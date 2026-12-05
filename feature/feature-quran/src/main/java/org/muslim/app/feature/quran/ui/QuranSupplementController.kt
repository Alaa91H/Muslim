package org.muslim.app.feature.quran.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.muslim.app.feature.quran.data.OfficialQuranTextSource
import org.muslim.app.feature.quran.data.QuranCastSupplementSelector
import org.muslim.app.feature.quran.data.QuranCastSupplements
import org.muslim.app.feature.quran.data.QuranPrefsRepository
import org.muslim.app.feature.quran.data.QuranSupplementRepository
import org.muslim.app.feature.quran.data.quranEncArabicMuyassarSource
import org.muslim.app.feature.quran.data.quranEncUzbekMuyassarSource
import org.muslim.app.feature.quran.domain.Ayah
import org.muslim.app.feature.quran.domain.TafsirEntry
import org.muslim.app.feature.quran.domain.selectQuranTextLanguage

/**
 * The one tafsir source the reader offers for a given UI language. Arabic is
 * the default; Uzbek is selected only for an Uzbek interface. UI and tests use
 * this pure function so the choice is never reimplemented in a screen.
 */
internal fun recommendedTafsirSource(appLanguage: String): OfficialQuranTextSource =
    if (appLanguage.substringBefore('-').equals("uz", ignoreCase = true)) {
        quranEncUzbekMuyassarSource()
    } else {
        quranEncArabicMuyassarSource()
    }

/** The only source the current interface may display; legacy packs stay hidden. */
internal fun visibleTafsirSource(appLanguage: String, installed: List<String>): String? =
    recommendedTafsirSource(appLanguage).storageKey.takeIf { it in installed }

/** A tap wins until the matching persisted value arrives. */
internal fun effectiveSupplementEnabled(persisted: Boolean, pending: Boolean?): Boolean =
    pending ?: persisted

internal const val QURAN_SURAH_COUNT = 114

/** Single-source state consumed by the one-button install sheet and reader. */
data class QuranTafsirUiState(
    val sourceTitle: String = "",
    val sourceLanguageTag: String = "ar",
    val attribution: String = "",
    val sourceUrl: String = "",
    val installed: Boolean = false,
    val enabled: Boolean = false,
    val downloading: Boolean = false,
    val completedSurahs: Int = 0,
    val error: String? = null,
)

/** Pure projection of the one-source install state, kept testable off-device. */
internal fun resolveTafsirUiState(
    appLanguage: String,
    installed: List<String>,
    enabled: Boolean,
    download: QuranReaderTafsirDownloadState,
): QuranTafsirUiState {
    val source = recommendedTafsirSource(appLanguage)
    val activeDownload = download.downloading?.takeIf { it.storageKey == source.storageKey }
    val completed = download.completedSource?.takeIf { it.storageKey == source.storageKey }
    return QuranTafsirUiState(
        sourceTitle = source.title,
        sourceLanguageTag = source.languageTag,
        attribution = source.sourceAttribution,
        sourceUrl = source.sourceUrl,
        installed = source.storageKey in installed || completed != null,
        enabled = if (source.storageKey in installed) enabled else completed != null,
        downloading = activeDownload != null,
        completedSurahs = when {
            activeDownload != null -> download.completedSurahs
            completed != null -> QURAN_SURAH_COUNT
            else -> 0
        },
        error = download.error
            ?.takeIf { download.failedSource?.storageKey == source.storageKey }
            ?.takeUnless { source.storageKey in installed },
    )
}

private data class QuranSupplementRequest(
    val ayah: Ayah?,
    val enabled: Boolean,
    val language: String,
    val appLanguage: String,
    val tafsirSource: String?,
)

private data class QuranCastSupplementRequest(
    val globalAyah: Int?,
    val enabled: Boolean,
    val language: String,
    val appLanguage: String,
)

