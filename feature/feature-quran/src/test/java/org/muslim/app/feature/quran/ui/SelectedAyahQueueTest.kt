package org.muslim.app.feature.quran.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.muslim.app.feature.quran.domain.Ayah

class SelectedAyahQueueTest {

    private fun ayah(number: Int, surah: Int = 2): Ayah = Ayah(
        globalNumber = surah * 100 + number,
        surahNumber = surah,
        numberInSurah = number,
        juz = 1,
        page = 1,
        text = "ayah $number",
    )

    @Test
    fun `selection starts the queue at the selected ayah`() {
        val ayahs = (1..5).map { ayah(it) }

        val queue = selectedAyahQueue(ayah(3), ayahs)

        assertEquals(listOf(3, 4, 5), queue?.map { it.numberInSurah })
    }

    @Test
    fun `selection that is not part of the surah returns null`() {
        val ayahs = (1..5).map { ayah(it) }

        assertNull(selectedAyahQueue(ayah(7), ayahs))
        assertNull(selectedAyahQueue(ayah(3, surah = 3), ayahs))
    }

    @Test
    fun `empty surah returns null instead of falling back to ayah one`() {
        assertNull(selectedAyahQueue(ayah(1), emptyList()))
    }

    @Test
    fun `last ayah produces a single-item queue`() {
        val ayahs = (1..5).map { ayah(it) }

        val queue = selectedAyahQueue(ayah(5), ayahs)

        assertEquals(listOf(5), queue?.map { it.numberInSurah })
    }
}
