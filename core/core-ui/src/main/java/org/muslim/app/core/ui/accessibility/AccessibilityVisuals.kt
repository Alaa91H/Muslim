package org.muslim.app.core.ui.accessibility

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import org.muslim.app.core.ui.R

/** Visual accessibility settings shared through [LocalAccessibilityVisuals]. */
data class AccessibilityVisuals(
    val readingModeEnabled: Boolean = false,
) {
    /** A locally bundled Arabic sans face with broad glyph coverage and clear forms. */
    val arabicReadingFont: FontFamily?
        get() = if (readingModeEnabled) ArabicReadingFont else null

    /** Extra leading keeps dense Arabic text easier to track line by line. */
    val arabicLineHeightMultiplier: Float
        get() = if (readingModeEnabled) 2.15f else 1.9f
}

val LocalAccessibilityVisuals = staticCompositionLocalOf { AccessibilityVisuals() }

val ArabicReadingFont = FontFamily(Font(R.font.noto_sans_arabic_variable))
