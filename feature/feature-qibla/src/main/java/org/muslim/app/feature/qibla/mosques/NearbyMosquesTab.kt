package org.muslim.app.feature.qibla.mosques

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.ui.theme.IslamicCard
import org.muslim.app.core.ui.theme.glassSelectedContent
import org.muslim.app.core.ui.theme.glassSelectedSurface
import org.muslim.app.core.ui.theme.IslamicPrimaryButton
import org.muslim.app.core.ui.theme.IslamicSecondaryButton
import org.muslim.app.core.ui.theme.MuslimBottomSheet
import org.muslim.app.core.ui.theme.MuslimEmptyState
import org.muslim.app.core.ui.theme.MuslimErrorState
import org.muslim.app.core.ui.theme.MuslimGroup
import org.muslim.app.core.ui.theme.MuslimMenuAction
import org.muslim.app.core.ui.theme.MuslimOverflowMenu
import org.muslim.app.core.ui.theme.MuslimSearchBar
import org.muslim.app.core.ui.theme.MuslimSegmentedControl
import org.muslim.app.core.ui.theme.MuslimSettingsItem
import org.muslim.app.core.ui.theme.MuslimLoadingState
import org.muslim.app.core.ui.theme.MuslimOfflineState
import org.muslim.app.core.ui.theme.MuslimPermissionRequiredState
import org.muslim.app.core.ui.theme.MuslimStateSurface
import org.muslim.app.feature.qibla.R
import org.muslim.app.feature.qibla.data.MosquePlace
import org.muslim.app.feature.qibla.data.NearbyMosque
import org.muslim.app.feature.qibla.data.NearbyMosqueRadiusOptionsKm

internal enum class MosqueSortMode {
    Distance,
    Name,
}

