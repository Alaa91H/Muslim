# Islamic visual identity: one Liquid Glass, three modes

The application has one visual identity: a quiet Liquid Glass interface whose brightness, glass tint and accent can be curated by the user. The default is the existing dark indigo field; Light and AMOLED are brightness modes of the same surface language, not alternate product themes. There is still no ornament engine, aurora, Dynamic Color, 12-palette system or reader theme.

> Readability and spiritual focus are the primary product requirements. Nothing decorative is drawn behind Quran text, recitation controls, or assistive-technology labels.

## Principles

| Principle | Decision | Guardrail |
|---|---|---|
| One surface language | Every screen, card, dialog, sheet, list row and state surface uses the same glass geometry, border and radii. | A screen may choose a semantic role, never its own palette. |
| Three brightness modes | Dark `#14122F` (default), Light `#F7F4FB` with `#17142A` ink, AMOLED `#000000`. | The same 16/28/20/34% alphas apply in every mode. |
| Curated, not arbitrary | Twenty-four glass tints (eight calm, sixteen vivid) and eight accents, each with a light and dark seed. | No free RGB picker; contrast is tested across all 576 combinations. |
| Sacred text first | The reader page is opaque and high-contrast; no motif sits behind verses. | Never animate or decorate Quran body text. |
| Calm interaction | Semantic content, one accent and restrained borders carry hierarchy. | No glow, gradient, shadow or elevation on components. |
| Accessible restraint | Colour is paired with labels, icons and state changes; every target is at least 44dp. | High contrast is an accessibility layer, not a fourth theme. |
| Stable behaviour | Search, bookmarks, progress, audio, downloads, notifications and RTL workflows are unchanged. | Visual work must not edit Quran text, ayah data or recitation logic. |

## Appearance model

`core-common/design/MuslimTheme.kt` is platform-neutral and is the source of truth:

- `MuslimThemeMode { Light, Dark, Amoled }`
- `GlassTintOption` (eight calm: neutral, sea glass, sapphire, amethyst, rose, amber, graphite, ice; sixteen vivid: scarlet, tangerine, saffron, lemon, lime, emerald, jade, teal, cyan, azure, cobalt, indigo, violet, purple, magenta, pink)
- `MuslimAccentOption` (mint default, turquoise, sky, indigo, violet, rose, amber, coral)
- `MuslimThemeConfig(mode, glassTint, accent)`
- `MuslimThemePalette` and `resolveThemePalette(config, highContrast)`

`AppPreferences` persists the three choices. A synchronous mirror supplies the launch window, activity theme and system bars before Compose attaches; every selection is saved immediately and there is no Apply button.

## Tokens

| Token | Value |
|---|---|
| Dark background | `#14122F` |
| Light background / ink | `#F7F4FB` / `#17142A` |
| AMOLED background | `#000000` |
| Surface | chosen tint at 16% |
| Decorative border | chosen tint at 28%, 1dp |
| Ambient glow A / B | mode background blended with accent / lit seed; large radial fields |
| Card highlight | restrained white top sheen; transparent in high contrast |
| Interactive control border | resolved 3:1 boundary, 1dp |
| Divider | chosen tint at 20%, 1dp |
| Selected segment/chip | chosen tint at 34%; content picks the highest-contrast ink |
| Large/small radius | 26dp / 22dp |
| Touch target | 44dp |
| Switch | 54×32dp track, 26dp thumb, 3dp inset, 22dp travel |
| Default accent | `#28CD96` |
| Light accents | darkened per choice so small labels clear 4.5:1 on glass |
| Switch motion | 250ms; zero under reduce motion |

`MuslimGlassTheme` installs the resolved `ColorScheme`, `MuslimTypography`, the glass shape scale and `LocalMuslimThemePalette`. `MuslimAmbientBackground` paints the mode background plus two slow accent glows behind every screen; `LocalMuslimAmbientActive` makes the first mount the only painter, so `LiquidGlassScreen` and nested `MuslimAppScaffold` calls reuse the same field instead of stacking another one. The platform `Theme.Muslim` keeps the default dark window and `Theme.Muslim.Light` covers platform-owned windows in light mode; the cast overlay remains an opaque dark fallback because MediaRouter owns it.

## Components

