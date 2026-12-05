package org.muslim.app.wear

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.muslim.app.core.common.wear.WearSyncContract

class WearSnapshotCompatibilityTest {

    @Test
    fun `old snapshot with deleted ornament fields is decoded safely`() {
        val snapshot = wearSnapshotFromPayload(
            mapOf(
                WearSyncContract.KEY_NEXT_PRAYER to "Fajr",
                WearSyncContract.KEY_NEXT_PRAYER_ID to "fajr",
                WearSyncContract.KEY_NEXT_PRAYER_AT to 1_700_000_000_000L,
                WearSyncContract.KEY_TASBIH_PHRASE to "Subhan Allah",
                WearSyncContract.KEY_TASBIH_COUNT to 12,
                WearSyncContract.KEY_TASBIH_TARGET to 33,
                WearSyncContract.KEY_SYNCED_AT to 1_699_999_000_000L,
                WearSyncContract.KEY_LANGUAGE_TAG to "en",
                // Retired keys still present in snapshots written before the
                // ornament migration. They must be ignored, not parsed.
                "ornament_style" to "Ottoman",
                "ornament_intensity" to "Rich",
            ),
        )

        assertThat(snapshot.nextPrayerName).isEqualTo("Fajr")
        assertThat(snapshot.nextPrayerId).isEqualTo("fajr")
        assertThat(snapshot.nextPrayerAtEpochMillis).isEqualTo(1_700_000_000_000L)
        assertThat(snapshot.tasbihPhrase).isEqualTo("Subhan Allah")
        assertThat(snapshot.tasbihCount).isEqualTo(12)
        assertThat(snapshot.tasbihTarget).isEqualTo(33)
        assertThat(snapshot.syncedAtEpochMillis).isEqualTo(1_699_999_000_000L)
        assertThat(snapshot.languageTag).isEqualTo("en")
        assertThat(snapshot.isValid()).isTrue()
    }

    @Test
    fun `new snapshot without ornament fields is decoded correctly`() {
        val snapshot = wearSnapshotFromPayload(
            mapOf(
                WearSyncContract.KEY_NEXT_PRAYER to "الفجر",
                WearSyncContract.KEY_NEXT_PRAYER_AT to 1_700_000_000_000L,
                WearSyncContract.KEY_TASBIH_PHRASE to "سُبْحَانَ اللَّهِ",
                WearSyncContract.KEY_TASBIH_COUNT to 0,
                WearSyncContract.KEY_TASBIH_TARGET to 33,
                WearSyncContract.KEY_SYNCED_AT to 1_699_999_000_000L,
            ),
        )

        assertThat(snapshot.nextPrayerName).isEqualTo("الفجر")
        assertThat(snapshot.nextPrayerId).isNull()
        assertThat(snapshot.nextPrayerAtEpochMillis).isEqualTo(1_700_000_000_000L)
        assertThat(snapshot.tasbihPhrase).isEqualTo("سُبْحَانَ اللَّهِ")
        assertThat(snapshot.tasbihCount).isEqualTo(0)
        assertThat(snapshot.tasbihTarget).isEqualTo(33)
        assertThat(snapshot.syncedAtEpochMillis).isEqualTo(1_699_999_000_000L)
        assertThat(snapshot.languageTag).isNull()
        assertThat(snapshot.isValid()).isTrue()
    }

    @Test
    fun `missing optional keys keep the historical defaults`() {
        val snapshot = wearSnapshotFromPayload(
            mapOf(
                WearSyncContract.KEY_TASBIH_PHRASE to "الحمد لله",
                WearSyncContract.KEY_SYNCED_AT to 1L,
            ),
        )

        assertThat(snapshot.nextPrayerName).isNull()
        assertThat(snapshot.nextPrayerAtEpochMillis).isNull()
        assertThat(snapshot.tasbihCount).isEqualTo(0)
        assertThat(snapshot.tasbihTarget).isEqualTo(33)
        assertThat(snapshot.isValid()).isTrue()
    }
}
