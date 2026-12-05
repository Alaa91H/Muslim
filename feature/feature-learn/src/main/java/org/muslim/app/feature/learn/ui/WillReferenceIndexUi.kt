package org.muslim.app.feature.learn.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.ui.theme.IslamicCard
import org.muslim.app.core.ui.theme.glassMutedContent
import org.muslim.app.feature.learn.R
import org.muslim.app.feature.learn.domain.LocalizedFuneralText
import org.muslim.app.feature.learn.domain.WillReferenceEntry

@Composable
fun WillReferenceIndex(
    entries: List<WillReferenceEntry>,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(IslamicSpacing.XSmall),
    ) {
        Text(
            text = stringResource(R.string.funeral_will_reference_index_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.funeral_will_reference_index_intro),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        entries.forEach { entry ->
            WillReferenceCard(
                entry = entry,
                isArabic = isArabic,
            )
        }
    }
}

@Composable
private fun WillReferenceCard(
    entry: WillReferenceEntry,
    isArabic: Boolean,
) {
    IslamicCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(IslamicSpacing.Compact),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.MenuBook,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(IslamicSpacing.XSmall))
        Text(
            text = entry.source.pickReference(isArabic),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(IslamicSpacing.XXSmall))
        Text(
            text = entry.scope.pickReference(isArabic),
            style = MaterialTheme.typography.bodySmall,
            color = glassMutedContent(),
        )
    }
}

private fun LocalizedFuneralText.pickReference(isArabic: Boolean): String =
    if (isArabic) arabic else english
