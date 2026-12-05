@file:Suppress("LongParameterList")

package org.muslim.app.core.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.muslim.app.core.designsystem.IslamicContentAlpha
import org.muslim.app.core.designsystem.IslamicIconSize
import org.muslim.app.core.designsystem.IslamicRadius
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.designsystem.IslamicStroke
import org.muslim.app.core.designsystem.MuslimSemanticTypography
import org.muslim.app.core.designsystem.MuslimTouchTarget
import org.muslim.app.core.ui.R

/** Dominant information surface for one current task or state. */
@Composable
fun MuslimHero(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    action: (@Composable RowScope.() -> Unit)? = null,
    iconContent: (@Composable () -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = liquidGlassSurfaceFill(),
        contentColor = glassContent(),
        border = BorderStroke(IslamicStroke.Standard, glassBorder()),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box {
            if (!glassPalette().highContrast) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(glassCardSheenBrush()),
                )
            }
            Column(
                modifier = Modifier.padding(IslamicSpacing.Comfortable),
                verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(IslamicSpacing.XSmall),
                ) {
                    Text(
                        text = title,
                        style = MuslimSemanticTypography.SectionTitle,
                        color = glassMutedContent(),
                    )
                    Text(
                        text = value,
                        style = MuslimSemanticTypography.Hero,
                        color = glassContent(),
                    )
                }
                if (iconContent != null) {
                    iconContent()
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = iconContentDescription,
                        modifier = Modifier.size(IslamicIconSize.Hero),
                    )
                }
            }
            supportingText?.takeIf(String::isNotBlank)?.let { text ->
                Text(
                    text = text,
                    style = MuslimSemanticTypography.Supporting,
                    color = glassMutedContent(),
                )
            }
            action?.let { slot ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.ControlGap),
                    content = slot,
                )
            }
                footer?.let { slot ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
                        content = slot,
                    )
                }
            }
        }
    }
}

/** Section hierarchy without forcing the section itself into a card. */
@Composable
fun MuslimSection(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
    ) {
        MuslimSectionHeader(
            title = title,
            supportingText = supportingText,
            action = action,
        )
        content()
    }
}

/** Quiet grouping primitive for related controls or information. */
@Composable
fun MuslimGroup(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = IslamicSpacing.Medium,
        vertical = IslamicSpacing.Small,
    ),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = liquidGlassSurfaceFill(),
        contentColor = glassContent(),
        border = BorderStroke(IslamicStroke.Standard, glassBorder()),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(IslamicSpacing.XSmall),
            content = content,
        )
    }
}

/** Shared settings/navigation row; specialized trailing controls remain caller-owned. */
@Composable
fun MuslimSettingsItem(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = MuslimTouchTarget.Min)
            .then(clickModifier)
            .padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.Compact),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = iconContentDescription,
                modifier = Modifier.size(IslamicIconSize.Standard),
                tint = if (enabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = IslamicContentAlpha.Disabled)
                },
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(IslamicSpacing.XXSmall),
        ) {
            Text(
                text = title,
                style = MuslimSemanticTypography.ItemTitle,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = IslamicContentAlpha.Disabled)
                },
            )
            supportingText?.takeIf(String::isNotBlank)?.let { text ->
                Text(
                    text = text,
                    style = MuslimSemanticTypography.Supporting,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = if (enabled) IslamicContentAlpha.Full else IslamicContentAlpha.Disabled,
                    ),
                )
            }
        }
        trailing?.let { slot -> Row(content = slot) }
    }
}

/** Opaque settings field for stable legibility over the static dark background. */
@Composable
fun muslimSettingsFieldColor(): Color = liquidGlassSettingsFieldColor()

/** Fully opaque settings card surface. */
@Composable
fun muslimSettingsCardColor(): Color = liquidGlassSurfaceFill()

