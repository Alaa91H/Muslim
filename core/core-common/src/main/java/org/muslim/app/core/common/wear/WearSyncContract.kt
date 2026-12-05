package org.muslim.app.core.common.wear

/**
 * Versioned, minimal payload contract shared by the phone and paired Wear OS
 * app. The contract contains no location, prayer-calculation settings, audio,
 * account identifiers, or home-automation credentials.
 */
object WearSyncContract {
    /** Capability advertised by the Android phone app. */
    const val CAPABILITY_PHONE_APP = "muslim_phone_companion_v1"

    /** Capability advertised by the Wear OS companion app. */
    const val CAPABILITY_WATCH_APP = "muslim_watch_companion_v1"

    const val DATA_PATH = "/muslim/wear/state/v1"
    const val SYNC_REQUEST_PATH = "/muslim/wear/sync-request/v1"
    const val TASBIH_INCREMENT_PATH = "/muslim/wear/tasbih/increment/v1"

    const val KEY_NEXT_PRAYER = "next_prayer"
    const val KEY_NEXT_PRAYER_ID = "next_prayer_id"
    const val KEY_NEXT_PRAYER_AT = "next_prayer_at"
    const val KEY_TASBIH_PHRASE = "tasbih_phrase"
    const val KEY_TASBIH_COUNT = "tasbih_count"
    const val KEY_TASBIH_TARGET = "tasbih_target"
    const val KEY_SYNCED_AT = "synced_at"
    const val KEY_LANGUAGE_TAG = "language_tag"

    /** Optional appearance keys: absent on older phones and safely defaulted. */
    const val KEY_THEME_MODE = "theme_mode"
    const val KEY_GLASS_TINT = "glass_tint"
    const val KEY_ACCENT_COLOR = "accent_color"
    const val KEY_HIGH_CONTRAST = "high_contrast"

    fun isSupportedIncrementPath(path: String): Boolean = path == TASBIH_INCREMENT_PATH

    fun isSupportedSyncRequestPath(path: String): Boolean = path == SYNC_REQUEST_PATH
}

/** A privacy-minimal snapshot rendered on the watch. */
data class WearPrayerSnapshot(
    val nextPrayerName: String?,
    /** Stable non-localized id used by the watch to render the prayer in its synced locale. */
    val nextPrayerId: String? = null,
    val nextPrayerAtEpochMillis: Long?,
    val tasbihPhrase: String,
    val tasbihCount: Int,
    val tasbihTarget: Int,
    val syncedAtEpochMillis: Long,
    /** Effective BCP-47 UI language resolved from the phone app setting. */
    val languageTag: String? = null,
    /** Brightness mode storage key; null means the watch uses the dark default. */
    val themeMode: String? = null,
    /** Curated glass tint storage key; null means neutral. */
    val glassTint: String? = null,
    /** Curated accent storage key; null means mint. */
    val accentColor: String? = null,
    /** Mirrors the phone's accessibility high-contrast setting. */
    val highContrast: Boolean = false,
) {
    fun isValid(): Boolean =
        tasbihPhrase.isNotBlank() &&
            tasbihCount >= 0 &&
            tasbihTarget in 1..100_000 &&
            syncedAtEpochMillis > 0
}