/** Lightweight list UI only: this tab intentionally embeds no map tiles or map SDK. */
@Suppress("LongMethod")
@Composable
internal fun NearbyMosquesTab(
    presentation: NearbyMosquesPresentation,
    onRefresh: () -> Unit,
    onRadiusSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.nearby_mosques_title)
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(MosqueSortMode.Distance) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = title },
        verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(IslamicSpacing.Medium),
    ) {
        item {
            NearbyMosquesHeader(
                radiusKm = presentation.radiusKm,
                onRefresh = onRefresh,
                onRadiusSelected = onRadiusSelected,
            )
        }

        when (val state = presentation.state) {
            NearbyMosquesUiState.Idle -> item { MosqueMessage(R.string.nearby_mosques_ready) }

            is NearbyMosquesUiState.LoadingLocation -> {
                item {
                    MuslimLoadingState(
                        title = stringResource(R.string.nearby_mosques_loading_location),
                    )
                }
                if (state.cachedPlaces.isNotEmpty()) {
                    item { MosqueMessage(R.string.nearby_mosques_cached_locations_loading) }
                    cachedMosqueRows(state.cachedPlaces)
                }
            }

            is NearbyMosquesUiState.LoadingMosques -> {
                if (state.cachedMosques.isNotEmpty()) {
                    item { MosqueMessage(R.string.nearby_mosques_refreshing_cache) }
                    mosqueResultSection(
                        source = state.cachedMosques,
                        searchQuery = searchQuery,
                        sortMode = sortMode,
                        onSearchQueryChange = { searchQuery = it },
                        onClearSearch = { searchQuery = "" },
                        onSortModeChange = { sortMode = it },
                    )
                } else {
                    item {
                        MuslimLoadingState(
                            title = stringResource(R.string.nearby_mosques_loading_mosques),
                        )
                    }
                }
            }

            is NearbyMosquesUiState.Success -> {
                mosqueResultSection(
                    source = state.mosques,
                    searchQuery = searchQuery,
                    sortMode = sortMode,
                    onSearchQueryChange = { searchQuery = it },
                    onClearSearch = { searchQuery = "" },
                    onSortModeChange = { sortMode = it },
                )
            }

            NearbyMosquesUiState.Empty -> item {
                MosqueEmptyState(
                    radiusKm = presentation.radiusKm,
                    onRadiusSelected = onRadiusSelected,
                    onRefresh = onRefresh,
                )
            }

            NearbyMosquesUiState.Error -> item {
                MuslimErrorState(
                    title = stringResource(R.string.nearby_mosques_error),
                    actionLabel = stringResource(R.string.nearby_mosques_retry),
                    onAction = onRefresh,
                )
            }

            is NearbyMosquesUiState.OfflineCache -> {
                item {
                    MuslimOfflineState(
                        title = stringResource(R.string.nearby_mosques_offline_cache),
                    )
                }
                mosqueResultSection(
                    source = state.mosques,
                    searchQuery = searchQuery,
                    sortMode = sortMode,
                    onSearchQueryChange = { searchQuery = it },
                    onClearSearch = { searchQuery = "" },
                    onSortModeChange = { sortMode = it },
                )
            }

            NearbyMosquesUiState.PermissionDenied -> item {
                MuslimPermissionRequiredState(
                    title = stringResource(R.string.nearby_mosques_permission_denied),
                    actionLabel = stringResource(R.string.nearby_mosques_retry),
                    onAction = onRefresh,
                )
            }

            NearbyMosquesUiState.LocationUnavailable -> item {
                MuslimErrorState(
                    title = stringResource(R.string.nearby_mosques_location_unavailable),
                    actionLabel = stringResource(R.string.nearby_mosques_retry),
                    onAction = onRefresh,
                )
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.mosqueResultSection(
    source: List<NearbyMosque>,
    searchQuery: String,
    sortMode: MosqueSortMode,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSortModeChange: (MosqueSortMode) -> Unit,
) {
    val visible = filterAndSortMosques(source, searchQuery, sortMode)
    val nearestKey = source.minByOrNull(NearbyMosque::distanceMeters)?.place?.stableKey()

    item(key = "mosque-tools") {
        MosqueResultsTools(
            query = searchQuery,
            visibleCount = visible.size,
            totalCount = source.size,
            sortMode = sortMode,
            onQueryChange = onSearchQueryChange,
            onSortModeChange = onSortModeChange,
        )
    }

    if (visible.isEmpty() && searchQuery.isNotBlank()) {
        item(key = "mosque-search-empty") {
            MosqueSearchEmpty(onClearSearch)
        }
    } else {
        mosqueRows(visible, nearestKey)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.mosqueRows(
    mosques: List<NearbyMosque>,
    nearestKey: String?,
) {
    items(mosques, key = { it.place.stableKey() }) { mosque ->
        NearbyMosqueRow(
            mosque = mosque,
            isNearest = mosque.place.stableKey() == nearestKey,
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.cachedMosqueRows(places: List<MosquePlace>) {
    items(places, key = { it.stableKey() }) { place ->
        CachedMosqueRow(place)
    }
}

@Composable
private fun NearbyMosquesHeader(
    radiusKm: Int,
    onRefresh: () -> Unit,
    onRadiusSelected: (Int) -> Unit,
) {
    var radiusSheetVisible by rememberSaveable { mutableStateOf(false) }

    NearbyMosquesHeaderSummary(
        radiusKm = radiusKm,
        onRefresh = onRefresh,
        onOpenRadius = { radiusSheetVisible = true },
    )

    if (radiusSheetVisible) {
        NearbyMosquesRadiusSheet(
            radiusKm = radiusKm,
            onDismiss = { radiusSheetVisible = false },
            onRadiusSelected = { option ->
                radiusSheetVisible = false
                if (option != radiusKm) onRadiusSelected(option)
            },
        )
    }
}

@Composable
private fun NearbyMosquesHeaderSummary(
    radiusKm: Int,
    onRefresh: () -> Unit,
    onOpenRadius: () -> Unit,
) {
    val refreshDescription = stringResource(R.string.nearby_mosques_refresh)

    MuslimGroup {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Compact),
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.nearby_mosques_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.nearby_mosques_location_status),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.semantics { contentDescription = refreshDescription },
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                )
            }
        }

        MuslimSettingsItem(
            title = stringResource(R.string.nearby_mosques_radius),
            supportingText = stringResource(
                R.string.nearby_mosques_radius_selected,
                radiusKm,
            ),
            icon = Icons.Default.LocationOn,
            onClick = onOpenRadius,
        )
    }
}

@Composable
private fun NearbyMosquesRadiusSheet(
    radiusKm: Int,
    onDismiss: () -> Unit,
    onRadiusSelected: (Int) -> Unit,
) {
    MuslimBottomSheet(
        title = stringResource(R.string.nearby_mosques_radius),
        onDismiss = onDismiss,
    ) {
        NearbyMosqueRadiusOptionsKm.forEach { option ->
            val selected = option == radiusKm
            MuslimSettingsItem(
                title = stringResource(R.string.nearby_mosques_radius_value, option),
                supportingText = if (selected) {
                    stringResource(R.string.nearby_mosques_radius_selected, option)
                } else {
                    null
                },
                onClick = { onRadiusSelected(option) },
                trailing = if (selected) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun MosqueResultsTools(
    query: String,
    visibleCount: Int,
    totalCount: Int,
    sortMode: MosqueSortMode,
    onQueryChange: (String) -> Unit,
    onSortModeChange: (MosqueSortMode) -> Unit,
) {
    MuslimGroup {
        MuslimSearchBar(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = stringResource(R.string.nearby_mosques_search_hint),
            clearContentDescription = stringResource(R.string.nearby_mosques_search_clear),
        )
        Text(
            text = stringResource(
                R.string.nearby_mosques_results_count,
                visibleCount,
                totalCount,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        MuslimSegmentedControl(
            options = listOf(
                stringResource(R.string.nearby_mosques_sort_distance),
                stringResource(R.string.nearby_mosques_sort_name),
            ),
            selectedIndex = when (sortMode) {
                MosqueSortMode.Distance -> 0
                MosqueSortMode.Name -> 1
            },
            onSelectedIndexChange = { index ->
                onSortModeChange(
                    if (index == 0) MosqueSortMode.Distance else MosqueSortMode.Name,
                )
            },
        )
    }
}

@Composable
private fun NearbyMosqueRow(
    mosque: NearbyMosque,
    isNearest: Boolean,
) = MosquePlaceRow(
    place = mosque.place,
    distanceMeters = mosque.distanceMeters,
    isNearest = isNearest,
)

@Composable
private fun CachedMosqueRow(place: MosquePlace) = MosquePlaceRow(
    place = place,
    distanceMeters = null,
    isNearest = false,
)

@Suppress("LongMethod")
@Composable
private fun MosquePlaceRow(
    place: MosquePlace,
    distanceMeters: Double?,
    isNearest: Boolean,
) {
    val context = LocalContext.current
    val mosqueName = place.name ?: stringResource(R.string.nearby_mosques_unnamed)
    val distance = if (distanceMeters != null) formatDistance(distanceMeters) else null
    val rowDescription = if (distance != null) {
        stringResource(R.string.nearby_mosques_item_description, mosqueName, distance)
    } else {
        stringResource(R.string.nearby_mosques_cached_item_description, mosqueName)
    }
    val mapDescription = stringResource(R.string.nearby_mosques_map, mosqueName)
    val directionsDescription = stringResource(R.string.nearby_mosques_directions, mosqueName)
    val shareChooserTitle = stringResource(R.string.nearby_mosques_share_chooser)
    val copiedMessage = stringResource(R.string.nearby_mosques_copied)
    var moreMenuExpanded by remember { mutableStateOf(false) }

    IslamicCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = rowDescription },
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Default.Mosque,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.size(10.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = mosqueName,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (isNearest) {
                        Spacer(Modifier.size(8.dp))
                        NearestBadge()
                    }
                }

                if (distance != null) {
                    Spacer(Modifier.size(3.dp))
                    Text(
                        text = distance,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                place.address?.let { address ->
                    Spacer(Modifier.size(4.dp))
                    Text(
                        text = address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            MuslimOverflowMenu(
                expanded = moreMenuExpanded,
                onExpandedChange = { moreMenuExpanded = it },
                contentDescription = stringResource(R.string.nearby_mosques_more_actions),
                actions = listOf(
                    MuslimMenuAction(
                        id = "share",
                        label = stringResource(R.string.nearby_mosques_share),
                        icon = Icons.Default.Share,
                        onClick = {
                            shareMosque(context, place, shareChooserTitle)
                        },
                    ),
                    MuslimMenuAction(
                        id = "copy",
                        label = if (place.address.isNullOrBlank()) {
                            stringResource(R.string.nearby_mosques_copy_coordinates)
                        } else {
                            stringResource(R.string.nearby_mosques_copy_address)
                        },
                        icon = Icons.Default.ContentCopy,
                        onClick = {
                            copyMosqueLocation(context, place, copiedMessage)
                        },
                    ),
                ),
            )
        }

        Spacer(Modifier.size(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IslamicSecondaryButton(
                onClick = { openExternalMap(context, place) },
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = mapDescription },
            ) {
                Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.nearby_mosques_map_action))
            }

            IslamicPrimaryButton(
                onClick = { openExternalDirections(context, place) },
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = directionsDescription },
            ) {
                Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(stringResource(R.string.nearby_mosques_directions_action))
            }
        }
    }
}

@Composable
private fun NearestBadge() {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = glassSelectedSurface(),
        contentColor = glassSelectedContent(),
    ) {
        Text(
            text = stringResource(R.string.nearby_mosques_nearest),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun MosqueEmptyState(
    radiusKm: Int,
    onRadiusSelected: (Int) -> Unit,
    onRefresh: () -> Unit,
) {
    val nextRadius = nextMosqueRadius(radiusKm)

    if (nextRadius != null) {
        MuslimEmptyState(
            title = stringResource(R.string.nearby_mosques_empty),
            supportingText = stringResource(R.string.nearby_mosques_empty_detail, radiusKm),
            icon = Icons.Default.Mosque,
            actionLabel = stringResource(R.string.nearby_mosques_expand_radius, nextRadius),
            onAction = { onRadiusSelected(nextRadius) },
            secondaryActionLabel = stringResource(R.string.nearby_mosques_retry),
            onSecondaryAction = onRefresh,
        )
    } else {
        MuslimEmptyState(
            title = stringResource(R.string.nearby_mosques_empty),
            supportingText = stringResource(R.string.nearby_mosques_empty_detail, radiusKm),
            icon = Icons.Default.Mosque,
            actionLabel = stringResource(R.string.nearby_mosques_retry),
            onAction = onRefresh,
        )
    }
}

@Composable
private fun MosqueSearchEmpty(onClearSearch: () -> Unit) {
    MuslimEmptyState(
        title = stringResource(R.string.nearby_mosques_search_empty),
        supportingText = stringResource(R.string.nearby_mosques_search_empty_detail),
        icon = Icons.Default.Search,
        actionLabel = stringResource(R.string.nearby_mosques_search_clear),
        onAction = onClearSearch,
    )
}

@Composable
private fun formatDistance(distanceMeters: Double): String = when {
    distanceMeters < 1_000.0 -> stringResource(R.string.nearby_mosques_distance_meters, distanceMeters.toInt())
    else -> stringResource(R.string.nearby_mosques_distance_kilometers, distanceMeters / 1_000.0)
}

@Composable
private fun MosqueMessage(message: Int) {
    MuslimStateSurface(
        title = stringResource(message),
    )
}

internal fun filterAndSortMosques(
    mosques: List<NearbyMosque>,
    query: String,
    sortMode: MosqueSortMode,
): List<NearbyMosque> {
    val trimmedQuery = query.trim()
    val filtered = if (trimmedQuery.isEmpty()) {
        mosques
    } else {
        mosques.filter { mosque ->
            mosque.place.name.orEmpty().contains(trimmedQuery, ignoreCase = true) ||
                mosque.place.address.orEmpty().contains(trimmedQuery, ignoreCase = true)
        }
    }

    return when (sortMode) {
        MosqueSortMode.Distance -> filtered.sortedBy(NearbyMosque::distanceMeters)
        MosqueSortMode.Name -> filtered.sortedWith(
            compareBy<NearbyMosque> { it.place.name.orEmpty().lowercase() }
                .thenBy(NearbyMosque::distanceMeters),
        )
    }
}

internal fun nextMosqueRadius(radiusKm: Int): Int? =
    NearbyMosqueRadiusOptionsKm.firstOrNull { it > radiusKm }

private fun MosquePlace.stableKey(): String = "$osmType/$osmId"

/** Keeps the source coordinates unrounded when constructing a map destination. */
internal fun navigationCoordinates(mosque: MosquePlace): String =
    "${mosque.latitude},${mosque.longitude}"

/** Standard geo URI for showing a mosque marker without starting turn-by-turn navigation. */
internal fun mosqueMapUri(mosque: MosquePlace): String {
    val coordinates = navigationCoordinates(mosque)
    val label = java.net.URLEncoder.encode(mosque.name ?: "Mosque", Charsets.UTF_8.name())
        .replace("+", "%20")
    return "geo:$coordinates?q=$coordinates($label)"
}

internal fun mosqueWebMapUrl(mosque: MosquePlace): String =
    "https://www.google.com/maps/search/?api=1&query=${mosque.latitude},${mosque.longitude}"

/**
 * Opens the mosque as a map marker. Google Maps is preferred when installed;
 * otherwise any geo-capable application, then a browser-based map, may handle it.
 */
internal fun openExternalMap(context: Context, mosque: MosquePlace) {
    val geoUri = Uri.parse(mosqueMapUri(mosque))
    val googleMaps = Intent(Intent.ACTION_VIEW, geoUri).setPackage("com.google.android.apps.maps")
    val genericMap = Intent(Intent.ACTION_VIEW, geoUri)
    val webMap = Intent(Intent.ACTION_VIEW, Uri.parse(mosqueWebMapUrl(mosque)))
    startFirstAvailable(context, googleMaps, genericMap, webMap)
}

/**
 * Opens turn-by-turn navigation. Google Maps navigation is preferred, with a
 * web directions URL and finally the standard geo URI as graceful fallbacks.
 */
internal fun openExternalDirections(context: Context, mosque: NearbyMosque) =
    openExternalDirections(context, mosque.place)

internal fun openExternalDirections(context: Context, mosque: MosquePlace) {
    val coordinates = navigationCoordinates(mosque)
    val googleMaps = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$coordinates"))
        .setPackage("com.google.android.apps.maps")
    val webDirections = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$coordinates"),
    )
    val geoFallback = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$coordinates"))
    startFirstAvailable(context, googleMaps, webDirections, geoFallback)
}

private fun shareMosque(context: Context, mosque: MosquePlace, chooserTitle: String) {
    val body = buildString {
        append(mosque.name ?: context.getString(R.string.nearby_mosques_unnamed))
        mosque.address?.takeIf(String::isNotBlank)?.let {
            append("\n")
            append(it)
        }
        append("\n")
        append(mosqueWebMapUrl(mosque))
    }
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, body)
    context.startActivity(Intent.createChooser(intent, chooserTitle))
}

private fun copyMosqueLocation(context: Context, mosque: MosquePlace, copiedMessage: String) {
    val value = mosque.address?.takeIf(String::isNotBlank) ?: navigationCoordinates(mosque)
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(mosque.name ?: "Mosque", value))
    Toast.makeText(context, copiedMessage, Toast.LENGTH_SHORT).show()
}

private fun startFirstAvailable(context: Context, vararg intents: Intent) {
    for (intent in intents) {
        try {
            context.startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
            // Try the next compatible maps/browser application.
        }
    }
}
