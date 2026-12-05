package org.muslim.app.core.datastore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.muslim.app.core.common.design.GlassTintOption
import org.muslim.app.core.common.design.MuslimAccentOption
import org.muslim.app.core.common.design.MuslimThemeConfig
import org.muslim.app.core.common.design.MuslimThemeMode

class AppPreferencesThemeTest {

    @Test
    fun `appearance defaults are dark neutral and mint`() {
        val preferences = AppPreferences()

        assertEquals(MuslimThemeMode.Dark, preferences.themeMode)
        assertEquals(GlassTintOption.Neutral, preferences.glassTint)
        assertEquals(MuslimAccentOption.Mint, preferences.accentColor)
        assertEquals(MuslimThemeConfig.Default, preferences.themeConfig)
        assertFalse(preferences.accessibilityHighContrast)
    }

    @Test
    fun `appearance fields compose into one theme config`() {
        val preferences = AppPreferences(
            themeMode = MuslimThemeMode.Light,
            glassTint = GlassTintOption.Sapphire,
            accentColor = MuslimAccentOption.Coral,
        )

        assertEquals(
            MuslimThemeConfig(MuslimThemeMode.Light, GlassTintOption.Sapphire, MuslimAccentOption.Coral),
            preferences.themeConfig,
        )
    }

    @Test
    fun `corrupt stored appearance values fall back without failing`() {
        assertEquals(MuslimThemeMode.Dark, MuslimThemeMode.fromStorage("sepia"))
        assertEquals(GlassTintOption.Neutral, GlassTintOption.fromStorage(""))
        assertEquals(MuslimAccentOption.Mint, MuslimAccentOption.fromStorage("dynamic-color"))
    }

    @Test
    fun `launch mirror decodes valid choices and heals each corrupt role separately`() {
        assertEquals(
            MuslimThemeConfig(MuslimThemeMode.Amoled, GlassTintOption.Ice, MuslimAccentOption.Sky),
            AppPreferencesRepository.themeConfigFromValues("amoled", "ice", "sky"),
        )
        assertEquals(
            MuslimThemeConfig(MuslimThemeMode.Dark, GlassTintOption.Amethyst, MuslimAccentOption.Rose),
            AppPreferencesRepository.themeConfigFromValues("sepia", "amethyst", "rose"),
        )
        assertEquals(
            MuslimThemeConfig.Default,
            AppPreferencesRepository.themeConfigFromValues(null, null, null),
        )
    }

    @Test
    fun `old preferences keep their defaults and are not rewritten`() {
        val old = AppPreferences(languageCode = "ar", startTab = AppPreferences.START_TAB_HOME)

        assertEquals(MuslimThemeConfig.Default, old.themeConfig)
        assertEquals("ar", old.languageCode)
        assertEquals(AppPreferences.START_TAB_HOME, old.startTab)
    }

    @Test
    fun `copy keeps appearance when an unrelated preference changes`() {
        val themed = AppPreferences(
            themeMode = MuslimThemeMode.Amoled,
            glassTint = GlassTintOption.Ice,
            accentColor = MuslimAccentOption.Sky,
        )

        val updated = themed.copy(reduceAnimations = true)

        assertEquals(themed.themeConfig, updated.themeConfig)
    }
}
