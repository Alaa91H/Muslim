package org.muslim.app.wear

import android.content.Context
import androidx.core.content.edit
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMap
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import org.muslim.app.core.common.wear.WearPrayerSnapshot
import org.muslim.app.core.common.wear.WearSyncContract

/**
 * Receives the privacy-minimal state published by the paired phone. The
 * service accepts only the versioned state path and persists it locally so the
 * watch remains useful between Data Layer deliveries.
 */
class WearDataLayerService : WearableListenerService() {

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        try {
            dataEvents
                .filter { event -> event.type == DataEvent.TYPE_CHANGED }
                .filter { event -> event.dataItem.uri.path == WearSyncContract.DATA_PATH }
                .forEach { event ->
                    val data = DataMapItem.fromDataItem(event.dataItem).dataMap
                    val snapshot = wearSnapshotFrom(data)
                    if (snapshot.isValid()) WearSnapshotStore.save(applicationContext, snapshot)
                }
        } finally {
            dataEvents.release()
        }
    }
}

internal fun wearSnapshotFrom(data: DataMap): WearPrayerSnapshot =
    wearSnapshotFromPayload(
        mapOf(
            WearSyncContract.KEY_NEXT_PRAYER to data.getString(WearSyncContract.KEY_NEXT_PRAYER),
            WearSyncContract.KEY_NEXT_PRAYER_ID to data.getString(WearSyncContract.KEY_NEXT_PRAYER_ID),
            WearSyncContract.KEY_NEXT_PRAYER_AT to data.getLong(WearSyncContract.KEY_NEXT_PRAYER_AT, 0L),
            WearSyncContract.KEY_TASBIH_PHRASE to data.getString(WearSyncContract.KEY_TASBIH_PHRASE),
            WearSyncContract.KEY_TASBIH_COUNT to data.getInt(WearSyncContract.KEY_TASBIH_COUNT, 0),
            WearSyncContract.KEY_TASBIH_TARGET to data.getInt(WearSyncContract.KEY_TASBIH_TARGET, 33),
            WearSyncContract.KEY_SYNCED_AT to data.getLong(WearSyncContract.KEY_SYNCED_AT, 0L),
            WearSyncContract.KEY_LANGUAGE_TAG to data.getString(WearSyncContract.KEY_LANGUAGE_TAG),
            WearSyncContract.KEY_THEME_MODE to data.getString(WearSyncContract.KEY_THEME_MODE),
            WearSyncContract.KEY_GLASS_TINT to data.getString(WearSyncContract.KEY_GLASS_TINT),
            WearSyncContract.KEY_ACCENT_COLOR to data.getString(WearSyncContract.KEY_ACCENT_COLOR),
            WearSyncContract.KEY_HIGH_CONTRAST to data.getBoolean(WearSyncContract.KEY_HIGH_CONTRAST, false),
        ),
    )

/**
 * Decodes only the current contract keys. Older payloads may still carry the
 * retired ornament keys (`ornament_style`, `ornament_intensity`); they are
 * intentionally ignored rather than parsed or required.
 */
internal fun wearSnapshotFromPayload(payload: Map<String, Any?>): WearPrayerSnapshot {
    fun string(key: String): String? = payload[key] as? String
    fun long(key: String): Long = (payload[key] as? Number)?.toLong() ?: 0L
    fun int(key: String, default: Int = 0): Int = (payload[key] as? Number)?.toInt() ?: default
    fun bool(key: String): Boolean = payload[key] as? Boolean ?: false

    return WearPrayerSnapshot(
        nextPrayerName = string(WearSyncContract.KEY_NEXT_PRAYER),
        nextPrayerId = string(WearSyncContract.KEY_NEXT_PRAYER_ID)?.takeIf { it.isNotBlank() },
        nextPrayerAtEpochMillis = long(WearSyncContract.KEY_NEXT_PRAYER_AT).takeIf { value -> value > 0L },
        tasbihPhrase = string(WearSyncContract.KEY_TASBIH_PHRASE).orEmpty(),
        tasbihCount = int(WearSyncContract.KEY_TASBIH_COUNT),
        tasbihTarget = int(WearSyncContract.KEY_TASBIH_TARGET, default = 33),
        syncedAtEpochMillis = long(WearSyncContract.KEY_SYNCED_AT),
        languageTag = string(WearSyncContract.KEY_LANGUAGE_TAG)?.takeIf { it.isNotBlank() },
        themeMode = string(WearSyncContract.KEY_THEME_MODE)?.takeIf { it.isNotBlank() },
        glassTint = string(WearSyncContract.KEY_GLASS_TINT)?.takeIf { it.isNotBlank() },
        accentColor = string(WearSyncContract.KEY_ACCENT_COLOR)?.takeIf { it.isNotBlank() },
        highContrast = bool(WearSyncContract.KEY_HIGH_CONTRAST),
    )
}