`IslamicCard`, `IslamicSelectableCard`, `IslamicPrimaryButton`, `IslamicSecondaryButton`, `IslamicListItem`, `MuslimHero`, `MuslimSection`, `MuslimGroup`, `MuslimSettingsItem`, `MuslimSplitButton`, `MuslimSegmentedControl`, `MuslimSearchBar`, `MuslimFilterBar`, `MuslimBottomSheet`, `MuslimActionSheet`, `MuslimOverflowMenu`, `MuslimStatusChip`, `MuslimInlineMessage` and the loading/empty/error/offline/permission states resolve to the same semantic glass roles. State surfaces use glass fill, an accent border and a text/icon label; they do not invent a second container palette. The More title is a `MuslimGlassTopBar`: the same glass card with a 64dp content height, 26dp corner, 28% hairline and status-bar inset. Translucent cards add `glassCardSheenBrush()` as a top-edge highlight; selected and high-contrast surfaces stay flat.

The switch respects the active layout direction. The segmented control gives equal-width options, a 34% selected fill and grows with large text. Focus is shown with a 2dp high-contrast ring. The appearance screen renders each glass swatch as composited glass on the current mode background and adds an explicit dot of the raw curated seed (not an accent-blended border) so the chosen tint is still identifiable. The primary navigation is one 26dp glass card at the bottom (and the same card vertically on wide layouts), with 16% fill, 28% hairline, top sheen, 34% selected pill, 48dp tab targets and system insets. Compact labels are chosen per tab slot and may wrap to two lines rather than clip.

## Reader

The Quran reader keeps its Arabic font, per-ayah bookmarking, last-read progress, download status, recitation playback and tajweed. It follows the chosen brightness mode: deep indigo, near-white with dark ink, or true black. The page is always opaque, with no ornament above or behind the text. Basmala transitions use a plain divider. Ayah markers use the selected accent; selection and playback use a line-aware background rather than another palette.

Tafsir is one attributed source, not a catalogue: At-Tafsir Al-Muyassar in Arabic by default, or its Uzbek edition only for an Uzbek interface. One `QuranTafsirSheet` owns the source attribution, a single download action with 0/114 progress, retry, and one visibility switch. The Arabic edition is installed only after the live QuranEnc edition card confirms the publisher and version; the pack records `source_verified`, which is provenance, not a claim of named human review. There is no language picker, source index, installed-pack list or JSON import in the reader.

## Settings and accessibility

`settings/appearance` is reached from a Settings card and Settings search. It offers the three modes, eight calm glass tints, sixteen vivid glass tints, eight accents, a live preview with an explicit colour sample, immediate saving, and reset to Dark + Neutral + Mint. The only cross-cutting accessibility controls remain:

- **High contrast**: switches surfaces to stable opaque fallbacks while preserving the chosen mode, tint and accent.
- **Reading mode**: keeps the larger Arabic reading treatment on the same glass components.
- **Reduce motion**: removes non-essential transitions, including the switch animation and the 28-second ambient drift.

## Widgets and Wear

Widgets resolve the same `AppPreferences.themeConfig` and high-contrast flag at render time, so they follow mode, glass and accent instead of fixed constants. A preference collector refreshes both widgets after an appearance change.

The Wear snapshot remains versioned and privacy-minimal. Optional mode/tint/accent/high-contrast fields were added; older payloads decode them as defaults, and unknown/retired keys remain ignored. The watch does not compute prayer times or store location. Its glass panels use the resolved palette.

## Native surfaces

The Adhan alarm reads the mirrored palette for its background, text and button, with on-accent text selected for contrast. The countdown notification uses the dynamic accent; in Light it uses the system-styled card rather than the opaque dark custom five-prayer strip, preserving readability. MediaRouter windows remain an opaque default fallback because the platform owns their rendering.

## Launcher and notifications

The existing approved full-colour geometric mark remains the launcher identity, and the monochrome status-bar vector remains the notification small icon. This identity is a brand mark, not an in-app ornamental layer; it does not reintroduce the retired decoration system.

## Verification

```bash
python3 scripts/verify_islamic_visual_identity.py
```

The verifier checks the three-mode model, curated choices, presence of the single resolver/theme helpers, the appearance route and strings, the retired-system absence, semantic colour allowlist and external-surface palette usage. It is a static guard, not a screenshot review.

No device or emulator is attached. TalkBack, real rendered contrast, performance on API 26/36, and screenshot approval have not been performed; do not describe them as completed.
