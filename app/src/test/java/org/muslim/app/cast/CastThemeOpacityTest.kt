package org.muslim.app.cast

import android.content.Context
import android.view.ContextThemeWrapper
import android.view.View
import android.graphics.Color
import android.util.TypedValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.muslim.app.core.common.design.themeContrastRatio
import org.junit.runner.RunWith
import org.w3c.dom.Element
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class CastThemeOpacityTest {
    @Test
    fun `MediaRouter button context resolves opaque colors at runtime`() {
        val appContext = RuntimeEnvironment.getApplication()
        val activityContext = ContextThemeWrapper(appContext, org.muslim.app.R.style.Theme_Muslim)
        val castContext = ContextThemeWrapper(
            activityContext,
            org.muslim.app.feature.quran.R.style.ThemeOverlay_Muslim_CastButton,
        )

        val primary = resolveColor(castContext, androidx.appcompat.R.attr.colorPrimary)
        val background = resolveColor(castContext, android.R.attr.colorBackground)
        assertEquals(Color.parseColor("#FF28CD96"), primary)
        assertEquals(Color.parseColor("#FF14122F"), background)
        val routeButton = androidx.mediarouter.app.MediaRouteButton(castContext) as View
        com.google.android.gms.cast.framework.CastButtonFactory.setUpMediaRouteButton(
            castContext,
            routeButton as androidx.mediarouter.app.MediaRouteButton,
        )
        assertNotNull(routeButton)
        assertEquals(
            "Cast must remain discoverable from the Quran reader even before a route is found",
            View.VISIBLE,
            routeButton.visibility,
        )
    }

    @Test
    fun `activity theme supplies opaque MediaRouter primary and background colors`() {
        val values = parseStyle("app/src/main/res/values/themes.xml", "Theme.Muslim")

        assertEquals("#FF28CD96", values["colorPrimary"])
        assertEquals("#FF14122F", values["android:colorBackground"])
    }

    @Test
    fun `runtime light window style stays opaque and matches the light palette`() {
        val values = parseStyle("app/src/main/res/values/themes.xml", "Theme.Muslim.Light")

        assertEquals("#FF056243", values["colorPrimary"])
        assertEquals("#FFF7F4FB", values["android:colorBackground"])
        assertEquals("true", values["android:windowLightStatusBar"])
    }

    @Test
    fun `light Cast overlay resolves an opaque dark-mint primary on the light page`() {
        val values = parseStyle(
            "feature/feature-quran/src/main/res/values/themes.xml",
            "ThemeOverlay.Muslim.CastButton.Light",
        )

        assertEquals("#FF056243", values["colorPrimary"])
        assertEquals("#FFF7F4FB", values["android:colorBackground"])
        val primary = Color.parseColor(values.getValue("colorPrimary"))
        val background = Color.parseColor(values.getValue("android:colorBackground"))
        assertTrue(
            "Cast icon must clear 4.5:1 on the light reader page",
            themeContrastRatio(primary, background) >= 4.5,
        )
    }

    @Test
    fun `Cast button wrapper keeps its own MediaRouter colors opaque`() {
        val values = parseStyle(
            "feature/feature-quran/src/main/res/values/themes.xml",
            "ThemeOverlay.Muslim.CastButton",
        )

        assertEquals("#FF28CD96", values["colorPrimary"])
        assertEquals("#FF14122F", values["android:colorBackground"])
    }

    private fun parseStyle(path: String, styleName: String): Map<String, String> {
        val candidates = listOf(File(path), File("../$path"))
        val resourceFile = candidates.firstOrNull(File::isFile)
            ?: error("Could not find $path from ${File(".").absolutePath}")
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(resourceFile)
        val styles = document.getElementsByTagName("style")
        val style = (0 until styles.length)
            .map { styles.item(it) as Element }
            .first { it.getAttribute("name") == styleName }
        val items = style.getElementsByTagName("item")
        return (0 until items.length).associate { index ->
            val item = items.item(index) as Element
            item.getAttribute("name") to item.textContent.trim()
        }
    }

    private fun resolveColor(context: Context, attribute: Int): Int {
        val value = TypedValue()
        check(context.theme.resolveAttribute(attribute, value, true)) {
            "Theme attribute $attribute was not resolved"
        }
        return if (value.resourceId != 0) {
            context.getColor(value.resourceId)
        } else {
            value.data
        }
    }
}
