package org.muslim.app.feature.prayertimes.ui.home

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.muslim.app.core.common.prayer.Prayer

/** Renders the real Canvas family and proves every prayer has its own silhouette. */
@RunWith(AndroidJUnit4::class)
class PrayerGlyphVisualTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun everyPrayerRendersANonEmptyDistinctGlyphAtRowAndHeroSizes() {
        composeRule.setContent {
            Column {
                Row {
                    Prayer.entries.take(3).forEach { prayer ->
                        PrayerGlyph(
                            prayer = prayer,
                            tint = Color.White,
                            modifier = Modifier
                                .size(PrayerGlyphSizes.Hero)
                                .testTag("hero-${prayer.name}"),
                        )
                    }
                }
                Row {
                    Prayer.entries.drop(3).forEach { prayer ->
                        PrayerGlyph(
                            prayer = prayer,
                            tint = Color.White,
                            modifier = Modifier
                                .size(PrayerGlyphSizes.Row)
                                .testTag("row-${prayer.name}"),
                        )
                    }
                }
                Row {
                    Prayer.entries.forEach { prayer ->
                        PrayerGlyph(
                            prayer = prayer,
                            tint = Color.White,
                            modifier = Modifier
                                .size(PrayerGlyphSizes.Hero)
                                .testTag("hero-${prayer.name}"),
                        )
                    }
                }
            }
        }

        val rowHashes = Prayer.entries.map { prayer ->
            val bitmap = capture("row-${prayer.name}")
            assertTrue("row ${prayer.name} must draw pixels", bitmap.hasInk())
            bitmap.pixelHash()
        }
        val heroHashes = Prayer.entries.map { prayer ->
            val bitmap = capture("hero-${prayer.name}")
            assertTrue("hero ${prayer.name} must draw pixels", bitmap.hasInk())
            bitmap.pixelHash()
        }

        assertEquals("row glyphs must be distinct", Prayer.entries.size, rowHashes.toSet().size)
        assertEquals("hero glyphs must be distinct", Prayer.entries.size, heroHashes.toSet().size)
    }

    private fun capture(tag: String): Bitmap =
        composeRule.onNodeWithTag(tag).captureToImage().asAndroidBitmap()

    private fun Bitmap.hasInk(): Boolean {
        val pixels = IntArray(width * height)
        getPixels(pixels, 0, width, 0, 0, width, height)
        return pixels.any { (it ushr 24) != 0 }
    }

    private fun Bitmap.pixelHash(): Int {
        val pixels = IntArray(width * height)
        getPixels(pixels, 0, width, 0, 0, width, height)
        return pixels.contentHashCode()
    }
}