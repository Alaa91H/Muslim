package org.muslim.app.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.muslim.app.core.datastore.AppPreferences
import org.muslim.app.feature.settings.R
import org.muslim.app.feature.settings.update.formatCheckDate
import org.muslim.app.core.designsystem.IslamicIconSize
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.ui.theme.GlassAlertDialog
import org.muslim.app.core.ui.theme.IslamicCard
import org.muslim.app.core.ui.theme.IslamicPrimaryButton
import org.muslim.app.core.ui.theme.IslamicSecondaryButton
import org.muslim.app.core.ui.theme.MuslimEmptyState
import org.muslim.app.core.ui.theme.MuslimScreen
import org.muslim.app.core.ui.theme.MuslimSearchBar
import org.muslim.app.core.ui.theme.LocalMuslimMotionPreferences
import org.muslim.app.core.ui.theme.MuslimSettingsItem
import org.muslim.app.core.ui.theme.MuslimSplitButton
import org.muslim.app.core.ui.theme.MuslimSplitButtonOption
import org.muslim.app.core.ui.theme.MuslimTopBar
import org.muslim.app.core.ui.theme.muslimSettingsCardColor

/** A user-selectable UI language (PROJECT_PROMPT.md §5). */
private data class LanguageOption(
    val code: String,
    val label: String,
)

/**
 * All UI languages the APK ships resources for, in native names, with the
 * System option pinned first. Uses [android.content.res.AssetManager.locales]
 * (the merged set of every `values-*` folder across all modules) so the list
 * always matches exactly what the app can actually display and stays correct
 * whenever a new locale folder is added.
 */
@Composable
private fun rememberLanguageOptions(): List<LanguageOption> {
    val context = LocalContext.current
    val systemLabel = stringResource(R.string.settings_language_system)
    return remember(context, systemLabel) {
        val system = LanguageOption(AppPreferences.SYSTEM_LANGUAGE, systemLabel)
        val bundled = context.assets.locales
            .mapNotNull { tag -> runCatching { Locale.forLanguageTag(tag) }.getOrNull() }
            .filter { it.language.isNotBlank() && it.language != "und" && it.language != "zz" }
            .distinctBy { it.toLanguageTag() }
            .map { locale ->
                LanguageOption(locale.toLanguageTag(), locale.getDisplayName(locale))
            }
            .sortedBy { it.label.lowercase() }
        listOf(system) + bundled
    }
}

/** A selectable start (default) tab shown when the app opens. */
private data class StartTabOption(val route: String, val labelRes: Int)

private val startTabOptions = listOf(
    StartTabOption("home", R.string.settings_start_home),
    StartTabOption("quran", R.string.settings_start_quran),
    StartTabOption("qibla", R.string.settings_start_qibla),
    StartTabOption("more", R.string.settings_start_more),
)

/** The app-wide clock system: 12-hour (default) or 24-hour. */
private data class TimeFormatOption(val use24h: Boolean, val labelRes: Int)

private val timeFormatOptions = listOf(
    TimeFormatOption(false, R.string.settings_time_12),
    TimeFormatOption(true, R.string.settings_time_24),
)

