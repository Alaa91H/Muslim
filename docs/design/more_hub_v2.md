> **Historical / superseded.** The app now ships one Liquid Glass language with three brightness modes (Dark, Light, AMOLED) and curated glass/accent palettes. Any obsolete theme, ornament, aurora or reader-theme behaviour described below is retired. See [liquid_glass_rollout.md](liquid_glass_rollout.md) and [glass-migration.md](../glass-migration.md).

# Muslim UI/UX 2.0 — UX11 More Hub

Date: 2026-09-29  
Phase: UX11  
Status: implementation complete, pending CI gate

## Goal

Turn More into a calm, searchable secondary-feature hub without removing any destination, persisted customization or seasonal behavior.

## Hub hierarchy

The legacy expandable list is replaced by:

- shared `MuslimScreen`
- shared `MuslimGlassTopBar`
- one full-width `MuslimSearchBar`
- a `LazyVerticalGrid` with two fixed columns
- a full-width section heading before each visible section
- one independent `IslamicCard` (`MoreEntryCard`) per destination: 40dp icon tile, title, 2–3 line description and a small chevron

Cards use the 26dp large shape and the 16% glass content fill; the icon tile uses the 34% selected fill. No destination is hidden behind a collapsed parent. The title is the same floating glass card as the content: 26dp corner, 28% hairline, 64dp content height, status-bar inset, no shadow and the shared top sheen. The grid begins below it with the normal page padding, so the card never overlaps a destination.

When search is active, non-matching destinations are removed and only sections with matches are rendered, so every result remains visible in the grid.

## Direct customization

A single Tune action in the More top bar opens the existing More-order route directly.

Users no longer have to discover section customization indirectly through Settings.

## Feature parity preserved

All existing secondary destinations remain represented:

- Adhkar
- Tasbih
- Ramadan
- Habits
- Hadith
- Learning
- Noorani / New Muslim
- Traveller / Expat
- Family Life
- Funeral / Will
- Reference
- Islamic History
- Scholar Library
- Zakat
- Islamic Finance
- Quran downloads
- Accessibility
- Settings

The seasonal Ramadan rule is unchanged: when Ramadan is already promoted to primary navigation, the duplicate More shortcut stays hidden.

## Persisted customization

Existing DataStore contracts remain unchanged:

- section order
- hidden sections
- default section identifiers

The customization screen still provides:

- long-press drag reorder
- show/hide switch for each section
- immediate persistence after drag
- restore-default action

## More-order screen V2

The customization destination now uses:

- `MuslimScreen`
- `MuslimTopBar`
- `MuslimInlineMessage`
- `IslamicSecondaryButton`
- shared semantic spacing

Drag state is isolated from rendering in `MoreReorderState`, reducing UI coupling while preserving the original gesture behavior.

## Accessibility

- Search has a localized clear description.
- The Customize action has a localized content description.
- Drag handles expose a localized reorder semantic.
- Destination rows keep explicit icon and trailing-navigation semantics.

## Verification

`verify_more_hub_v2.py` guards:

- V2 shared components and the two-column card grid
- search filtering and section headings
- section order/hide contracts
- every destination callback
- seasonal Ramadan behavior
- direct More-order route
- drag, switch, persistence and reset capabilities
- absence of the legacy raw TopAppBar / IslamicListItem / expandable-list hub pattern

## Exit gate

UX11 closes only when:

- [ ] static UX11 contract passes
- [ ] debug builds succeed
- [ ] unit tests succeed
- [ ] Android lint succeeds
- [ ] Detekt succeeds
- [ ] Prayer/Qibla emulator tests API 26 and 36 succeed
- [ ] Family Life emulator tests API 26 and 36 succeed
- [ ] all previous UI/UX V2 contracts remain green
