package org.muslim.app.core.ui.theme

import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min
import org.muslim.app.core.common.design.LiquidGlassSpec
import org.muslim.app.core.common.design.MuslimThemePalette
import org.muslim.app.core.common.design.compositeArgb
import org.muslim.app.core.designsystem.IslamicSpacing

/** Central Android/Compose adaptation of the liquid-glass specification. */
object LiquidGlassTokens {
    const val SurfaceAlpha = LiquidGlassSpec.SurfaceAlpha
    const val BorderAlpha = LiquidGlassSpec.BorderAlpha
    const val DividerAlpha = LiquidGlassSpec.DividerAlpha

    const val SelectedChipBorderAlpha = 0.60f
    const val SwitchOnAlpha = 0.90f
    const val SwitchAnimationMillis = LiquidGlassSpec.MotionMillis

    val LargeRadius = LiquidGlassSpec.LargeRadiusDp.dp
    val SmallRadius = LiquidGlassSpec.SmallRadiusDp.dp
    val SwitchWidth = LiquidGlassSpec.SwitchWidthDp.dp
    val SwitchHeight = LiquidGlassSpec.SwitchHeightDp.dp
    val SwitchThumbSize = LiquidGlassSpec.SwitchThumbDp.dp
    val SwitchThumbInset = LiquidGlassSpec.SwitchInsetDp.dp
    val SwitchTravel = LiquidGlassSpec.SwitchTravelDp.dp
    val TouchTarget = LiquidGlassSpec.TouchTargetDp.dp
}

/**
 * The surface a glass control is actually drawn on: the translucent 16% fill
 * on modern devices, the opaque fallback below Android 12 and in high contrast.
 */
fun glassSurfaceFillArgb(
    palette: MuslimThemePalette,
    sdkInt: Int = Build.VERSION.SDK_INT,
): Int = if (palette.highContrast || sdkInt >= Build.VERSION_CODES.S) {
    palette.surfaceFillArgb
} else {
    palette.fallbackSurfaceArgb
}

/**
 * The opaque surface a selected control actually paints: the 34% selected
 * overlay on top of the effective 16% glass base. Selected content is resolved
 * against exactly this composition, so controls must use this role instead of
 * painting the 34% overlay directly on the page.
 */
fun glassSelectedSurfaceArgb(
    palette: MuslimThemePalette,
    sdkInt: Int = Build.VERSION.SDK_INT,
): Int {
    val base = compositeArgb(glassSurfaceFillArgb(palette, sdkInt), palette.backgroundArgb)
    return compositeArgb(palette.selectedFillArgb, base)
}

/** Current resolved appearance palette. */
@Composable
fun glassPalette(): MuslimThemePalette = LocalMuslimThemePalette.current

@Composable
fun glassBackground(): Color = Color(glassPalette().backgroundArgb)

@Composable
fun glassSurfaceFill(): Color = Color(glassSurfaceFillArgb(glassPalette()))

/** Compatibility alias used by the existing component set. */
@Composable
fun liquidGlassSurfaceFill(): Color = glassSurfaceFill()

@Composable
fun glassPopupFill(): Color = Color(glassPalette().popupFillArgb)

@Composable
fun liquidGlassPopupFill(): Color = glassPopupFill()

@Composable
fun glassSettingsFieldColor(): Color = Color(glassPalette().settingsFieldArgb)

@Composable
fun liquidGlassSettingsFieldColor(): Color = glassSettingsFieldColor()

@Composable
fun glassBorder(): Color = Color(glassPalette().surfaceBorderArgb)

/** High-contrast boundary for interactive controls (3:1 minimum). */
@Composable
fun glassControlBorder(): Color = Color(glassPalette().controlBorderArgb)

@Composable
fun glassDividerColor(): Color = Color(glassPalette().dividerArgb)

@Composable
fun glassSelectedFill(): Color = Color(glassPalette().selectedFillArgb)

/** Selected 34% glass over the effective glass base; use behind selected content. */
@Composable
fun glassSelectedSurface(): Color = Color(glassSelectedSurfaceArgb(glassPalette()))

fun glassSelectedContentArgb(
    palette: MuslimThemePalette,
    sdkInt: Int = Build.VERSION.SDK_INT,
): Int = if (!palette.highContrast && sdkInt < Build.VERSION_CODES.S) {
    palette.selectedFallbackContentArgb
} else {
    palette.selectedContentArgb
}

@Composable
fun glassSelectedContent(): Color = Color(glassSelectedContentArgb(glassPalette()))

@Composable
fun glassContent(): Color = Color(glassPalette().onBackgroundArgb)

@Composable
fun glassMutedContent(): Color = Color(glassPalette().mutedContentArgb)

@Composable
fun glassAccent(): Color = Color(glassPalette().accentArgb)