private data class SettingsSearchEntry(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/**
 * Central settings hub (PROJECT_PROMPT.md §6 "وحدة الإعدادات العامة").
 * Cross-feature sections (prayer & adhan) are reached via app-level
 * navigation so this module never depends on another feature module.
 */
@Suppress("LongMethod")
@Composable
fun SettingsScreen(
    onOpenPrayerSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onLanguageChanged: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenMoreOrder: () -> Unit = {},
    /** Opens the in-app update screen (changelog + download). */
    onOpenUpdates: () -> Unit = {},
    /** Opens the Liquid Glass appearance studio (mode, glass tint and accent). */
    onOpenAppearance: () -> Unit = {},
    /** Opens local reading, contrast, TalkBack and optional voice-navigation settings. */
    onOpenAccessibility: () -> Unit = {},
    /** Opens optional Android Auto, Wear OS and home-automation bridge settings. */
    onOpenSmartDevices: () -> Unit = {},
    /** Opens Quran recitation download/storage management. */
    onOpenDownloads: () -> Unit = {},
    /** Opens Scholar Library content packs and study backup management. */
    onOpenScholarDataManager: () -> Unit = {},
    /** Back affordance when opened as a sub-screen (from the More hub). */
    onBack: (() -> Unit)? = null,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val updateCheckResult by viewModel.updateCheckResult.collectAsStateWithLifecycle()
    val updateCheckError by viewModel.updateCheckError.collectAsStateWithLifecycle()
    val isCheckingForUpdates by viewModel.isCheckingForUpdates.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    // Accordion: sections start collapsed; tapping one expands it and collapses
    // the previously expanded section (single expanded card at a time).
    var expandedSection by rememberSaveable { mutableStateOf<String?>(null) }

    var settingsQuery by rememberSaveable { mutableStateOf("") }

    // One-time confirmation before background update downloads are enabled.
    var confirmAutoUpdate by remember { mutableStateOf(false) }
    val toggleOn = stringResource(R.string.settings_toggle_on)
    val toggleOff = stringResource(R.string.settings_toggle_off)
    fun toggleOptions(current: Boolean, onChange: (Boolean) -> Unit) = listOf(
        MuslimSplitButtonOption(
            id = "on",
            label = toggleOn,
            selected = current,
            onClick = { onChange(true) },
        ),
        MuslimSplitButtonOption(
            id = "off",
            label = toggleOff,
            selected = !current,
            onClick = { onChange(false) },
        ),
    )

    // Every locale the APK ships resources for, shown in its own native name
    // (System first). Built once per composition from the merged assets.
    val languageOptions = rememberLanguageOptions()
    fun toggleSection(section: SettingsSection) {
        expandedSection = if (expandedSection == section.name) null else section.name
    }

    fun openSectionFromSearch(section: SettingsSection) {
        settingsQuery = ""
        expandedSection = section.name
    }

    val searchEntries = listOf(
        SettingsSearchEntry(
            stringResource(R.string.settings_section_start),
            Icons.Filled.Home,
        ) { openSectionFromSearch(SettingsSection.Start) },
        SettingsSearchEntry(
            stringResource(R.string.settings_section_time_format),
            Icons.Filled.Schedule,
        ) { openSectionFromSearch(SettingsSection.TimeFormat) },
        SettingsSearchEntry(
            stringResource(R.string.settings_section_language),
            Icons.Filled.Language,
        ) { openSectionFromSearch(SettingsSection.Language) },
        SettingsSearchEntry(
            stringResource(R.string.appearance_title),
            Icons.Filled.Palette,
            onOpenAppearance,
        ),
        SettingsSearchEntry(
            stringResource(R.string.settings_more_order),
            Icons.Filled.ExpandLess,
            onOpenMoreOrder,
        ),
        SettingsSearchEntry(
            stringResource(R.string.settings_prayer_section),
            Icons.Filled.Schedule,
            onOpenPrayerSettings,
        ),
        SettingsSearchEntry(
            stringResource(R.string.settings_notifications),
            Icons.Filled.NotificationsActive,
            onOpenNotifications,
        ),
        SettingsSearchEntry(
            stringResource(R.string.settings_permissions),
            Icons.Filled.Lock,
            onOpenPermissions,
        ),
        SettingsSearchEntry(
            stringResource(R.string.accessibility_title),
            Icons.Filled.Visibility,
            onOpenAccessibility,
        ),
        SettingsSearchEntry(
            stringResource(R.string.settings_smart_devices),
            Icons.Filled.Settings,
            onOpenSmartDevices,
        ),
        SettingsSearchEntry(
            stringResource(R.string.settings_quran_downloads),
            Icons.Filled.Download,
            onOpenDownloads,
        ),
        SettingsSearchEntry(
            stringResource(R.string.settings_scholar_data),
            Icons.Filled.Settings,
            onOpenScholarDataManager,
        ),
        SettingsSearchEntry(
            stringResource(R.string.settings_section_updates),
            Icons.Filled.SystemUpdate,
        ) { openSectionFromSearch(SettingsSection.Updates) },
        SettingsSearchEntry(
            stringResource(R.string.settings_privacy),
            Icons.Filled.PrivacyTip,
            onOpenPrivacy,
        ),
        SettingsSearchEntry(
            stringResource(R.string.settings_about),
            Icons.Filled.Info,
            onOpenAbout,
        ),
    )

    MuslimScreen(
        modifier = modifier,
        topBar = {
            MuslimTopBar(
                title = stringResource(R.string.settings_title),
                onNavigateBack = onBack,
                navigationContentDescription = if (onBack != null) {
                    stringResource(R.string.settings_back)
                } else {
                    null
                },
            )
        },
    ) {
        if (confirmAutoUpdate) {
            GlassAlertDialog(
                                onDismissRequest = { confirmAutoUpdate = false },
                title = { Text(stringResource(R.string.settings_auto_update_confirm_title)) },
                text = { Text(stringResource(R.string.settings_auto_update_confirm_body)) },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.setAutoUpdateEnabled(true)
                        confirmAutoUpdate = false
                    }) {
                        Text(stringResource(R.string.settings_auto_update_confirm))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmAutoUpdate = false }) {
                        Text(stringResource(R.string.settings_cancel))
                    }
                },
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
            MuslimSearchBar(
                query = settingsQuery,
                onQueryChange = { settingsQuery = it },
                placeholder = stringResource(R.string.settings_search_hint),
                clearContentDescription = stringResource(R.string.settings_search_clear),
                modifier = Modifier.padding(
                    horizontal = IslamicSpacing.PageHorizontal,
                    vertical = IslamicSpacing.Small,
                ),
            )
            if (settingsQuery.isBlank()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = IslamicSpacing.PageHorizontal,
                        vertical = IslamicSpacing.Compact,
                    ),
                    verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
                ) {
            item(key = SettingsSection.Appearance.name) {
                SectionCard(
                    title = stringResource(R.string.appearance_title),
                    icon = Icons.Filled.Palette,
                    expanded = expandedSection == SettingsSection.Appearance.name,
                    onToggle = { toggleSection(SettingsSection.Appearance) },
                ) {
                    MuslimSettingsItem(
                        title = stringResource(R.string.appearance_title),
                        supportingText = stringResource(R.string.appearance_summary),
                        icon = Icons.Filled.Palette,
                        onClick = onOpenAppearance,
                        trailing = { Chevron() },
                    )
                }
            }

            item(key = SettingsSection.Start.name) {
                SectionCard(
                    title = stringResource(R.string.settings_section_start),
                    icon = Icons.Filled.Home,
                    expanded = expandedSection == SettingsSection.Start.name,
                    onToggle = { toggleSection(SettingsSection.Start) },
                ) {
                    val selectedStartLabel = stringResource(
                        startTabOptions.firstOrNull { it.route == preferences.startTab }?.labelRes
                            ?: R.string.settings_start_home,
                    )
                    MuslimSplitButton(
                        title = stringResource(R.string.settings_section_start),
                        value = selectedStartLabel,
                        icon = Icons.Filled.Home,
                        menuOptions = startTabOptions.map { option ->
                            MuslimSplitButtonOption(
                                id = option.route,
                                label = stringResource(option.labelRes),
                                selected = preferences.startTab == option.route,
                                onClick = { viewModel.setStartTab(option.route) },
                            )
                        },
                        menuContentDescription = stringResource(R.string.settings_more_options),
                        openMenuOnPrimaryClick = true,
                        onPrimaryClick = {},
                        modifier = Modifier.padding(
                            horizontal = IslamicSpacing.Medium,
                            vertical = IslamicSpacing.XSmall,
                        ),
                    )
                }
            }

            item(key = SettingsSection.TimeFormat.name) {
                SectionCard(
                    title = stringResource(R.string.settings_section_time_format),
                    icon = Icons.Filled.Schedule,
                    expanded = expandedSection == SettingsSection.TimeFormat.name,
                    onToggle = { toggleSection(SettingsSection.TimeFormat) },
                ) {
                    val selectedTimeLabel = stringResource(
                        timeFormatOptions.firstOrNull { it.use24h == preferences.timeFormat24h }?.labelRes
                            ?: R.string.settings_time_12,
                    )
                    MuslimSplitButton(
                        title = stringResource(R.string.settings_section_time_format),
                        value = selectedTimeLabel,
                        icon = Icons.Filled.Schedule,
                        menuOptions = timeFormatOptions.map { option ->
                            MuslimSplitButtonOption(
                                id = option.use24h.toString(),
                                label = stringResource(option.labelRes),
                                selected = preferences.timeFormat24h == option.use24h,
                                onClick = { viewModel.setTimeFormat24h(option.use24h) },
                            )
                        },
                        menuContentDescription = stringResource(R.string.settings_more_options),
                        openMenuOnPrimaryClick = true,
                        onPrimaryClick = {},
                        modifier = Modifier.padding(
                            horizontal = IslamicSpacing.Medium,
                            vertical = IslamicSpacing.XSmall,
                        ),
                    )
                }
            }

            item(key = SettingsSection.Language.name) {
                SectionCard(
                    title = stringResource(R.string.settings_section_language),
                    icon = Icons.Filled.Language,
                    expanded = expandedSection == SettingsSection.Language.name,
                    onToggle = { toggleSection(SettingsSection.Language) },
                ) {
                    val selectedLanguageLabel = languageOptions
                        .firstOrNull { it.code == preferences.languageCode }
                        ?.label
                        ?: stringResource(R.string.settings_language_system)
                    MuslimSplitButton(
                        title = stringResource(R.string.settings_section_language),
                        value = selectedLanguageLabel,
                        icon = Icons.Filled.Language,
                        menuOptions = languageOptions.map { option ->
                            MuslimSplitButtonOption(
                                id = option.code,
                                label = option.label,
                                selected = preferences.languageCode == option.code,
                                onClick = {
                                    scope.launch {
                                        viewModel.setLanguage(option.code)
                                        onLanguageChanged()
                                    }
                                },
                            )
                        },
                        menuContentDescription = stringResource(R.string.settings_more_options),
                        openMenuOnPrimaryClick = true,
                        onPrimaryClick = {},
                        modifier = Modifier.padding(
                            horizontal = IslamicSpacing.Medium,
                            vertical = IslamicSpacing.XSmall,
                        ),
                    )
                }
            }

            item(key = SettingsSection.More.name) {
                SectionCard(
                    title = stringResource(R.string.settings_section_more),
                    icon = Icons.Filled.ExpandLess,
                    expanded = expandedSection == SettingsSection.More.name,
                    onToggle = { toggleSection(SettingsSection.More) },
                ) {
                    MuslimSettingsItem(
                        title = stringResource(R.string.settings_more_order),
                        supportingText = stringResource(R.string.settings_more_order_desc),
                        icon = Icons.Filled.ExpandLess,
                        onClick = onOpenMoreOrder,
                        trailing = { Chevron() },
                    )
                }
            }

            item(key = SettingsSection.Prayer.name) {
                SectionCard(
                    title = stringResource(R.string.settings_section_prayer),
                    icon = Icons.Filled.NotificationsActive,
                    expanded = expandedSection == SettingsSection.Prayer.name,
                    onToggle = { toggleSection(SettingsSection.Prayer) },
                ) {
                    MuslimSettingsItem(
                        title = stringResource(R.string.settings_prayer_section),
                        supportingText = stringResource(R.string.settings_prayer_section_desc),
                        icon = Icons.Filled.Schedule,
                        onClick = onOpenPrayerSettings,
                        trailing = { Chevron() },
                    )
                }
            }

            item(key = SettingsSection.Managers.name) {
                SectionCard(
                    title = stringResource(R.string.settings_section_managers),
                    icon = Icons.Filled.Lock,
                    expanded = expandedSection == SettingsSection.Managers.name,
                    onToggle = { toggleSection(SettingsSection.Managers) },
                ) {
                    MuslimSettingsItem(
                        title = stringResource(R.string.settings_notifications),
                        supportingText = stringResource(R.string.settings_notifications_desc),
                        icon = Icons.Filled.NotificationsActive,
                        onClick = onOpenNotifications,
                        trailing = { Chevron() },
                    )
                    MuslimSettingsItem(
                        title = stringResource(R.string.settings_permissions),
                        supportingText = stringResource(R.string.settings_permissions_desc),
                        icon = Icons.Filled.Lock,
                        onClick = onOpenPermissions,
                        trailing = { Chevron() },
                    )
                    MuslimSettingsItem(
                        title = stringResource(R.string.accessibility_title),
                        supportingText = stringResource(R.string.accessibility_intro),
                        icon = Icons.Filled.Visibility,
                        onClick = onOpenAccessibility,
                        trailing = { Chevron() },
                    )
                    MuslimSettingsItem(
                        title = stringResource(R.string.settings_smart_devices),
                        supportingText = stringResource(R.string.settings_smart_devices_desc),
                        icon = Icons.Filled.Settings,
                        onClick = onOpenSmartDevices,
                        trailing = { Chevron() },
                    )
                }
            }

            item(key = SettingsSection.Updates.name) {
                SectionCard(
                    title = stringResource(R.string.settings_section_updates),
                    icon = Icons.Filled.SystemUpdate,
                    expanded = expandedSection == SettingsSection.Updates.name,
                    onToggle = { toggleSection(SettingsSection.Updates) },
                ) {
                    MuslimSplitButton(
                        title = stringResource(R.string.settings_updates_check),
                        supportingText = stringResource(R.string.settings_updates_check_desc),
                        icon = Icons.Filled.SystemUpdate,
                        value = if (preferences.updateCheckEnabled) toggleOn else toggleOff,
                        menuOptions = toggleOptions(
                            preferences.updateCheckEnabled,
                            viewModel::setUpdateCheckEnabled,
                        ),
                        menuContentDescription = stringResource(R.string.settings_more_options),
                        onPrimaryClick = {
                            viewModel.setUpdateCheckEnabled(!preferences.updateCheckEnabled)
                        },
                        modifier = Modifier.padding(
                            horizontal = IslamicSpacing.Medium,
                            vertical = IslamicSpacing.XSmall,
                        ),
                    )
                    if (preferences.updateCheckEnabled) {
                        MuslimSplitButton(
                            title = stringResource(R.string.settings_auto_update),
                            supportingText = stringResource(R.string.settings_auto_update_desc),
                            icon = Icons.Filled.Download,
                            value = if (preferences.autoUpdateEnabled) toggleOn else toggleOff,
                            menuOptions = toggleOptions(preferences.autoUpdateEnabled) { enabled ->
                                if (enabled) {
                                    confirmAutoUpdate = true
                                } else {
                                    viewModel.setAutoUpdateEnabled(false)
                                }
                            },
                            menuContentDescription = stringResource(R.string.settings_more_options),
                            onPrimaryClick = {
                                if (preferences.autoUpdateEnabled) {
                                    viewModel.setAutoUpdateEnabled(false)
                                } else {
                                    confirmAutoUpdate = true
                                }
                            },
                            modifier = Modifier.padding(
                                horizontal = IslamicSpacing.Medium,
                                vertical = IslamicSpacing.XSmall,
                            ),
                        )
                        if (preferences.autoUpdateEnabled) {
                            MuslimSplitButton(
                                title = stringResource(R.string.settings_auto_update_wifi_only),
                                supportingText = stringResource(R.string.settings_auto_update_wifi_only_desc),
                                icon = Icons.Filled.Download,
                                value = if (preferences.autoUpdateWifiOnly) toggleOn else toggleOff,
                                menuOptions = toggleOptions(
                                    preferences.autoUpdateWifiOnly,
                                    viewModel::setAutoUpdateWifiOnly,
                                ),
                                menuContentDescription = stringResource(R.string.settings_more_options),
                                onPrimaryClick = {
                                    viewModel.setAutoUpdateWifiOnly(!preferences.autoUpdateWifiOnly)
                                },
                                modifier = Modifier.padding(
                                    horizontal = IslamicSpacing.Medium,
                                    vertical = IslamicSpacing.XSmall,
                                ),
                            )
                        }
                        val selectedChannel = updateChannelOptions.firstOrNull {
                            it.channel == preferences.updateChannel
                        } ?: updateChannelOptions.first()
                        MuslimSplitButton(
                            title = stringResource(R.string.settings_updates_channel),
                            supportingText = stringResource(
                                if (preferences.updateChannel == AppPreferences.UPDATE_CHANNEL_BETA) {
                                    R.string.settings_updates_channel_beta_desc
                                } else {
                                    R.string.settings_updates_channel_stable_desc
                                },
                            ),
                            icon = Icons.Filled.SystemUpdate,
                            value = stringResource(selectedChannel.labelRes),
                            menuOptions = updateChannelOptions.map { option ->
                                MuslimSplitButtonOption(
                                    id = option.channel,
                                    label = stringResource(option.labelRes),
                                    selected = preferences.updateChannel == option.channel,
                                    onClick = { viewModel.setUpdateChannel(option.channel) },
                                )
                            },
                            menuContentDescription = stringResource(R.string.settings_more_options),
                            openMenuOnPrimaryClick = true,
                            onPrimaryClick = {},
                            modifier = Modifier.padding(
                                horizontal = IslamicSpacing.Medium,
                                vertical = IslamicSpacing.XSmall,
                            ),
                        )

                        val selectedFrequency = updateFrequencyOptions.firstOrNull {
                            it.frequency == preferences.updateCheckFrequency
                        } ?: updateFrequencyOptions.first()
                        MuslimSplitButton(
                            title = stringResource(R.string.settings_updates_frequency),
                            icon = Icons.Filled.Schedule,
                            value = stringResource(selectedFrequency.labelRes),
                            menuOptions = updateFrequencyOptions.map { option ->
                                MuslimSplitButtonOption(
                                    id = option.frequency,
                                    label = stringResource(option.labelRes),
                                    selected = preferences.updateCheckFrequency == option.frequency,
                                    onClick = { viewModel.setUpdateCheckFrequency(option.frequency) },
                                )
                            },
                            menuContentDescription = stringResource(R.string.settings_more_options),
                            openMenuOnPrimaryClick = true,
                            onPrimaryClick = {},
                            modifier = Modifier.padding(
                                horizontal = IslamicSpacing.Medium,
                                vertical = IslamicSpacing.XSmall,
                            ),
                        )
                        Spacer(Modifier.height(IslamicSpacing.Small))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.XSmall),
                        horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
                    ) {
                        IslamicSecondaryButton(
                            onClick = viewModel::checkForUpdatesNow,
                            enabled = !isCheckingForUpdates,
                            modifier = Modifier.weight(1f),
                        ) {
                            if (isCheckingForUpdates) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(IslamicIconSize.Supporting),
                                    strokeWidth = 2.dp,
                                )
                                Spacer(Modifier.width(IslamicSpacing.Small))
                                Text(stringResource(R.string.settings_updates_checking))
                            } else {
                                Text(stringResource(R.string.settings_updates_check_now))
                            }
                        }
                        IslamicPrimaryButton(
                            onClick = onOpenUpdates,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(R.string.settings_updates_open))
                        }
                    }
                    if (preferences.lastUpdateCheckEpoch > 0L) {
                        Text(
                            text = stringResource(
                                R.string.settings_updates_last_successful,
                                formatCheckDate(preferences.lastUpdateCheckEpoch),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.XSmall),
                        )
                    }
                    when (updateCheckResult) {
                        is org.muslim.app.feature.settings.update.UpdateChecker.Result.UpdateAvailable -> {
                            val release = (updateCheckResult as org.muslim.app.feature.settings.update.UpdateChecker.Result.UpdateAvailable).release
                            Text(
                                text = stringResource(R.string.settings_updates_found, release.version),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.XSmall),
                            )
                            LaunchedEffect(updateCheckResult) {
                                viewModel.consumeUpdateCheckResult()
                                onOpenUpdates()
                            }
                        }
                        is org.muslim.app.feature.settings.update.UpdateChecker.Result.UpToDate -> {
                            Text(
                                text = stringResource(R.string.settings_updates_latest),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.XSmall),
                            )
                            LaunchedEffect(updateCheckResult) {
                                viewModel.consumeUpdateCheckResult()
                            }
                        }
                        is org.muslim.app.feature.settings.update.UpdateChecker.Result.Unavailable -> {
                            Text(
                                text = stringResource(R.string.settings_updates_error),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.XSmall),
                            )
                            updateCheckError?.let { message ->
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = IslamicSpacing.Medium, vertical = IslamicSpacing.XSmall),
                                )
                            }
                            LaunchedEffect(updateCheckResult) {
                                viewModel.consumeUpdateCheckResult()
                                viewModel.consumeUpdateCheckError()
                            }
                        }
                        null -> Unit
                    }
                }
            }

            item(key = SettingsSection.Storage.name) {
                SectionCard(
                    title = stringResource(R.string.settings_section_storage),
                    icon = Icons.Filled.Download,
                    expanded = expandedSection == SettingsSection.Storage.name,
                    onToggle = { toggleSection(SettingsSection.Storage) },
                ) {
                    MuslimSettingsItem(
                        title = stringResource(R.string.settings_quran_downloads),
                        supportingText = stringResource(R.string.settings_quran_downloads_desc),
                        icon = Icons.Filled.Download,
                        onClick = onOpenDownloads,
                        trailing = { Chevron() },
                    )
                    MuslimSettingsItem(
                        title = stringResource(R.string.settings_scholar_data),
                        supportingText = stringResource(R.string.settings_scholar_data_desc),
                        icon = Icons.Filled.Settings,
                        onClick = onOpenScholarDataManager,
                        trailing = { Chevron() },
                    )
                }
            }

            item(key = SettingsSection.Data.name) {
                SectionCard(
                    title = stringResource(R.string.settings_section_data),
                    icon = Icons.Filled.PrivacyTip,
                    expanded = expandedSection == SettingsSection.Data.name,
                    onToggle = { toggleSection(SettingsSection.Data) },
                ) {
                    MuslimSettingsItem(
                        title = stringResource(R.string.settings_privacy),
                        supportingText = stringResource(R.string.settings_privacy_desc),
                        icon = Icons.Filled.PrivacyTip,
                        onClick = onOpenPrivacy,
                        trailing = { Chevron() },
                    )
                }
            }

                item(key = SettingsSection.About.name) {
                    SectionCard(
                        title = stringResource(R.string.settings_section_about),
                        icon = Icons.Filled.Info,
                        expanded = expandedSection == SettingsSection.About.name,
                        onToggle = { toggleSection(SettingsSection.About) },
                    ) {
                        MuslimSettingsItem(
                            title = stringResource(R.string.settings_about),
                            supportingText = stringResource(R.string.settings_about_desc),
                            icon = Icons.Filled.Info,
                            onClick = onOpenAbout,
                            trailing = { Chevron() },
                        )
                    }
                }
            }
            } else {
                SettingsSearchResults(
                    query = settingsQuery,
                    entries = searchEntries,
                )
            }
        }
    }
}

