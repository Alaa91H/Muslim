# Liquid Glass rollout

Status: the app shell, feature surfaces, reader, home widgets, Wear companion and native prayer surfaces now share one Liquid Glass language with **three brightness modes** and curated glass/accent choices. This document is a source-level contract; device screenshots and launch/frame measurements are recorded outside this file.

Scope: the native Android application built with Jetpack Compose, its home-screen widgets, the paired Wear OS companion, the Adhan alarm surface and platform notifications where Android permits dynamic colour.

## One design language, three brightness modes

`MuslimThemeMode` has exactly three values:

- **Dark** (`#14122F`) — the default and the reference appearance for existing screenshots.
- **Light** (`#F7F4FB`, ink `#17142A`) — the same glass alphas over a light field.
- **AMOLED** (`#000000`) — true black with light translucent glass.

These are brightness modes inside one Liquid Glass system, not a return to the retired 12-palette, reader-theme, Dynamic Color, ornament or aurora systems. Every mode keeps the same 16/28/20/34% alpha scale, 26dp/22dp corners, 44dp touch target, 54×32dp switch and 250ms motion.

## Automatic ambient backdrop

`MuslimAmbientBackground` paints the page colour plus two large, low-alpha radial glows derived from `ambientPrimaryArgb` and `ambientSecondaryArgb`. `LocalMuslimAmbientActive` makes the first mount the sole painter: `LiquidGlassScreen` or `MuslimAppScaffold` may both be composed, but nested scaffolds only pass content through and cannot stack another opaque field or restart the motion. There is no user-facing backdrop switch: Light gets a warm accent wash plus a cool lower glow, Dark a saturated indigo field, and AMOLED keeps true black with faint glows that do not lift the black floor. The two centres drift and gently pulse on one 28-second loop; the motion is frozen at a fixed phase when reduce motion or high contrast is active, and high contrast paints a single flat page colour. No image, blur or new dependency is involved.

Twenty-four curated glass tints — eight calm (neutral, sea glass, sapphire, amethyst, rose, amber, graphite, ice) and sixteen vivid spectrum options from scarlet through pink — plus eight accents (mint default `#28CD96`, turquoise, sky, indigo, violet, rose, amber, coral) produce 3 × 24 × 8 = **576 combinations**. Each option has a light-mode seed and a dark/AMOLED seed; the resolved glass seed is blended toward the active accent before the 16/28/34% alpha buckets are applied. Vivid tints mix only 6% (Light) or 10% (Dark/AMOLED) of the accent so they keep their own identity instead of collapsing into one hue. A free RGB picker is deliberately absent so contrast can be tested exhaustively.

`MuslimThemePalette` resolves every colour role in `core-common` with no Compose or Android dependency, so Compose, Glance widgets and Wear use the same values. `resolveThemePalette(config, highContrast)` is the single resolver.

## Preferences and launch

`AppPreferences` persists `themeMode`, `glassTint` and `accentColor` with safe defaults and enum fallbacks for corrupt or retired values. Old values are ignored, never deleted. The DataStore flow drives Compose; a synchronous `app_theme` SharedPreferences mirror supplies the window background, activity theme and system-bar icon treatment before the first frame. The activity also applies the platform `Theme.Muslim.Light` when the chosen mode is light.

Every selection on `settings/appearance` is saved immediately. There is no Apply button; the whole app, widgets and the preview card update from the same preference flow. A reset action restores Dark + Neutral + Mint.

## Theme engine

- `MuslimGlassTheme(config, highContrast, accessibilityReadingMode, reduceAnimations)` is the only theme entry point. It installs `ColorScheme`, `MuslimTypography`, glass shapes, `LocalMuslimThemePalette` and the high-contrast/motion locals.
- `LiquidGlassScreen` paints the selected ambient background only; it no longer builds a nested `MaterialTheme`.
- Semantic helpers are the only UI colour API: `glassBackground()`, `glassSurfaceFill()`, `glassPopupFill()`, `glassSettingsFieldColor()`, `glassBorder()`, `glassDividerColor()`, `glassSelectedFill()`, `glassSelectedContent()`, `glassContent()`, `glassMutedContent()`, `glassAccent()`, `glassOnAccent()` and `glassScrim()`.
- Direct `Color.White`/`Color.Black`/fixed token usage is limited to the HSV picker and the user-defined Adhkar overlay preview, where those colours are the subject rather than the theme.

## Fixed geometry and alpha

