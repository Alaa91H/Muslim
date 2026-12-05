package org.muslim.app.core.common.wear

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class WearPrayerSnapshotTest {

    @Test
    fun `accepts a minimal valid companion snapshot`() {
        val snapshot = WearPrayerSnapshot(
            nextPrayerName = "الفجر",
            nextPrayerAtEpochMillis = 1_700_000_000_000L,
            tasbihPhrase = "سُبْحَانَ اللَّهِ",
            tasbihCount = 12,
            tasbihTarget = 33,
            syncedAtEpochMillis = 1_699_999_000_000L,
        )

        assertThat(snapshot.isValid()).isTrue()
    }

    @Test
    fun `rejects invalid counter limits and missing sync timestamp`() {
        val invalid = WearPrayerSnapshot(
            nextPrayerName = null,
            nextPrayerAtEpochMillis = null,
            tasbihPhrase = "",
            tasbihCount = -1,
            tasbihTarget = 0,
            syncedAtEpochMillis = 0L,
        )

        assertThat(invalid.isValid()).isFalse()
    }

    @Test
    fun `optional defaults keep old snapshots compatible`() {
        val snapshot = WearPrayerSnapshot(
            nextPrayerName = "الفجر",
            nextPrayerAtEpochMillis = null,
            tasbihPhrase = "الحمد لله",
            tasbihCount = 0,
            tasbihTarget = 33,
            syncedAtEpochMillis = 1L,
        )

        assertThat(snapshot.nextPrayerId).isNull()
        assertThat(snapshot.languageTag).isNull()
        assertThat(snapshot.themeMode).isNull()
        assertThat(snapshot.glassTint).isNull()
        assertThat(snapshot.accentColor).isNull()
        assertThat(snapshot.highContrast).isFalse()
    }

    @Test
    fun `appearance fields travel with an otherwise valid snapshot`() {
        val snapshot = WearPrayerSnapshot(
            nextPrayerName = "Fajr",
            nextPrayerAtEpochMillis = 1_700_000_000_000L,
            tasbihPhrase = "Subhan Allah",
            tasbihCount = 1,
            tasbihTarget = 33,
            syncedAtEpochMillis = 1_699_999_000_000L,
            themeMode = "amoled",
            glassTint = "sapphire",
            accentColor = "coral",
            highContrast = true,
        )

        assertThat(snapshot.isValid()).isTrue()
        assertThat(snapshot.themeMode).isEqualTo("amoled")
        assertThat(snapshot.glassTint).isEqualTo("sapphire")
        assertThat(snapshot.accentColor).isEqualTo("coral")
        assertThat(snapshot.highContrast).isTrue()
    }

    @Test
    fun `snapshot carries phone language and stable prayer id`() {
        val snapshot = WearPrayerSnapshot(
            nextPrayerName = "Fajr",
            nextPrayerId = "fajr",
            nextPrayerAtEpochMillis = 1_700_000_000_000L,
            tasbihPhrase = "Subhan Allah",
            tasbihCount = 1,
            tasbihTarget = 33,
            syncedAtEpochMillis = 1_699_999_000_000L,
            languageTag = "de",
        )

        assertThat(snapshot.nextPrayerId).isEqualTo("fajr")
        assertThat(snapshot.languageTag).isEqualTo("de")
        assertThat(snapshot.isValid()).isTrue()
    }

    @Test
    fun `recognizes only versioned watch command paths`() {
        assertThat(WearSyncContract.isSupportedIncrementPath(WearSyncContract.TASBIH_INCREMENT_PATH)).isTrue()
        assertThat(WearSyncContract.isSupportedSyncRequestPath(WearSyncContract.SYNC_REQUEST_PATH)).isTrue()
        assertThat(WearSyncContract.isSupportedIncrementPath("/muslim/wear/unknown")).isFalse()
        assertThat(WearSyncContract.isSupportedSyncRequestPath("/muslim/wear/unknown")).isFalse()
    }

    @Test
    fun `phone and watch advertise distinct capabilities`() {
        assertThat(WearSyncContract.CAPABILITY_PHONE_APP).isNotEqualTo(WearSyncContract.CAPABILITY_WATCH_APP)
        assertThat(WearSyncContract.CAPABILITY_PHONE_APP).contains("phone")
        assertThat(WearSyncContract.CAPABILITY_WATCH_APP).contains("watch")
    }
}
