package org.muslim.app.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.muslim.app.core.common.design.GlassTintOption
import org.muslim.app.core.common.design.glassTintSeedArgb
import org.muslim.app.core.common.design.MuslimAccentOption
import org.muslim.app.core.common.design.MuslimThemeConfig
import org.muslim.app.core.common.design.MuslimThemeMode
import org.muslim.app.core.common.design.MuslimThemePalette
import org.muslim.app.core.common.design.resolveThemePalette
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.ui.theme.IslamicCard
import org.muslim.app.core.ui.theme.IslamicSecondaryButton
import org.muslim.app.core.ui.theme.LiquidGlassTokens
import org.muslim.app.core.ui.theme.glassContent
import org.muslim.app.core.ui.theme.glassControlBorder
import org.muslim.app.core.ui.theme.glassSelectedContent
import org.muslim.app.core.ui.theme.glassSelectedContentArgb
import org.muslim.app.core.ui.theme.glassSelectedFill
import org.muslim.app.core.ui.theme.glassSelectedSurface
import org.muslim.app.core.ui.theme.glassSelectedSurfaceArgb
import org.muslim.app.core.ui.theme.glassSurfaceFill
import org.muslim.app.core.ui.theme.glassSurfaceFillArgb
import org.muslim.app.core.ui.theme.MuslimScreen
import org.muslim.app.core.ui.theme.MuslimTopBar

/**
 * The single appearance studio: three Liquid Glass brightness modes, a curated
 * glass tint and a curated accent. Every tap is applied and persisted
 * immediately, so the whole app and the preview below update together.
 */
@Composable
fun AppearanceScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val preferences = viewModel.preferences.collectAsStateWithLifecycle().value
    val config = preferences.themeConfig

    MuslimScreen(
        modifier = modifier,
        topBar = {
            MuslimTopBar(
                title = stringResource(R.string.appearance_title),
                onNavigateBack = onBack,
                navigationContentDescription = stringResource(R.string.appearance_back),
            )
        },
    ) {
        AppearanceContent(
            config = config,
            highContrast = preferences.accessibilityHighContrast,
            onModeSelect = viewModel::setThemeMode,
            onTintSelect = viewModel::setGlassTint,
            onAccentSelect = viewModel::setAccentColor,
            onReset = viewModel::resetAppearance,
        )
    }
}

@Composable
private fun AppearanceContent(
    config: MuslimThemeConfig,
    highContrast: Boolean,
    onModeSelect: (MuslimThemeMode) -> Unit,
    onTintSelect: (GlassTintOption) -> Unit,
    onAccentSelect: (MuslimAccentOption) -> Unit,
    onReset: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(
            horizontal = IslamicSpacing.PageHorizontal,
            vertical = IslamicSpacing.Compact,
        ),
        verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
    ) {
        item {
            Text(
                text = stringResource(R.string.appearance_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item { AppearancePreviewSection(config, highContrast) }
        item { AppearanceModeSection(config.mode, onModeSelect) }
        item {
            AppearanceTintSection(
                config = config,
                highContrast = highContrast,
                onTintSelect = onTintSelect,
            )
        }
        item {
            AppearanceAccentSection(
                config = config,
                highContrast = highContrast,
                onAccentSelect = onAccentSelect,
            )
        }
        item { AppearanceResetSection(onReset) }
        item { Spacer(Modifier.height(IslamicSpacing.Large)) }
    }
}

@Composable
private fun AppearancePreviewSection(config: MuslimThemeConfig, highContrast: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact)) {
        SectionTitle(
            title = stringResource(R.string.appearance_preview_title),
            supporting = stringResource(R.string.appearance_preview_desc),
        )
        ThemePreview(config = config, highContrast = highContrast)
        AutosaveNote()
    }
}

@Composable
private fun AppearanceModeSection(selected: MuslimThemeMode, onSelect: (MuslimThemeMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact)) {
        SectionTitle(
            title = stringResource(R.string.appearance_mode_title),
            supporting = stringResource(R.string.appearance_mode_desc),
        )
        ModeSelector(selected = selected, onSelect = onSelect)
    }
}

