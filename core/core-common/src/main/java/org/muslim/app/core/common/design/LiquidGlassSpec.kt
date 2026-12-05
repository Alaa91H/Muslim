package org.muslim.app.core.common.design

/**
 * Shared Liquid Glass geometry and alpha constants.
 *
 * Colours live only in [resolveThemePalette] so Compose, Glance and Wear all
 * read one source. This object stays dependency-free for those three targets.
 */
object LiquidGlassSpec {
    const val SurfaceAlpha: Float = 0.16f
    const val BorderAlpha: Float = 0.28f
    const val DividerAlpha: Float = 0.20f
    const val SelectedAlpha: Float = 0.34f

    const val LargeRadiusDp: Int = 26
    const val SmallRadiusDp: Int = 22
    const val TouchTargetDp: Int = 44
    const val SwitchWidthDp: Int = 54
    const val SwitchHeightDp: Int = 32
    const val SwitchThumbDp: Int = 26
    const val SwitchInsetDp: Int = 3
    const val SwitchTravelDp: Int = 22
    const val MotionMillis: Int = 250
}
