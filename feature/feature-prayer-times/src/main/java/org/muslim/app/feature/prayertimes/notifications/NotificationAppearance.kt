package org.muslim.app.feature.prayertimes.notifications

import android.content.Context
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import org.muslim.app.core.common.design.MuslimThemePalette
import org.muslim.app.core.common.design.resolveThemePalette
import org.muslim.app.core.datastore.AppPreferencesRepository

/**
 * Reads the mirrored appearance for platform-owned notification surfaces.
 * The fallback keeps previews, tests and a broken preference file on the
 * documented default instead of crashing a background service.
 */
internal fun Context.notificationAppearance(): MuslimThemePalette = runCatching {
    val repository = EntryPointAccessors.fromApplication(
        applicationContext,
        NotificationAppearanceEntryPoint::class.java,
    ).appPreferencesRepository()
    resolveThemePalette(
        repository.readThemeConfigSync(),
        repository.readHighContrastSync(),
    )
}.getOrElse { resolveThemePalette() }

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NotificationAppearanceEntryPoint {
    fun appPreferencesRepository(): AppPreferencesRepository
}
