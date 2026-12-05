package org.muslim.app.feature.prayertimes.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test
import org.muslim.app.core.common.prayer.Prayer

class HomePrayerProgressTest {

    @Test
    fun `progress is half way between two prayer boundaries`() {
        assertEquals(0.5f, prayerProgress(now = 150L, previousAt = 100L, nextAt = 200L))
    }

    @Test
    fun `progress clamps before and after the window`() {
        assertEquals(0f, prayerProgress(now = 50L, previousAt = 100L, nextAt = 200L))
        assertEquals(1f, prayerProgress(now = 250L, previousAt = 100L, nextAt = 200L))
    }

    @Test
    fun `missing or invalid bounds do not produce NaN`() {
        assertEquals(0f, prayerProgress(now = 150L, previousAt = null, nextAt = 200L))
        assertEquals(0f, prayerProgress(now = 150L, previousAt = 200L, nextAt = 200L))
    }

    @Test
    fun `previous prayer follows the daily cycle`() {
        assertEquals(Prayer.Isha, Prayer.Fajr.previousPrayer())
        assertEquals(Prayer.Fajr, Prayer.Dhuhr.previousPrayer())
        assertEquals(Prayer.Dhuhr, Prayer.Asr.previousPrayer())
        assertEquals(Prayer.Asr, Prayer.Maghrib.previousPrayer())
        assertEquals(Prayer.Maghrib, Prayer.Isha.previousPrayer())
    }
}
