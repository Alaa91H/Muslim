package org.muslim.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.muslim.app.crash.AppError
import org.muslim.app.crash.AppErrorBus
import org.muslim.app.crash.CrashLogStore
import org.muslim.app.core.notifications.NotificationChannels
import org.muslim.app.core.permissions.AppPermission
import org.muslim.app.core.permissions.PermissionManager
import org.muslim.app.core.common.design.MuslimThemeConfig
import org.muslim.app.core.common.design.resolveThemePalette
import org.muslim.app.core.datastore.AppPreferencesRepository
import org.muslim.app.core.datastore.prayer.PrayerSettingsRepository
import org.muslim.app.feature.prayertimes.notifications.AdhanScheduler
import org.muslim.app.feature.prayertimes.notifications.NextAdhanService
import org.muslim.app.feature.prayertimes.widget.refreshPrayerTimesWidgets
import org.muslim.app.feature.tasbih.widget.refreshMisbahaWidgets
import org.muslim.app.feature.settings.locale.withAppLocale
import org.muslim.app.feature.settings.update.UpdateCheckScheduler
import org.muslim.app.ui.MuslimApp
import org.muslim.app.ui.systemBarStyle
import org.muslim.app.cast.QuranCastPlayback
import org.muslim.app.cast.QuranCastPlaybackCallbacks
import org.muslim.app.cast.CastReceiverConfig
import org.muslim.app.feature.quran.domain.QuranCastPayload
import org.muslim.app.feature.quran.ui.LocalQuranCastPayloadSink
import org.muslim.app.feature.quran.ui.LocalQuranCastPlaybackSink
import org.muslim.app.feature.quran.ui.LocalQuranCastConnected
import org.muslim.app.feature.quran.ui.LocalQuranCastDeviceName
import org.muslim.app.feature.quran.ui.LocalQuranCastError
import org.muslim.app.feature.quran.ui.LocalQuranCastStartSink
import org.muslim.app.feature.quran.ui.QuranCastHandoffManager
import android.util.Log
import java.util.ArrayDeque
import javax.inject.Inject

/**
 * Single-activity entry point hosting the main navigation graph.
 *
 * Also wires app-startup concerns: notification channels, the first-install
 * permission flow, and (re)scheduling the Adhan alarms from persisted settings.
 */