@Composable
private fun AppearanceTintSection(
    config: MuslimThemeConfig,
    highContrast: Boolean,
    onTintSelect: (GlassTintOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact)) {
        SectionTitle(
            title = stringResource(R.string.appearance_glass_title),
            supporting = stringResource(R.string.appearance_glass_desc),
        )
        Text(
            text = stringResource(R.string.appearance_glass_calm),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GlassTintGrid(
            options = GlassTintOption.entries.filterNot(GlassTintOption::vivid),
            selected = config.glassTint,
            mode = config.mode,
            accent = config.accent,
            highContrast = highContrast,
            onSelect = onTintSelect,
        )
        Text(
            text = stringResource(R.string.appearance_glass_vivid),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GlassTintGrid(
            options = GlassTintOption.entries.filter(GlassTintOption::vivid),
            selected = config.glassTint,
            mode = config.mode,
            accent = config.accent,
            highContrast = highContrast,
            onSelect = onTintSelect,
        )
    }
}

@Composable
private fun AppearanceAccentSection(
    config: MuslimThemeConfig,
    highContrast: Boolean,
    onAccentSelect: (MuslimAccentOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact)) {
        SectionTitle(
            title = stringResource(R.string.appearance_accent_title),
            supporting = stringResource(R.string.appearance_accent_desc),
        )
        AccentGrid(
            selected = config.accent,
            mode = config.mode,
            glassTint = config.glassTint,
            highContrast = highContrast,
            onSelect = onAccentSelect,
        )
    }
}

@Composable
private fun AppearanceResetSection(onReset: () -> Unit) {
    IslamicCard {
        Column(verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Small)) {
            Text(
                text = stringResource(R.string.appearance_reset_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IslamicSecondaryButton(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.appearance_reset))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, supporting: String) {
    Column(verticalArrangement = Arrangement.spacedBy(IslamicSpacing.XXSmall)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = supporting,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AutosaveNote() {
    Text(
        text = stringResource(R.string.appearance_autosave),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.End,
    )
}

@Composable
private fun ModeSelector(
    selected: MuslimThemeMode,
    onSelect: (MuslimThemeMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(LiquidGlassTokens.SmallRadius))
            .background(glassSurfaceFill())
            .border(
                width = 1.dp,
                color = glassControlBorder(),
                shape = RoundedCornerShape(LiquidGlassTokens.SmallRadius),
            )
            .padding(3.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        MuslimThemeMode.entries.forEach { mode ->
            val isSelected = mode == selected
            val shape = RoundedCornerShape(LiquidGlassTokens.SmallRadius - 4.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 76.dp)
                    .background(
                        if (isSelected) glassSelectedFill() else Color.Transparent,
                        shape,
                    )
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                1.dp,
                                glassSelectedContent().copy(alpha = LiquidGlassTokens.SelectedChipBorderAlpha),
                                shape,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(mode) },
                    )
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = when (mode) {
                        MuslimThemeMode.Light -> Icons.Filled.LightMode
                        MuslimThemeMode.Dark -> Icons.Filled.DarkMode
                        MuslimThemeMode.Amoled -> Icons.Filled.Brightness2
                    },
                    contentDescription = null,
                    tint = if (isSelected) {
                        glassSelectedContent()
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(mode.labelRes()),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    color = if (isSelected) {
                        glassSelectedContent()
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun GlassTintGrid(
    options: List<GlassTintOption>,
    selected: GlassTintOption,
    mode: MuslimThemeMode,
    accent: MuslimAccentOption,
    highContrast: Boolean,
    onSelect: (GlassTintOption) -> Unit,
) {
    SwatchGrid(
        options = options,
        columnsForWidth = { width -> if (width >= 520.dp) 4 else 2 },
        label = { stringResource(it.labelRes()) },
        selected = selected,
        onSelect = onSelect,
    ) { tint, _ ->
        val palette = resolveThemePalette(
            MuslimThemeConfig(mode = mode, glassTint = tint, accent = accent),
            highContrast = highContrast,
        )
        GlassTintSample(
            palette = palette,
            tint = tint,
            mode = mode,
            selected = tint == selected,
        )
    }
}

@Composable
private fun AccentGrid(
    selected: MuslimAccentOption,
    mode: MuslimThemeMode,
    glassTint: GlassTintOption,
    highContrast: Boolean,
    onSelect: (MuslimAccentOption) -> Unit,
) {
    SwatchGrid(
        options = MuslimAccentOption.entries,
        columnsForWidth = { width -> if (width >= 520.dp) 4 else 2 },
        label = { stringResource(it.labelRes()) },
        selected = selected,
        onSelect = onSelect,
    ) { accent, _ ->
        val palette = resolveThemePalette(
            MuslimThemeConfig(mode = mode, glassTint = glassTint, accent = accent),
            highContrast = highContrast,
        )
        AccentSample(
            palette = palette,
            selected = accent == selected,
        )
    }
}

@Composable
private fun <T> SwatchGrid(
    options: List<T>,
    columnsForWidth: (androidx.compose.ui.unit.Dp) -> Int,
    label: @Composable (T) -> String,
    selected: T,
    onSelect: (T) -> Unit,
    sample: @Composable (T, String) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = columnsForWidth(maxWidth).coerceAtLeast(2)
        Column(verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Small)) {
            options.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Small)) {
                    row.forEach { option ->
                        val text = label(option)
                        Box(modifier = Modifier.weight(1f)) {
                            SwatchOption(
                                label = text,
                                selected = option == selected,
                                onClick = { onSelect(option) },
                            ) {
                                sample(option, text)
                            }
                        }
                    }
                    repeat(columns - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SwatchOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    sample: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(LiquidGlassTokens.SmallRadius)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) glassSelectedSurface() else glassSurfaceFill())
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) {
                    glassSelectedContent().copy(alpha = LiquidGlassTokens.SelectedChipBorderAlpha)
                } else {
                    glassControlBorder()
                },
                shape = shape,
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        sample()
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            minLines = 1,
            color = if (selected) glassSelectedContent() else glassContent(),
        )
    }
}

@Composable
private fun GlassTintSample(
    palette: MuslimThemePalette,
    tint: GlassTintOption,
    mode: MuslimThemeMode,
    selected: Boolean,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(Color(palette.backgroundArgb), shape)
            .border(1.dp, Color(palette.surfaceBorderArgb), shape)
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(Color(glassSurfaceFillArgb(palette)), RoundedCornerShape(8.dp))
                .border(1.dp, Color(palette.surfaceBorderArgb), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color(palette.onBackgroundArgb),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(10.dp)
                .background(Color(glassTintSeedArgb(tint, mode)), CircleShape),
        )
    }
}

@Composable
private fun AccentSample(
    palette: MuslimThemePalette,
    selected: Boolean,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(Color(palette.backgroundArgb), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 34.dp, height = 24.dp)
                    .background(Color(palette.accentArgb), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color(palette.onAccentArgb),
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Text(
                        text = stringResource(R.string.appearance_preview_sample),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(palette.onAccentArgb),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(width = 2.dp, height = 24.dp)
                    .background(Color(palette.accentArgb), RoundedCornerShape(1.dp)),
            )
        }
    }
}

