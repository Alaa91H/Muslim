#!/usr/bin/env python3
"""Guardrails for the shared adaptive Compose layout foundation."""

from __future__ import annotations

from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
LAYOUT = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/IslamicAppLayout.kt"
THEME = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/Theme.kt"
THEME_MODEL = ROOT / "core/core-common/src/main/java/org/muslim/app/core/common/design/MuslimTheme.kt"
GLASS = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/LiquidGlass.kt"
SPEC = ROOT / "core/core-common/src/main/java/org/muslim/app/core/common/design/LiquidGlassSpec.kt"
COMPONENTS = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/IslamicComponents.kt"
SCREEN_V2 = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/MuslimScreenV2.kt"
CONTENT_V2 = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/MuslimContentV2.kt"
FEEDBACK_V2 = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/MuslimFeedbackV2.kt"
INTERACTION_V2 = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/MuslimInteractionV2.kt"
ADAPTIVE_V2 = ROOT / "core/core-ui/src/main/java/org/muslim/app/core/ui/theme/MuslimAdaptiveLayout.kt"
APP = ROOT / "app/src/main/java/org/muslim/app/ui/MuslimApp.kt"
HOME = ROOT / "feature/feature-prayer-times/src/main/java/org/muslim/app/feature/prayertimes/ui/home/HomeScreen.kt"
LOCATION = ROOT / "feature/feature-prayer-times/src/main/java/org/muslim/app/feature/prayertimes/ui/location/LocationScreen.kt"
HADITH = ROOT / "feature/feature-hadith/src/main/java/org/muslim/app/feature/hadith/ui/HadithScreen.kt"
MORE = ROOT / "app/src/main/java/org/muslim/app/ui/MoreScreen.kt"
SETTINGS = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/SettingsScreen.kt"
BOOKMARKS = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/BookmarksScreen.kt"
NEARBY_MOSQUES = ROOT / "feature/feature-qibla/src/main/java/org/muslim/app/feature/qibla/mosques/NearbyMosquesTab.kt"
SCHOLAR_DATA = ROOT / "feature/feature-scholar-library/src/main/java/org/muslim/app/feature/scholarlibrary/ui/ScholarLibraryDataManagerScreen.kt"
QURAN_DOWNLOADS = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranDownloadsScreen.kt"
QURAN_READER = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranReaderScreen.kt"
SURAH_LIST = ROOT / "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/SurahListScreen.kt"
UPDATE_SCREEN = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/update/UpdateScreen.kt"
NOTIFICATION_SETTINGS = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/NotificationSettingsScreen.kt"
PRAYER_SETTINGS = ROOT / "feature/feature-prayer-times/src/main/java/org/muslim/app/feature/prayertimes/ui/settings/PrayerSettingsScreen.kt"
ACCESSIBILITY_SETTINGS = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/AccessibilityScreen.kt"
PERMISSIONS_SETTINGS = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/PermissionsScreen.kt"
ABOUT_SETTINGS = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/AboutScreen.kt"
PRIVACY_SETTINGS = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/PrivacyScreen.kt"
SMART_DEVICES_SETTINGS = ROOT / "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/SmartDevicesScreen.kt"
QIBLA = ROOT / "feature/feature-qibla/src/main/java/org/muslim/app/feature/qibla/ui/QiblaScreen.kt"
ADHKAR = ROOT / "feature/feature-adhkar/src/main/java/org/muslim/app/feature/adhkar/ui/AdhkarScreen.kt"
ADHKAR_SETTINGS = ROOT / "feature/feature-adhkar/src/main/java/org/muslim/app/feature/adhkar/ui/AdhkarSettingsScreen.kt"
TASBIH = ROOT / "feature/feature-tasbih/src/main/java/org/muslim/app/feature/tasbih/ui/TasbihScreen.kt"
RAMADAN = ROOT / "feature/feature-ramadan/src/main/java/org/muslim/app/feature/ramadan/ui/RamadanScreen.kt"
HABIT_TRACKER = ROOT / "feature/feature-ramadan/src/main/java/org/muslim/app/feature/ramadan/ui/HabitTrackerScreen.kt"


def require(condition: bool, message: str) -> None:
    if not condition:
        raise AssertionError(message)


