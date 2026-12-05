package org.muslim.app.core.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.muslim.app.core.designsystem.IslamicIconSize
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.designsystem.MuslimTouchTarget

/** A Liquid Glass surface: translucent white fill, 28% border and no shadow.
 *
 * The card remains reading-first: no elevation, no gradient and no decoration.
 */
@Composable
fun IslamicCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    contentPadding: PaddingValues = PaddingValues(IslamicSpacing.Medium),
    containerColor: Color = liquidGlassSurfaceFill(),
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val clickable = if (onClick != null) {
        Modifier
            .defaultMinSize(minHeight = LiquidGlassTokens.TouchTarget)
            .clickable(
                enabled = enabled,
                role = androidx.compose.ui.semantics.Role.Button,
                onClick = onClick,
            )
    } else Modifier
    val showSheen = !glassPalette().highContrast && containerColor.alpha < 0.99f
    Card(
        modifier = modifier.then(clickable),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, if (onClick != null) glassControlBorder() else glassBorder()),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
    ) {
        Box {
            if (showSheen) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(glassCardSheenBrush()),
                )
            }
            Column(
                modifier = Modifier.padding(contentPadding),
                content = { content() },
            )
        }
    }
}

/**
 * Shared glass selectable card for single-choice rows and option previews.
 * Selection uses the same 34% fill and brighter border as the segmented control.
 */
@Composable
fun IslamicSelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    contentPadding: PaddingValues = PaddingValues(IslamicSpacing.Medium),
    containerColor: Color = liquidGlassSurfaceFill(),
    content: @Composable () -> Unit,
) {
    val showSheen = !selected && !glassPalette().highContrast && containerColor.alpha < 0.99f
    Card(
        modifier = modifier.selectable(
            selected = selected,
            role = androidx.compose.ui.semantics.Role.RadioButton,
            onClick = onClick,
        ),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) glassSelectedSurface() else containerColor,
            contentColor = if (selected) glassSelectedContent() else glassContent(),
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                glassSelectedContent().copy(alpha = LiquidGlassTokens.SelectedChipBorderAlpha)
            } else {
                glassControlBorder()
            },
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
    ) {
        Box {
            if (showSheen) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(glassCardSheenBrush()),
                )
            }
            Column(
                modifier = Modifier.padding(contentPadding),
                content = { content() },
            )
        }
    }
}

/** Semantic prominence for user-facing empty, loading, unavailable and recovery states.
 *  Each tone maps to a Material container role so colour is never the sole signal:
 *  title + icon + container + action together communicate the state.
 */
enum class MuslimStateTone {
    Neutral,
    Information,
    Positive,
    Warning,
    Critical,
}

/**
 * A concise state surface with a clear hierarchy and an optional recovery action.
 * Feature modules own their state logic; this component only standardises presentation.
 */
@Composable
fun MuslimStateSurface(
    title: String,
    supportingText: String? = null,
    modifier: Modifier = Modifier,
    tone: MuslimStateTone = MuslimStateTone.Neutral,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    showProgress: Boolean = false,
) {
    val accent = stateAccentColor(tone)
    val content = glassContent()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = liquidGlassSurfaceFill(),
        contentColor = content,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(IslamicSpacing.Comfortable),
            verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
        ) {
            MuslimStateHeader(
                title = title,
                icon = icon,
                iconContentDescription = iconContentDescription,
                showProgress = showProgress,
                contentColor = content,
            )
            supportingText?.takeIf(String::isNotBlank)?.let { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = content.copy(alpha = 0.84f),
                )
            }
            MuslimStateActions(
                actionLabel = actionLabel,
                onAction = onAction,
                secondaryActionLabel = secondaryActionLabel,
                onSecondaryAction = onSecondaryAction,
            )
        }
    }
}

@Composable
private fun stateAccentColor(tone: MuslimStateTone): Color {
    val colors = MaterialTheme.colorScheme
    return when (tone) {
        MuslimStateTone.Neutral -> colors.onSurfaceVariant
        MuslimStateTone.Information -> colors.secondary
        MuslimStateTone.Positive -> colors.primary
        MuslimStateTone.Warning -> colors.tertiary
        MuslimStateTone.Critical -> colors.error
    }
}

@Composable
private fun MuslimStateHeader(
    title: String,
    icon: ImageVector?,
    iconContentDescription: String?,
    showProgress: Boolean,
    contentColor: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (showProgress) {
            CircularProgressIndicator(
                modifier = Modifier.size(IslamicIconSize.Standard),
                strokeWidth = 2.dp,
                color = contentColor,
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = iconContentDescription,
                modifier = Modifier.size(IslamicIconSize.Standard),
                tint = contentColor,
            )
        }
        if (showProgress || icon != null) {
            androidx.compose.foundation.layout.Spacer(Modifier.size(IslamicSpacing.Small))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
        )
    }
}

