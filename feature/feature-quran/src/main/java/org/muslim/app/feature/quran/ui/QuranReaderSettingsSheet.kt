package org.muslim.app.feature.quran.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.ui.theme.LiquidGlassDivider
import org.muslim.app.core.ui.theme.LiquidGlassSwitch
import org.muslim.app.core.ui.theme.MuslimBottomSheet
import org.muslim.app.core.ui.theme.MuslimSettingsItem
import org.muslim.app.core.ui.theme.MuslimToggleSplitButton
import org.muslim.app.feature.quran.R

private const val MIN_FONT_SP = 18f
private const val MAX_FONT_SP = 40f
private const val FONT_STEP_SP = 2f

internal data class ReaderSettingsState(
    val fontSize: Float,
    val keepScreenOn: Boolean,
    val tajweedEnabled: Boolean,
    val supplementEnabled: Boolean,
    val tafsirInstalled: Boolean,
    val tafsirDownloading: Boolean,
    val canOpenDetails: Boolean,
)

internal data class ReaderSettingsActions(
    val onDismiss: () -> Unit,
    val onFontSizeChanged: (Float) -> Unit,
    val onKeepScreenOnChanged: (Boolean) -> Unit,
    val onTajweedChanged: (Boolean) -> Unit,
    val onSupplementEnabledChanged: (Boolean) -> Unit,
    val onOpenTafsir: () -> Unit,
    val onOpenDetails: () -> Unit,
    val onOpenDownloads: () -> Unit,
)

@Composable
internal fun ReaderSettingsSheet(
    state: ReaderSettingsState,
    actions: ReaderSettingsActions,
) {
    MuslimBottomSheet(
        onDismiss = actions.onDismiss,
        title = stringResource(R.string.quran_more_actions),
        scrollable = true,
    ) {
        val tafsirTitle = stringResource(R.string.quran_tafsir_muyassar)
        ReaderSettingsSectionLabel(stringResource(R.string.quran_reader_settings_reading))
        ReaderFontSizeSetting(state.fontSize, actions.onFontSizeChanged)
        MuslimToggleSplitButton(
            title = stringResource(R.string.quran_keep_screen_on),
            checked = state.keepScreenOn,
            onCheckedChange = actions.onKeepScreenOnChanged,
        )
        MuslimToggleSplitButton(
            title = stringResource(R.string.quran_tajweed_show),
            icon = Icons.Filled.Nightlight,
            checked = state.tajweedEnabled,
            onCheckedChange = actions.onTajweedChanged,
        )
        LiquidGlassDivider(
            Modifier.padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.XSmall),
        )
        ReaderSettingsSectionLabel(stringResource(R.string.quran_reader_settings_content))
        MuslimSettingsItem(
            title = tafsirTitle,
            modifier = Modifier.testTag("quran-tafsir-settings-row"),
            supportingText = when {
                state.tafsirDownloading -> stringResource(R.string.quran_tafsir_downloading)
                !state.tafsirInstalled -> stringResource(R.string.quran_tafsir_not_installed_action)
                state.supplementEnabled -> stringResource(R.string.quran_tafsir_shown_with_ayah)
                else -> stringResource(R.string.quran_tafsir_hidden)
            },
            icon = Icons.Filled.AutoStories,
            onClick = actions.onOpenTafsir,
            trailing = if (state.tafsirInstalled) {
                {
                    LiquidGlassSwitch(
                        checked = state.supplementEnabled,
                        onCheckedChange = actions.onSupplementEnabledChanged,
                        enabled = !state.tafsirDownloading,
                        modifier = Modifier
                            .testTag("quran-tafsir-visibility-switch")
                            .semantics { contentDescription = tafsirTitle },
                    )
                }
            } else {
                null
            },
        )
        MuslimSettingsItem(
            title = stringResource(R.string.quran_details),
            icon = Icons.Filled.Info,
            enabled = state.canOpenDetails,
            onClick = actions.onOpenDetails,
        )
        MuslimSettingsItem(
            title = stringResource(R.string.quran_downloads_title),
            icon = Icons.Filled.Download,
            onClick = actions.onOpenDownloads,
        )
    }
}

@Composable
private fun ReaderSettingsSectionLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(
            start = IslamicSpacing.Medium,
            end = IslamicSpacing.Medium,
            top = IslamicSpacing.Small,
            bottom = IslamicSpacing.XXSmall,
        ),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun ReaderFontSizeSetting(fontSize: Float, onChanged: (Float) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.quran_font_size), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        FontSizeControls(fontSize = fontSize, onChanged = onChanged)
    }
}

@Composable
private fun FontSizeControls(
    fontSize: Float,
    onChanged: (Float) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = { onChanged((fontSize - FONT_STEP_SP).coerceAtLeast(MIN_FONT_SP)) },
            enabled = fontSize > MIN_FONT_SP,
        ) {
            Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = stringResource(R.string.quran_font_smaller),
            )
        }
        Text(
            text = fontSize.toInt().toString(),
            modifier = Modifier.padding(horizontal = 4.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium,
        )
        IconButton(
            onClick = { onChanged((fontSize + FONT_STEP_SP).coerceAtMost(MAX_FONT_SP)) },
            enabled = fontSize < MAX_FONT_SP,
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.quran_font_larger),
            )
        }
    }
}