def main() -> None:
    layout = LAYOUT.read_text(encoding="utf-8")
    theme = THEME.read_text(encoding="utf-8")
    theme_model = THEME_MODEL.read_text(encoding="utf-8")
    glass = GLASS.read_text(encoding="utf-8")
    spec = SPEC.read_text(encoding="utf-8")
    components = COMPONENTS.read_text(encoding="utf-8")
    screen_v2 = SCREEN_V2.read_text(encoding="utf-8")
    content_v2 = CONTENT_V2.read_text(encoding="utf-8")
    feedback_v2 = FEEDBACK_V2.read_text(encoding="utf-8")
    interaction_v2 = INTERACTION_V2.read_text(encoding="utf-8")
    adaptive_v2 = ADAPTIVE_V2.read_text(encoding="utf-8")
    app = APP.read_text(encoding="utf-8")

    require("IslamicLayout" in layout, "shared layout tokens must drive the adaptive content frame")
    require("fun MuslimAppScaffold" in layout, "shared application scaffold is required")
    require("fun MuslimContentFrame" in layout, "adaptive content frame is required")
    require("DefaultMuslimContentWidth = IslamicLayout.ReadableContentMaxWidth" in layout, "wide content must use the shared readable-width token")
    require("MuslimMotionPreferences" in layout, "motion preference model is required")
    require("reduceAnimations: Boolean" in theme, "theme must accept the persisted reduce-motion preference")
    require("LocalMuslimMotionPreferences provides MuslimMotionPreferences(reduceAnimations)" in theme, "theme must provide motion preference")
    require("reduceAnimations = preferences.reduceAnimations" in app, "app must bind the stored reduce-motion preference")
    require("MuslimAppScaffold" in app, "root app must use the shared scaffold")
    require("fun IslamicListItem" in components, "shared list item component is required")

    for component_name in (
        "fun MuslimScreen",
        "fun MuslimTopBar",
        "fun MuslimReaderScaffold",
    ):
        require(component_name in screen_v2, f"UI/UX V2 screen primitive missing: {component_name}")
    for component_name in (
        "fun MuslimHero",
        "fun MuslimSection",
        "fun MuslimGroup",
        "fun MuslimSettingsItem",
        "fun MuslimSplitButton",
        "fun MuslimStatusChip",
        "fun MuslimInlineMessage",
    ):
        require(component_name in content_v2, f"UI/UX V2 content primitive missing: {component_name}")
    require("fun muslimSettingsFieldColor" in content_v2, "opaque settings field helper is required")
    require("containerColor = fieldColor" in content_v2, "split-button value menu must use the opaque field color")
    require("settingsFieldArgb" in theme_model, "settings field must be a resolved palette role")
    require("private fun settingsSurface(" in theme_model, "settings field surface must stay opaque")
    require("fun glassSettingsFieldColor()" in glass, "settings field must use the semantic palette helper")
    require("fun GlassAlertDialog" in interaction_v2, "dialogs must use the shared glass dialog wrapper")
    require(
        "containerColor = liquidGlassPopupFill()" in interaction_v2,
        "the shared dialog wrapper must render the opaque popup fill",
    )
    require(
        "fun ExposedDropdownMenuBoxScope.GlassExposedDropdownMenu" in interaction_v2,
        "exposed dropdown menus must use the shared glass menu wrapper",
    )
    raw_exposed_menu_files = [
        str(path.relative_to(ROOT))
        for path in ROOT.rglob("*.kt")
        if path != INTERACTION_V2
        and re.search(r"(?<![\w.])ExposedDropdownMenu\(", path.read_text(encoding="utf-8", errors="ignore"))
    ]
    require(
        not raw_exposed_menu_files,
        f"raw ExposedDropdownMenu call sites must use GlassExposedDropdownMenu: {raw_exposed_menu_files}",
    )
    require(
        "modifier.border(1.dp, glassControlBorder(), shape)" in interaction_v2,
        "glass dialogs must draw the stronger semantic border",
    )
    raw_dialog_files = []
    for path in ROOT.rglob("*.kt"):
        if "build" in path.parts or path.name == "MuslimInteractionV2.kt":
            continue
        if re.search(r"(?<![\w.])AlertDialog\(", path.read_text(encoding="utf-8", errors="ignore")):
            raw_dialog_files.append(str(path.relative_to(ROOT)))
    require(not raw_dialog_files, f"raw AlertDialog call sites must use GlassAlertDialog: {raw_dialog_files}")
    for component_name in (
        "fun MuslimProgressHeader",
        "fun MuslimMetric",
        "fun MuslimExpandableSection",
        "fun MuslimSkeleton",
    ):
        require(component_name in feedback_v2, f"UI/UX V2 feedback primitive missing: {component_name}")
    for component_name in (
        "fun MuslimSegmentedControl",
        "fun MuslimSearchBar",
        "fun MuslimFilterBar",
        "fun MuslimBottomSheet",
        "fun MuslimActionSheet",
        "fun MuslimOverflowMenu",
    ):
        require(component_name in interaction_v2, f"UI/UX V2 interaction primitive missing: {component_name}")

    for component_name in (
        "fun MuslimAdaptiveContentFrame",
        "fun MuslimAdaptiveScreen",
    ):
        require(component_name in adaptive_v2, f"UI/UX V2 adaptive primitive missing: {component_name}")
    require("IslamicLayout.adaptiveSpec(maxWidth)" in adaptive_v2, "adaptive screens must use the shared width policy")
    require("fun IslamicSelectableCard" in components, "shared selectable card component is required")
    for state_component in (
        "fun MuslimLoadingState",
        "fun MuslimEmptyState",
        "fun MuslimErrorState",
        "fun MuslimOfflineState",
        "fun MuslimPermissionRequiredState",
    ):
        require(state_component in components, f"shared UI state component missing: {state_component}")
    require("secondaryActionLabel" in components, "state surfaces must support a secondary recovery action")

    for path, label in (
        (HOME, "prayer home"),
        (LOCATION, "location"),
        (HADITH, "Hadith library"),
        (SETTINGS, "settings"),
    ):
        source = path.read_text(encoding="utf-8")
        require(
            any(
                shell in source
                for shell in (
                    "MuslimContentFrame",
                    "MuslimAdaptiveContentFrame",
                    "MuslimAdaptiveScreen(",
                    "MuslimScreen(",
                )
            ),
            f"{label} must use a shared adaptive screen/content shell",
        )

    more_source = MORE.read_text(encoding="utf-8")
    require(
        "MuslimScreen(" in more_source
        or "MuslimAdaptiveScreen(" in more_source
        or "MuslimContentFrame" in more_source,
        "More hub must use a shared adaptive screen/content shell",
    )
    require(
        "LazyVerticalGrid" in more_source
        and "MoreEntryCard" in more_source
        and "IslamicCard" in more_source,
        "More hub must use the shared two-column card grid",
    )
    home = HOME.read_text(encoding="utf-8")
    location = LOCATION.read_text(encoding="utf-8")

    bookmarks = BOOKMARKS.read_text(encoding="utf-8")
    nearby_mosques = NEARBY_MOSQUES.read_text(encoding="utf-8")
    scholar_data = SCHOLAR_DATA.read_text(encoding="utf-8")
    hadith = HADITH.read_text(encoding="utf-8")
    quran_downloads = QURAN_DOWNLOADS.read_text(encoding="utf-8")
    quran_reader = QURAN_READER.read_text(encoding="utf-8")
    surah_list = SURAH_LIST.read_text(encoding="utf-8")
    update_screen = UPDATE_SCREEN.read_text(encoding="utf-8")
    notification_settings = NOTIFICATION_SETTINGS.read_text(encoding="utf-8")
    prayer_settings = PRAYER_SETTINGS.read_text(encoding="utf-8")
    accessibility_settings = ACCESSIBILITY_SETTINGS.read_text(encoding="utf-8")
    permissions_settings = PERMISSIONS_SETTINGS.read_text(encoding="utf-8")
    about_settings = ABOUT_SETTINGS.read_text(encoding="utf-8")
    privacy_settings = PRIVACY_SETTINGS.read_text(encoding="utf-8")
    smart_devices_settings = SMART_DEVICES_SETTINGS.read_text(encoding="utf-8")
    qibla = QIBLA.read_text(encoding="utf-8")
    adhkar = ADHKAR.read_text(encoding="utf-8")
    adhkar_settings = ADHKAR_SETTINGS.read_text(encoding="utf-8")
    tasbih = TASBIH.read_text(encoding="utf-8")
    ramadan = RAMADAN.read_text(encoding="utf-8")
    habit_tracker = HABIT_TRACKER.read_text(encoding="utf-8")
    require("MuslimEmptyState" in bookmarks, "Quran bookmarks must use the shared empty state")
    require("MuslimEmptyState" in scholar_data, "Scholar data manager must use the shared empty state")
    for state_component in (
        "MuslimLoadingState",
        "MuslimEmptyState",
        "MuslimErrorState",
        "MuslimOfflineState",
        "MuslimPermissionRequiredState",
    ):
        require(
            state_component in nearby_mosques,
            f"Nearby Mosques must use the shared state component: {state_component}",
        )
    require(
        "CircularProgressIndicator" not in nearby_mosques,
        "Nearby Mosques must not reintroduce a screen-local loading indicator",
    )
    for state_component in ("MuslimLoadingState", "MuslimErrorState", "MuslimEmptyState"):
        require(
            state_component in hadith,
            f"Hadith must use the shared state component: {state_component}",
        )
    require(
        "CircularProgressIndicator" not in hadith,
        "Hadith import and paging loading states must use MuslimLoadingState",
    )
    require(
        "MuslimEmptyState" in quran_downloads,
        "Quran Downloads must use the shared empty state",
    )
    require(
        "MuslimLoadingState" in update_screen and "MuslimErrorState" in update_screen,
        "Update screen must use shared loading and error states",
    )

    raw_material_component = re.compile(r"(?<![A-Za-z0-9_])(Card|Button|OutlinedButton)\(")
    raw_spacing_literal = re.compile(
        r"(?:padding|spacedBy)\([^\n)]*\d+\.dp|Spacer\([^\n)]*\d+\.dp"
    )
    for source, label in (
        (update_screen, "Update screen"),
        (scholar_data, "Scholar data manager"),
    ):
        require(
            raw_material_component.search(source) is None,
            f"{label} must use shared Islamic card/button components",
        )
        require(
            raw_spacing_literal.search(source) is None,
            f"{label} must use IslamicSpacing tokens for layout spacing",
        )
    require(
        raw_spacing_literal.search(bookmarks) is None,
        "Quran bookmarks must use IslamicSpacing tokens for layout spacing",
    )
    for source, label in (
        (notification_settings, "Notification settings"),
        (prayer_settings, "Prayer settings"),
        (hadith, "Hadith library"),
    ):
        require(
            raw_material_component.search(source) is None,
            f"{label} must use shared Islamic card/button components",
        )
    require(
        raw_spacing_literal.search(quran_downloads) is None,
        "Quran Downloads must use IslamicSpacing tokens for layout spacing",
    )
    require(
        raw_material_component.search(quran_reader) is None,
        "Quran Reader must use shared Islamic card surfaces",
    )
    require(
        "IslamicCard" in quran_reader and "IslamicSelectableCard" in quran_reader,
        "Quran Reader supplement and reciter selection must use shared card surfaces",
    )
    require(
        raw_material_component.search(surah_list) is None,
        "Surah list must remain free of ordinary raw Material card/button patterns",
    )
    require(
        raw_spacing_literal.search(surah_list) is None,
        "Surah list must use shared spacing tokens",
    )
    require(
        "MuslimSearchBar" in surah_list
        and "MuslimSegmentedControl" in surah_list
        and "MuslimHero" in surah_list
        and "MuslimProgressHeader" in surah_list,
        "Quran home must use V2 search, segmented discovery, continue-reading hero and progress hierarchy",
    )
    require(
        "TAB_SURAHS" in surah_list
        and "TAB_JUZ" in surah_list
        and "TAB_BOOKMARKS" in surah_list,
        "Quran home must retain Surah/Juz/Bookmarks segmented navigation",
    )
    require(
        "IslamicCard" in notification_settings
        and "IslamicPrimaryButton" in notification_settings
        and "IslamicSecondaryButton" in notification_settings,
        "Notification settings must use shared cards and actions",
    )
    require(
        "IslamicCard" in prayer_settings
        and "IslamicPrimaryButton" in prayer_settings
        and "IslamicSecondaryButton" in prayer_settings,
        "Prayer settings must use shared cards and actions",
    )
    require("IslamicCard" in hadith, "Hadith library must use the shared card surface")
    require(
        raw_spacing_literal.search(hadith) is None,
        "Hadith library must use IslamicSpacing tokens for ordinary layout spacing",
    )

    for source, label in (
        (accessibility_settings, "Accessibility settings"),
        (permissions_settings, "Permissions settings"),
        (about_settings, "About settings"),
        (privacy_settings, "Privacy settings"),
        (smart_devices_settings, "Smart devices settings"),
    ):
        require(
            raw_spacing_literal.search(source) is None,
            f"{label} must use IslamicSpacing tokens for layout spacing",
        )
    for source, label in (
        (accessibility_settings, "Accessibility settings"),
        (permissions_settings, "Permissions settings"),
        (about_settings, "About settings"),
    ):
        require(
            raw_material_component.search(source) is None,
            f"{label} must use shared Islamic card/button components",
        )
    require(
        "IslamicPrimaryButton" in permissions_settings,
        "Permissions settings must use the shared primary action",
    )
    require(
        "IslamicPrimaryButton" in smart_devices_settings,
        "Smart devices settings must use the shared primary action",
    )
    require(
        raw_material_component.search(home) is None,
        "Prayer home must use shared Islamic actions instead of raw Card/Button patterns",
    )
    require(
        "MuslimHero" in home
        and "MuslimGroup" in home
        and "MuslimOverflowMenu" in home,
        "Prayer home must use the V2 hero/group/overflow hierarchy",
    )
    require(
        "alert.volume" not in home,
        "Prayer home must not expose raw per-prayer volume percentages",
    )
    require(
        "MonthlyTimetable" in home and "Prayer.entries.forEach" in home,
        "Prayer home monthly mode must expose the complete all-prayer timetable",
    )
    require(
        raw_material_component.search(location) is None,
        "Location screen must use shared Islamic cards/actions",
    )
    require(
        raw_spacing_literal.search(location) is None,
        "Location screen must use IslamicSpacing tokens for layout spacing",
    )
    require(
        "IslamicListItem" in location
        and "IslamicPrimaryButton" in location
        and "IslamicSecondaryButton" in location,
        "Location screen must use shared list and primary/secondary actions",
    )
    require(
        raw_material_component.search(SETTINGS.read_text(encoding="utf-8")) is None,
        "Main settings must use shared Islamic card/button components",
    )
    require(
        raw_spacing_literal.search(SETTINGS.read_text(encoding="utf-8")) is None,
        "Main settings must use IslamicSpacing tokens for layout spacing",
    )
    require(
        "IslamicPrimaryButton" in SETTINGS.read_text(encoding="utf-8")
        and "IslamicSecondaryButton" in SETTINGS.read_text(encoding="utf-8"),
        "Main settings update actions must use shared primary/secondary actions",
    )

    for source, label in (
        (qibla, "Qibla"),
        (adhkar, "Adhkar"),
        (adhkar_settings, "Adhkar settings"),
        (tasbih, "Tasbih"),
        (ramadan, "Ramadan"),
        (habit_tracker, "Ramadan habit tracker"),
    ):
        require(
            raw_material_component.search(source) is None,
            f"{label} must remain free of ordinary raw Material card/button patterns",
        )
        require(
            raw_spacing_literal.search(source) is None,
            f"{label} must use IslamicSpacing tokens for ordinary layout spacing",
        )
    require(
        "IslamicPrimaryButton" in adhkar
        and "IslamicSecondaryButton" in adhkar
        and "IslamicCard" in adhkar,
        "Adhkar must use shared cards and primary/secondary reader actions",
    )
    require(
        "IslamicPrimaryButton" in adhkar_settings
        and "IslamicSecondaryButton" in adhkar_settings
        and "IslamicCard" in adhkar_settings,
        "Adhkar settings must use shared cards and actions",
    )

    # Transparency policy: ordinary feature/app surfaces must not paint Material
    # container roles or transparent clickable cards. The documented exceptions
    # below are preview/picker/navigation layers whose transparency is composited
    # by a dedicated opaque or glass parent.
    container_role = re.compile(
        r"MaterialTheme\.colorScheme\.(?:on)?(?:primary|secondary|tertiary)Container\b"
    )
    transparent_exceptions = {
        "feature/feature-settings/src/main/java/org/muslim/app/feature/settings/AppearanceScreen.kt",
        "feature/feature-adhkar/src/main/java/org/muslim/app/feature/adhkar/ui/HsvColorPicker.kt",
        "feature/feature-quran/src/main/java/org/muslim/app/feature/quran/ui/QuranReaderScreen.kt",
        "app/src/main/java/org/muslim/app/ui/MuslimApp.kt",
    }
    raw_card = re.compile(r"(?<![A-Za-z0-9_.])Card\(")
    native_button_exceptions = {
        "feature/feature-prayer-times/src/main/java/org/muslim/app/feature/prayertimes/notifications/AdhanAlarmActivity.kt",
    }
    policy_violations: list[str] = []
    for root_dir in (ROOT / "feature", ROOT / "app" / "src" / "main" / "java"):
        for path in root_dir.rglob("*.kt"):
            if "build" in path.parts:
                continue
            source_text = path.read_text(encoding="utf-8", errors="ignore")
            relative = str(path.relative_to(ROOT)).replace("\\", "/")
            if container_role.search(source_text):
                policy_violations.append(f"{relative}: Material container role")
            if raw_card.search(source_text):
                policy_violations.append(f"{relative}: raw Card surface")
            if (
                relative not in native_button_exceptions
                and raw_material_component.search(source_text)
            ):
                policy_violations.append(f"{relative}: raw Material button")
            if (
                relative not in transparent_exceptions
                and "Color.Transparent" in source_text
            ):
                policy_violations.append(f"{relative}: transparent surface")
    require(
        not policy_violations,
        "transparency policy violations (use glass tokens or document an allowlist entry): "
        + ", ".join(policy_violations),
    )

    print("Adaptive design-system, shared states, and token adoption verified.")


if __name__ == "__main__":
    main()
