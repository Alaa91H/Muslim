package org.muslim.app.core.common.design

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * The three brightness modes of the one Liquid Glass design language.
 *
 * These are not alternate product themes: every mode uses the same geometry,
 * glass alphas and component hierarchy. Only the background, foreground and
 * the mode-appropriate glass seed change.
 */
enum class MuslimThemeMode(val storageKey: String) {
    Light("light"),
    Dark("dark"),
    Amoled("amoled"),
    ;

    companion object {
        val Default: MuslimThemeMode = Dark

        fun fromStorage(raw: String?): MuslimThemeMode =
            entries.firstOrNull { it.storageKey == raw?.trim()?.lowercase() } ?: Default

        fun fromName(raw: String?): MuslimThemeMode =
            entries.firstOrNull { it.name == raw } ?: Default
    }
}

/** Curated glass tints. Each tint has a light-mode and a dark-mode seed. */
enum class GlassTintOption(val storageKey: String, val vivid: Boolean = false) {
    Neutral("neutral"),
    SeaGlass("sea_glass"),
    Sapphire("sapphire"),
    Amethyst("amethyst"),
    Rose("rose"),
    Amber("amber"),
    Graphite("graphite"),
    Ice("ice"),

    // Saturated spectrum seeds. The glass alpha buckets stay untouched; only
    // the seed identity and its accent mix differ from the calm family.
    Scarlet("scarlet", vivid = true),
    Tangerine("tangerine", vivid = true),
    Saffron("saffron", vivid = true),
    Lemon("lemon", vivid = true),
    Lime("lime", vivid = true),
    Emerald("emerald", vivid = true),
    Jade("jade", vivid = true),
    Teal("teal", vivid = true),
    Cyan("cyan", vivid = true),
    Azure("azure", vivid = true),
    Cobalt("cobalt", vivid = true),
    Indigo("indigo", vivid = true),
    Violet("violet", vivid = true),
    Purple("purple", vivid = true),
    Magenta("magenta", vivid = true),
    Pink("pink", vivid = true),
    ;

    companion object {
        val Default: GlassTintOption = Neutral

        fun fromStorage(raw: String?): GlassTintOption =
            entries.firstOrNull { it.storageKey == raw?.trim()?.lowercase() } ?: Default

        fun fromName(raw: String?): GlassTintOption =
            entries.firstOrNull { it.name == raw } ?: Default
    }
}

/** Curated accent colours with guaranteed contrast on every mode. */
enum class MuslimAccentOption(val storageKey: String) {
    Mint("mint"),
    Turquoise("turquoise"),
    Sky("sky"),
    Indigo("indigo"),
    Violet("violet"),
    Rose("rose"),
    Amber("amber"),
    Coral("coral"),
    ;

    companion object {
        val Default: MuslimAccentOption = Mint

        fun fromStorage(raw: String?): MuslimAccentOption =
            entries.firstOrNull { it.storageKey == raw?.trim()?.lowercase() } ?: Default

        fun fromName(raw: String?): MuslimAccentOption =
            entries.firstOrNull { it.name == raw } ?: Default
    }
}

/** The complete user-selectable appearance configuration. */
data class MuslimThemeConfig(
    val mode: MuslimThemeMode = MuslimThemeMode.Default,
    val glassTint: GlassTintOption = GlassTintOption.Default,
    val accent: MuslimAccentOption = MuslimAccentOption.Default,
) {
    companion object {
        val Default = MuslimThemeConfig()
    }
}

/**
 * Resolved, dependency-free colour roles for one appearance configuration.
 *
 * All ARGB values are plain 32-bit integers so the same palette can be consumed
 * by Compose, Glance and Wear without one module owning the others.
 */
