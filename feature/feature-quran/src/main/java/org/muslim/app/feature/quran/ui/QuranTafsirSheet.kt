package org.muslim.app.feature.quran.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import java.util.Locale
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.ui.theme.IslamicPrimaryButton
import org.muslim.app.core.ui.theme.LiquidGlassSwitch
import org.muslim.app.core.ui.theme.MuslimBottomSheet
import org.muslim.app.core.ui.theme.glassMutedContent
import org.muslim.app.feature.quran.R

/**
 * The only tafsir surface in the reader: one attributed source, one install
 * action with 0/114 progress, then one visibility switch. No language picker,
 * source catalogue, installed-pack list or JSON import lives here.
 */
@Composable
internal fun QuranTafsirSheet(
    state: QuranTafsirUiState,
    onInstall: () -> Unit,
    onEnabledChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var startedDownload by remember { mutableStateOf(false) }
    LaunchedEffect(state.downloading) {
        if (state.downloading) startedDownload = true
    }

    MuslimBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(R.string.quran_tafsir_muyassar),
        scrollable = true,
    ) {
        TafsirSourceHeader(state)
        if (state.installed) {
            TafsirInstalledSection(
                state = state,
                showReveal = startedDownload,
                onEnabledChanged = onEnabledChanged,
                onDismiss = onDismiss,
            )
        } else {
            TafsirInstallSection(state = state, onInstall = onInstall)
        }
        Text(
            text = stringResource(R.string.quran_tafsir_single_source_note),
            style = MaterialTheme.typography.labelSmall,
            color = glassMutedContent(),
        )
    }
}

@Composable
private fun TafsirSourceHeader(state: QuranTafsirUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
    ) {
        Icon(
            imageVector = Icons.Filled.AutoStories,
            contentDescription = null,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = state.sourceTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(
                    R.string.quran_tafsir_source_language,
                    displayLanguageName(state.sourceLanguageTag),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = glassMutedContent(),
            )
        }
        if (state.installed) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = stringResource(R.string.quran_tafsir_installed),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
    Text(
        text = stringResource(R.string.quran_tafsir_sheet_description),
        style = MaterialTheme.typography.bodyMedium,
        color = glassMutedContent(),
    )
    Text(
        text = state.attribution,
        style = MaterialTheme.typography.bodySmall,
        color = glassMutedContent(),
    )
    if (state.installed) {
        Text(
            text = stringResource(R.string.quran_tafsir_source_verified),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    Text(
        text = state.sourceUrl,
        style = MaterialTheme.typography.labelSmall,
        color = glassMutedContent(),
    )
}

@Composable
private fun TafsirInstalledSection(
    state: QuranTafsirUiState,
    showReveal: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = IslamicSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.quran_supplement_show),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
        LiquidGlassSwitch(
            checked = state.enabled,
            onCheckedChange = onEnabledChanged,
            enabled = !state.downloading,
        )
    }
    if (showReveal) {
        IslamicPrimaryButton(
            onClick = {
                onEnabledChanged(true)
                onDismiss()
            },
            modifier = Modifier.fillMaxWidth().padding(top = IslamicSpacing.Small),
        ) {
            Text(stringResource(R.string.quran_tafsir_reveal))
        }
    }
}

@Composable
private fun TafsirInstallSection(
    state: QuranTafsirUiState,
    onInstall: () -> Unit,
) {
    Text(
        text = stringResource(R.string.quran_tafsir_switch_after_install),
        style = MaterialTheme.typography.bodySmall,
        color = glassMutedContent(),
    )
    if (state.downloading || state.completedSurahs > 0) {
        LinearProgressIndicator(
            progress = { (state.completedSurahs / 114f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(
                R.string.quran_tafsir_download_progress,
                state.completedSurahs,
                114,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = glassMutedContent(),
        )
    }
    state.error?.let { error ->
        Text(
            text = stringResource(R.string.quran_tafsir_download_failed, error),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
    IslamicPrimaryButton(
        onClick = onInstall,
        modifier = Modifier.fillMaxWidth().padding(top = IslamicSpacing.Small),
        enabled = !state.downloading,
    ) {
        Icon(
            imageVector = Icons.Filled.Download,
            contentDescription = null,
        )
        Text(
            text = when {
                state.downloading -> stringResource(R.string.quran_tafsir_downloading)
                state.error != null -> stringResource(R.string.quran_tafsir_retry)
                else -> stringResource(R.string.quran_supplement_download_source)
            },
            modifier = Modifier.padding(start = IslamicSpacing.XSmall),
        )
    }
}

@Composable
private fun displayLanguageName(tag: String): String {
    val locale = LocalConfiguration.current.locales[0]
    return runCatching { Locale.forLanguageTag(tag).getDisplayName(locale) }.getOrElse { tag }
}
