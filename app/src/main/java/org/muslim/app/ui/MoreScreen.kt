package org.muslim.app.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.muslim.app.R
import org.muslim.app.core.datastore.AppPreferences
import org.muslim.app.core.designsystem.IslamicRadius
import org.muslim.app.core.designsystem.IslamicSpacing
import org.muslim.app.core.ui.theme.IslamicCard
import org.muslim.app.core.ui.theme.MuslimEmptyState
import org.muslim.app.core.ui.theme.MuslimGlassTopBar
import org.muslim.app.core.ui.theme.MuslimScreen
import org.muslim.app.core.ui.theme.MuslimSearchBar
import org.muslim.app.core.ui.theme.MuslimSectionHeader
import org.muslim.app.core.ui.theme.glassContent
import org.muslim.app.core.ui.theme.glassMutedContent
import org.muslim.app.core.ui.theme.glassSelectedContent
import org.muslim.app.core.ui.theme.glassSelectedSurface

private data class MoreEntry(
    val titleRes: Int,
    val subtitleRes: Int,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val subtitleText: String? = null,
)

private data class MoreSection(
    val id: String,
    val titleRes: Int,
    val entries: List<MoreEntry>,
)

private data class WorshipActions(
    val adhkar: () -> Unit,
    val tasbih: () -> Unit,
    val ramadan: () -> Unit,
    val habits: () -> Unit,
)

private data class StudyActions(
    val hadith: () -> Unit,
    val learn: () -> Unit,
    val reference: () -> Unit,
    val history: () -> Unit,
    val scholarLibrary: () -> Unit,
)

private data class LifeActions(
    val noorani: () -> Unit,
    val traveler: () -> Unit,
    val family: () -> Unit,
    val funeralWill: () -> Unit,
)

private data class ToolActions(
    val zakat: () -> Unit,
    val finance: () -> Unit,
    val downloads: () -> Unit,
)

private data class AppActions(
    val settings: () -> Unit,
    val accessibility: () -> Unit,
)

private data class MoreActions(
    val worship: WorshipActions,
    val study: StudyActions,
    val life: LifeActions,
    val tools: ToolActions,
    val app: AppActions,
)

@Suppress("LongParameterList")
@Composable
fun MoreScreen(
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit,
    onOpenHadith: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenRamadan: () -> Unit,
    showRamadanShortcut: Boolean = true,
    onOpenHabits: () -> Unit = {},
    onOpenZakat: () -> Unit,
    onOpenIslamicFinance: () -> Unit = {},
    onOpenLearn: () -> Unit,
    onOpenReference: () -> Unit,
    onOpenIslamicHistory: () -> Unit = {},
    onOpenScholarLibrary: () -> Unit = {},
    onOpenAccessibility: () -> Unit = {},
    onOpenDownloads: () -> Unit,
    onOpenFamily: () -> Unit = {},
    onOpenFuneralWill: () -> Unit = {},
    onOpenNoorani: () -> Unit = {},
    onOpenTraveler: () -> Unit = {},
    onOpenMoreOrder: () -> Unit = {},
    sectionOrder: List<String> = AppPreferences.DEFAULT_MORE_SECTION_ORDER,
    hiddenSections: Set<String> = emptySet(),
) {
    val actions = MoreActions(
        worship = WorshipActions(
            adhkar = onOpenAdhkar,
            tasbih = onOpenTasbih,
            ramadan = onOpenRamadan,
            habits = onOpenHabits,
        ),
        study = StudyActions(
            hadith = onOpenHadith,
            learn = onOpenLearn,
            reference = onOpenReference,
            history = onOpenIslamicHistory,
            scholarLibrary = onOpenScholarLibrary,
        ),
        life = LifeActions(
            noorani = onOpenNoorani,
            traveler = onOpenTraveler,
            family = onOpenFamily,
            funeralWill = onOpenFuneralWill,
        ),
        tools = ToolActions(
            zakat = onOpenZakat,
            finance = onOpenIslamicFinance,
            downloads = onOpenDownloads,
        ),
        app = AppActions(
            settings = onOpenSettings,
            accessibility = onOpenAccessibility,
        ),
    )
    val sectionsById = moreSections(actions, showRamadanShortcut)

    MuslimScreen(
        modifier = modifier,
        topBar = {
            MoreTopBar(onOpenMoreOrder)
        },
    ) {
        MoreHubContent(
            sectionsById = sectionsById,
            sectionOrder = sectionOrder,
            hiddenSections = hiddenSections,
        )
    }
}