@Composable
private fun SettingsSearchResults(
    query: String,
    entries: List<SettingsSearchEntry>,
) {
    val results = remember(query, entries) {
        entries.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }
    if (results.isEmpty()) {
        MuslimEmptyState(
            title = stringResource(R.string.settings_search_empty),
            icon = Icons.Filled.Settings,
            modifier = Modifier.padding(IslamicSpacing.Large),
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = IslamicSpacing.PageHorizontal,
            vertical = IslamicSpacing.Compact,
        ),
        verticalArrangement = Arrangement.spacedBy(IslamicSpacing.XSmall),
    ) {
        items(results, key = { it.label }) { entry ->
            MuslimSettingsItem(
                title = entry.label,
                icon = entry.icon,
                onClick = entry.onClick,
                trailing = { Chevron() },
            )
        }
    }
}

/** One collapsible settings card: header toggles, content below. */
@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    IslamicCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = muslimSettingsCardColor(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(
                    horizontal = IslamicSpacing.Medium,
                    vertical = IslamicSpacing.Compact,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(IslamicIconSize.Standard),
            )
            Spacer(Modifier.width(IslamicSpacing.Compact))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = if (LocalMuslimMotionPreferences.current.reduceMotion) EnterTransition.None else expandVertically(),
            exit = if (LocalMuslimMotionPreferences.current.reduceMotion) ExitTransition.None else shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = IslamicSpacing.Small),
            ) {
                content()
            }
        }
    }
}

