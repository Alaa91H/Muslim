package org.muslim.app.feature.quran.data

import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import java.io.File

/**
 * Guards the bundled Hafs tajweed pack against the regression where colours
 * only reached one surah: the pack must cover all 114 surahs, and every span
 * must fit the exact ayah text it is rendered against.
 */
class TajweedAssetCoverageTest {
    private fun assetFile(name: String): File {
        val candidates = listOf(
            File("src/main/assets/$name"),
            File("feature/feature-quran/src/main/assets/$name"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("asset not found: $name")
    }

    @Test
    fun `pack covers every surah and every span fits its ayah`() {
        val ayahs = QuranAssetParser.parseAyahs(
            assetFile("quran_ayahs.txt").reader(Charsets.UTF_8),
        )
        val texts = ayahs.associate { ayah -> (ayah.surahNumber to ayah.numberInSurah) to ayah.text }
        val items = Json.parseToJsonElement(
            assetFile("quran_tajweed_hafs_annotations.json").readText(Charsets.UTF_8),
        ).jsonArray.map { it.jsonObject }

        assertThat(items).hasSize(6_236)
        assertThat(items.map { it.getValue("surah").jsonPrimitive.int }.toSet())
            .isEqualTo((1..114).toSet())
        assertThat(items.sumOf { item -> item.getValue("annotations").jsonArray.size })
            .isEqualTo(60_057)

        val invalid = items.flatMap { item ->
            val surah = item.getValue("surah").jsonPrimitive.int
            val ayah = item.getValue("ayah").jsonPrimitive.int
            val text = texts[surah to ayah] ?: error("missing ayah text $surah:$ayah")
            item.getValue("annotations").jsonArray.mapNotNull { element ->
                val span = element.jsonObject
                val start = span.getValue("start").jsonPrimitive.int
                val end = span.getValue("end").jsonPrimitive.int
                if (start < 0 || end <= start || end > text.length) {
                    "$surah:$ayah [$start,$end) outside ${text.length}"
                } else {
                    null
                }
            }
        }

        assertThat(invalid).isEmpty()
    }
}