@Composable
fun glassOnAccent(): Color = Color(glassPalette().onAccentArgb)

@Composable
fun glassScrim(): Color = Color(glassPalette().scrimArgb)

/** Large, very low-contrast glow behind the page content. */
@Composable
fun glassAmbientPrimary(): Color = Color(glassPalette().ambientPrimaryArgb)

/** Secondary glow that gives the page depth without becoming a second theme. */
@Composable
fun glassAmbientSecondary(): Color = Color(glassPalette().ambientSecondaryArgb)

/** Top-edge sheen layered over a translucent card; never an opaque surface. */
@Composable
fun glassSurfaceHighlight(): Color = Color(glassPalette().surfaceHighlightArgb)

/**
 * A restrained top-to-bottom highlight for glass cards. The 16/28/34% fill
 * and border remain unchanged; this only adds depth to the existing surface.
 * High contrast and legacy opaque fallbacks keep a flat surface.
 */
@Composable
fun glassCardSheenBrush(): Brush {
    val highlight = glassSurfaceHighlight()
    return if (glassPalette().highContrast) {
        SolidColor(highlight.copy(alpha = 0f))
    } else {
        Brush.verticalGradient(
            colors = listOf(highlight, highlight.copy(alpha = 0f)),
        )
    }
}

/** Opaque page surface for sacred text; AMOLED uses true black. */
@Composable
fun glassReaderSurface(): Color {
    val palette = glassPalette()
    return if (palette.isOled) {
        Color(palette.backgroundArgb)
    } else {
        Color(compositeArgb(palette.fallbackSurfaceArgb, palette.backgroundArgb))
    }
}

/**
 * One Liquid Glass screen: the outer theme owns colours and typography, this
 * composable only paints the selected mode's background.
 */
@Composable
fun LiquidGlassScreen(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    MuslimAmbientBackground(modifier = modifier.fillMaxSize()) {
        content()
    }
}

internal fun liquidGlassColors(
    palette: MuslimThemePalette,
    sdkInt: Int = Build.VERSION.SDK_INT,
): ColorScheme {
    val background = Color(palette.backgroundArgb)
    val onBackground = Color(palette.onBackgroundArgb)
    val legacyOpaqueSurface = !palette.highContrast && sdkInt < Build.VERSION_CODES.S
    val surfaceFill = Color(
        if (palette.highContrast) palette.surfaceFillArgb else palette.fallbackSurfaceArgb,
    )
    val translucentFill = Color(palette.surfaceFillArgb)
    val effectiveFill = if (palette.highContrast || legacyOpaqueSurface) surfaceFill else translucentFill
    val menu = Color(palette.popupFillArgb)
    val accent = Color(palette.accentArgb)
    val onAccent = Color(palette.onAccentArgb)
    val outline = Color(palette.controlBorderArgb)
    val muted = Color(palette.mutedContentArgb)

    val base = if (palette.isLight) lightColorScheme() else darkColorScheme()
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = effectiveFill,
        onPrimaryContainer = onBackground,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = effectiveFill,
        onSecondaryContainer = onBackground,
        tertiary = accent,
        onTertiary = onAccent,
        tertiaryContainer = effectiveFill,
        onTertiaryContainer = onBackground,
        error = Color(palette.errorArgb),
        onError = Color(palette.onErrorArgb),
        errorContainer = Color(palette.errorContainerArgb),
        onErrorContainer = Color(palette.onErrorContainerArgb),
        background = background,
        onBackground = onBackground,
        surface = effectiveFill,
        onSurface = onBackground,
        surfaceVariant = effectiveFill,
        onSurfaceVariant = muted,
        surfaceDim = background,
        surfaceBright = surfaceFill,
        surfaceContainerLowest = surfaceFill,
        surfaceContainerLow = effectiveFill,
        surfaceContainer = menu,
        surfaceContainerHigh = effectiveFill,
        surfaceContainerHighest = surfaceFill,
        outline = outline,
        outlineVariant = Color(palette.surfaceBorderArgb),
        surfaceTint = Color.Transparent,
    )
}

internal fun liquidGlassShapes() = Shapes(
    small = RoundedCornerShape(LiquidGlassTokens.SmallRadius),
    medium = RoundedCornerShape(LiquidGlassTokens.LargeRadius),
    large = RoundedCornerShape(LiquidGlassTokens.LargeRadius),
    extraLarge = RoundedCornerShape(LiquidGlassTokens.LargeRadius),
)