@Composable
private fun MoreTopBar(onOpenMoreOrder: () -> Unit) {
    MuslimGlassTopBar(
        title = stringResource(R.string.tab_more),
        actions = {
            IconButton(
                onClick = onOpenMoreOrder,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = stringResource(R.string.more_customize),
                )
            }
        },
    )
}

@Composable
private fun MoreHubContent(
    sectionsById: Map<String, MoreSection>,
    sectionOrder: List<String>,
    hiddenSections: Set<String>,
) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val orderedSections = remember(sectionOrder, hiddenSections, sectionsById) {
        sectionOrder
            .filter { it !in hiddenSections }
            .mapNotNull(sectionsById::get)
    }
    val filteredSections = remember(context, orderedSections, searchQuery) {
        filterMoreSections(
            context = context,
            sections = orderedSections,
            query = searchQuery,
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = IslamicSpacing.PageHorizontal,
            vertical = IslamicSpacing.Compact,
        ),
        horizontalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
        verticalArrangement = Arrangement.spacedBy(IslamicSpacing.Small),
    ) {
        item(
            key = "search",
            span = { GridItemSpan(maxLineSpan) },
            contentType = "search",
        ) {
            MuslimSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.more_search_hint),
                clearContentDescription = stringResource(R.string.more_search_clear),
            )
        }

        if (filteredSections.isEmpty()) {
            item(
                key = "empty",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "empty",
            ) {
                MuslimEmptyState(
                    title = stringResource(R.string.more_search_empty),
                    icon = Icons.Filled.Search,
                    modifier = Modifier.padding(vertical = IslamicSpacing.Large),
                )
            }
        } else {
            filteredSections.forEach { section ->
                item(
                    key = "section_${section.id}",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "header",
                ) {
                    MuslimSectionHeader(
                        title = stringResource(section.titleRes),
                        modifier = Modifier.padding(top = IslamicSpacing.Small),
                    )
                }
                items(
                    items = section.entries,
                    key = { entry -> "${section.id}_${entry.titleRes}" },
                    contentType = { "entry" },
                ) { entry ->
                    MoreEntryCard(entry)
                }
            }
        }
    }
}

@Composable
private fun MoreEntryCard(entry: MoreEntry) {
    val title = stringResource(entry.titleRes)
    val subtitle = entry.subtitleText ?: stringResource(entry.subtitleRes)
    val openLabel = stringResource(R.string.more_open_item)

    IslamicCard(
        onClick = entry.onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp)
            .semantics {
                contentDescription = "$title. $subtitle. $openLabel"
            },
        contentPadding = PaddingValues(IslamicSpacing.Medium),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(IslamicRadius.Small))
                    .background(glassSelectedSurface()),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = entry.icon,
                    contentDescription = null,
                    tint = glassSelectedContent(),
                    modifier = Modifier.size(22.dp),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = glassMutedContent(),
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.height(IslamicSpacing.Small))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = glassContent(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(IslamicSpacing.XXSmall))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = glassMutedContent(),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun filterMoreSections(
    context: Context,
    sections: List<MoreSection>,
    query: String,
): List<MoreSection> {
    if (query.isBlank()) return sections
    return sections.mapNotNull { section ->
        val entries = section.entries.filter { entryMatches(context, it, query) }
        section.takeIf { entries.isNotEmpty() }?.copy(entries = entries)
    }
}

private fun moreSections(
    actions: MoreActions,
    showRamadanShortcut: Boolean,
): Map<String, MoreSection> = mapOf(
    AppPreferences.MORE_SECTION_WORSHIP to worshipSection(actions, showRamadanShortcut),
    AppPreferences.MORE_SECTION_KNOWLEDGE to knowledgeSection(actions),
    AppPreferences.MORE_SECTION_TOOLS to toolsSection(actions),
    AppPreferences.MORE_SECTION_APP to appSection(actions),
)

