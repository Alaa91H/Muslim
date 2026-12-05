package org.muslim.app.core.datastore

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.core.content.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import org.muslim.app.core.common.design.GlassTintOption
import org.muslim.app.core.common.design.MuslimAccentOption
import org.muslim.app.core.common.design.MuslimThemeConfig
import org.muslim.app.core.common.design.MuslimThemeMode
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.appPreferencesDataStore by preferencesDataStore(name = "app_preferences")

/**
 * Persists the app-wide preferences ([AppPreferences]) in a DataStore on the
 * device. This is the single source for the app language, motion and
 * accessibility-related toggles (PROJECT_PROMPT.md §4/§5/§6).
 */
@Singleton
class AppPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    val preferences: Flow<AppPreferences> = context.appPreferencesDataStore.data.map { prefs ->
        AppPreferences(
            languageCode = prefs[Keys.LANGUAGE] ?: AppPreferences.SYSTEM_LANGUAGE,
            reduceAnimations = prefs[Keys.REDUCE_ANIMATIONS] ?: false,
            startTab = prefs[Keys.START_TAB] ?: AppPreferences.START_TAB_HOME,
            timeFormat24h = prefs[Keys.TIME_FORMAT_24H] ?: false,
            accessibilityReadingMode = prefs[Keys.ACCESSIBILITY_READING_MODE] ?: false,
            informationDensity = enumOr(prefs[Keys.INFORMATION_DENSITY], AppInformationDensity.Comfortable),
            accessibilityHighContrast = prefs[Keys.ACCESSIBILITY_HIGH_CONTRAST] ?: false,
            themeMode = MuslimThemeMode.fromStorage(prefs[Keys.THEME_MODE]),
            glassTint = GlassTintOption.fromStorage(prefs[Keys.GLASS_TINT]),
            accentColor = MuslimAccentOption.fromStorage(prefs[Keys.ACCENT_COLOR]),
            voiceNavigationEnabled = prefs[Keys.VOICE_NAVIGATION_ENABLED] ?: false,
            wearCompanionEnabled = prefs[Keys.WEAR_COMPANION_ENABLED] ?: false,
            showPrayerTrackerOnHome = prefs[Keys.SHOW_PRAYER_TRACKER_ON_HOME] ?: false,
            smartHomeBridgeEnabled = prefs[Keys.SMART_HOME_BRIDGE_ENABLED] ?: false,
            smartHomeBridgeEndpoint = prefs[Keys.SMART_HOME_BRIDGE_ENDPOINT].orEmpty(),
            moreSectionOrder = AppPreferences.decodeSectionOrder(prefs[Keys.MORE_SECTION_ORDER]),
            hiddenMoreSections = AppPreferences.decodeHiddenSections(prefs[Keys.MORE_SECTION_HIDDEN]),
            updateCheckEnabled = prefs[Keys.UPDATE_CHECK_ENABLED] ?: false,
            updateCheckFrequency = prefs[Keys.UPDATE_CHECK_FREQUENCY] ?: AppPreferences.UPDATE_CHECK_DAILY,
            updateChannel = prefs[Keys.UPDATE_CHANNEL]
                ?.takeIf {
                    it == AppPreferences.UPDATE_CHANNEL_STABLE ||
                        it == AppPreferences.UPDATE_CHANNEL_BETA
                }
                ?: AppPreferences.UPDATE_CHANNEL_STABLE,
            autoUpdateEnabled = prefs[Keys.AUTO_UPDATE_ENABLED] ?: false,
            autoUpdateWifiOnly = prefs[Keys.AUTO_UPDATE_WIFI_ONLY] ?: true,
            lastUpdateCheckEpoch = prefs[Keys.LAST_UPDATE_CHECK] ?: 0L,
            lastNotifiedUpdateVersion = prefs[Keys.LAST_NOTIFIED_UPDATE_VERSION].orEmpty(),
            nearbyMosqueSearchRadiusKm = (prefs[Keys.NEARBY_MOSQUE_SEARCH_RADIUS_KM]
                ?: AppPreferences.DEFAULT_NEARBY_MOSQUE_RADIUS_KM)
                .takeIf { it in AppPreferences.NEARBY_MOSQUE_RADIUS_OPTIONS_KM }
                ?: AppPreferences.DEFAULT_NEARBY_MOSQUE_RADIUS_KM,
            nearbyMosqueCacheJson = prefs[Keys.NEARBY_MOSQUE_CACHE_JSON].orEmpty(),
            nearbyMosqueCacheSavedAtEpochMillis = prefs[Keys.NEARBY_MOSQUE_CACHE_SAVED_AT] ?: 0L,
            updateDownloadId = prefs[Keys.UPDATE_DOWNLOAD_ID] ?: -1L,
            updateDownloadVersion = prefs[Keys.UPDATE_DOWNLOAD_VERSION].orEmpty(),
            updateDownloadFileName = prefs[Keys.UPDATE_DOWNLOAD_FILE_NAME].orEmpty(),
            updateDownloadSha256 = prefs[Keys.UPDATE_DOWNLOAD_SHA256].orEmpty(),
            updateDownloadVersionCode = prefs[Keys.UPDATE_DOWNLOAD_VERSION_CODE] ?: 0L,
        )
    }

    suspend fun setLanguage(languageCode: String) {
        edit { prefs -> prefs[Keys.LANGUAGE] = languageCode }
        // Synchronous mirror so attachBaseContext can apply the locale without
        // an async read (DataStore cannot be read synchronously).
        languageMirror.edit { putString(LOCALE_MIRROR_KEY, languageCode) }
    }

    suspend fun setReduceAnimations(enabled: Boolean) = edit { prefs -> prefs[Keys.REDUCE_ANIMATIONS] = enabled }

    suspend fun setStartTab(route: String) {
        edit { prefs -> prefs[Keys.START_TAB] = route }
        // Synchronous mirror so the chosen start tab can be read at launch
        // without an async DataStore read (same pattern as language/time).
        startTabMirror.edit { putString("start_tab", route) }
    }

    suspend fun setTimeFormat24h(use24h: Boolean) {
        edit { prefs -> prefs[Keys.TIME_FORMAT_24H] = use24h }
        // Synchronous mirror so background services/widgets can format without
        // an async DataStore read (same pattern as the language mirror).
        timeFormatMirror.edit { putBoolean(Keys.TIME_FORMAT_24H.name, use24h) }
    }

    suspend fun setAccessibilityReadingMode(enabled: Boolean) {
        edit { prefs -> prefs[Keys.ACCESSIBILITY_READING_MODE] = enabled }
    }

    /** Persists the preferred amount of supporting information in adaptable UI surfaces. */
    suspend fun setInformationDensity(density: AppInformationDensity) {
        edit { prefs -> prefs[Keys.INFORMATION_DENSITY] = density.name }
    }

    suspend fun setAccessibilityHighContrast(enabled: Boolean) {
        edit { prefs -> prefs[Keys.ACCESSIBILITY_HIGH_CONTRAST] = enabled }
        themeMirror.edit { putBoolean(THEME_MIRROR_HIGH_CONTRAST, enabled) }
    }

    /** Persists the brightness mode and mirrors it for the next cold start. */
    suspend fun setThemeMode(mode: MuslimThemeMode) {
        edit { prefs -> prefs[Keys.THEME_MODE] = mode.storageKey }
        themeMirror.edit { putString(THEME_MIRROR_MODE, mode.storageKey) }
    }

    /** Persists the curated glass tint and mirrors it for the next cold start. */
    suspend fun setGlassTint(tint: GlassTintOption) {
        edit { prefs -> prefs[Keys.GLASS_TINT] = tint.storageKey }
        themeMirror.edit { putString(THEME_MIRROR_TINT, tint.storageKey) }
    }

    /** Persists the curated accent and mirrors it for the next cold start. */
    suspend fun setAccentColor(accent: MuslimAccentOption) {
        edit { prefs -> prefs[Keys.ACCENT_COLOR] = accent.storageKey }
        themeMirror.edit { putString(THEME_MIRROR_ACCENT, accent.storageKey) }
    }

    suspend fun setVoiceNavigationEnabled(enabled: Boolean) {
        edit { prefs -> prefs[Keys.VOICE_NAVIGATION_ENABLED] = enabled }
    }

    suspend fun setWearCompanionEnabled(enabled: Boolean) {
        edit { prefs -> prefs[Keys.WEAR_COMPANION_ENABLED] = enabled }
    }

    suspend fun setShowPrayerTrackerOnHome(enabled: Boolean) {
        edit { prefs -> prefs[Keys.SHOW_PRAYER_TRACKER_ON_HOME] = enabled }
    }

    suspend fun setSmartHomeBridgeEnabled(enabled: Boolean) {
        edit { prefs -> prefs[Keys.SMART_HOME_BRIDGE_ENABLED] = enabled }
    }

    suspend fun setSmartHomeBridgeEndpoint(endpoint: String) {
        edit { prefs -> prefs[Keys.SMART_HOME_BRIDGE_ENDPOINT] = endpoint.trim() }
    }

    /** Persists the user-defined order of the "More" hub sections. */
    suspend fun setMoreSectionOrder(order: List<String>) {
        edit { prefs -> prefs[Keys.MORE_SECTION_ORDER] = order.joinToString(",") }
    }

    /** Persists the set of "More" hub sections the user chose to hide. */
    suspend fun setHiddenMoreSections(hidden: Set<String>) {
        edit { prefs ->
            if (hidden.isEmpty()) prefs.remove(Keys.MORE_SECTION_HIDDEN)
            else prefs[Keys.MORE_SECTION_HIDDEN] = hidden.joinToString(",")
        }
    }

    /**
     * Returns whether the initial-install permission flow has not yet been
     * shown. This is intentionally separate from each system grant state: a
     * user may decline a permission and later revisit the Permission Center.
     */
    suspend fun isInitialPermissionSetupPending(): Boolean =
        context.appPreferencesDataStore.data.first()[Keys.INITIAL_PERMISSION_SETUP_HANDLED] != true

    /** Marks the one-time first-install permission flow as handled. */
    suspend fun markInitialPermissionSetupHandled() {
        edit { prefs -> prefs[Keys.INITIAL_PERMISSION_SETUP_HANDLED] = true }
    }

    /** Turns the periodic update check on/off (off by default). */
    suspend fun setUpdateCheckEnabled(enabled: Boolean) {
        edit { prefs -> prefs[Keys.UPDATE_CHECK_ENABLED] = enabled }
    }

    /** Sets the update-check cadence (daily/weekly/monthly). */
    suspend fun setUpdateCheckFrequency(frequency: String) {
        edit { prefs -> prefs[Keys.UPDATE_CHECK_FREQUENCY] = frequency }
    }

    /** Selects stable-only or beta-inclusive GitHub release discovery. */
    suspend fun setUpdateChannel(channel: String) {
        require(
            channel == AppPreferences.UPDATE_CHANNEL_STABLE ||
                channel == AppPreferences.UPDATE_CHANNEL_BETA,
        ) { "Unsupported update channel: $channel" }
        edit { prefs -> prefs[Keys.UPDATE_CHANNEL] = channel }
    }

    /** Enables/disables automatic download of newly discovered releases. */
    suspend fun setAutoUpdateEnabled(enabled: Boolean) {
        edit { prefs -> prefs[Keys.AUTO_UPDATE_ENABLED] = enabled }
    }

    /** Restricts automatic update downloads to Wi-Fi. */
    suspend fun setAutoUpdateWifiOnly(enabled: Boolean) {
        edit { prefs -> prefs[Keys.AUTO_UPDATE_WIFI_ONLY] = enabled }
    }

    /** Records the timestamp of the last successful update check. */
    suspend fun setLastUpdateCheck(epochMillis: Long) {
        edit { prefs -> prefs[Keys.LAST_UPDATE_CHECK] = epochMillis }
    }

    /** Records the release version for which a notification was actually posted. */
    suspend fun setLastNotifiedUpdateVersion(version: String) {
        edit { prefs -> prefs[Keys.LAST_NOTIFIED_UPDATE_VERSION] = version.trim() }
    }

    /** Persists the DownloadManager record so download state survives process death. */
    suspend fun setUpdateDownload(
        id: Long,
        version: String,
        fileName: String,
        sha256: String?,
        versionCode: Long?,
    ) {
        edit { prefs ->
            prefs[Keys.UPDATE_DOWNLOAD_ID] = id
            prefs[Keys.UPDATE_DOWNLOAD_VERSION] = version.trim()
            prefs[Keys.UPDATE_DOWNLOAD_FILE_NAME] = fileName
            if (sha256.isNullOrBlank()) prefs.remove(Keys.UPDATE_DOWNLOAD_SHA256)
            else prefs[Keys.UPDATE_DOWNLOAD_SHA256] = sha256.trim().lowercase()
            if (versionCode == null || versionCode <= 0L) prefs.remove(Keys.UPDATE_DOWNLOAD_VERSION_CODE)
            else prefs[Keys.UPDATE_DOWNLOAD_VERSION_CODE] = versionCode
        }
    }

    /** Clears persisted update-download metadata after replacement/cancellation. */
    suspend fun clearUpdateDownload() {
        edit { prefs ->
            prefs.remove(Keys.UPDATE_DOWNLOAD_ID)
            prefs.remove(Keys.UPDATE_DOWNLOAD_VERSION)
            prefs.remove(Keys.UPDATE_DOWNLOAD_FILE_NAME)
            prefs.remove(Keys.UPDATE_DOWNLOAD_SHA256)
            prefs.remove(Keys.UPDATE_DOWNLOAD_VERSION_CODE)
        }
    }

    /** Persists a supported nearby-mosque radius and rejects corrupted values. */
    suspend fun setNearbyMosqueSearchRadiusKm(radiusKm: Int) {
        require(radiusKm in AppPreferences.NEARBY_MOSQUE_RADIUS_OPTIONS_KM) { "Unsupported mosque radius: $radiusKm" }
        edit { prefs -> prefs[Keys.NEARBY_MOSQUE_SEARCH_RADIUS_KM] = radiusKm }
    }

    /** Stores raw mosque places and their refresh timestamp; user distances are always recalculated. */
    suspend fun setNearbyMosqueCache(serializedPlaces: String, savedAtEpochMillis: Long) {
        edit { prefs ->
            prefs[Keys.NEARBY_MOSQUE_CACHE_JSON] = serializedPlaces
            prefs[Keys.NEARBY_MOSQUE_CACHE_SAVED_AT] = savedAtEpochMillis
        }
    }

    /** Blocking read of the 24-hour flag, safe for services and widget workers. */
    fun readTimeFormat24hSync(): Boolean =
        timeFormatMirror.getBoolean(Keys.TIME_FORMAT_24H.name, false)

    /**
     * Blocking theme read used before the first Compose frame so a persisted
     * light/AMOLED choice cannot flash the default dark theme on launch.
     */
    fun readThemeConfigSync(): MuslimThemeConfig = themeConfigFromValues(
        mode = themeMirror.getString(THEME_MIRROR_MODE, null),
        glassTint = themeMirror.getString(THEME_MIRROR_TINT, null),
        accent = themeMirror.getString(THEME_MIRROR_ACCENT, null),
    )

    /** Blocking read of the high-contrast accessibility layer for the first frame. */
    fun readHighContrastSync(): Boolean =
        themeMirror.getBoolean(THEME_MIRROR_HIGH_CONTRAST, false)

    /** Blocking read of the persisted language, safe for [android.app.Activity.attachBaseContext]. */
    fun readLanguageSync(): String =
        languageMirror.getString(LOCALE_MIRROR_KEY, AppPreferences.SYSTEM_LANGUAGE)
            ?: AppPreferences.SYSTEM_LANGUAGE

    /**
     * Blocking read of the chosen start tab, safe for cold start. The mirror
     * is deliberately read **once** per process so that changing the setting
     * from Settings only persists the choice instead of navigating there.
     */
    fun readStartTabSync(): String =
        startTabMirror.getString("start_tab", AppPreferences.START_TAB_HOME)
            ?: AppPreferences.START_TAB_HOME

    private fun <T : Enum<T>> enumOr(value: String?, default: T): T =
        value?.let { raw -> default::class.java.enumConstants?.firstOrNull { it.name == raw } } ?: default

    private suspend fun edit(transform: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.appPreferencesDataStore.edit { prefs -> transform(prefs) }
    }

    private val languageMirror: SharedPreferences
        get() = context.getSharedPreferences(LOCALE_MIRROR_FILE, Context.MODE_PRIVATE)

    private val startTabMirror: SharedPreferences
        get() = context.getSharedPreferences("app_start_tab", Context.MODE_PRIVATE)

    private val timeFormatMirror: SharedPreferences
        get() = context.getSharedPreferences("app_time_format", Context.MODE_PRIVATE)

    private val themeMirror: SharedPreferences
        get() = context.getSharedPreferences(THEME_MIRROR_FILE, Context.MODE_PRIVATE)

    companion object {
        /** Mirror file/key for the UI language (see [setLanguage]). */
        const val LOCALE_MIRROR_FILE = "app_locale"
        const val LOCALE_MIRROR_KEY = "language"

        /** Synchronous mirror used before Compose is attached. */
        const val THEME_MIRROR_FILE = "app_theme"
        const val THEME_MIRROR_MODE = "mode"
        const val THEME_MIRROR_TINT = "glass_tint"
        const val THEME_MIRROR_ACCENT = "accent"
        const val THEME_MIRROR_HIGH_CONTRAST = "high_contrast"

        /**
         * Decodes the synchronous launch mirror defensively: corrupt or old
         * values fall back per role instead of rejecting the whole mirror.
         */
        fun themeConfigFromValues(
            mode: String?,
            glassTint: String?,
            accent: String?,
        ): MuslimThemeConfig = MuslimThemeConfig(
            mode = MuslimThemeMode.fromStorage(mode),
            glassTint = GlassTintOption.fromStorage(glassTint),
            accent = MuslimAccentOption.fromStorage(accent),
        )
    }

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val REDUCE_ANIMATIONS = booleanPreferencesKey("reduce_animations")
        val START_TAB = stringPreferencesKey("start_tab")
        val TIME_FORMAT_24H = booleanPreferencesKey("time_format_24h")
        val ACCESSIBILITY_READING_MODE = booleanPreferencesKey("accessibility_reading_mode")
        val INFORMATION_DENSITY = stringPreferencesKey("information_density")
        val ACCESSIBILITY_HIGH_CONTRAST = booleanPreferencesKey("accessibility_high_contrast")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val GLASS_TINT = stringPreferencesKey("glass_tint")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val VOICE_NAVIGATION_ENABLED = booleanPreferencesKey("voice_navigation_enabled")
        val WEAR_COMPANION_ENABLED = booleanPreferencesKey("wear_companion_enabled")
        val SHOW_PRAYER_TRACKER_ON_HOME = booleanPreferencesKey("show_prayer_tracker_on_home")
        val SMART_HOME_BRIDGE_ENABLED = booleanPreferencesKey("smart_home_bridge_enabled")
        val SMART_HOME_BRIDGE_ENDPOINT = stringPreferencesKey("smart_home_bridge_endpoint")
        val MORE_SECTION_ORDER = stringPreferencesKey("more_section_order")
        val MORE_SECTION_HIDDEN = stringPreferencesKey("more_section_hidden")
        val UPDATE_CHECK_ENABLED = booleanPreferencesKey("update_check_enabled")
        val UPDATE_CHECK_FREQUENCY = stringPreferencesKey("update_check_frequency")
        val UPDATE_CHANNEL = stringPreferencesKey("update_channel")
        val AUTO_UPDATE_ENABLED = booleanPreferencesKey("auto_update_enabled")
        val AUTO_UPDATE_WIFI_ONLY = booleanPreferencesKey("auto_update_wifi_only")
        val LAST_UPDATE_CHECK = androidx.datastore.preferences.core.longPreferencesKey("last_update_check")
        val LAST_NOTIFIED_UPDATE_VERSION = stringPreferencesKey("last_notified_update_version")
        val UPDATE_DOWNLOAD_ID = androidx.datastore.preferences.core.longPreferencesKey("update_download_id")
        val UPDATE_DOWNLOAD_VERSION = stringPreferencesKey("update_download_version")
        val UPDATE_DOWNLOAD_FILE_NAME = stringPreferencesKey("update_download_file_name")
        val UPDATE_DOWNLOAD_SHA256 = stringPreferencesKey("update_download_sha256")
        val UPDATE_DOWNLOAD_VERSION_CODE = androidx.datastore.preferences.core.longPreferencesKey("update_download_version_code")
        val NEARBY_MOSQUE_SEARCH_RADIUS_KM = androidx.datastore.preferences.core.intPreferencesKey("nearby_mosque_search_radius_km")
        val NEARBY_MOSQUE_CACHE_JSON = stringPreferencesKey("nearby_mosque_cache_json")
        val NEARBY_MOSQUE_CACHE_SAVED_AT = androidx.datastore.preferences.core.longPreferencesKey("nearby_mosque_cache_saved_at")
        val INITIAL_PERMISSION_SETUP_HANDLED = booleanPreferencesKey("initial_permission_setup_handled")
    }

}