/** Owns the single tafsir source, its one-button install state and visibility. */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
internal class QuranSupplementController(
    private val repository: QuranSupplementRepository,
    private val preferences: QuranPrefsRepository,
    private val scope: CoroutineScope,
    supplementAyah: StateFlow<Ayah?>,
    playingGlobalAyah: StateFlow<Int?>,
) {
    private val appLanguage = MutableStateFlow(java.util.Locale.getDefault().language)

    /** Optimistic switch value so the panel opens/closes on tap, not after DataStore. */
    private val pendingSupplementEnabled = MutableStateFlow<Boolean?>(null)

    val supplementEnabled: StateFlow<Boolean> = combine(
        preferences.supplementEnabled,
        pendingSupplementEnabled,
    ) { persisted, pending -> effectiveSupplementEnabled(persisted, pending) }
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        scope.launch {
            preferences.supplementEnabled.collect { persisted ->
                if (pendingSupplementEnabled.value == persisted) {
                    pendingSupplementEnabled.value = null
                }
            }
        }
    }

    fun setAppLanguage(language: String) {
        appLanguage.value = language.ifBlank { java.util.Locale.getDefault().toLanguageTag() }
    }

    val installedTafsirSources: StateFlow<List<String>> = repository.observeInstalledTafsirSources()
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val effectiveSelectedTafsirSource = combine(
        installedTafsirSources,
        appLanguage,
    ) { installed, language ->
        // Only the language's one recommended source is visible. A legacy Uzbek
        // pack must not leak into an Arabic/English reader while Arabic installs.
        visibleTafsirSource(language, installed)
    }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), null)

    val selectedTafsirSource: StateFlow<String?> = effectiveSelectedTafsirSource

    val supplements: StateFlow<QuranReaderSupplementUi> = combine(
        supplementAyah,
        supplementEnabled,
        preferences.supplementLanguage,
        appLanguage,
        effectiveSelectedTafsirSource,
    ) { ayah, enabled, language, currentAppLanguage, tafsirSource ->
        QuranSupplementRequest(ayah, enabled, language, currentAppLanguage, tafsirSource)
    }
        .flatMapLatest(::observeAyahSupplements)
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), QuranReaderSupplementUi())

    val castSupplements: StateFlow<QuranCastSupplements> = combine(
        playingGlobalAyah,
        supplementEnabled,
        preferences.supplementLanguage,
        appLanguage,
    ) { globalAyah, enabled, language, currentAppLanguage ->
        QuranCastSupplementRequest(globalAyah, enabled, language, currentAppLanguage)
    }
        .flatMapLatest { request ->
            val globalAyah = request.globalAyah
            if (!request.enabled || globalAyah == null) {
                flowOf(QuranCastSupplements())
            } else {
                combine(
                    repository.observeTranslations(globalAyah),
                    repository.observeTafsir(globalAyah),
                ) { translations, tafsir ->
                    val selectedLanguage = if (request.language == QuranPrefsRepository.AUTO_LANGUAGE) {
                        request.appLanguage
                    } else {
                        request.language
                    }
                    QuranCastSupplementSelector.select(
                        enabled = true,
                        selectedLanguage = selectedLanguage,
                        translations = translations,
                        tafsir = tafsir,
                    )
                }
            }
        }
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), QuranCastSupplements())

    val supplementLanguage: StateFlow<String> = preferences.supplementLanguage
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), QuranPrefsRepository.AUTO_LANGUAGE)

    private val _tafsirDownloadState = MutableStateFlow(QuranReaderTafsirDownloadState())
    val tafsirDownloadState: StateFlow<QuranReaderTafsirDownloadState> = _tafsirDownloadState.asStateFlow()

    /** Exactly one source, one install state and one visibility switch. */
    val tafsirUiState: StateFlow<QuranTafsirUiState> = combine(
        appLanguage,
        installedTafsirSources,
        supplementEnabled,
        _tafsirDownloadState,
    ) { language, installed, enabled, download ->
        resolveTafsirUiState(language, installed, enabled, download)
    }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), QuranTafsirUiState())

    /** Starts the one supported download immediately; no picker or catalog dialog. */
    fun installRecommendedTafsir() {
        if (_tafsirDownloadState.value.downloading != null) return
        val source = recommendedTafsirSource(appLanguage.value)
        if (source.storageKey in installedTafsirSources.value) {
            setSupplementEnabled(true)
            return
        }
        scope.launch {
            _tafsirDownloadState.value = QuranReaderTafsirDownloadState(
                downloading = source,
                completedSurahs = 0,
            )
            runCatching {
                repository.downloadOfficialText(source) { completedSurahs ->
                    _tafsirDownloadState.value = QuranReaderTafsirDownloadState(
                        downloading = source,
                        completedSurahs = completedSurahs,
                    )
                }
            }.onSuccess {
                preferences.setSelectedTafsirSource(source.storageKey)
                preferences.setSupplementLanguage(source.languageTag)
                setSupplementEnabled(true)
                _tafsirDownloadState.value = QuranReaderTafsirDownloadState(
                    completedSource = source,
                    completedSurahs = QURAN_SURAH_COUNT,
                )
            }.onFailure { error ->
                _tafsirDownloadState.value = QuranReaderTafsirDownloadState(
                    failedSource = source,
                    error = error.message ?: "Tafsir download failed",
                )
            }
        }
    }

    fun setSupplementEnabled(enabled: Boolean) {
        pendingSupplementEnabled.value = enabled
        scope.launch {
            runCatching { preferences.setSupplementEnabled(enabled) }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    if (pendingSupplementEnabled.value == enabled) {
                        pendingSupplementEnabled.value = null
                    }
                }
        }
    }

    private fun observeAyahSupplements(request: QuranSupplementRequest) = with(request) {
        if (ayah == null || !enabled) {
            flowOf(QuranReaderSupplementUi())
        } else {
            combine(
                repository.observeTranslations(ayah.globalNumber),
                repository.observeTafsir(ayah.globalNumber),
            ) { translations, tafsir ->
                val resolvedLanguage = if (language == QuranPrefsRepository.AUTO_LANGUAGE) {
                    appLanguage
                } else {
                    language
                }
                val matchingTranslations = selectQuranTextLanguage(translations, resolvedLanguage) { it.language }
                // With one selected tafsir source, its language is authoritative;
                // the UI language filters meanings, never the tafsir itself.
                val matchingTafsir = tafsir.filterSelectedSource(tafsirSource)
                QuranReaderSupplementUi(
                    translations = matchingTranslations,
                    tafsir = matchingTafsir,
                )
            }
        }
    }

    private fun List<TafsirEntry>.filterSelectedSource(source: String?) =
        source?.let { selected -> filter { it.source == selected } } ?: this
}
