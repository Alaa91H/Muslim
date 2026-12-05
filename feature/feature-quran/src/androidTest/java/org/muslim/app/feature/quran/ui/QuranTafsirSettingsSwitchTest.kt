package org.muslim.app.feature.quran.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.muslim.app.core.ui.theme.MuslimGlassTheme
import org.muslim.app.feature.quran.domain.Ayah

class QuranTafsirSettingsSwitchTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun installedTafsirSwitchTogglesWithoutOpeningSourceSheet() {
        var enabled by mutableStateOf(true)
        var opened = false
        composeRule.setContent {
            MuslimGlassTheme {
                ReaderSettingsSheet(
                    state = settingsState(enabled = enabled),
                    actions = settingsActions(
                        onSupplementEnabledChanged = { enabled = it },
                        onOpenTafsir = { opened = true },
                    ),
                )
            }
        }

        composeRule.onNodeWithTag("quran-tafsir-visibility-switch")
            .assertIsOn()
            .performClick()
            .assertIsOff()

        assertFalse(opened)
    }

    @Test
    fun tafsirRowOpensSourceSheetBeforeInstallation() {
        var opened = false
        composeRule.setContent {
            MuslimGlassTheme {
                ReaderSettingsSheet(
                    state = settingsState(enabled = false, installed = false),
                    actions = settingsActions(onOpenTafsir = { opened = true }),
                )
            }
        }

        composeRule.onNodeWithTag("quran-tafsir-visibility-switch").assertDoesNotExist()
        composeRule.onNodeWithTag("quran-tafsir-settings-row").performClick()

        assertTrue(opened)
    }

    @Test
    fun tafsirSwitchIsDisabledWhileDownloadIsActive() {
        composeRule.setContent {
            MuslimGlassTheme {
                ReaderSettingsSheet(
                    state = settingsState(enabled = true, downloading = true),
                    actions = settingsActions(),
                )
            }
        }

        composeRule.onNodeWithTag("quran-tafsir-visibility-switch")
            .assertIsNotEnabled()
    }

    @Test
    fun installedTafsirSettingsSwitchHidesReaderPanel() {
        var enabled by mutableStateOf(true)
        var opened = false
        composeRule.setContent {
            MuslimGlassTheme {
                Column {
                    ReaderSettingsSheet(
                        state = settingsState(enabled = enabled),
                        actions = settingsActions(
                            onSupplementEnabledChanged = { enabled = it },
                            onOpenTafsir = { opened = true },
                        ),
                    )
                    SupplementPanel(
                        supplements = QuranReaderSupplementUi(),
                        currentAyah = Ayah(
                            globalNumber = 1,
                            surahNumber = 1,
                            numberInSurah = 1,
                            juz = 1,
                            page = 1,
                            text = "بسم الله الرحمن الرحيم",
                        ),
                        enabled = enabled,
                        tafsir = QuranTafsirUiState(installed = true, enabled = enabled),
                        onDownload = {},
                    )
                }
            }
        }

        composeRule.onNodeWithTag("quran-supplement-panel").assertExists()
        composeRule.onNodeWithTag("quran-tafsir-visibility-switch").performClick()

        assertFalse(opened)
        assertFalse(enabled)
        composeRule.onNodeWithTag("quran-supplement-panel").assertDoesNotExist()
    }

    private fun settingsState(
        enabled: Boolean,
        installed: Boolean = true,
        downloading: Boolean = false,
    ) = ReaderSettingsState(
        fontSize = 28f,
        keepScreenOn = true,
        tajweedEnabled = true,
        supplementEnabled = enabled,
        tafsirInstalled = installed,
        tafsirDownloading = downloading,
        canOpenDetails = true,
    )

    private fun settingsActions(
        onSupplementEnabledChanged: (Boolean) -> Unit = {},
        onOpenTafsir: () -> Unit = {},
    ) = ReaderSettingsActions(
        onDismiss = {},
        onFontSizeChanged = {},
        onKeepScreenOnChanged = {},
        onTajweedChanged = {},
        onSupplementEnabledChanged = onSupplementEnabledChanged,
        onOpenTafsir = onOpenTafsir,
        onOpenDetails = {},
        onOpenDownloads = {},
    )
}