/** Compose corner curve approximation; it does not claim native continuous-corner parity. */
data class LiquidGlassShape(val radius: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: androidx.compose.ui.unit.Density,
    ): Outline {
        val r = with(density) { radius.toPx() }.coerceAtMost(min(size.width, size.height) / 2f)
        val c = r * 0.38f
        val path = Path().apply {
            moveTo(r, 0f)
            lineTo(size.width - r, 0f)
            cubicTo(size.width - r + c, 0f, size.width, r - c, size.width, r)
            lineTo(size.width, size.height - r)
            cubicTo(size.width, size.height - r + c, size.width - r + c, size.height, size.width - r, size.height)
            lineTo(r, size.height)
            cubicTo(r - c, size.height, 0f, size.height - r + c, 0f, size.height - r)
            lineTo(0f, r)
            cubicTo(0f, r - c, r - c, 0f, r, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    large: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = LiquidGlassShape(if (large) LiquidGlassTokens.LargeRadius else LiquidGlassTokens.SmallRadius)
    val clickModifier = if (onClick == null) {
        Modifier
    } else {
        Modifier
            .heightIn(min = LiquidGlassTokens.TouchTarget)
            .clickable(
                role = Role.Button,
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick,
            )
    }
    Surface(
        modifier = modifier.then(clickModifier),
        shape = shape,
        color = liquidGlassSurfaceFill(),
        contentColor = glassContent(),
        border = BorderStroke(1.dp, if (onClick != null) glassControlBorder() else glassBorder()),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
            content = content,
        )
    }
}

@Composable
fun LiquidGlassDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(glassDividerColor()))
}

/** One switch variant, RTL by design, with the accent border required by the spec. */
@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var focused by remember { mutableStateOf(false) }
    val reduceMotion = LocalMuslimMotionPreferences.current.reduceMotion
    val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == LayoutDirection.Rtl
    val thumbOffset by animateDpAsState(
        targetValue = when {
            !checked -> 0.dp
            isRtl -> -LiquidGlassTokens.SwitchTravel
            else -> LiquidGlassTokens.SwitchTravel
        },
        animationSpec = tween(if (reduceMotion) 0 else LiquidGlassTokens.SwitchAnimationMillis),
        label = "glass-switch-thumb",
    )
    Box(
        modifier = modifier
            .widthIn(min = LiquidGlassTokens.SwitchWidth)
            .heightIn(min = LiquidGlassTokens.TouchTarget)
            .onFocusChanged { focused = it.isFocused }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        val trackShape = RoundedCornerShape(16.dp)
        val trackColor = if (checked) glassAccent().copy(alpha = LiquidGlassTokens.SwitchOnAlpha) else liquidGlassSurfaceFill()
        val borderColor = when {
            focused -> glassContent()
            checked -> glassAccent()
            else -> glassControlBorder()
        }
        Box(
            modifier = Modifier
                .size(LiquidGlassTokens.SwitchWidth, LiquidGlassTokens.SwitchHeight)
                .background(trackColor, trackShape)
                .border(if (focused) 2.dp else 1.dp, borderColor, trackShape),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = LiquidGlassTokens.SwitchThumbInset)
                    .offset(x = thumbOffset)
                    .size(LiquidGlassTokens.SwitchThumbSize)
                    .background(if (checked) glassOnAccent() else glassContent(), CircleShape),
            )
        }
    }
}

@Composable
fun LiquidGlassSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (options.isEmpty()) return
    val trackShape = RoundedCornerShape(LiquidGlassTokens.SmallRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(liquidGlassSurfaceFill(), trackShape)
            .border(1.dp, glassControlBorder(), trackShape)
            .padding(3.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { index, label ->
            var focused by remember(index) { mutableStateOf(false) }
            val selected = selectedIndex == index
            val shape = RoundedCornerShape(18.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = LiquidGlassTokens.TouchTarget)
                    .background(
                        if (selected) glassSelectedFill() else Color.Transparent,
                        shape,
                    )
                    .onFocusChanged { focused = it.isFocused }
                    .then(if (focused) Modifier.border(2.dp, glassContent(), shape) else Modifier)
                    .selectable(
                        selected = selected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = { onSelectedIndexChange(index) },
                    )
                    .padding(horizontal = 8.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (selected) glassSelectedContent() else glassMutedContent(),
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(LiquidGlassTokens.SmallRadius)
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .heightIn(min = LiquidGlassTokens.TouchTarget)
            .background(if (selected) glassSelectedSurface() else Color.Transparent, shape)
            .border(
                if (focused) 2.dp else 1.dp,
                if (focused) {
                    glassContent()
                } else if (selected) {
                    glassSelectedContent().copy(alpha = LiquidGlassTokens.SelectedChipBorderAlpha)
                } else {
                    glassControlBorder()
                },
                shape,
            )
            .onFocusChanged { focused = it.isFocused }
            .toggleable(
                value = selected,
                enabled = enabled,
                role = Role.Checkbox,
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onValueChange = onSelectedChange,
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(15.dp), contentAlignment = Alignment.Center) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = glassSelectedContent(),
                )
            }
        }
        Text(
            text = label,
            color = if (selected) glassSelectedContent() else glassContent(),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
