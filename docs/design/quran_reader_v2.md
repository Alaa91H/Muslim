> **Historical / superseded.** The app now ships one Liquid Glass language with three brightness modes (Dark, Light, AMOLED) and curated glass/accent palettes. Any obsolete theme, ornament, aurora or reader-theme behaviour described below is retired. See [liquid_glass_rollout.md](liquid_glass_rollout.md) and [glass-migration.md](../glass-migration.md).

# Muslim UI/UX 2.0 — UX08 Quran Reader & Recitation V2

Date: 2026-09-29  
Phase: UX08  
Status: implementation in progress

## Goals

Make the Quran reader reading-first while preserving all current playback, bookmark, Tajweed, supplement, download, session-restore and offline behavior.

## Highlight rendering

All ayah state highlights now use one line-aware renderer:

- tapped ayah
- active playback ayah
- ayah opened from search/bookmark/resume
- selected ayah

The reader no longer uses `SpanStyle(background = ...)` for ayah state backgrounds.

### Geometry contract

For each highlighted ayah:

1. Resolve actual wrapped lines with `TextLayoutResult`.
2. Intersect the ayah character range with each real line.
3. Scan glyph bounding boxes so Arabic bidi punctuation and the ayah marker do not produce incorrect logical-edge assumptions.
4. Draw one rounded rectangle per line.
5. Shrink the rectangle vertically inside the Compose line bounds instead of expanding it.
6. Keep a real gap between adjacent lines.
7. Exclude the trailing separator from the ayah highlight range.
8. Never change text layout when highlight state changes.

Playback may retain a stronger fill and border, but it uses the exact same line-local geometry as every other highlight state.

## Ayah marker color contract

The Mushaf page renderer must keep ayah-number ornaments visually consistent:

- the first visible ayah marker on every page uses the same gold/bronze marker color as later ayah markers,
- page slicing must not cause the first ayah marker to inherit the green primary/accent color,
- selected/tapped/opened/playback states may highlight the ayah text/background but must not create a one-off first-marker color,
- the contract applies to light, sepia and dark reading themes and across page transitions,
- regression coverage must include a page whose first visible ayah is not ayah 1 of the Surah.

## Contextual ayah actions

Tapping an ayah still selects and scrolls to it, and now opens one shared `MuslimActionSheet`.

The sheet preserves/provides:

- play from selected ayah
- add/remove bookmark
- meanings/tafsir controls
- share ayah
- copy ayah

The permanent bookmark action is removed from the top bar because bookmarking belongs to the selected ayah context.

## Selection and direct playback

The selected ayah now lives in `QuranReaderViewModel.selectedAyah`, not in a screen-local `remember`. Tapping an ayah selects it; the action sheet, the central play button and the “play from selected ayah” chip all resolve the selection through one pure `selectedAyahQueue(selected, ayahs)` helper. The helper returns `null` when the ayah is absent, so a page or surah boundary can never silently fall back to ayah one. The ViewModel loads the selected ayah's own surah, switches the reader title to that surah, and clears the selection only through the explicit selection lifecycle.

The permanent player is a floating 26dp glass container with a popup fill and a stronger border. It shows the reciter, the current surah/ayah, elapsed and total time, a thin accent progress bar, glass previous/next targets, a 52dp accent play target and a compact accent chip for playing from the selection. Advanced reciter, repeat and range controls stay in the recitation bottom sheet.

The mushaf page keeps its compact title/header fixed, scrolls only the ayah body, and pins a page/juz progress footer with a thin accent bar, so the pagination context never scrolls out of view.

The reciter picker is a `MuslimBottomSheet`: each reciter is a 26dp selectable card (16% glass, 34% selected fill, selected-content ink and a check). Tapping the card selects and closes; a separate 44dp accent preview target stops propagation. The old `MuslimSplitButton` picker and the transparent `GlassAlertDialog` picker are gone.

## Reader settings

The previous long top-bar dropdown is replaced by one shared `MuslimBottomSheet`.

It contains:

Two labelled groups keep the sheet scannable:

- **Reading**: font size, keep screen on, Tajweed
- **Content**: one tafsir entry, Surah details, Quran downloads

The tafsir entry is a real switch row, not a text-only on/off label. Before installation it shows “not installed — tap to download” with no switch; once installed it shows a `LiquidGlassSwitch` on the trailing edge and the supporting text reads “shown with the ayah” or “hidden”. Tapping the row opens the source/attribution sheet; tapping only the switch writes the new visibility immediately through `setSupplementEnabled`, without opening the sheet. The controller projects that tap optimistically, so the panel and switch change before the DataStore round-trip completes; the persisted value then replaces the projection. The switch is disabled while its download is active. The reading theme is no longer a permanently exposed top-bar icon.

The reading theme is no longer a permanently exposed top-bar icon.

## One-source tafsir

The old source catalogue, language picker, installed-pack list and JSON import are gone. The reader offers one attributed source: At-Tafsir Al-Muyassar in Arabic by default, or the Uzbek edition only when the app language is Uzbek. A single `QuranTafsirSheet` shows the source title, language, attribution and link, then one download button with 0/114 progress, retry after failure, and one visibility switch after installation. The switch is intentionally absent until installation so there is no dead control; it is disabled while downloading and is the only control that changes visibility after success. The sheet also explains that the switch appears after installation and keeps the “show tafsir” action after a completed download. The meanings/tafsir affordance starts the download immediately without an intermediate dialog; the install auto-enables the source, keeps the sheet open on success with a single “show tafsir” action, and then displays the current ayah’s tafsir. The Arabic original is accepted only after the live QuranEnc edition card confirms the Arabic title, the King Fahd Complex publisher and the edition version; its pack records `source_verified`, not a human-review claim.

## Recitation bar

The permanent player surface now exposes only the frequent controls:

- current reciter identity
- current Surah/ayah and elapsed time when active
- previous
- play/pause
- next
- recitation settings
- stop while active

Advanced controls move into a recitation settings sheet:

- reciter selection
- repeat count / continuous mode
- stop at end of Mushaf for continuous playback
- playback range

This keeps every existing capability while reducing the height and control density of the permanent player.

## Feature parity preserved

UX08 must not change:

- recitation queue semantics
- local-first audio behavior
- download behavior
- persisted reader theme/font/Tajweed/supplement preferences
- session restore
- retry behavior
- repeat semantics
- playback range semantics
- Surah navigation
- opening-Basmala rules
- bookmark persistence
- current/last-read persistence

## Tests and guards

- `QuranTextHighlightRendererTest` verifies adjacent line bounds remain separated.
- `QuranReaderAyahActionsTest` verifies shared/copied ayah text formatting.
- `SelectedAyahQueueTest` verifies the queue starts at the selected ayah, rejects an absent/other-surah ayah and never falls back to ayah one.
- `verify_quran_reader_v2.py` prevents hard SpanStyle ayah backgrounds from returning.
- CI runs the reader verifier with the existing Quran playback and session-restore contracts.

## UX08 exit gate

UX08 closes only when:

- [ ] debug app + Wear builds succeed
- [ ] Quran unit tests succeed
- [ ] all project unit tests succeed
- [ ] Android lint succeeds
- [ ] Detekt succeeds
- [ ] prayer/Qibla emulator tests API 26 and 36 succeed
- [ ] Family Life emulator tests API 26 and 36 succeed
- [ ] existing Quran playback/session verifiers succeed
- [ ] Quran Reader V2 verifier succeeds