@Composable
private fun MuslimStateActions(
    actionLabel: String?,
    onAction: (() -> Unit)?,
    secondaryActionLabel: String?,
    onSecondaryAction: (() -> Unit)?,
) {
    val primaryAction = actionLabel?.let { label ->
        onAction?.let { action -> label to action }
    }
    val secondaryAction = secondaryActionLabel?.let { label ->
        onSecondaryAction?.let { action -> label to action }
    }
    if (primaryAction == null && secondaryAction == null) return

    Row(
        horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        primaryAction?.let { (label, action) ->
            if (secondaryAction != null) {
                Button(
                    onClick = action,
                    modifier = Modifier.defaultMinSize(minHeight = MuslimTouchTarget.Min),
                ) {
                    Text(label)
                }
            } else {
                TextButton(
                    onClick = action,
                    modifier = Modifier.defaultMinSize(minHeight = MuslimTouchTarget.Min),
                ) {
                    Text(label)
                }
            }
        }
        secondaryAction?.let { (label, action) ->
            TextButton(
                onClick = action,
                modifier = Modifier.defaultMinSize(minHeight = MuslimTouchTarget.Min),
            ) {
                Text(label)
            }
        }
    }
}

/**
 * Standard loading state. Content screens keep ownership of data/state logic;
 * the design system owns the visual and accessibility presentation.
 */
@Composable
fun MuslimLoadingState(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
) = MuslimStateSurface(
    title = title,
    supportingText = supportingText,
    modifier = modifier,
    tone = MuslimStateTone.Information,
    showProgress = true,
)

/** Standard empty-content state with optional primary and secondary recovery actions. */
@Composable
fun MuslimEmptyState(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) = MuslimStateSurface(
    title = title,
    supportingText = supportingText,
    modifier = modifier,
    tone = MuslimStateTone.Neutral,
    icon = icon,
    iconContentDescription = iconContentDescription,
    actionLabel = actionLabel,
    onAction = onAction,
    secondaryActionLabel = secondaryActionLabel,
    onSecondaryAction = onSecondaryAction,
)

/** Standard recoverable error state. */
@Composable
fun MuslimErrorState(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) = MuslimStateSurface(
    title = title,
    supportingText = supportingText,
    modifier = modifier,
    tone = MuslimStateTone.Critical,
    icon = icon,
    actionLabel = actionLabel,
    onAction = onAction,
)

/** Standard offline/degraded-network state. */
@Composable
fun MuslimOfflineState(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) = MuslimStateSurface(
    title = title,
    supportingText = supportingText,
    modifier = modifier,
    tone = MuslimStateTone.Warning,
    icon = icon,
    actionLabel = actionLabel,
    onAction = onAction,
)

/** Standard permission-required state with a single explicit recovery action. */
@Composable
fun MuslimPermissionRequiredState(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) = MuslimStateSurface(
    title = title,
    supportingText = supportingText,
    modifier = modifier,
    tone = MuslimStateTone.Information,
    icon = icon,
    actionLabel = actionLabel,
    onAction = onAction,
)

/** A section title with optional supporting context and a single trailing action.
 *  Uses a clear hierarchy (titleLarge + bodySmall) and keeps the trailing slot
 *  aligned to the title baseline so settings and more screens feel calm.
 */
@Composable
fun MuslimSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            supportingText?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        action?.invoke()
    }
}

/**
 * A reusable feature/list row for secondary navigation and settings surfaces.
 * The entire row is one accessible target with a stable title/subtitle hierarchy.
 */
@Composable
fun IslamicListItem(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: ImageVector? = null,
    trailingContentDescription: String? = null,
) {
    val rowModifier = modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 64.dp)
        .then(
            if (onClick != null) {
                Modifier
                    .clickable(
                        enabled = enabled,
                        role = androidx.compose.ui.semantics.Role.Button,
                        onClick = onClick,
                    )
            } else {
                Modifier
            },
        )
    Surface(
        modifier = rowModifier,
        shape = MaterialTheme.shapes.large,
        color = liquidGlassSurfaceFill(),
        contentColor = glassContent(),
        border = BorderStroke(1.dp, if (onClick != null) glassControlBorder() else glassBorder()),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.Compact),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
        ) {
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = iconContentDescription,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(IslamicIconSize.Standard),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                subtitle?.takeIf(String::isNotBlank)?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            trailingIcon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = trailingContentDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Primary action with an explicit accessible minimum height and no elevation. */
@Composable
fun IslamicPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = LiquidGlassTokens.TouchTarget),
        enabled = enabled,
        shape = RoundedCornerShape(LiquidGlassTokens.SmallRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = glassAccent(),
            contentColor = glassOnAccent(),
            disabledContainerColor = glassAccent().copy(alpha = 0.40f),
            disabledContentColor = glassOnAccent().copy(alpha = 0.55f),
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
        content = { content() },
    )
}

/** Secondary action with the same touch ergonomics and restrained outline. */
@Composable
fun IslamicSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = LiquidGlassTokens.TouchTarget),
        enabled = enabled,
        shape = RoundedCornerShape(LiquidGlassTokens.SmallRadius),
        border = BorderStroke(1.dp, glassControlBorder()),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = liquidGlassSurfaceFill(),
            contentColor = glassContent(),
        ),
        content = { content() },
    )
}

/** Centres a short state label without relying on a screen-local empty-state layout. */
@Composable
fun MuslimCenteredStatus(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}
