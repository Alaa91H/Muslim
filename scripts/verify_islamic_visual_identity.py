#!/usr/bin/env python3
"""Static guard for the one Liquid Glass identity with three brightness modes.

This is not a screenshot or accessibility test. It verifies source-level
contracts that can be checked without an emulator or device.
"""
from __future__ import annotations

import os
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
SPEC = ROOT / "core/core-common/src/main/java/org/muslim/app/core/common/design/LiquidGlassSpec.kt"
THEME_MODEL = ROOT / "core/core-common/src/main/java/org/muslim/app/core/common/design/MuslimTheme.kt"
GLASS = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/LiquidGlass.kt"
AMBIENT = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/MuslimAmbientBackground.kt"
SCREEN_V2 = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/MuslimScreenV2.kt"
COMPONENTS = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/IslamicComponents.kt"
THEME = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/Theme.kt"
LAYOUT = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/IslamicAppLayout.kt"
READER = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranReaderScreen.kt"
PRAYER_WIDGET = ROOT / "feature/feature-prayer-times/src/main/java/org/muslim/app/feature/prayertimes/widget/PrayerTimesWidget.kt"
TASBIH_WIDGET = ROOT / "feature/feature-tasbih/src/main/java/org/muslim/app/feature/tasbih/widget/MisbahaWidget.kt"
WEAR_CONTRACT = ROOT / "core/core-common/src/main/java/org/muslim/app/core/common/wear/WearSyncContract.kt"
WEAR_ACTIVITY = ROOT / "wear/src/main/java/org/muslim/app/wear/WearMainActivity.kt"
THEME_XML = ROOT / "app/src/main/res/values/themes.xml"
NIGHT_THEME_XML = ROOT / "app/src/main/res/values-night/themes.xml"
QURAN_THEME_XML = ROOT / "feature/feature-quran/src/main/res/values/themes.xml"
APPEARANCE = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/AppearanceScreen.kt"
SETTINGS = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/SettingsScreen.kt"
MUSLIM_APP = ROOT / "app/src/main/java/org/muslim/app/ui/MuslimApp.kt"
AR_STRINGS = ROOT / "feature/feature-settings/src/main/res/values/strings.xml"
EN_STRINGS = ROOT / "feature/feature-settings/src/main/res/values-en/strings.xml"
CAST_THEME_TEST = ROOT / "app/src/test/java/org/muslim/app/cast/CastThemeOpacityTest.kt"
HADITH = ROOT / "feature/feature-hadith/src/main/java/org/muslim/app/feature/hadith/ui/HadithScreen.kt"
PRAYER_COLORS = ROOT / "feature/feature-prayer-times/src/main/res/values/colors.xml"

FORBIDDEN_IDENTIFIERS = (
    "IslamicDecoration",
    "IslamicReading",
    "IslamicOrnaments",
    "IslamicGirihLine",
    "GirihFrameLayout",
    "WidgetOrnamentSpec",
    "widgetOrnamentSpec",
    "AppColorPalette",
    "IslamicPalette",
    "MuslimLightColors",
    "MuslimSepiaColors",
    "MuslimDarkColors",
    "AppThemeMode",
    "CardCornerStyle",
    "AppOrnamentStyle",
    "OrnamentIntensity",
    "ReaderTheme",
    "LiquidGlassAuroraBackground",
    "auroraBackgroundEnabled",
)
FORBIDDEN_FILES = (
    "core/core-common/src/main/java/org/muslim/app/core/common/appearance/AppAppearance.kt",
    "core/core-design-system/src/main/java/org/muslim/app/core/designsystem/Color.kt",
    "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/IslamicDecorationTheme.kt",
    "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/IslamicOrnaments.kt",
    "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/IslamicGirihLine.kt",
    "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/GirihFrameLayout.kt",
    "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/WidgetOrnamentSpec.kt",
    "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/IslamicDesignShowcase.kt",
    "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/AppearanceSettingsContent.kt",
    "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/domain/ReaderTheme.kt",
)
SOURCE_ROOTS = ("app/src", "core", "feature", "wear/src")
SKIP_PARTS = {"build", ".gradle", ".git", ".toolchain", "test", "androidTest"}


