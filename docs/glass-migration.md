# Liquid Glass migration record

This document records the removal of the old theme/ornament/aurora systems and the later extension of the surviving Liquid Glass language with three brightness modes and curated palettes.

## Final decision

- One Liquid Glass language with three modes: **Dark** (default, `#14122F`), **Light** (`#F7F4FB`, ink `#17142A`) and **AMOLED** (`#000000`).
- Fixed geometry and alpha: 16% fill, 28% border, 20% divider, 34% selection; 26dp/22dp corners; 44dp targets; 54×32dp switch; 250ms motion.
- Twenty-four curated glass tints (eight calm, sixteen vivid) and eight curated accents, 576 tested combinations. Default accent remains mint `#28CD96`.
- High contrast, reading mode and reduce motion remain accessibility layers on the same components.
- Dynamic Color, the 12-palette builder, Light/Sepia/Dark reader themes, ornament styles, aurora and free-form RGB pickers do **not** return.
- Existing DataStore values for retired settings are ignored. User data is not deleted or migrated destructively.

## Appearance layer added

| Area | Change |
|---|---|
| Model | `MuslimTheme.kt` in `core-common` adds `MuslimThemeMode`, `GlassTintOption`, `MuslimAccentOption`, `MuslimThemeConfig`, `MuslimThemePalette` and `resolveThemePalette`. |
| Persistence | `AppPreferences` adds `themeMode`, `glassTint` and `accentColor`; DataStore keys, safe fallbacks and setters. A synchronous `app_theme` mirror supplies launch/window/system-bar values. |
| Theme | `MuslimGlassTheme` builds the only `ColorScheme` from the palette and provides `LocalMuslimThemePalette`; `LiquidGlassScreen` now only paints the background. |
| Surfaces | Semantic helpers (`glassBackground`, `glassContent`, `glassAccent`, etc.) replaced direct white/black/accent/border usages across features, reader, dialogs, sheets and lists. |
| Appearance screen | New `settings/appearance` route with live preview, mode control, glass/accent grids, immediate saving and reset. Settings card and search entry added. |
| Widgets | `PrayerTimesWidget` and `MisbahaWidget` resolve the palette from preferences at render time; appearance changes refresh both. |
| Wear | Optional mode/tint/accent/high-contrast fields added to the versioned snapshot and DataMap, with defaults for older phones. |
| Native surfaces | Adhan alarm uses palette background/text/button roles; notification accent follows the palette, with a system-card fallback in Light. |
| Platform XML | `values/themes.xml` keeps the default dark window and adds `Theme.Muslim.Light`; `values-night/themes.xml` preserves the dark launch fallback. |

## Removed code and resources (unchanged)

| Removed | Replacement |
|---|---|
| `AppAppearance.kt`, `AppThemeMode`, `AppColorPalette`, `CardCornerStyle`, `AppOrnamentStyle`, `OrnamentIntensity` | No replacement; preferences and setters removed. |
| `AppTheme`, `IslamicPalette`, `MuslimLightColors`, `MuslimSepiaColors`, `MuslimDarkColors` and the 12-palette theme builder | `MuslimGlassTheme` and the curated `MuslimThemePalette`. |
| `AppearanceSettingsContent` (the old fixed-only settings content) | New `AppearanceScreen` built on the live palette. |
| `ReaderTheme.kt`, `setReaderTheme`, reader Light/Sepia/Dark picker | Reader follows the selected brightness mode while remaining an opaque reading surface. |
| `IslamicDecorationTheme.kt`, `IslamicOrnaments.kt`, `IslamicGirihLine.kt`, `GirihFrameLayout.kt`, `WidgetOrnamentSpec.kt`, `IslamicDesignShowcase.kt` | Spacing/plain dividers; no decorative layer. |
| `LiquidGlassAuroraBackground`, aurora drawing, colors and motion | Static mode background and glass surfaces. |
| `ic_ornament_*` drawables | Deleted. |
| Wear ornament fields, DataMap keys, snapshot persistence and drawing | Removed; older snapshots remain valid because unknown keys are ignored. |
| Widget ornament accents and fixed top-level colors | Palette resolution at render time. |
| Light/dark notification colour resources as the only source | Dynamic palette accent with a documented system fallback. |
| Reader-theme/ornament/aurora strings | Removed from every locale. |

## Screen coverage

The migration covers the app shell and navigation, prayer home/monthly/settings, Quran home/reader/downloads/bookmarks, Hadith, Adhkar, Tasbih, Qibla, Ramadan and habit tracking, Zakat, Islamic finance, Learn, Family, Reference/Scholar library, Settings, Appearance, Accessibility, Privacy, Updates, Smart devices, widgets, Wear and the native Adhan surface.

## Reader page

The Mushaf page is always opaque for sacred-text stability. In Dark it uses the deep-indigo reader surface with white ink, in Light a near-white surface with dark ink, and in AMOLED a true-black surface with light ink. Tajweed annotations switch between the light and dark sets based on the resolved page background. Ayah markers use the selected accent; selection/playback remains line-aware rather than another palette.

## Widgets and Wear

Widgets resolve the palette at `provideGlance` time; no top-level `LiquidGlassSpec.BackgroundArgb`/fill/border constants remain. The compact 110dp bucket still trims padding and type, and the Wear root scrolls rather than clipping panels.

The Wear snapshot remains versioned and privacy-minimal. Appearance fields are optional and default safely when a watch receives an older payload.

## Verification

Automated:

- `./gradlew :app:assembleDebug :wear:assembleDebug`
- Unit tests including `MuslimThemePaletteTest` (all 576 combinations and high contrast), `AppPreferencesThemeTest`, `LiquidGlassTokensTest` and Wear compatibility tests.
- `python3 scripts/verify_islamic_visual_identity.py` and the repository design/adoption/Quran-reader verifiers.
- XML well-formedness check for all locale files.

Not performed:

- No emulator or physical device is attached, so TalkBack, real screenshots, rendered contrast, and API 26/36 performance are unverified.
- No visual approval is claimed from static checks alone.
