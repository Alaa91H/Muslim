package org.muslim.app.feature.quran.ui

import androidx.compose.ui.graphics.Color
import org.muslim.app.feature.quran.domain.TajweedRule

/**
 * Explicit tajweed colours rather than theme roles. Theme roles repeat between
 * rules (and sometimes match the page colour), which hid the annotations. The
 * two sets are chosen to keep at least 3:1 contrast on the reader's light and
 * dark surfaces while remaining visually distinct from one another.
 */
internal object TajweedPalette {
    fun color(rule: TajweedRule, darkBackground: Boolean): Color =
        if (darkBackground) dark(rule) else light(rule)

    private fun light(rule: TajweedRule): Color = when (rule) {
        TajweedRule.Ghunnah -> Color(0xFF14612D)
        TajweedRule.Idghaam -> Color(0xFF1A4F8F)
        TajweedRule.Ikhfa -> Color(0xFF8A3B00)
        TajweedRule.Iqlab -> Color(0xFF63309A)
        TajweedRule.Madd -> Color(0xFF9B1B14)
        TajweedRule.Qalqalah -> Color(0xFF00564B)
        TajweedRule.HamzatWasl -> Color(0xFF414A5C)
        TajweedRule.LamShamsiyyah -> Color(0xFF745000)
        TajweedRule.Silent -> Color(0xFF545A6E)
    }

    private fun dark(rule: TajweedRule): Color = when (rule) {
        TajweedRule.Ghunnah -> Color(0xFF7CE38B)
        TajweedRule.Idghaam -> Color(0xFF8FC7FF)
        TajweedRule.Ikhfa -> Color(0xFFFFC078)
        TajweedRule.Iqlab -> Color(0xFFD5A6FF)
        TajweedRule.Madd -> Color(0xFFFF9B95)
        TajweedRule.Qalqalah -> Color(0xFF6FE0D2)
        TajweedRule.HamzatWasl -> Color(0xFFC7CBE8)
        TajweedRule.LamShamsiyyah -> Color(0xFFE6C58A)
        TajweedRule.Silent -> Color(0xFFAEB3C8)
    }
}