@Composable
private fun ThemePreview(
    config: MuslimThemeConfig,
    highContrast: Boolean,
) {
    val palette = resolveThemePalette(config, highContrast)
    val shape = RoundedCornerShape(LiquidGlassTokens.LargeRadius)
    val content = Color(palette.onBackgroundArgb)
    val muted = Color(palette.mutedContentArgb)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(palette.ambientPrimaryArgb),
                        Color(palette.backgroundArgb),
                        Color(palette.ambientSecondaryArgb),
                    ),
                ),
            )
            .border(1.dp, Color(palette.surfaceBorderArgb), shape)
            .padding(IslamicSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color(palette.accentArgb), CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.appearance_preview_hero),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = content,
                )
                Text(
                    text = stringResource(R.string.appearance_preview_supporting),
                    style = MaterialTheme.typography.bodySmall,
                    color = muted,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Small)) {
            PreviewGlass(
                modifier = Modifier.weight(1.4f),
                palette = palette,
                label = stringResource(R.string.appearance_preview_today),
                value = stringResource(R.string.appearance_preview_time_today),
            )
            PreviewGlass(
                modifier = Modifier.weight(1f),
                palette = palette,
                label = stringResource(R.string.appearance_preview_next),
                value = stringResource(R.string.appearance_preview_time_next),
            )
        }
        PreviewModeStrip(config = config, palette = palette)
        Row(horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.XSmall)) {
            PreviewPill(
                text = stringResource(R.string.appearance_preview_selected),
                palette = palette,
                selected = true,
            )
            PreviewPill(
                text = stringResource(R.string.appearance_preview_unselected),
                palette = palette,
                selected = false,
            )
        }
        PreviewAction(palette)
    }
}

@Composable
private fun PreviewAction(palette: MuslimThemePalette) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .background(Color(palette.accentArgb), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.appearance_preview_action),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(palette.onAccentArgb),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PreviewGlass(
    palette: MuslimThemePalette,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(Color(glassSurfaceFillArgb(palette)), RoundedCornerShape(14.dp))
            .border(1.dp, Color(palette.surfaceBorderArgb), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(palette.mutedContentArgb),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(palette.onBackgroundArgb),
        )
    }
}