data class MuslimThemePalette(
    val mode: MuslimThemeMode,
    val glassTint: GlassTintOption,
    val accent: MuslimAccentOption,
    val highContrast: Boolean,
    val backgroundArgb: Int,
    val ambientPrimaryArgb: Int,
    val ambientSecondaryArgb: Int,
    val onBackgroundArgb: Int,
    val mutedContentArgb: Int,
    val surfaceFillArgb: Int,
    val surfaceBorderArgb: Int,
    val dividerArgb: Int,
    val controlBorderArgb: Int,
    val selectedFillArgb: Int,
    val selectedContentArgb: Int,
    val selectedFallbackContentArgb: Int,
    val popupFillArgb: Int,
    val settingsFieldArgb: Int,
    val fallbackSurfaceArgb: Int,
    val surfaceHighlightArgb: Int,
    val accentArgb: Int,
    val onAccentArgb: Int,
    val errorArgb: Int,
    val onErrorArgb: Int,
    val errorContainerArgb: Int,
    val onErrorContainerArgb: Int,
    val scrimArgb: Int,
) {
    val isLight: Boolean get() = mode == MuslimThemeMode.Light
    val isOled: Boolean get() = mode == MuslimThemeMode.Amoled
}

private val White = 0xFFFFFFFF.toInt()
private val Black = 0xFF000000.toInt()
private val DarkInk = 0xFF17142A.toInt()
private val DarkBackground = 0xFF14122F.toInt()
private val LightBackground = 0xFFF7F4FB.toInt()
private val AmoledBackground = Black
private val OnAccentInk = 0xFF1A1640.toInt()

private val NeutralDarkSeed = White
private val NeutralLightSeed = 0xFF1A1730.toInt()

private val lightGlassSeeds = mapOf(
    GlassTintOption.Neutral to NeutralLightSeed,
    GlassTintOption.SeaGlass to 0xFF0E3A2E.toInt(),
    GlassTintOption.Sapphire to 0xFF142A52.toInt(),
    GlassTintOption.Amethyst to 0xFF33204A.toInt(),
    GlassTintOption.Rose to 0xFF4A1F30.toInt(),
    GlassTintOption.Amber to 0xFF4A3510.toInt(),
    GlassTintOption.Graphite to 0xFF24262E.toInt(),
    GlassTintOption.Ice to 0xFF103A46.toInt(),
    GlassTintOption.Scarlet to 0xFF7A0018.toInt(),
    GlassTintOption.Tangerine to 0xFF7A3600.toInt(),
    GlassTintOption.Saffron to 0xFF705000.toInt(),
    GlassTintOption.Lemon to 0xFF5F5A00.toInt(),
    GlassTintOption.Lime to 0xFF3F6400.toInt(),
    GlassTintOption.Emerald to 0xFF006B3C.toInt(),
    GlassTintOption.Jade to 0xFF006657.toInt(),
    GlassTintOption.Teal to 0xFF00636E.toInt(),
    GlassTintOption.Cyan to 0xFF005F7A.toInt(),
    GlassTintOption.Azure to 0xFF0F4F8A.toInt(),
    GlassTintOption.Cobalt to 0xFF183D9E.toInt(),
    GlassTintOption.Indigo to 0xFF392A9E.toInt(),
    GlassTintOption.Violet to 0xFF5E1D9E.toInt(),
    GlassTintOption.Purple to 0xFF741A8A.toInt(),
    GlassTintOption.Magenta to 0xFF8A1268.toInt(),
    GlassTintOption.Pink to 0xFF8A1A48.toInt(),
)

private val darkGlassSeeds = mapOf(
    GlassTintOption.Neutral to NeutralDarkSeed,
    GlassTintOption.SeaGlass to 0xFFB8FFE8.toInt(),
    GlassTintOption.Sapphire to 0xFFB8D4FF.toInt(),
    GlassTintOption.Amethyst to 0xFFE0C8FF.toInt(),
    GlassTintOption.Rose to 0xFFFFC8DC.toInt(),
    GlassTintOption.Amber to 0xFFFFE0A8.toInt(),
    GlassTintOption.Graphite to 0xFFD0D6E8.toInt(),
    GlassTintOption.Ice to 0xFFD8F4FF.toInt(),
    GlassTintOption.Scarlet to 0xFFFF6B7A.toInt(),
    GlassTintOption.Tangerine to 0xFFFFA15C.toInt(),
    GlassTintOption.Saffron to 0xFFFFD166.toInt(),
    GlassTintOption.Lemon to 0xFFF2F06A.toInt(),
    GlassTintOption.Lime to 0xFFC6F26B.toInt(),
    GlassTintOption.Emerald to 0xFF4DE3A2.toInt(),
    GlassTintOption.Jade to 0xFF4DE0C0.toInt(),
    GlassTintOption.Teal to 0xFF45D6E8.toInt(),
    GlassTintOption.Cyan to 0xFF5CD8FF.toInt(),
    GlassTintOption.Azure to 0xFF7CC4FF.toInt(),
    GlassTintOption.Cobalt to 0xFF7E9CFF.toInt(),
    GlassTintOption.Indigo to 0xFFA596FF.toInt(),
    GlassTintOption.Violet to 0xFFC79BFF.toInt(),
    GlassTintOption.Purple to 0xFFE29BFF.toInt(),
    GlassTintOption.Magenta to 0xFFFF7AD9.toInt(),
    GlassTintOption.Pink to 0xFFFF9AC2.toInt(),
)