| Token | Value |
|---|---|
| Surface fill | tint seed at 16% |
| Border | tint seed at 28%, 1dp |
| Divider | tint seed at 20%, 1dp |
| Selected segment/chip | tint seed at 34% |
| Card sheen | white at 13% (dark/AMOLED) / 36% (light), never in high contrast |
| Large / small corner | 26dp / 22dp |
| Minimum touch target | 44dp |
| Switch | 54 × 32dp track, 26dp thumb, 3dp inset, 22dp travel |
| Motion | 250ms; zero under reduce motion |
| Default accent | `#28CD96` |

High contrast is an accessibility layer: it keeps the chosen mode, tint and accent but replaces translucent surfaces with opaque fallbacks, strengthens borders and content, and makes selected surfaces opaque. It is not a fourth theme.

Floating surfaces use a separate popup fill: dialogs, bottom sheets, action menus, the recitation player and the reciter picker sit above moving content, so they use the near-opaque `glassPopupFill()` with the stronger `controlBorder` instead of the 16% content fill. Content cards keep 16%, selected cards keep the composited 34% surface, and ordinary surfaces never use `primaryContainer`/`secondaryContainer`/`tertiaryContainer` or `Color.Transparent` as a clickable background. `glassCardSheenBrush()` adds a restrained top-edge highlight over translucent cards, the hero, sheets and the glass title bar without changing those alpha buckets; high contrast keeps a flat opaque surface. The More title uses `MuslimGlassTopBar`: the same 26dp glass card, 28% hairline, 64dp content height and status-bar inset as the rest of the shell. `verify_design_system_adoption.py` enforces the transparency policy across every feature/app Kotlin file, rejects raw `Card(...)`/ordinary `Button(...)` call sites, and keeps only the documented transparent exceptions (appearance previews, HSV picker, Quran reader top bar).

The primary navigation is one glass card rather than a transparent Material bar. On phones `PrimaryNavigationBar` is a 26dp card with the shared 16% fill, 28% hairline, top sheen, 64dp minimum content height and `navigationBarsPadding()`; tabs are 48dp-tall selectable targets with `Role.Tab`, a 34% selected pill and 20–24dp icons. Compact styling is chosen from the per-tab slot width, not the total width, so the Ramadan fifth tab stays compact at 360dp; compact labels wrap to two lines instead of clipping, and a tighter 13sp compact line height keeps the card within the 64–72dp target at 130% font scale. The same shared tab item and card are used vertically by `PrimaryNavigationRail`, which applies both status-bar and navigation-bar insets on wide layouts. Short landscape windows get a 96dp dense rail with 48dp single-line items and 6dp spacing, so five tabs fit without clipping at 600×360dp. Routes, the Ramadan fifth tab and tab state are unchanged.

Selected glass is a 34% seed over the 16% surface, so in dark mode it is lighter than the page. Selection content therefore chooses the highest-contrast ink among black, ink and white per palette; the default dark palette uses black there because it clears 4.5:1 on that selected glass base, an intentional accessibility-first difference from the old white selected label. Selected chips, selectable cards, swatches and preview pills paint `glassSelectedSurface()` — the 34% overlay composited on the effective 16% glass base — rather than putting the 34% overlay directly on the page, so the tested composition is the one that ships. Interactive controls use a separate opaque `controlBorder` role: it is blended from the tint seed only as far as needed and verified at 3:1 against the page and against the glass, fallback, popup and settings surfaces it can border. Switches, chips, clickable cards/rows, segmented controls and secondary buttons use it; the 28% glass border remains the decorative hairline. High contrast uses opaque content ink for that boundary.

## Platform adaptation

Compose does not expose arbitrary backdrop blur. Cards use translucent fill, a thin border and the Compose Bézier corner approximation; no native continuous-corner or optical-refraction parity is claimed. Android 12+ uses the translucent fill; older devices use the 85% dark / 95% light tinted fallback for the Material surface and selected-content role (opaque once composited on the page). High contrast uses opaque surfaces on every API.

System bars are transparent with light icons in Dark/AMOLED and dark icons in Light. `values/themes.xml` supplies the default dark platform window and a `Theme.Muslim.Light` override; `values-night/themes.xml` keeps the launch/MediaRouter fallback dark. MediaRouter's system-owned chooser cannot be fully re-coloured dynamically, so it keeps an opaque dark mint fallback; the app-owned Cast button chooses a light overlay in Light mode so its platform icon clears 4.5:1 on the light reader page.

The native Adhan alarm reads the mirrored palette for background, text and button colours. The custom five-prayer notification strip is an opaque dark surface and remains in Dark/AMOLED; in Light the notification falls back to the system-styled card with the dynamic accent so text remains readable.