@Composable
private fun PreviewModeStrip(
    config: MuslimThemeConfig,
    palette: MuslimThemePalette,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(glassSurfaceFillArgb(palette)))
            .border(1.dp, Color(palette.controlBorderArgb), RoundedCornerShape(12.dp))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        MuslimThemeMode.entries.forEach { mode ->
            val selected = mode == config.mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        if (selected) {
                            Color(glassSelectedSurfaceArgb(palette))
                        } else {
                            Color.Transparent
                        },
                    )
                    .padding(horizontal = 2.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(mode.labelRes()),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) {
                        Color(glassSelectedContentArgb(palette))
                    } else {
                        Color(palette.mutedContentArgb)
                    },
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PreviewPill(
    text: String,
    palette: MuslimThemePalette,
    selected: Boolean,
) {
    Box(
        modifier = Modifier
            .background(
                if (selected) Color(glassSelectedSurfaceArgb(palette)) else Color.Transparent,
                RoundedCornerShape(50),
            )
            .border(
                1.dp,
                if (selected) {
                    Color(glassSelectedContentArgb(palette))
                        .copy(alpha = LiquidGlassTokens.SelectedChipBorderAlpha)
                } else {
                    Color(palette.controlBorderArgb)
                },
                RoundedCornerShape(50),
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) {
                Color(glassSelectedContentArgb(palette))
            } else {
                Color(palette.mutedContentArgb)
            },
        )
    }
}

private fun MuslimThemeMode.labelRes(): Int = when (this) {
    MuslimThemeMode.Light -> R.string.appearance_mode_light
    MuslimThemeMode.Dark -> R.string.appearance_mode_dark
    MuslimThemeMode.Amoled -> R.string.appearance_mode_amoled
}

private val calmTintLabels = mapOf(
    GlassTintOption.Neutral to R.string.appearance_tint_neutral,
    GlassTintOption.SeaGlass to R.string.appearance_tint_sea_glass,
    GlassTintOption.Sapphire to R.string.appearance_tint_sapphire,
    GlassTintOption.Amethyst to R.string.appearance_tint_amethyst,
    GlassTintOption.Rose to R.string.appearance_tint_rose,
    GlassTintOption.Amber to R.string.appearance_tint_amber,
    GlassTintOption.Graphite to R.string.appearance_tint_graphite,
    GlassTintOption.Ice to R.string.appearance_tint_ice,
)

private val vividTintLabels = mapOf(
    GlassTintOption.Scarlet to R.string.appearance_tint_scarlet,
    GlassTintOption.Tangerine to R.string.appearance_tint_tangerine,
    GlassTintOption.Saffron to R.string.appearance_tint_saffron,
    GlassTintOption.Lemon to R.string.appearance_tint_lemon,
    GlassTintOption.Lime to R.string.appearance_tint_lime,
    GlassTintOption.Emerald to R.string.appearance_tint_emerald,
    GlassTintOption.Jade to R.string.appearance_tint_jade,
    GlassTintOption.Teal to R.string.appearance_tint_teal,
    GlassTintOption.Cyan to R.string.appearance_tint_cyan,
    GlassTintOption.Azure to R.string.appearance_tint_azure,
    GlassTintOption.Cobalt to R.string.appearance_tint_cobalt,
    GlassTintOption.Indigo to R.string.appearance_tint_indigo,
    GlassTintOption.Violet to R.string.appearance_tint_violet,
    GlassTintOption.Purple to R.string.appearance_tint_purple,
    GlassTintOption.Magenta to R.string.appearance_tint_magenta,
    GlassTintOption.Pink to R.string.appearance_tint_pink,
)

internal fun GlassTintOption.labelRes(): Int =
    checkNotNull(calmTintLabels[this] ?: vividTintLabels[this]) { "Missing tint label" }

private fun MuslimAccentOption.labelRes(): Int = when (this) {
    MuslimAccentOption.Mint -> R.string.appearance_accent_mint
    MuslimAccentOption.Turquoise -> R.string.appearance_accent_turquoise
    MuslimAccentOption.Sky -> R.string.appearance_accent_sky
    MuslimAccentOption.Indigo -> R.string.appearance_accent_indigo
    MuslimAccentOption.Violet -> R.string.appearance_accent_violet
    MuslimAccentOption.Rose -> R.string.appearance_accent_rose
    MuslimAccentOption.Amber -> R.string.appearance_accent_amber
    MuslimAccentOption.Coral -> R.string.appearance_accent_coral
}
