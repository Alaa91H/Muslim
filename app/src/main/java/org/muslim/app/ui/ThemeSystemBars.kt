package org.muslim.app.ui

import android.graphics.Color
import androidx.activity.SystemBarStyle
import org.muslim.app.core.common.design.MuslimThemePalette

/**
 * Maps a resolved Liquid Glass mode to transparent system bars with the
 * matching light/dark icon treatment.
 */
fun MuslimThemePalette.systemBarStyle(): SystemBarStyle =
    if (isLight) {
        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    } else {
        SystemBarStyle.dark(Color.TRANSPARENT)
    }