private fun glassSeed(tint: GlassTintOption, mode: MuslimThemeMode): Int =
    (if (mode == MuslimThemeMode.Light) lightGlassSeeds else darkGlassSeeds).getValue(tint)

/** Raw curated seed for previews; surfaces still use the resolved glass roles. */
fun glassTintSeedArgb(tint: GlassTintOption, mode: MuslimThemeMode): Int = glassSeed(tint, mode)

private val lightAccents = mapOf(
    MuslimAccentOption.Mint to 0xFF056243.toInt(),
    MuslimAccentOption.Turquoise to 0xFF05635A.toInt(),
    MuslimAccentOption.Sky to 0xFF0F5C9B.toInt(),
    MuslimAccentOption.Indigo to 0xFF3547B5.toInt(),
    MuslimAccentOption.Violet to 0xFF6C2EAC.toInt(),
    MuslimAccentOption.Rose to 0xFFA02250.toInt(),
    MuslimAccentOption.Amber to 0xFF774E00.toInt(),
    MuslimAccentOption.Coral to 0xFF9E3320.toInt(),
)

private val darkAccents = mapOf(
    MuslimAccentOption.Mint to 0xFF28CD96.toInt(),
    MuslimAccentOption.Turquoise to 0xFF2BD9C4.toInt(),
    MuslimAccentOption.Sky to 0xFF62B8FF.toInt(),
    MuslimAccentOption.Indigo to 0xFF9CAEFF.toInt(),
    MuslimAccentOption.Violet to 0xFFCFA2FF.toInt(),
    MuslimAccentOption.Rose to 0xFFFF8FB1.toInt(),
    MuslimAccentOption.Amber to 0xFFFFC857.toInt(),
    MuslimAccentOption.Coral to 0xFFFF9884.toInt(),
)

private fun accentArgb(accent: MuslimAccentOption, mode: MuslimThemeMode): Int =
    (if (mode == MuslimThemeMode.Light) lightAccents else darkAccents).getValue(accent)

private fun bestOnAccent(accent: Int): Int {
    val inkContrast = themeContrastRatio(OnAccentInk, accent)
    val whiteContrast = themeContrastRatio(White, accent)
    return if (inkContrast >= whiteContrast) OnAccentInk else White
}

/**
 * Selected glass can be lighter than the page even in a dark mode because it
 * is a 34% seed over a 16% surface. Pure black is sometimes the only WCAG-safe
 * ink there, so selection content considers it explicitly instead of forcing
 * the brand ink that is used on accent buttons.
 */
private fun bestOnSelected(fill: Int): Int =
    listOf(Black, OnAccentInk, White).maxBy { themeContrastRatio(it, fill) }

/**
 * Opaque interactive boundary that clears the 3:1 control requirement against
 * the page and against every glass/fallback surface a control can sit on.
 * Blending from the decorative 28% edge towards the tint's seed only as far as
 * needed keeps the light glass look while making the boundary measurable.
 */
private fun controlBorder(background: Int, seed: Int, surfaces: List<Int>): Int {
    var fraction = LiquidGlassSpec.BorderAlpha
    var border = opaqueBlend(background, seed, fraction)
    while (fraction < 1f && !clearsControlContrast(border, background, surfaces)) {
        fraction = (fraction + 0.04f).coerceAtMost(1f)
        border = opaqueBlend(background, seed, fraction)
    }
    return border
}

private fun clearsControlContrast(border: Int, background: Int, surfaces: List<Int>): Boolean =
    themeContrastRatio(border, background) >= 3.0 &&
        surfaces.all { themeContrastRatio(border, it) >= 3.0 }