def fail(message: str) -> None:
    print(f"FAIL: {message}")
    raise SystemExit(1)


def require(condition: bool, message: str) -> None:
    if not condition:
        fail(message)


def read(path: pathlib.Path) -> str:
    return path.read_text(encoding="utf-8")


def source_files():
    for root_name in SOURCE_ROOTS:
        root = ROOT / root_name
        if not root.exists():
            continue
        for directory, dirnames, filenames in os.walk(root):
            dirnames[:] = [name for name in dirnames if name not in SKIP_PARTS]
            for filename in filenames:
                path = pathlib.Path(directory) / filename
                if path.suffix in {".kt", ".xml", ".kts"}:
                    yield path


DIRECT_COLOR_ALLOWLIST = {
    # HSV is a colour picker: pure white/black are the gradient and handle.
    "feature/feature-adhkar/src/main/java/org/muslim/app/feature/adhkar/ui/HsvColorPicker.kt",
    # The user-defined overlay preview deliberately shows its own colour.
    "feature/feature-adhkar/src/main/java/org/muslim/app/feature/adhkar/ui/AdhkarSettingsScreen.kt",
}


def main() -> None:
    spec = read(SPEC)
    theme_model = read(THEME_MODEL)
    glass = read(GLASS)
    ambient = read(AMBIENT)
    screen_v2 = read(SCREEN_V2)
    components = read(COMPONENTS)
    theme = read(THEME)
    layout = read(LAYOUT)
    reader = read(READER)
    prayer_widget = read(PRAYER_WIDGET)
    tasbih_widget = read(TASBIH_WIDGET)
    wear_contract = read(WEAR_CONTRACT)
    wear_activity = read(WEAR_ACTIVITY)
    theme_xml = read(THEME_XML)
    night_theme_xml = read(NIGHT_THEME_XML)
    quran_theme_xml = read(QURAN_THEME_XML)
    appearance = read(APPEARANCE)
    settings = read(SETTINGS)
    muslim_app = read(MUSLIM_APP)
    arabic_strings = read(AR_STRINGS)
    english_strings = read(EN_STRINGS)

    # Fixed geometry/alphas live in the platform-neutral spec; colours live in
    # the single palette resolver so Compose, Glance and Wear share one source.
    require("private val DarkBackground = 0xFF14122F.toInt()" in theme_model, "dark background must be #14122F")
    require("private val LightBackground = 0xFFF7F4FB.toInt()" in theme_model, "light background must be #F7F4FB")
    require("private val AmoledBackground = Black" in theme_model, "AMOLED background must be true black")
    require("MuslimAccentOption.Mint to 0xFF28CD96.toInt()" in theme_model, "default accent must be #28CD96")
    require("SurfaceAlpha: Float = 0.16f" in spec, "surface must be 16%")
    require("BorderAlpha: Float = 0.28f" in spec, "border must be 28%")
    require("DividerAlpha: Float = 0.20f" in spec, "divider must be 20%")
    require("SelectedAlpha: Float = 0.34f" in spec, "selected controls must be 34%")
    require("LargeRadiusDp: Int = 26" in spec and "SmallRadiusDp: Int = 22" in spec, "radii must be 26/22dp")
    require("TouchTargetDp: Int = 44" in spec, "touch target must be 44dp")
    require("SwitchWidthDp: Int = 54" in spec and "SwitchHeightDp: Int = 32" in spec, "switch must be 54x32dp")
    require("SwitchThumbDp: Int = 26" in spec, "switch thumb must be 26dp")
    require("SwitchInsetDp: Int = 3" in spec and "SwitchTravelDp: Int = 22" in spec, "switch inset/travel must be 3/22dp")
    require("private fun fallbackSurface(" in theme_model and "0xFF28245A" in theme_model, "opaque fallback must stay in the palette resolver")
    require("MotionMillis: Int = 250" in spec, "switch motion must be 250ms")
    for token in ("SurfaceAlpha", "BorderAlpha", "DividerAlpha", "LargeRadiusDp", "SmallRadiusDp", "TouchTargetDp", "SwitchWidthDp", "SwitchHeightDp", "SwitchThumbDp", "SwitchInsetDp", "SwitchTravelDp", "MotionMillis"):
        require(f"LiquidGlassSpec.{token}" in glass, f"Compose tokens must source {token} from LiquidGlassSpec")
    require("LiquidGlassSpec.SelectedAlpha" in theme_model, "the palette must source the 34% selected overlay from LiquidGlassSpec")

    # One theme and one screen entry point.
    require("fun MuslimGlassTheme(" in theme, "MuslimGlassTheme must exist")
    require("fun AppTheme(" not in theme, "AppTheme must be removed")
    require("LocalMuslimThemePalette" in theme, "theme must expose the resolved palette")
    require(
        "LocalMuslimThemePalette" in theme and "resolveThemePalette(config, highContrast)" in theme,
        "high contrast must switch to opaque glass fallbacks through the palette",
    )
    require("fun LiquidGlassScreen(" in glass, "LiquidGlassScreen must exist")
    screen_start = glass.index("fun LiquidGlassScreen(")
    screen_block = glass[screen_start:screen_start + 900]
    require("MaterialTheme(" not in screen_block, "LiquidGlassScreen must not rebuild MaterialTheme")
    require("MuslimAmbientBackground(" in screen_block, "the glass screen must reuse the automatic ambient backdrop")
    require("ambientPrimaryArgb" in theme_model and "ambientSecondaryArgb" in theme_model, "the palette must expose ambient roles")
    require("surfaceHighlightArgb" in theme_model, "the palette must expose a card highlight role")
    require("fun MuslimAmbientBackground(" in ambient, "one automatic ambient backdrop is required")
    require("rememberInfiniteTransition(" in ambient and "28_000" in ambient, "the ambient motion must be a slow 28s loop")
    require("palette.highContrast" in ambient and "reduceMotion" in ambient, "ambient motion must freeze for high contrast and reduce motion")
    require(
        "LocalMuslimAmbientActive" in ambient and "staticCompositionLocalOf" in ambient,
        "nested scaffolds must share one ambient layer through a composition local",
    )
    require(
        "LocalMuslimAmbientActive.current" in ambient and "CompositionLocalProvider(LocalMuslimAmbientActive provides true)" in ambient,
        "only the first ambient mount may paint and animate the backdrop",
    )
    require("MuslimAmbientBackground(" in layout, "the shared scaffold must mount the ambient backdrop once")
    require("fun glassCardSheenBrush(" in glass, "cards must share a restrained glass sheen")
    require("fun MuslimGlassTopBar(" in screen_v2, "the More title must use the shared glass top bar")
    require("glassCardSheenBrush()" in components, "shared cards must layer the glass sheen")
    require("fun LiquidGlassSwitch(" in glass, "one LiquidGlassSwitch must exist")
    require("fun LiquidGlassSegmentedControl(" in glass, "segmented control must exist")
    card_start = components.index("fun IslamicSelectableCard(")
    card_block = components[card_start:card_start + 1800]
    require("glassSelectedSurface()" in card_block, "selectable cards must paint the composited selected surface")
    require("glassSelectedContent()" in card_block, "selectable cards must apply the selected-content ink")
    reciter_start = reader.index("private fun ReciterSelectionRow(")
    reciter_block = reader[reciter_start:reciter_start + 2200]
    require("glassSelectedContent()" in reciter_block, "selected reciter rows must use the selected-content ink")
    require("val primaryContent = if (selected) selectedContent else glassContent()" in reciter_block, "selected reciter labels must switch to the selected-content ink")
    require("quran_reciter_selected" in reciter_block, "the selected reciter must carry a visible text badge")
    for helper in (
        "glassBackground()", "glassSurfaceFill()", "glassPopupFill()", "glassBorder()",
        "glassDividerColor()", "glassSelectedFill()", "glassContent()", "glassMutedContent()",
        "glassAccent()", "glassOnAccent()", "glassScrim()",
    ):
        require(f"fun {helper}" in glass, f"missing semantic helper {helper}")
    require("fun MuslimAppScaffold(" in layout, "shared scaffold must exist")
    require("LocalLiquidGlassMode.current" not in layout, "scaffold must not branch on a retired mode")
    require("ReaderTheme" not in reader, "reader theme switch must be removed")
    require("glassReaderSurface()" in reader, "reader page must use the palette-aware opaque surface")

    # The single platform-neutral appearance model owns all curated choices.
    require("enum class MuslimThemeMode" in theme_model, "MuslimThemeMode must exist")
    require("Light(\"light\")" in theme_model and "Dark(\"dark\")" in theme_model and "Amoled(\"amoled\")" in theme_model, "three brightness modes must exist")
    require("enum class GlassTintOption" in theme_model and "enum class MuslimAccentOption" in theme_model, "curated glass and accent options must exist")
    require(theme_model.count("GlassTintOption.") >= 24, "twenty-four glass tints must be available")
    require(theme_model.count("vivid = true") == 16, "sixteen saturated glass tints must be marked vivid")
    require(theme_model.count("MuslimAccentOption.") >= 8, "eight accents must be available")
    require("fun resolveThemePalette(" in theme_model, "resolveThemePalette must be the single colour resolver")
    require("themeMode" in read(ROOT / "core/core-datastore/src/main/java/org/muslim/app/core/datastore/AppPreferences.kt"), "theme mode must be persisted")
    require("settings/appearance" in muslim_app, "appearance route must be registered")
    require("onOpenAppearance" in settings, "settings must link to appearance")
    require("appearance_title" in appearance and "appearance_title" in arabic_strings and "appearance_title" in english_strings, "appearance strings must exist in Arabic and English")
    require(
        "appearance_glass_calm" in appearance and "appearance_glass_vivid" in appearance
        and "appearance_glass_calm" in arabic_strings and "appearance_glass_vivid" in english_strings,
        "appearance must split calm and vivid glass families in both languages",
    )
    require(
        "GlassTintOption.entries.filterNot(GlassTintOption::vivid)" in appearance
        and "GlassTintOption.entries.filter(GlassTintOption::vivid)" in appearance,
        "the tint grid must render the calm and vivid families separately",
    )
    require(
        "glassTintSeedArgb(tint, mode)" in appearance,
        "each tint card must show the explicit raw seed colour, not an accent-shifted border",
    )

    # The primary navigation is one 26dp glass card on phones and on the rail.
    require(
        "NavigationBar(containerColor" not in muslim_app and "NavigationRail(containerColor" not in muslim_app,
        "the primary navigation must not remain a transparent Material bar/rail",
    )
    require(
        muslim_app.count("RoundedCornerShape(26.dp)") >= 2
        and muslim_app.count("glassSurfaceFill()") >= 2
        and muslim_app.count("glassCardSheenBrush()") >= 2,
        "bottom bar and rail must share the 26dp glass card, fill and sheen",
    )
    require(
        "navigationBarsPadding()" in muslim_app and "selectableGroup()" in muslim_app
        and "role = Role.Tab" in muslim_app and "heightIn(min = metrics.minHeight)" in muslim_app
        and "dense -> 48.dp" in muslim_app and "dense = dense" in muslim_app
        and "maxWidth / tabCount < 88.dp" in muslim_app and "maxLines = if (twoLineLabel) 2 else 1" in muslim_app
        and "statusBarsPadding()" in muslim_app,
        "primary navigation must respect system bars, tab semantics and 48dp touch targets",
    )

    for name, xml in (("app window theme", theme_xml), ("cast theme overlay", quran_theme_xml)):
        require("Theme.AppCompat.NoActionBar" in xml, f"{name} must use the AppCompat base")
        require("#FF14122F" in xml and "#FF28CD96" in xml, f"{name} must keep the default dark palette as fallback")
        require("#FFFFFFFF" not in xml, f"{name} must not keep a white window background")
        require("windowLightNavigationBar" not in xml, f"{name} must not use the API-27 navigation-bar flag")
    require("Theme.Muslim.Light" in theme_xml, "app must provide a platform light window theme")
    require("#FFF7F4FB" in theme_xml, "light platform theme must use the approved light background")
    require("#FF14122F" in night_theme_xml, "night platform fallback must stay dark")
    require("#FF28CD96" in read(CAST_THEME_TEST), "cast theme test must lock the default accent")

    # External surfaces read the same resolved palette instead of top-level constants.
    hadith = read(HADITH)
    for name, source in (("prayer widget", prayer_widget), ("tasbih widget", tasbih_widget), ("Wear", wear_activity)):
        require("ornament" not in source.lower(), f"{name} must not draw ornaments")
        require("resolveThemePalette" in source, f"{name} must resolve the shared palette")
        require("0xFF14122F" not in source, f"{name} must not hard-code the dark background")
        require("0xFF28CD96" not in source, f"{name} must not hard-code the default accent")
        require("LiquidGlassTokens." not in source, f"{name} must not use the retired fixed colour tokens")
    require("appPreferencesRepository" in prayer_widget and "themeConfig" in prayer_widget, "prayer widget must read appearance preferences")
    require("appPreferencesRepository" in tasbih_widget and "themeConfig" in tasbih_widget, "tasbih widget must read appearance preferences")
    require("themeConfig" in wear_activity and "resolveThemePalette" in wear_activity, "Wear must resolve the synced appearance")
    require("WearGlassPanel" in wear_activity, "Wear must render glass panels")
    for key in ("themeMode", "glassTint", "accentColor", "highContrast"):
        require(key in wear_contract, f"Wear snapshot must carry optional {key}")
    require("KEY_THEME_MODE" in wear_contract and "KEY_GLASS_TINT" in wear_contract, "Wear DataMap must carry appearance keys")
    require("HadithLibraryContent" not in hadith, "Hadith no-op migration wrapper must be removed")
    require("HadithCoverPalette" not in hadith, "Hadith local cover palette must be removed")
    require("liquidGlassSurfaceFill()" in hadith, "Hadith surfaces must use the shared glass fill helper")
    require("ornament" not in wear_contract.lower(), "Wear snapshot must not carry ornament fields")
    require("notification_gold" not in read(PRAYER_COLORS), "notifications must use the single accent, not gold")

    for relative in FORBIDDEN_FILES:
        require(not (ROOT / relative).exists(), f"retired file still exists: {relative}")

    for path in source_files():
        relative = path.relative_to(ROOT).as_posix()
        text = path.read_text(encoding="utf-8")
        for identifier in FORBIDDEN_IDENTIFIERS:
            if identifier in text:
                fail(f"{relative} still references {identifier}")
        if "ic_ornament_" in text:
            fail(f"{relative} still references an ornament drawable")
        if path.suffix == ".kt" and relative not in DIRECT_COLOR_ALLOWLIST:
            for direct in ("Color.White", "Color.Black", "LiquidGlassTokens.Background", "LiquidGlassTokens.Accent"):
                if direct in text:
                    fail(f"{relative} uses direct UI colour {direct}; use the semantic glass role")
        if path.suffix == ".kt" and relative not in {
            # The palette resolver is the one place raw ARGB seeds may live.
            "core/core-common/src/main/java/org/muslim/app/core/common/design/MuslimTheme.kt",
            "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/LiquidGlass.kt",
        }:
            for constant in ("0xFF14122F", "0xFF28CD96"):
                if constant in text:
                    fail(f"{relative} hard-codes {constant}; use resolveThemePalette")

    # Dead strings must be gone from every locale.
    string_roots = (
        ROOT / "feature/feature-settings/src/main/res",
        ROOT / "feature/feature-quran/src/main/res",
    )
    dead_names = (
        "settings_section_appearance",
        "settings_theme_",
        "settings_amoled_",
        "settings_dynamic_color",
        "settings_color_palette",
        "settings_palette_",
        "settings_appearance_preview",
        "settings_card_corners",
        "settings_corners_",
        "settings_ornament",
        "settings_aurora_",
        "quran_reader_theme",
    )
    name_re = re.compile(r'<string\s+name="([^"]+)"')
    for root in string_roots:
        for path in root.glob("values*/strings.xml"):
            for line in read(path).splitlines():
                match = name_re.search(line)
                if match and match.group(1).startswith(dead_names):
                    fail(f"dead string remains in {path.relative_to(ROOT)}: {match.group(1)}")

    print("OK: single Liquid Glass identity with three modes, curated palettes, retired systems absent, external surfaces aligned")


if __name__ == "__main__":
    main()