private fun worshipSection(
    actions: MoreActions,
    showRamadanShortcut: Boolean,
): MoreSection = MoreSection(
    id = AppPreferences.MORE_SECTION_WORSHIP,
    titleRes = R.string.more_section_worship,
    entries = buildList {
        add(MoreEntry(R.string.more_adhkar, R.string.more_adhkar_desc, Icons.Filled.Favorite, actions.worship.adhkar))
        add(MoreEntry(R.string.more_tasbih, R.string.more_tasbih_desc, Icons.Filled.AutoStories, actions.worship.tasbih))
        if (showRamadanShortcut) {
            add(MoreEntry(R.string.more_ramadan, R.string.more_ramadan_desc, Icons.Filled.NightsStay, actions.worship.ramadan))
        }
        add(MoreEntry(R.string.more_habits, R.string.more_habits_desc, Icons.Filled.SelfImprovement, actions.worship.habits))
    },
)

private fun knowledgeSection(actions: MoreActions): MoreSection = MoreSection(
    id = AppPreferences.MORE_SECTION_KNOWLEDGE,
    titleRes = R.string.more_section_knowledge,
    entries = listOf(
        MoreEntry(R.string.more_hadith, R.string.more_hadith_desc, Icons.AutoMirrored.Filled.MenuBook, actions.study.hadith),
        MoreEntry(R.string.more_learn, R.string.more_learn_desc, Icons.Filled.School, actions.study.learn),
        MoreEntry(R.string.more_noorani, R.string.more_noorani_desc, Icons.Filled.School, actions.life.noorani),
        MoreEntry(R.string.more_traveler, R.string.more_traveler_desc, Icons.Filled.Place, actions.life.traveler),
        MoreEntry(R.string.more_family, R.string.more_family_desc, Icons.Filled.FamilyRestroom, actions.life.family),
        MoreEntry(
            R.string.more_funeral_will,
            R.string.more_funeral_will_desc,
            Icons.Filled.HealthAndSafety,
            actions.life.funeralWill,
        ),
        MoreEntry(R.string.more_reference, R.string.more_reference_desc, Icons.Filled.AutoStories, actions.study.reference),
        MoreEntry(R.string.more_islamic_history, R.string.more_islamic_history_desc, Icons.Filled.AutoStories, actions.study.history),
        MoreEntry(
            R.string.more_scholar_library,
            R.string.more_scholar_library_desc,
            Icons.AutoMirrored.Filled.LibraryBooks,
            actions.study.scholarLibrary,
        ),
    ),
)

private fun toolsSection(actions: MoreActions): MoreSection = MoreSection(
    id = AppPreferences.MORE_SECTION_TOOLS,
    titleRes = R.string.more_section_tools,
    entries = listOf(
        MoreEntry(R.string.more_zakat, R.string.more_zakat_desc, Icons.Filled.Calculate, actions.tools.zakat),
        MoreEntry(
            R.string.more_islamic_finance,
            R.string.more_islamic_finance_desc,
            Icons.Filled.AccountBalance,
            actions.tools.finance,
        ),
        MoreEntry(R.string.more_downloads, R.string.more_downloads_desc, Icons.Filled.Download, actions.tools.downloads),
    ),
)

private fun appSection(actions: MoreActions): MoreSection = MoreSection(
    id = AppPreferences.MORE_SECTION_APP,
    titleRes = R.string.more_section_app,
    entries = listOf(
        MoreEntry(
            R.string.more_accessibility,
            R.string.more_accessibility_desc,
            Icons.Filled.Visibility,
            actions.app.accessibility,
        ),
        MoreEntry(R.string.more_settings, R.string.more_settings_desc, Icons.Filled.Settings, actions.app.settings),
    ),
)

private fun entryMatches(
    context: Context,
    entry: MoreEntry,
    query: String,
): Boolean {
    val needle = query.trim()
    if (needle.isEmpty()) return true
    val title = context.getString(entry.titleRes)
    val subtitle = entry.subtitleText ?: context.getString(entry.subtitleRes)
    return title.contains(needle, ignoreCase = true) ||
        subtitle.contains(needle, ignoreCase = true)
}