/** The settings sections shown as accordion cards (one expanded at a time). */
private enum class SettingsSection(val titleRes: Int) {
    Appearance(R.string.appearance_title),
    Start(R.string.settings_section_start),
    TimeFormat(R.string.settings_section_time_format),
    Language(R.string.settings_section_language),
    More(R.string.settings_section_more),
    Prayer(R.string.settings_section_prayer),
    Managers(R.string.settings_section_managers),
    Updates(R.string.settings_section_updates),
    Storage(R.string.settings_section_storage),
    Data(R.string.settings_section_data),
    About(R.string.settings_section_about),
}

/** Update-check cadence options (see [org.muslim.app.core.datastore.AppPreferences]). */
private data class UpdateFrequencyOption(val frequency: String, val labelRes: Int)

private val updateFrequencyOptions = listOf(
    UpdateFrequencyOption(AppPreferences.UPDATE_CHECK_DAILY, R.string.settings_updates_daily),
    UpdateFrequencyOption(AppPreferences.UPDATE_CHECK_WEEKLY, R.string.settings_updates_weekly),
    UpdateFrequencyOption(AppPreferences.UPDATE_CHECK_MONTHLY, R.string.settings_updates_monthly),
)

/** Release channels: stable-only or beta-inclusive. */
private data class UpdateChannelOption(val channel: String, val labelRes: Int)

private val updateChannelOptions = listOf(
    UpdateChannelOption(AppPreferences.UPDATE_CHANNEL_STABLE, R.string.settings_updates_channel_stable),
    UpdateChannelOption(AppPreferences.UPDATE_CHANNEL_BETA, R.string.settings_updates_channel_beta),
)

@Composable
private fun Chevron() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
