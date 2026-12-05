#!/usr/bin/env python3
"""Guard the Quran Reader V2 highlight contract."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
READER = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranReaderScreen.kt"
VIEW_MODEL = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranReaderViewModel.kt"
RENDERER = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranTextHighlightRenderer.kt"
SETTINGS = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranReaderSettingsSheet.kt"
TAFSIR_SHEET = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranTafsirSheet.kt"
CONTROLLER = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranSupplementController.kt"
SWITCH_TEST = ROOT / "feature/feature-quran/src/androidTest/java/org/muslim/app/feature/quran/ui/QuranTafsirSettingsSwitchTest.kt"


def require(condition: bool, message: str) -> None:
    if not condition:
        raise AssertionError(message)


def main() -> None:
    reader = READER.read_text(encoding="utf-8")
    view_model = VIEW_MODEL.read_text(encoding="utf-8")
    renderer = RENDERER.read_text(encoding="utf-8")
    settings = SETTINGS.read_text(encoding="utf-8")
    tafsir_sheet = TAFSIR_SHEET.read_text(encoding="utf-8")
    controller = CONTROLLER.read_text(encoding="utf-8")

    require(
        "SpanStyle(background =" not in reader and "SpanStyle(background=" not in reader,
        "Quran ayah states must not use hard SpanStyle background blocks",
    )
    require(
        "drawQuranTextHighlights(" in reader,
        "reader must route all ayah highlighting through the line-aware renderer",
    )
    require(
        "QuranHighlightKind.Tapped" in reader
        and "QuranHighlightKind.Playback" in reader
        and "QuranHighlightKind.Opened" in reader
        and "QuranHighlightKind.Selected" in reader,
        "all reader highlight states must use the shared line-aware path",
    )
    require(
        "insetHighlightVerticalBounds(" in renderer,
        "renderer must keep per-line highlights vertically inset",
    )
    require(
        "MuslimActionSheet(" in reader and "showAyahActions = true" in reader,
        "tapping an ayah must open the shared contextual action sheet",
    )
    require(
        "ReaderSettingsSheet(" in reader
        and "MuslimBottomSheet(" in reader
        and "showReaderSettings = true" in reader,
        "secondary reader settings must use the shared bottom sheet",
    )
    require(
        "RecitationSettingsSheet(" in reader
        and "quran_playback_settings" in reader,
        "advanced recitation controls must move out of the permanent player row",
    )
    require(
        "selectedAyahQueue(" in view_model
        and "selectedAyah" in view_model
        and "playSelectedAyah(" in view_model,
        "selected-ayah playback must be resolved in the ViewModel without an ayah-one fallback",
    )
    require(
        "glassPopupFill()" in reader
        and "RecitationProgress(" in reader
        and "MushafPageProgressFooter(" in reader,
        "the reader player must use the popup fill, progress row and page footer",
    )
    require(
        "QuranTafsirSheet(" in reader
        and "installRecommendedTafsir" in reader
        and "SupplementControlsDialog(" not in reader
        and "quran_text_catalog" not in reader
        and "quran_text_pack_import" not in reader
        and "importTextPack" not in reader,
        "tafsir must be one source, one button and one sheet with no catalogue, language or import UI",
    )
    require(
        "LiquidGlassSwitch(" in settings
        and "onSupplementEnabledChanged" in settings
        and "onOpenTafsir" in settings
        and "tafsirInstalled" in settings
        and "tafsirDownloading" in settings,
        "reader settings must expose tafsir as a real switch row with an explicit action",
    )
    require(
        "muslim_option_on" not in settings and "muslim_option_off" not in settings,
        "tafsir visibility must not regress to a text-only on/off row",
    )
    require(
        "ReaderSettingsSectionLabel(" in settings
        and "quran_reader_settings_reading" in settings
        and "quran_reader_settings_content" in settings,
        "reader settings must separate reading controls from content controls",
    )
    require(
        "onSupplementEnabledChanged = viewModel.supplementController::setSupplementEnabled" in reader,
        "the reader settings switch must write through setSupplementEnabled",
    )
    require(
        "pendingSupplementEnabled" in controller
        and "effectiveSupplementEnabled(persisted, pending)" in controller
        and "effectiveSupplementEnabled" in (ROOT / "feature/feature-quran/src/test/java/org/muslim/app/feature/quran/ui/TafsirSingleSourceTest.kt").read_text(encoding="utf-8"),
        "the tafsir switch must project the tap optimistically before DataStore settles",
    )
    require(
        "enabled = !state.downloading" in tafsir_sheet
        and "quran_tafsir_switch_after_install" in tafsir_sheet,
        "the tafsir sheet must disable its switch during download and explain the pre-install state",
    )
    require(
        SWITCH_TEST.exists()
        and "quran-tafsir-visibility-switch" in SWITCH_TEST.read_text(encoding="utf-8")
        and "performClick" in SWITCH_TEST.read_text(encoding="utf-8"),
        "a device test must exercise the tafsir switch toggle",
    )
    require(
        "var repeatMenu by remember" not in reader
        and "var rangeMenu by remember" not in reader
        and "var reciterMenu by remember" not in reader,
        "legacy reciter/repeat/range popup menus must not return to the permanent player",
    )
    require(
        "ReaderTheme" not in reader and "setReaderTheme" not in reader,
        "reader theme cycling must be fully removed",
    )
    require(
        'id = "play"' in reader
        and 'id = "bookmark"' in reader
        and 'id = "supplement"' in reader
        and 'id = "share"' in reader
        and 'id = "copy"' in reader,
        "reader ayah sheet must preserve core contextual actions",
    )
    require(
        "IconButton(\n                        onClick = viewModel::toggleBookmark" not in reader,
        "bookmarking must not return as a permanently exposed top-bar action",
    )
    require(
        "getBoundingBox(offset)" in renderer,
        "renderer must derive visual horizontal edges from laid-out glyph boxes",
    )
    require(
        "getLineStart(line)" in renderer and "getLineEnd(line, visibleEnd = true)" in renderer,
        "renderer must split wrapped ayat into actual line-local segments",
    )
    require(
        "lineTop + safeInset" in renderer and "lineBottom - safeInset" in renderer,
        "renderer must shrink rather than expand line backgrounds",
    )

    marker_literal = r'append("\uFD3F${ayah.numberInSurah.toString()}\uFD3E")'
    marker_index = reader.find(marker_literal)
    require(marker_index >= 0, "ayah marker ornament append contract is missing")
    marker_context = reader[max(0, marker_index - 900): marker_index + len(marker_literal) + 200]
    require(
        "color = scheme.tertiary" in marker_context,
        "ayah-number marker must use the selected Liquid Glass accent tone",
    )
    require(
        "0xFFF0D38A" not in reader,
        "the retired gold/bronze reader accent must not return",
    )

    print("Quran Reader V2 line-aware highlight contract verified.")


if __name__ == "__main__":
    main()