@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    private var castPlayback: QuranCastPlayback? = null
    private var pendingCastPayload: QuranCastPayload? = null
    private val castConnected = mutableStateOf(false)
    private val castDeviceName = mutableStateOf<String?>(null)
    private val castError = mutableStateOf<String?>(null)

    @Inject
    lateinit var settingsRepository: PrayerSettingsRepository

    @Inject
    lateinit var appPreferencesRepository: AppPreferencesRepository

    @Inject
    lateinit var adhanScheduler: AdhanScheduler

    @Inject
    lateinit var permissionManager: PermissionManager

    @Inject
    lateinit var quranCastHandoffManager: QuranCastHandoffManager

    /** Tab requested by an App Shortcut (`muslim://times` etc.), else home. */
    private val targetRoute = MutableStateFlow(ROUTE_HOME)

    /** Special-access pages must be opened one at a time by Android. */
    private val initialSpecialPermissionQueue = ArrayDeque<AppPermission>()

    private val initialRuntimePermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            launchNextInitialSpecialAccess()
        }

    private val initialSpecialAccessLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            launchNextInitialSpecialAccess()
        }

    /**
     * Applies the user-chosen UI language before any resource is inflated.
     * The value comes from a synchronous mirror updated on every change.
     * Hilt fields are not injected yet at this stage, so the repository is
     * resolved through an [EntryPoint] on the application graph.
     */
    override fun attachBaseContext(newBase: Context) {
        val repository = EntryPointAccessors
            .fromApplication(newBase.applicationContext, LocaleEntryPoint::class.java)
            .appPreferencesRepository()
        val localizedBase = newBase.withAppLocale(repository.readLanguageSync())
        // The CI screenshot matrix needs deterministic large-font renders on
        // emulator images that do not honor `settings put system font_scale`.
        // This hook is debug-only; production always follows Android's setting.
        val qaFontScale = if (BuildConfig.DEBUG) {
            newBase.getSharedPreferences(QA_OVERRIDE_PREFERENCES, Context.MODE_PRIVATE)
                .getFloat(QA_FONT_SCALE_KEY, 0f)
        } else {
            0f
        }
        val baseContext = if (qaFontScale in QA_FONT_SCALE_MIN..QA_FONT_SCALE_MAX) {
            localizedBase.createConfigurationContext(
                Configuration(localizedBase.resources.configuration).apply { fontScale = qaFontScale },
            )
        } else {
            localizedBase
        }
        super.attachBaseContext(baseContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialPalette = resolveThemePalette(
            appPreferencesRepository.readThemeConfigSync(),
            appPreferencesRepository.readHighContrastSync(),
        )
        setTheme(if (initialPalette.isLight) R.style.Theme_Muslim_Light else R.style.Theme_Muslim)
        window.setBackgroundDrawable(ColorDrawable(initialPalette.backgroundArgb))
        enableEdgeToEdge(
            statusBarStyle = initialPalette.systemBarStyle(),
            navigationBarStyle = initialPalette.systemBarStyle(),
        )
        castPlayback = createCastPlayback()

        // Surface the persisted fatal crash (from the auto-relaunch) once.
        showPreviousCrashIfAny()

        NotificationChannels.create(this)
        requestInitialPermissionsOnFreshInstall()
        lifecycleScope.launch {
            val settings = settingsRepository.settings.first()
            // Preserve the user's per-prayer sound and volume choices exactly.
            // Readiness can diagnose a quiet configuration, but app startup must
            // never rewrite it or make the scheduled delivery louder than chosen.
            adhanScheduler.schedule(settings)
            // Keep the permanent next-adhan countdown notification fresh.
            NextAdhanService.start(applicationContext)
            // Re-anchor the optional update check to the persisted cadence
            // (daily/weekly/monthly) — or cancel it when the user turned it off.
            val prefs = appPreferencesRepository.preferences.first()
            withContext(Dispatchers.IO) {
                if (prefs.updateCheckEnabled) {
                    UpdateCheckScheduler.schedule(applicationContext, prefs.updateCheckFrequency)
                } else {
                    UpdateCheckScheduler.cancel(applicationContext)
                }
            }
        }
        // Keep both widgets on the live palette. The first emission also gives
        // every app open a fresh countdown; later emissions are appearance edits.
        lifecycleScope.launch {
            var lastAppearance: Pair<MuslimThemeConfig, Boolean>? = null
            appPreferencesRepository.preferences.collect { preferences ->
                val appearance = preferences.themeConfig to preferences.accessibilityHighContrast
                if (appearance == lastAppearance) return@collect
                lastAppearance = appearance
                refreshPrayerTimesWidgets(applicationContext)
                refreshMisbahaWidgets(applicationContext)
            }
        }
        targetRoute.value = routeFromIntent(intent)
        val castPayloadSink: (QuranCastPayload?) -> Unit = { payload ->
            pendingCastPayload = payload
        }
        val castPlaybackSink: (Boolean?) -> Unit = { shouldPlay ->
            if (shouldPlay != null && castPlayback?.isConnected() == true) {
                castPlayback?.syncPlayback(shouldPlay)
            }
        }
        val castStartSink: (QuranCastPayload, org.muslim.app.feature.quran.data.RecitationPlaybackSnapshot) -> Unit = { payload, snapshot ->
            if (castPlayback?.isConnected() == true) {
                castPlayback?.loadSnapshot(payload, snapshot)
            }
        }
        setContent {
            CompositionLocalProvider(
                LocalQuranCastPayloadSink provides castPayloadSink,
                LocalQuranCastPlaybackSink provides castPlaybackSink,
                LocalQuranCastConnected provides castConnected.value,
                LocalQuranCastDeviceName provides castDeviceName.value,
                LocalQuranCastError provides castError.value,
                LocalQuranCastStartSink provides castStartSink,
            ) {
                val route by targetRoute.collectAsStateWithLifecycle()
                MuslimApp(
                    initialRoute = route,
                    // Read once per process: changing the start tab in Settings only
                    // persists the choice; it takes effect on the next cold start.
                    initialStartTab = appPreferencesRepository.readStartTabSync(),
                    onLanguageChanged = ::recreate,
                )
            }
        }
    }

    private fun createCastPlayback(): QuranCastPlayback? = runCatching {
        QuranCastPlayback(this, QuranCastPlaybackCallbacks(
            onSessionChanged = { connected ->
                castConnected.value = connected
                castDeviceName.value = if (connected) castPlayback?.deviceName() else null
                if (connected) castError.value = null
                if (connected) {
                    pendingCastPayload?.let { castPlayback?.sendCurrentState(it) }
                }
            },
            onError = { message ->
                castError.value = message
                Log.w("MuslimCast", message)
            },
            mediaUrlFor = { payload ->
                quranCastHandoffManager.mediaUrl(payload)
            },
            onRemoteEnded = {
                val (position, playing) = castPlayback?.lastRemotePosition ?: (0L to false)
                quranCastHandoffManager.handoffToLocal(position, playing)
                quranCastHandoffManager.endSession()
                castConnected.value = false
                castDeviceName.value = null
            },
            onRemoteAccepted = { position ->
                quranCastHandoffManager.handoffToRemote(position)
            },
            onRemoteProgress = { position, duration, playing ->
                quranCastHandoffManager.acceptRemotePosition(position, duration, playing)
            },
            onRemoteItemEnded = quranCastHandoffManager::onRemoteMediaEnded,
            customReceiverEnabled = CastReceiverConfig.applicationId(this) != null,
        ))
        }.onFailure { Log.w("MuslimCast", "Cast services are unavailable on this device.", it) }
            .getOrNull()
            ?.also {
                quranCastHandoffManager.onRemoteCommand = it::execute
                it.start()
            }

    override fun onResume() {
        super.onResume()
        runCatching { castPlayback?.start() }
        // Exact-alarm access is granted in a system settings screen. The first
        // launch may have scheduled a degraded inexact alarm before the user
        // returned from that screen, so always replace it with the correct
        // schedule when the activity resumes.
        lifecycleScope.launch {
            adhanScheduler.schedule(settingsRepository.settings.first())
        }
    }

    override fun onDestroy() {
        castPlayback?.release()
        quranCastHandoffManager.onRemoteCommand = null
        castPlayback = null
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        targetRoute.value = routeFromIntent(intent)
    }

    /** Maps a `muslim://<tab>` deep link (App Shortcuts) to a navigation route. */
    private fun routeFromIntent(intent: Intent?): String {
        val explicitRoute = intent?.getStringExtra(EXTRA_ROUTE)
        if (explicitRoute != null) return explicitRoute
        val data = intent?.data?.toString().orEmpty()
        return when {
            // The standalone times page was merged into the home tab ("أوقات
            // الصلاة"), so the old times shortcut now opens the home tab.
            data.startsWith("muslim://times") -> ROUTE_HOME
            data.startsWith("muslim://qibla") -> ROUTE_QIBLA
            // The update-available notification opens the in-app update screen.
            data.startsWith("muslim://settings/update") -> ROUTE_UPDATE
            data.startsWith("muslim://accessibility") -> ROUTE_ACCESSIBILITY
            data.startsWith("muslim://settings") -> ROUTE_SETTINGS
            data.startsWith("muslim://hadith") -> ROUTE_HADITH
            data.startsWith("muslim://finance") -> ROUTE_FINANCE
            data.startsWith("muslim://noorani") -> ROUTE_NOORANI
            data.startsWith("muslim://traveler") -> ROUTE_TRAVELER
            data.startsWith("muslim://history") -> ROUTE_HISTORY
            data.startsWith("muslim://learn") -> ROUTE_LEARN
            else -> ROUTE_HOME
        }
    }

    /** Re-reads the persisted fatal crash and shows the elegant error dialog once. */
    private fun showPreviousCrashIfAny() {
        lifecycleScope.launch(Dispatchers.IO) {
            val report = CrashLogStore.readLatest(this@MainActivity) ?: return@launch
            CrashLogStore.clear(this@MainActivity)
            withContext(Dispatchers.Main.immediate) {
                AppErrorBus.show(AppError(detail = report, fatal = true))
            }
        }
    }

    /**
     * Requests the app's runtime permissions on the first open after a fresh
     * install, then opens each applicable special-access setting in turn. Android
     * does not permit special access (exact alarms, DND, overlay, battery, and
     * notification listener) to be granted from one runtime dialog.
     */
    private fun requestInitialPermissionsOnFreshInstall() {
        lifecycleScope.launch {
            if (!isFreshInstall() || !appPreferencesRepository.isInitialPermissionSetupPending()) return@launch
            // Record before showing system UI. A denial remains manageable from
            // Settings, but the app must not repeatedly interrupt later launches.
            appPreferencesRepository.markInitialPermissionSetupHandled()

            initialSpecialPermissionQueue.clear()
            AppPermission.entries
                .filter { permission ->
                    permission.kind == AppPermission.Kind.SpecialAccess && !permissionManager.isGranted(permission)
                }
                .forEach(initialSpecialPermissionQueue::addLast)

            val runtimePermissions = AppPermission.entries
                .filter { permission ->
                    permission.kind == AppPermission.Kind.Runtime && permissionManager.canRequest(permission)
                }
                .flatMap { permission -> permissionManager.runtimeRequestArray(permission)?.asList().orEmpty() }
                .distinct()

            if (runtimePermissions.isEmpty()) {
                launchNextInitialSpecialAccess()
            } else {
                initialRuntimePermissionsLauncher.launch(runtimePermissions.toTypedArray())
            }
        }
    }

    /** Opens the next system-only access page after the previous one returns. */
    private fun launchNextInitialSpecialAccess() {
        while (initialSpecialPermissionQueue.isNotEmpty()) {
            val permission = initialSpecialPermissionQueue.removeFirst()
            if (permissionManager.isGranted(permission)) continue
            val intent = permissionManager.systemSettingsIntent(permission) ?: continue
            initialSpecialAccessLauncher.launch(intent)
            return
        }
    }

    @Suppress("DEPRECATION")
    private fun isFreshInstall(): Boolean = runCatching {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(
                packageName,
                android.content.pm.PackageManager.PackageInfoFlags.of(0),
            )
        } else {
            packageManager.getPackageInfo(packageName, 0)
        }
        packageInfo.firstInstallTime == packageInfo.lastUpdateTime
    }.getOrDefault(false)

    /** Exposes [AppPreferencesRepository] before the activity is injected. */
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface LocaleEntryPoint {
        fun appPreferencesRepository(): AppPreferencesRepository
    }

    private companion object {
        private const val QA_OVERRIDE_PREFERENCES = "uiux-qa-overrides"
        private const val QA_FONT_SCALE_KEY = "font-scale"
        private const val QA_FONT_SCALE_MIN = 0.8f
        private const val QA_FONT_SCALE_MAX = 3f
        const val ROUTE_HOME = "home"
        const val ROUTE_QIBLA = "qibla"
        const val ROUTE_SETTINGS = "settings"
        const val ROUTE_ACCESSIBILITY = "accessibility"
        const val ROUTE_HADITH = "hadith"
        const val ROUTE_FINANCE = "finance"
        const val ROUTE_NOORANI = "learn/noorani-new-muslim"
        const val ROUTE_TRAVELER = "learn/traveler-expat"
        const val ROUTE_HISTORY = "history"
        const val ROUTE_LEARN = "learn"
        const val ROUTE_UPDATE = "settings/update"
        const val EXTRA_ROUTE = "org.muslim.app.extra.ROUTE"
    }
}