private fun opaqueBlend(base: Int, overlay: Int, overlayFraction: Float): Int {
    val fraction = overlayFraction.coerceIn(0f, 1f)
    val baseR = (base ushr 16) and 0xFF
    val baseG = (base ushr 8) and 0xFF
    val baseB = base and 0xFF
    val overR = (overlay ushr 16) and 0xFF
    val overG = (overlay ushr 8) and 0xFF
    val overB = overlay and 0xFF
    val r = (baseR + (overR - baseR) * fraction).toInt().coerceIn(0, 255)
    val g = (baseG + (overG - baseG) * fraction).toInt().coerceIn(0, 255)
    val b = (baseB + (overB - baseB) * fraction).toInt().coerceIn(0, 255)
    return argb(0xFF, r, g, b)
}

private fun argb(alpha: Int, red: Int, green: Int, blue: Int): Int =
    (alpha shl 24) or (red shl 16) or (green shl 8) or blue

private fun withAlpha(color: Int, alpha: Int): Int =
    (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)

/** Composites [foreground] over an opaque [background], returning an opaque ARGB colour. */
fun compositeArgb(foreground: Int, background: Int): Int {
    val a = ((foreground ushr 24) and 0xFF) / 255.0
    if (a >= 1.0) return foreground
    val fgR = (foreground ushr 16) and 0xFF
    val fgG = (foreground ushr 8) and 0xFF
    val fgB = foreground and 0xFF
    val bgR = (background ushr 16) and 0xFF
    val bgG = (background ushr 8) and 0xFF
    val bgB = background and 0xFF
    val r = (fgR * a + bgR * (1.0 - a)).toInt().coerceIn(0, 255)
    val g = (fgG * a + bgG * (1.0 - a)).toInt().coerceIn(0, 255)
    val b = (fgB * a + bgB * (1.0 - a)).toInt().coerceIn(0, 255)
    return argb(0xFF, r, g, b)
}