## Appearance screen

`settings/appearance` is reachable from a Settings card and Settings search. It contains:

1. A live preview with the selected background, two glass surfaces, a mode segmented control, selected/unselected pills, a mini accent button/border and primary/secondary text.
2. A three-option mode control with icons.
3. An eight-option glass grid rendered as composited glass on the current background, with names, check marks and TalkBack labels.
4. An eight-option accent grid with an action/contrast preview.
5. Reset to Dark + Neutral + Mint and an explicit "saved automatically" note.

The layout uses RTL-aware composition, 44dp minimum targets, `heightIn`/intrinsic sizing and non-clipping swatch labels for large fonts. Arabic strings live in `values`, English in `values-en`.

## Reader

The Quran page follows the selected mode: light page with dark ink, deep-indigo dark, or true-black AMOLED, always on an opaque reading surface. Tajweed colours switch between the existing light and dark annotation sets based on the resolved background. No ornament is drawn above, behind or between verses. Reading controls, font size, line spacing and recitation are unchanged. Supplements are now one source: the single tafsir sheet offers At-Tafsir Al-Muyassar with one download action, progress, retry and one visibility switch; the old catalogue, language picker, imported packs and follow-playback option are gone.

## Widgets and Wear

Both widgets resolve the same `AppPreferences.themeConfig` and high-contrast flag inside `provideGlance`; no top-level colour constants remain. Theme changes refresh both widgets through the activity's preference collector as well as the existing startup/boundary refresh paths.

The Wear snapshot gains optional `theme_mode`, `glass_tint`, `accent_color` and `high_contrast` fields. Older payloads decode them as null/false and stay valid. The watch resolves the same palette; its custom glass panels are painted with palette roles.

## Migration inventory

| Area | Migration |
|---|---|
| Theme and shell | `AppTheme`, `IslamicPalette`, `MuslimLightColors`, `MuslimSepiaColors`, `MuslimDarkColors` and `ReaderTheme` remain retired. `MuslimGlassTheme` + `LocalMuslimThemePalette` replaced the fixed-only builder. |
| Preferences | `themeMode`, `glassTint`, `accentColor` and their setters were added beside the existing accessibility/motion preferences. Retired appearance keys are ignored. |
| Appearance UI | New `settings/appearance` screen, Settings card and Settings-search entry. No Apply button. |
| Feature surfaces | All feature screens use semantic glass roles; Hadith and the Quran reader were migrated from the last direct white/accent/border constants. Dialogs/sheets/player use the popup fill; More uses a two-column `IslamicCard` grid; the Quran page uses the 26dp opaque reader surface. |
| Widgets and Wear | Fixed top-level colors replaced by palette resolution; Wear contract remains versioned and backward compatible. |
| Native surfaces | Adhan alarm and notification accents read the mirrored palette; custom dark notification strip is skipped in Light. |
| Verification | `verify_islamic_visual_identity.py` now checks the three-mode model, curated options, route/strings, palette helpers and direct-colour allowlist. |

## Verification boundaries

`MuslimThemePaletteTest` exercises all 576 combinations plus high contrast, asserting text contrast ≥4.5:1 (≥7:1 in high contrast) on the page and on both worst-case ambient glows, accent on glass and on the composited popup ≥4.5:1 (so small widget/settings labels are safe), on-accent ≥4.5:1, selected content ≥4.5:1 on both the glass and fallback selected compositions, control border ≥3:1 against the page and against glass/fallback/popup/settings, and the rounded 16/28/20/34% alpha values. It also asserts that every accent produces a distinct fill and border for each tint, that the sixteen vivid seeds stay distinct in every mode, and that high contrast replaces the ambient field and sheen with flat opaque roles. `LiquidGlassTokensTest` repeats the selected-surface composition and contrast for every palette and both API paths. The 28% glass edge stays a decorative material accent; `controlBorderArgb` is the tested 3:1 interactive boundary. The pre-Android-12 tinted fallback has its own selected-content role and contrast assertion.

The CI screenshot matrix captures the 96 screen/locale/font/window images in the default Dark reference mode; Light and AMOLED are covered by the 576-combination palette tests and the Appearance screen rather than by duplicating the full matrix per mode.

TalkBack, rendered screenshots, device performance and the final rendered contrast of every screen are verified only when the recorded device pass is present; the palette tests alone do not prove them. This document stays a source-level contract, not a substitute for that evidence.