/** Local storage for the non-sensitive state rendered by [WearMainActivity]. */
internal object WearSnapshotStore {
    internal const val FILE_NAME = "wear_companion_snapshot"
    private const val NEXT_PRAYER = "next_prayer"
    private const val NEXT_PRAYER_ID = "next_prayer_id"
    private const val NEXT_PRAYER_AT = "next_prayer_at"
    private const val TASBIH_PHRASE = "tasbih_phrase"
    private const val TASBIH_COUNT = "tasbih_count"
    private const val TASBIH_TARGET = "tasbih_target"
    private const val SYNCED_AT = "synced_at"
    private const val LANGUAGE_TAG = "language_tag"
    private const val THEME_MODE = "theme_mode"
    private const val GLASS_TINT = "glass_tint"
    private const val ACCENT_COLOR = "accent_color"
    private const val HIGH_CONTRAST = "high_contrast"

    fun save(context: Context, snapshot: WearPrayerSnapshot) {
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE).edit {
            putString(NEXT_PRAYER, snapshot.nextPrayerName)
            putString(NEXT_PRAYER_ID, snapshot.nextPrayerId)
            putLong(NEXT_PRAYER_AT, snapshot.nextPrayerAtEpochMillis ?: 0L)
            putString(TASBIH_PHRASE, snapshot.tasbihPhrase)
            putInt(TASBIH_COUNT, snapshot.tasbihCount)
            putInt(TASBIH_TARGET, snapshot.tasbihTarget)
            putLong(SYNCED_AT, snapshot.syncedAtEpochMillis)
            putString(LANGUAGE_TAG, snapshot.languageTag)
            putString(THEME_MODE, snapshot.themeMode)
            putString(GLASS_TINT, snapshot.glassTint)
            putString(ACCENT_COLOR, snapshot.accentColor)
            putBoolean(HIGH_CONTRAST, snapshot.highContrast)
        }
    }

    fun read(context: Context): WearPrayerSnapshot? {
        val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        val snapshot = WearPrayerSnapshot(
            nextPrayerName = prefs.getString(NEXT_PRAYER, null),
            nextPrayerId = prefs.getString(NEXT_PRAYER_ID, null),
            nextPrayerAtEpochMillis = prefs.getLong(NEXT_PRAYER_AT, 0L).takeIf { it > 0L },
            tasbihPhrase = prefs.getString(TASBIH_PHRASE, "").orEmpty(),
            tasbihCount = prefs.getInt(TASBIH_COUNT, 0),
            tasbihTarget = prefs.getInt(TASBIH_TARGET, 33),
            syncedAtEpochMillis = prefs.getLong(SYNCED_AT, 0L),
            languageTag = prefs.getString(LANGUAGE_TAG, null),
            themeMode = prefs.getString(THEME_MODE, null),
            glassTint = prefs.getString(GLASS_TINT, null),
            accentColor = prefs.getString(ACCENT_COLOR, null),
            highContrast = prefs.getBoolean(HIGH_CONTRAST, false),
        )
        return snapshot.takeIf(WearPrayerSnapshot::isValid)
    }

    fun readLanguageTag(context: Context): String? =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .getString(LANGUAGE_TAG, null)
            ?.takeIf { it.isNotBlank() }

    fun preferences(context: Context) =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    const val LANGUAGE_PREFERENCE_KEY = LANGUAGE_TAG
}
