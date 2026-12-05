package org.muslim.app.wear

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.wearable.DataMap
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.muslim.app.core.common.wear.WearSyncContract
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class WearSnapshotBoundaryCompatibilityTest {

    @Test
    fun `real DataMap with retired ornament keys decodes safely`() {
        val data = DataMap().apply {
            putString(WearSyncContract.KEY_NEXT_PRAYER, "Fajr")
            putString(WearSyncContract.KEY_NEXT_PRAYER_ID, "fajr")
            putLong(WearSyncContract.KEY_NEXT_PRAYER_AT, 1_700_000_000_000L)
            putString(WearSyncContract.KEY_TASBIH_PHRASE, "Subhan Allah")
            putInt(WearSyncContract.KEY_TASBIH_COUNT, 12)
            putInt(WearSyncContract.KEY_TASBIH_TARGET, 33)
            putLong(WearSyncContract.KEY_SYNCED_AT, 1_699_999_000_000L)
            putString(WearSyncContract.KEY_LANGUAGE_TAG, "en")
            putString("ornament_style", "Ottoman")
            putString("ornament_intensity", "Rich")
        }

        val snapshot = wearSnapshotFrom(data)

        assertThat(snapshot.nextPrayerName).isEqualTo("Fajr")
        assertThat(snapshot.tasbihCount).isEqualTo(12)
        assertThat(snapshot.syncedAtEpochMillis).isEqualTo(1_699_999_000_000L)
        assertThat(snapshot.isValid()).isTrue()
    }

    @Test
    fun `appearance keys decode with defaults for older payloads`() {
        val newer = DataMap().apply {
            putString(WearSyncContract.KEY_NEXT_PRAYER, "Fajr")
            putString(WearSyncContract.KEY_TASBIH_PHRASE, "Subhan Allah")
            putInt(WearSyncContract.KEY_TASBIH_COUNT, 1)
            putInt(WearSyncContract.KEY_TASBIH_TARGET, 33)
            putLong(WearSyncContract.KEY_SYNCED_AT, 1_699_999_000_000L)
            putString(WearSyncContract.KEY_THEME_MODE, "light")
            putString(WearSyncContract.KEY_GLASS_TINT, "rose")
            putString(WearSyncContract.KEY_ACCENT_COLOR, "indigo")
            putBoolean(WearSyncContract.KEY_HIGH_CONTRAST, true)
        }
        val snapshot = wearSnapshotFrom(newer)

        assertThat(snapshot.themeMode).isEqualTo("light")
        assertThat(snapshot.glassTint).isEqualTo("rose")
        assertThat(snapshot.accentColor).isEqualTo("indigo")
        assertThat(snapshot.highContrast).isTrue()
        assertThat(snapshot.isValid()).isTrue()
    }

    @Test
    fun `persisted legacy snapshot with retired ornament keys is read safely`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(WearSnapshotStore.FILE_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("next_prayer", "Fajr")
            .putString("next_prayer_id", "fajr")
            .putLong("next_prayer_at", 1_700_000_000_000L)
            .putString("tasbih_phrase", "Subhan Allah")
            .putInt("tasbih_count", 12)
            .putInt("tasbih_target", 33)
            .putLong("synced_at", 1_699_999_000_000L)
            .putString("language_tag", "en")
            .putString("ornament_style", "Ottoman")
            .putString("ornament_intensity", "Rich")
            .commit()

        val snapshot = WearSnapshotStore.read(context)

        assertThat(snapshot).isNotNull()
        assertThat(snapshot!!.nextPrayerName).isEqualTo("Fajr")
        assertThat(snapshot.tasbihCount).isEqualTo(12)
        assertThat(snapshot.isValid()).isTrue()
    }
}
