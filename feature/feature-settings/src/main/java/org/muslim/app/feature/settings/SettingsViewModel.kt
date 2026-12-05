package org.muslim.app.feature.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.muslim.app.core.common.design.GlassTintOption
import org.muslim.app.core.common.design.MuslimAccentOption
import org.muslim.app.core.common.design.MuslimThemeMode
import org.muslim.app.core.datastore.AppPreferences
import org.muslim.app.core.datastore.AppPreferencesRepository
import org.muslim.app.core.datastore.SmartHomeBridgeSecretStore
import org.muslim.app.feature.settings.update.UpdateCheckScheduler
import org.muslim.app.feature.settings.update.UpdateChecker
import javax.inject.Inject

/**
 * App-wide settings hub (PROJECT_PROMPT.md §6 "وحدة الإعدادات العامة"):
 * language, reading and accessibility preferences persisted via
 * [AppPreferencesRepository] (core-datastore).
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val smartHomeBridgeSecretStore: SmartHomeBridgeSecretStore,
    private val updateChecker: UpdateChecker,
) : ViewModel() {

    private val initialAppearance = appPreferencesRepository.readThemeConfigSync()

    val preferences: StateFlow<AppPreferences> =
        appPreferencesRepository.preferences
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                AppPreferences(
                    themeMode = initialAppearance.mode,
                    glassTint = initialAppearance.glassTint,
                    accentColor = initialAppearance.accent,
                    accessibilityHighContrast = appPreferencesRepository.readHighContrastSync(),
                ),
            )

    fun setReduceAnimations(enabled: Boolean) = launch { appPreferencesRepository.setReduceAnimations(enabled) }

    fun setStartTab(route: String) = launch { appPreferencesRepository.setStartTab(route) }

    fun setTimeFormat24h(use24h: Boolean) = launch { appPreferencesRepository.setTimeFormat24h(use24h) }

    fun setAccessibilityReadingMode(enabled: Boolean) = launch {
        appPreferencesRepository.setAccessibilityReadingMode(enabled)
    }

    fun setAccessibilityHighContrast(enabled: Boolean) = launch {
        appPreferencesRepository.setAccessibilityHighContrast(enabled)
    }

    fun setThemeMode(mode: MuslimThemeMode) = launch {
        appPreferencesRepository.setThemeMode(mode)
    }

    fun setGlassTint(tint: GlassTintOption) = launch {
        appPreferencesRepository.setGlassTint(tint)
    }

    fun setAccentColor(accent: MuslimAccentOption) = launch {
        appPreferencesRepository.setAccentColor(accent)
    }

    /** Applies the curated Liquid Glass defaults without deleting any user data. */
    fun resetAppearance() = launch {
        appPreferencesRepository.setThemeMode(MuslimThemeMode.Default)
        appPreferencesRepository.setGlassTint(GlassTintOption.Default)
        appPreferencesRepository.setAccentColor(MuslimAccentOption.Default)
    }

    fun setVoiceNavigationEnabled(enabled: Boolean) = launch {
        appPreferencesRepository.setVoiceNavigationEnabled(enabled)
    }

    fun setWearCompanionEnabled(enabled: Boolean) = launch {
        appPreferencesRepository.setWearCompanionEnabled(enabled)
    }

    fun setSmartHomeBridgeEnabled(enabled: Boolean) = launch {
        appPreferencesRepository.setSmartHomeBridgeEnabled(enabled)
    }

    fun setSmartHomeBridgeEndpoint(endpoint: String) = launch {
        appPreferencesRepository.setSmartHomeBridgeEndpoint(endpoint)
    }

    fun saveSmartHomeBridgeToken(token: String) = launch {
        smartHomeBridgeSecretStore.save(token)
    }

    fun clearSmartHomeBridgeToken() = launch {
        smartHomeBridgeSecretStore.clear()
    }

    fun setMoreSectionOrder(order: List<String>) = launch { appPreferencesRepository.setMoreSectionOrder(order) }

    /**
     * Enables/disables the periodic update check (off by default). Turning it
     * on schedules the daily/weekly/monthly worker; turning it off cancels it.
     */
    fun setUpdateCheckEnabled(enabled: Boolean) = launch {
        appPreferencesRepository.setUpdateCheckEnabled(enabled)
        if (enabled) {
            UpdateCheckScheduler.schedule(context, preferences.value.updateCheckFrequency)
        } else {
            UpdateCheckScheduler.cancel(context)
        }
    }

    /** Changes the update-check cadence and re-anchors the periodic job. */
    fun setUpdateCheckFrequency(frequency: String) = launch {
        appPreferencesRepository.setUpdateCheckFrequency(frequency)
        if (preferences.value.updateCheckEnabled) {
            UpdateCheckScheduler.schedule(context, frequency)
        }
    }

    /** Changes the GitHub release channel used by update discovery. */
    fun setUpdateChannel(channel: String) = launch {
        appPreferencesRepository.setUpdateChannel(channel)
    }

    /** Enables automatic download of newly discovered releases. */
    fun setAutoUpdateEnabled(enabled: Boolean) = launch {
        appPreferencesRepository.setAutoUpdateEnabled(enabled)
    }

    /** Restricts automatic release downloads to Wi-Fi. */
    fun setAutoUpdateWifiOnly(enabled: Boolean) = launch {
        appPreferencesRepository.setAutoUpdateWifiOnly(enabled)
    }

    /** Result of the last manual "check now" run (null until one is done). */
    private val _updateCheckResult = MutableStateFlow<UpdateChecker.Result?>(null)
    val updateCheckResult: StateFlow<UpdateChecker.Result?> = _updateCheckResult.asStateFlow()

    /** Human-readable failure detail of the last manual check (null on success). */
    private val _updateCheckError = MutableStateFlow<String?>(null)
    val updateCheckError: StateFlow<String?> = _updateCheckError.asStateFlow()

    /** Prevents duplicate manual checks and drives the Settings progress UI. */
    private val _isCheckingForUpdates = MutableStateFlow(false)
    val isCheckingForUpdates: StateFlow<Boolean> = _isCheckingForUpdates.asStateFlow()

    /**
     * Runs an immediate check against the GitHub releases page. When a newer
     * version exists the update-available notification is posted; the caller
     * (settings screen) opens the update screen for the details. Failures are
     * surfaced with the underlying reason instead of crashing the screen.
     */
    fun checkForUpdatesNow() {
        if (_isCheckingForUpdates.value) return
        viewModelScope.launch {
            _isCheckingForUpdates.value = true
            _updateCheckResult.value = null
            _updateCheckError.value = null
            try {
                runCatching { updateChecker.checkAndNotify() }
                    .onSuccess { result ->
                        _updateCheckResult.value = result
                        if (result !is UpdateChecker.Result.Unavailable) {
                            appPreferencesRepository.setLastUpdateCheck(System.currentTimeMillis())
                        }
                    }
                    .onFailure { e ->
                        _updateCheckError.value = e.message?.takeIf { it.isNotBlank() }
                            ?: e.javaClass.simpleName
                    }
            } finally {
                _isCheckingForUpdates.value = false
            }
        }
    }

    /** Clears the last manual-check error (after the UI consumed it). */
    fun consumeUpdateCheckError() {
        _updateCheckError.value = null
    }

    /** Clears the last manual-check result (after the UI consumed it). */
    fun consumeUpdateCheckResult() {
        _updateCheckResult.value = null
    }

    /**
     * Suspends until the new language is persisted, so the caller can safely
     * recreate the activity afterwards without a read race.
     */
    suspend fun setLanguage(languageCode: String) = appPreferencesRepository.setLanguage(languageCode)

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