/** WCAG relative luminance for an opaque ARGB colour. */
fun themeRelativeLuminance(color: Int): Double {
    fun channel(raw: Int): Double {
        val value = raw / 255.0
        return if (value <= 0.03928) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * channel((color ushr 16) and 0xFF) +
        0.7152 * channel((color ushr 8) and 0xFF) +
        0.0722 * channel(color and 0xFF)
}

/** WCAG contrast ratio between two opaque ARGB colours. */
fun themeContrastRatio(first: Int, second: Int): Double {
    val a = themeRelativeLuminance(first)
    val b = themeRelativeLuminance(second)
    return (max(a, b) + 0.05) / (min(a, b) + 0.05)
}

private data class SurfaceRoles(
    val fallback: Int,
    val popup: Int,
    val settingsField: Int,
)

private fun fallbackBase(mode: MuslimThemeMode): Int = when (mode) {
    MuslimThemeMode.Dark -> 0xFF28245A.toInt()
    MuslimThemeMode.Light -> 0xFFFFFDFF.toInt()
    MuslimThemeMode.Amoled -> 0xFF0C0C12.toInt()
}

private fun fallbackSurface(mode: MuslimThemeMode, seed: Int, neutral: Boolean): Int {
    val overlay = if (neutral) 0.035f else if (mode == MuslimThemeMode.Light) 0.06f else 0.14f
    val alpha = if (mode == MuslimThemeMode.Light) 0xF2 else if (neutral) 0xFF else 0xD9
    return withAlpha(opaqueBlend(fallbackBase(mode), seed, overlay), alpha)
}

private fun popupSurface(mode: MuslimThemeMode, seed: Int, neutral: Boolean): Int = when (mode) {
    MuslimThemeMode.Dark -> withAlpha(
        opaqueBlend(0xFF28245A.toInt(), seed, if (neutral) 0.045f else 0.14f),
        0xF2,
    )
    MuslimThemeMode.Light -> withAlpha(
        opaqueBlend(0xFFFFFDFF.toInt(), seed, if (neutral) 0.04f else 0.06f),
        0xF7,
    )
    MuslimThemeMode.Amoled -> withAlpha(
        opaqueBlend(0xFF101018.toInt(), seed, if (neutral) 0.04f else 0.10f),
        0xF5,
    )
}

private fun settingsSurface(mode: MuslimThemeMode, seed: Int, neutral: Boolean): Int = when (mode) {
    MuslimThemeMode.Dark -> opaqueBlend(0xFF15122F.toInt(), seed, if (neutral) 0.035f else 0.06f)
    MuslimThemeMode.Light -> opaqueBlend(0xFFEFEBF5.toInt(), seed, if (neutral) 0.03f else 0.05f)
    MuslimThemeMode.Amoled -> opaqueBlend(0xFF08080C.toInt(), seed, if (neutral) 0.03f else 0.05f)
}

private fun surfaceRoles(mode: MuslimThemeMode, seed: Int, neutral: Boolean): SurfaceRoles =
    SurfaceRoles(
        fallback = fallbackSurface(mode, seed, neutral),
        popup = popupSurface(mode, seed, neutral),
        settingsField = settingsSurface(mode, seed, neutral),
    )

private fun highContrastSurface(mode: MuslimThemeMode, seed: Int): Int = opaqueBlend(
    when (mode) {
        MuslimThemeMode.Light -> 0xFFF2EEF7.toInt()
        MuslimThemeMode.Dark -> 0xFF1A1738.toInt()
        MuslimThemeMode.Amoled -> 0xFF050508.toInt()
    },
    seed,
    0.08f,
)

private fun errorArgb(mode: MuslimThemeMode): Int =
    if (mode == MuslimThemeMode.Light) 0xFFB3261E.toInt() else 0xFFFFB4AB.toInt()

private fun onErrorArgb(mode: MuslimThemeMode): Int =
    if (mode == MuslimThemeMode.Light) White else 0xFF3A0906.toInt()

private fun scrimArgb(mode: MuslimThemeMode): Int = when (mode) {
    MuslimThemeMode.Dark -> 0x8C000000.toInt()
    MuslimThemeMode.Light -> 0x4D000000.toInt()
    MuslimThemeMode.Amoled -> 0xB3000000.toInt()
}

private data class AmbientRoles(val primary: Int, val secondary: Int)

private fun ambientRoles(
    mode: MuslimThemeMode,
    background: Int,
    accent: Int,
    litSeed: Int,
): AmbientRoles = AmbientRoles(
    primary = opaqueBlend(
        background,
        accent,
        when (mode) {
            MuslimThemeMode.Light -> 0.22f
            MuslimThemeMode.Dark -> 0.34f
            MuslimThemeMode.Amoled -> 0.20f
        },
    ),
    secondary = opaqueBlend(
        background,
        litSeed,
        when (mode) {
            MuslimThemeMode.Light -> 0.14f
            MuslimThemeMode.Dark -> 0.22f
            MuslimThemeMode.Amoled -> 0.11f
        },
    ),
)

private fun interactiveBorderArgb(
    background: Int,
    seed: Int,
    surfaceFill: Int,
    roles: SurfaceRoles,
): Int = controlBorder(
    background = background,
    seed = seed,
    surfaces = listOf(
        compositeArgb(surfaceFill, background),
        compositeArgb(roles.fallback, background),
        compositeArgb(roles.settingsField, background),
        compositeArgb(roles.popup, background),
    ),
)

private fun selectedContentArgb(selected: Int, surface: Int): Int =
    bestOnSelected(compositeArgb(selected, surface))

/**
 * Resolves every colour role for [config]. [highContrast] keeps the selected
 * mode/tint/accent but replaces translucent surfaces with opaque fallbacks and
 * strengthens borders and content.
 */
fun resolveThemePalette(
    config: MuslimThemeConfig = MuslimThemeConfig.Default,
    highContrast: Boolean = false,
): MuslimThemePalette {
    val mode = config.mode
    val seed = glassSeed(config.glassTint, mode)
    val background = when (mode) {
        MuslimThemeMode.Dark -> DarkBackground
        MuslimThemeMode.Light -> LightBackground
        MuslimThemeMode.Amoled -> AmoledBackground
    }
    val onBackground = if (mode == MuslimThemeMode.Light) DarkInk else White
    val accent = accentArgb(config.accent, mode)
    // The glass seed is warmed towards the selected accent so tints keep their
    // identity; vivid seeds use a lighter mix. Alpha buckets stay 16/28/34%.
    val seedAccentMix = when {
        config.glassTint.vivid && mode == MuslimThemeMode.Light -> 0.06f
        config.glassTint.vivid -> 0.10f
        mode == MuslimThemeMode.Light -> 0.16f
        else -> 0.24f
    }
    val litSeed = opaqueBlend(seed, accent, seedAccentMix)
    val surfaceFill = withAlpha(litSeed, (LiquidGlassSpec.SurfaceAlpha * 255f).roundToInt())
    val surfaceBorder = withAlpha(
        opaqueBlend(litSeed, accent, if (config.glassTint.vivid) 0.12f else 0.30f),
        (LiquidGlassSpec.BorderAlpha * 255f).roundToInt(),
    )
    val divider = withAlpha(seed, (LiquidGlassSpec.DividerAlpha * 255f).roundToInt())
    val selected = withAlpha(
        opaqueBlend(litSeed, accent, if (config.glassTint.vivid) 0.12f else 0.24f),
        (LiquidGlassSpec.SelectedAlpha * 255f).roundToInt(),
    )
    val surfaceRoles = surfaceRoles(mode, litSeed, config.glassTint == GlassTintOption.Neutral)
    val ambient = ambientRoles(mode, background, accent, litSeed)
    val surfaceHighlight = withAlpha(
        White,
        if (mode == MuslimThemeMode.Light) 0x5C else 0x22,
    )
    val interactiveBorder = interactiveBorderArgb(background, seed, surfaceFill, surfaceRoles)
    val onAccent = bestOnAccent(accent)
    val mutedContent = opaqueBlend(onBackground, background, 0.18f)
    val selectedContent = selectedContentArgb(selected, compositeArgb(surfaceFill, background))
    val selectedFallbackContent = selectedContentArgb(
        selected,
        compositeArgb(surfaceRoles.fallback, background),
    )
    val error = errorArgb(mode)
    val onError = onErrorArgb(mode)
    val errorContainer = opaqueBlend(background, error, 0.18f)
    val scrim = scrimArgb(mode)
    val standard = MuslimThemePalette(
        mode = mode,
        glassTint = config.glassTint,
        accent = config.accent,
        highContrast = false,
        backgroundArgb = background,
        ambientPrimaryArgb = ambient.primary,
        ambientSecondaryArgb = ambient.secondary,
        onBackgroundArgb = onBackground,
        mutedContentArgb = mutedContent,
        surfaceFillArgb = surfaceFill,
        surfaceBorderArgb = surfaceBorder,
        dividerArgb = divider,
        controlBorderArgb = interactiveBorder,
        selectedFillArgb = selected,
        selectedContentArgb = selectedContent,
        selectedFallbackContentArgb = selectedFallbackContent,
        popupFillArgb = surfaceRoles.popup,
        settingsFieldArgb = surfaceRoles.settingsField,
        fallbackSurfaceArgb = surfaceRoles.fallback,
        surfaceHighlightArgb = surfaceHighlight,
        accentArgb = accent,
        onAccentArgb = onAccent,
        errorArgb = error,
        onErrorArgb = onError,
        errorContainerArgb = errorContainer,
        onErrorContainerArgb = onBackground,
        scrimArgb = scrim,
    )
    return if (highContrast) standard.highContrastVariant(background, onBackground, seed) else standard
}

private fun MuslimThemePalette.highContrastVariant(
    background: Int,
    onBackground: Int,
    seed: Int,
): MuslimThemePalette {
    val fallback = highContrastSurface(mode, seed)
    val decorativeBorder = withAlpha(onBackground, 0xCC)
    val selected = opaqueBlend(background, seed, 0.20f)
    val selectedContent = bestOnSelected(selected)
    return copy(
        highContrast = true,
        mutedContentArgb = onBackground,
        surfaceFillArgb = fallback,
        surfaceBorderArgb = decorativeBorder,
        dividerArgb = withAlpha(onBackground, 0x66),
        controlBorderArgb = onBackground,
        selectedFillArgb = selected,
        selectedContentArgb = selectedContent,
        selectedFallbackContentArgb = selectedContent,
        popupFillArgb = fallback,
        settingsFieldArgb = fallback,
        fallbackSurfaceArgb = fallback,
        ambientPrimaryArgb = background,
        ambientSecondaryArgb = background,
        surfaceHighlightArgb = background,
    )
}
