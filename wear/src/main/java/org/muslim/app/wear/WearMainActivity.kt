package org.muslim.app.wear

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.core.content.edit
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.muslim.app.core.common.design.GlassTintOption
import org.muslim.app.core.common.design.LiquidGlassSpec
import org.muslim.app.core.common.design.MuslimAccentOption
import org.muslim.app.core.common.design.MuslimThemeConfig
import org.muslim.app.core.common.design.MuslimThemeMode
import org.muslim.app.core.common.design.MuslimThemePalette
import org.muslim.app.core.common.design.resolveThemePalette
import org.muslim.app.core.common.wear.WearPrayerSnapshot
import java.text.DateFormat
import java.util.Date

/**
 * A compact, paired-phone Wear OS companion. It never calculates prayer times
 * or stores location: it renders the latest snapshot the phone explicitly
 * synchronized and relays a single tasbih increment when tapped.
 */
class WearMainActivity : ComponentActivity(), SharedPreferences.OnSharedPreferenceChangeListener {

    private val connectionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var refreshJob: Job? = null

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(
            newBase.withSyncedWearLocale(WearSnapshotStore.readLanguageTag(newBase)),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WearCompanionApp() }
    }

    override fun onStart() {
        super.onStart()
        WearSnapshotStore.preferences(this).registerOnSharedPreferenceChangeListener(this)
    }

    override fun onResume() {
        super.onResume()
        refreshJob?.cancel()
        refreshJob = connectionScope.launch {
            WearConnectionManager.refreshFromPhone(applicationContext)
        }
    }

    override fun onStop() {
        WearSnapshotStore.preferences(this).unregisterOnSharedPreferenceChangeListener(this)
        super.onStop()
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        if (key == WearSnapshotStore.LANGUAGE_PREFERENCE_KEY && !isFinishing) {
            recreate()
        }
    }

    override fun onDestroy() {
        connectionScope.cancel()
        super.onDestroy()
    }
}

@Suppress("LongMethod")
@Composable
private fun WearCompanionApp() {
    val context = LocalContext.current
    val actionScope = rememberCoroutineScope()
    var snapshot by remember { mutableStateOf(WearSnapshotStore.read(context)) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var hapticsEnabled by remember {
        mutableStateOf(
            context.getSharedPreferences(HAPTICS_FILE, Activity.MODE_PRIVATE)
                .getBoolean(HAPTICS_ENABLED, true),
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            snapshot = WearSnapshotStore.read(context)
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val themeConfig = MuslimThemeConfig(
        mode = MuslimThemeMode.fromStorage(snapshot?.themeMode),
        glassTint = GlassTintOption.fromStorage(snapshot?.glassTint),
        accent = MuslimAccentOption.fromStorage(snapshot?.accentColor),
    )
    val palette = resolveThemePalette(themeConfig, snapshot?.highContrast == true)
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Color(palette.accentArgb),
            onPrimary = Color(palette.onAccentArgb),
            primaryContainer = Color(palette.selectedFillArgb),
            onPrimaryContainer = Color(palette.selectedContentArgb),
            background = Color(palette.backgroundArgb),
            onBackground = Color(palette.onBackgroundArgb),
            onSurface = Color(palette.onBackgroundArgb),
            onSurfaceVariant = Color(palette.mutedContentArgb),
            error = Color(palette.errorArgb),
            onError = Color(palette.onErrorArgb),
            outline = Color(palette.controlBorderArgb),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(Color(palette.backgroundArgb))
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WearGlassPanel(palette = palette) {
                Text(
                    text = stringResource(org.muslim.app.wear.R.string.wear_next_prayer),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(palette.accentArgb),
                )
                snapshot?.let { state ->
                    PrayerOverview(snapshot = state, nowMillis = nowMillis)
                } ?: Text(
                    text = stringResource(org.muslim.app.wear.R.string.wear_app_name),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            snapshot?.let { state ->
                WearGlassPanel(palette = palette) {
                    Text(
                        text = stringResource(org.muslim.app.wear.R.string.wear_tasbih),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(palette.accentArgb),
                    )
                    Text(
                        text = state.tasbihPhrase,
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = state.tasbihCount.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(
                            org.muslim.app.wear.R.string.wear_tasbih_of_target,
                            state.tasbihTarget,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Button(
                        onClick = {
                            if (hapticsEnabled) {
                                (context as? Activity)?.window?.decorView?.performHapticFeedback(
                                    HapticFeedbackConstants.CONFIRM,
                                )
                            }
                            actionScope.launch { WearConnectionManager.sendTasbihIncrement(context) }
                        },
                    ) {
                        Text(text = stringResource(org.muslim.app.wear.R.string.wear_increment))
                    }
                }
            }
            Button(
                onClick = {
                    hapticsEnabled = !hapticsEnabled
                    context.getSharedPreferences(HAPTICS_FILE, Activity.MODE_PRIVATE).edit {
                        putBoolean(HAPTICS_ENABLED, hapticsEnabled)
                    }
                },
            ) {
                Text(
                    text = (if (hapticsEnabled) "✓ " else "○ ") +
                        stringResource(org.muslim.app.wear.R.string.wear_vibration),
                )
            }
        }
    }
}


@Composable
private fun WearGlassPanel(palette: MuslimThemePalette, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(LiquidGlassSpec.SmallRadiusDp.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(palette.surfaceFillArgb))
            .border(1.dp, Color(palette.surfaceBorderArgb), shape),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            content = content,
        )
    }
}

@Composable
private fun PrayerOverview(snapshot: WearPrayerSnapshot, nowMillis: Long) {
    val nextPrayerAt = snapshot.nextPrayerAtEpochMillis
    val nextPrayerName = localizedPrayerName(snapshot)
    if (nextPrayerAt == null || nextPrayerName.isBlank()) {
        Text(text = stringResource(org.muslim.app.wear.R.string.wear_no_prayer))
        return
    }
    Text(
        text = nextPrayerName,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
    )
    Text(
        text = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(nextPrayerAt)),
        style = MaterialTheme.typography.bodySmall,
    )
    Text(
        text = stringResource(
            org.muslim.app.wear.R.string.wear_countdown,
            formatCountdown((nextPrayerAt - nowMillis).coerceAtLeast(0L)),
        ),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun localizedPrayerName(snapshot: WearPrayerSnapshot): String =
    when (snapshot.nextPrayerId) {
        "fajr" -> stringResource(org.muslim.app.wear.R.string.wear_prayer_fajr)
        "sunrise" -> stringResource(org.muslim.app.wear.R.string.wear_prayer_sunrise)
        "dhuhr" -> stringResource(org.muslim.app.wear.R.string.wear_prayer_dhuhr)
        "asr" -> stringResource(org.muslim.app.wear.R.string.wear_prayer_asr)
        "maghrib" -> stringResource(org.muslim.app.wear.R.string.wear_prayer_maghrib)
        "isha" -> stringResource(org.muslim.app.wear.R.string.wear_prayer_isha)
        else -> snapshot.nextPrayerName.orEmpty()
    }

private fun formatCountdown(millis: Long): String {
    val totalSeconds = millis / 1_000L
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    return if (hours > 0) "%d:%02d".format(hours, minutes) else "%d:%02d".format(minutes, totalSeconds % 60L)
}

private const val HAPTICS_FILE = "wear_haptics"
private const val HAPTICS_ENABLED = "enabled"
