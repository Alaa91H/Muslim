package org.muslim.app.feature.quran.ui

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.muslim.app.feature.quran.data.quranEncArabicMuyassarSource
import org.muslim.app.feature.quran.data.quranEncUzbekMuyassarSource

class TafsirSingleSourceTest {
    @Test
    fun `a switch tap wins until the persisted value settles`() {
        assertThat(effectiveSupplementEnabled(persisted = false, pending = true)).isTrue()
        assertThat(effectiveSupplementEnabled(persisted = true, pending = false)).isFalse()
        assertThat(effectiveSupplementEnabled(persisted = true, pending = null)).isTrue()
        assertThat(effectiveSupplementEnabled(persisted = false, pending = null)).isFalse()
    }

    @Test
    fun `Arabic is the default tafsir and is never replaced by Uzbek`() {
        listOf("ar", "ar-EG", "en", "fr-FR", "").forEach { language ->
            assertThat(recommendedTafsirSource(language).storageKey).isEqualTo("arabic_moyassar")
        }
        assertThat(recommendedTafsirSource("uz").storageKey).isEqualTo("uzbek_moyassar")
        assertThat(recommendedTafsirSource("uz-UZ").storageKey).isEqualTo("uzbek_moyassar")
    }

    @Test
    fun `empty install state offers the Arabic source without a download`() {
        val state = resolveTafsirUiState(
            appLanguage = "ar",
            installed = emptyList(),
            enabled = false,
            download = QuranReaderTafsirDownloadState(),
        )

        assertThat(state.installed).isFalse()
        assertThat(state.downloading).isFalse()
        assertThat(state.completedSurahs).isEqualTo(0)
        assertThat(state.error).isNull()
        assertThat(state.sourceLanguageTag).isEqualTo("ar")
    }

    @Test
    fun `downloading state exposes the surah progress`() {
        val state = resolveTafsirUiState(
            appLanguage = "ar",
            installed = emptyList(),
            enabled = false,
            download = QuranReaderTafsirDownloadState(
                downloading = quranEncArabicMuyassarSource(),
                completedSurahs = 42,
            ),
        )

        assertThat(state.downloading).isTrue()
        assertThat(state.completedSurahs).isEqualTo(42)
        assertThat(state.installed).isFalse()
    }

    @Test
    fun `completed install turns on the single source and hides stale errors`() {
        val state = resolveTafsirUiState(
            appLanguage = "ar",
            installed = emptyList(),
            enabled = false,
            download = QuranReaderTafsirDownloadState(
                completedSource = quranEncArabicMuyassarSource(),
                completedSurahs = 114,
                error = "stale",
            ),
        )

        assertThat(state.installed).isTrue()
        assertThat(state.enabled).isTrue()
        assertThat(state.downloading).isFalse()
        assertThat(state.completedSurahs).isEqualTo(114)
    }

    @Test
    fun `failed install offers retry while keeping the source visible`() {
        val state = resolveTafsirUiState(
            appLanguage = "ar",
            installed = emptyList(),
            enabled = false,
            download = QuranReaderTafsirDownloadState(
                failedSource = quranEncArabicMuyassarSource(),
                error = "network",
            ),
        )

        assertThat(state.installed).isFalse()
        assertThat(state.downloading).isFalse()
        assertThat(state.error).isEqualTo("network")
    }

    @Test
    fun `a failed Arabic install is not shown as an Uzbek error`() {
        val state = resolveTafsirUiState(
            appLanguage = "uz",
            installed = emptyList(),
            enabled = false,
            download = QuranReaderTafsirDownloadState(
                failedSource = quranEncArabicMuyassarSource(),
                error = "network",
            ),
        )

        assertThat(state.sourceLanguageTag).isEqualTo("uz")
        assertThat(state.error).isNull()
    }

    @Test
    fun `a legacy Uzbek pack never appears in an Arabic reader`() {
        val arabic = quranEncArabicMuyassarSource().storageKey
        val uzbek = quranEncUzbekMuyassarSource().storageKey

        assertThat(visibleTafsirSource("ar", listOf(uzbek))).isNull()
        assertThat(visibleTafsirSource("en", listOf(uzbek))).isNull()
        assertThat(visibleTafsirSource("ar", listOf(uzbek, arabic))).isEqualTo(arabic)
        assertThat(visibleTafsirSource("uz", listOf(uzbek, arabic))).isEqualTo(uzbek)
        assertThat(visibleTafsirSource("uz", listOf(arabic))).isNull()
    }

    @Test
    fun `completed install exposes the reveal action for this session`() {
        assertThat(
            revealTafsirActionAvailable(
                QuranTafsirUiState(installed = true, completedSurahs = QURAN_SURAH_COUNT),
            ),
        ).isTrue()
        assertThat(
            revealTafsirActionAvailable(QuranTafsirUiState(installed = true, completedSurahs = 0)),
        ).isFalse()
        assertThat(
            revealTafsirActionAvailable(
                QuranTafsirUiState(installed = false, completedSurahs = QURAN_SURAH_COUNT),
            ),
        ).isFalse()
    }

    @Test
    fun `installed source follows the one visibility switch`() {
        val state = resolveTafsirUiState(
            appLanguage = "ar",
            installed = listOf(quranEncArabicMuyassarSource().storageKey),
            enabled = false,
            download = QuranReaderTafsirDownloadState(),
        )

        assertThat(state.installed).isTrue()
        assertThat(state.enabled).isFalse()
        assertThat(state.sourceTitle).isEqualTo(quranEncArabicMuyassarSource().title)
        assertThat(quranEncUzbekMuyassarSource().storageKey).isNotEqualTo("arabic_moyassar")
    }
}