/** One value offered by a split settings button. */
data class MuslimSplitButtonOption(
    val id: String,
    val label: String,
    val selected: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * Canonical boolean option: the main segment toggles and the arrow exposes the
 * explicit on/off values, so every toggle in the app matches the settings UI.
 */
@Composable
fun MuslimToggleSplitButton(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    enabled: Boolean = true,
) {
    val onLabel = stringResource(R.string.muslim_option_on)
    val offLabel = stringResource(R.string.muslim_option_off)
    MuslimSplitButton(
        title = title,
        value = if (checked) onLabel else offLabel,
        supportingText = supportingText,
        icon = icon,
        iconContentDescription = iconContentDescription,
        enabled = enabled,
        menuOptions = listOf(
            MuslimSplitButtonOption(
                id = "on",
                label = onLabel,
                selected = checked,
                onClick = { onCheckedChange(true) },
            ),
            MuslimSplitButtonOption(
                id = "off",
                label = offLabel,
                selected = !checked,
                onClick = { onCheckedChange(false) },
            ),
        ),
        menuContentDescription = stringResource(R.string.muslim_option_choose),
        onPrimaryClick = { onCheckedChange(!checked) },
        modifier = modifier,
    )
}

/**
 * Two-segment settings control: the main segment performs the setting action
 * while the trailing arrow opens the same value list for an explicit choice.
 * The divider and separate touch targets make the split visible without
 * compromising the shared 48dp target.
 */
@Composable
fun MuslimSplitButton(
    title: String,
    menuOptions: List<MuslimSplitButtonOption>,
    menuContentDescription: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    supportingText: String? = null,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    enabled: Boolean = true,
    openMenuOnPrimaryClick: Boolean = false,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var buttonWidthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val shape = MaterialTheme.shapes.medium
    val fieldColor = muslimSettingsFieldColor()
    val fieldBorder = glassControlBorder()
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = IslamicContentAlpha.Disabled)
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { buttonWidthPx = it.width },
            shape = shape,
            color = fieldColor,
            contentColor = contentColor,
            border = BorderStroke(IslamicStroke.Standard, fieldBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            onClick = {
                                if (openMenuOnPrimaryClick) {
                                    if (menuOptions.isNotEmpty()) menuExpanded = true
                                } else {
                                    onPrimaryClick()
                                }
                            },
                        )
                        .padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.Compact),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = iconContentDescription,
                            modifier = Modifier.size(IslamicIconSize.Standard),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(IslamicSpacing.XXSmall),
                    ) {
                        Text(
                            text = title,
                            style = MuslimSemanticTypography.ItemTitle,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        value?.takeIf(String::isNotBlank)?.let { text ->
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = RoundedCornerShape(IslamicRadius.Pill),
                            ) {
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                )
                            }
                        }
                        supportingText?.takeIf(String::isNotBlank)?.let { text ->
                            Text(
                                text = text,
                                style = MuslimSemanticTypography.Supporting,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = if (enabled) IslamicContentAlpha.Full else IslamicContentAlpha.Disabled,
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(IslamicStroke.Standard)
                        .background(fieldBorder),
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(MuslimTouchTarget.Min)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        .clickable(
                            enabled = enabled && menuOptions.isNotEmpty(),
                            role = Role.Button,
                            onClick = { menuExpanded = true },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = menuContentDescription,
                        modifier = Modifier.size(IslamicIconSize.Standard),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = if (buttonWidthPx > 0) {
                Modifier.width(with(density) { buttonWidthPx.toDp() })
            } else {
                Modifier
            },
            containerColor = fieldColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(IslamicStroke.Standard, fieldBorder),
        ) {
            menuOptions.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            style = MuslimSemanticTypography.ItemTitle,
                        )
                    },
                    onClick = {
                        option.onClick()
                        menuExpanded = false
                    },
                    leadingIcon = {
                        if (option.selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                )
            }
        }
    }
}

/** Compact non-interactive status label. State meaning includes text/icon, never color alone. */
@Composable
fun MuslimStatusChip(
    label: String,
    modifier: Modifier = Modifier,
    tone: MuslimStateTone = MuslimStateTone.Neutral,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
) {
    val colors = statusToneColors(tone)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(IslamicRadius.Pill),
        color = colors.first,
        contentColor = colors.second,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = IslamicSpacing.Compact,
                vertical = IslamicSpacing.XSmall,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.XSmall),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    modifier = Modifier.size(IslamicIconSize.Supporting),
                )
            }
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/** Compact contextual message for information, warning, success or error. */
@Composable
fun MuslimInlineMessage(
    message: String,
    modifier: Modifier = Modifier,
    tone: MuslimStateTone = MuslimStateTone.Information,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
) {
    val colors = statusToneColors(tone)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = colors.first,
        contentColor = colors.second,
    ) {
        Row(
            modifier = Modifier.padding(IslamicSpacing.Compact),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    modifier = Modifier.size(IslamicIconSize.Supporting),
                )
            }
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MuslimSemanticTypography.Supporting,
            )
        }
    }
}

@Composable
private fun statusToneColors(tone: MuslimStateTone): Pair<Color, Color> {
    val colors = MaterialTheme.colorScheme
    return when (tone) {
        MuslimStateTone.Neutral -> colors.surfaceContainerHigh to colors.onSurface
        MuslimStateTone.Information -> colors.secondaryContainer to colors.onSecondaryContainer
        MuslimStateTone.Positive -> colors.primaryContainer to colors.onPrimaryContainer
        MuslimStateTone.Warning -> colors.tertiaryContainer to colors.onTertiaryContainer
        MuslimStateTone.Critical -> colors.errorContainer to colors.onErrorContainer
    }
}
