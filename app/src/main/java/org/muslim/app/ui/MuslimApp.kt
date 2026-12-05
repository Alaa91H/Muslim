package org.muslim.app.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import org.muslim.app.BuildConfig
import org.muslim.app.R
import org.muslim.app.crash.CrashReportDialog
import org.muslim.app.core.common.design.resolveThemePalette
import org.muslim.app.core.common.prayer.Prayer
import org.muslim.app.core.designsystem.IslamicLayout
import org.muslim.app.core.ui.theme.LiquidGlassScreen
import org.muslim.app.core.ui.theme.glassBorder
import org.muslim.app.core.ui.theme.glassCardSheenBrush
import org.muslim.app.core.ui.theme.glassContent
import org.muslim.app.core.ui.theme.glassSurfaceFill
import org.muslim.app.core.ui.theme.glassSelectedContent
import org.muslim.app.core.ui.theme.glassSelectedSurface
import org.muslim.app.core.ui.theme.MuslimAppScaffold
import org.muslim.app.core.ui.theme.MuslimGlassTheme
import org.muslim.app.feature.prayertimes.ui.home.MonthlyPrayerScreen
import org.muslim.app.feature.prayertimes.ui.home.HomeScreen
import org.muslim.app.feature.prayertimes.ui.location.LocationScreen
import org.muslim.app.feature.prayertimes.ui.settings.PrayerSettingsScreen
import org.muslim.app.feature.adhkar.ui.AdhkarScreen
import org.muslim.app.feature.hadith.ui.HadithScreen
import org.muslim.app.feature.learn.domain.LearningFeatureDestination
import org.muslim.app.feature.learn.ui.LearnScreen
import org.muslim.app.feature.family.ui.FamilyLifeScreen
import org.muslim.app.feature.learn.ui.FuneralWillScreen
import org.muslim.app.feature.learn.ui.NooraniNewMuslimScreen
import org.muslim.app.feature.learn.ui.TravelerExpatsScreen
import org.muslim.app.feature.qibla.ui.QiblaScreen
import org.muslim.app.feature.quran.domain.QuranAyahIndex
import org.muslim.app.feature.quran.ui.BookmarksScreen
import org.muslim.app.feature.ramadan.ui.HabitTrackerScreen
import org.muslim.app.feature.ramadan.ui.RamadanScreen
import org.muslim.app.feature.quran.ui.QuranDownloadsScreen
import org.muslim.app.feature.quran.ui.QuranReaderScreen
import org.muslim.app.feature.quran.ui.SurahListScreen
import org.muslim.app.feature.reference.ui.IslamicHistoryScreen
import org.muslim.app.feature.reference.ui.ReferenceScreen
import org.muslim.app.feature.scholarlibrary.ui.ScholarAuthorsScreen
import org.muslim.app.feature.scholarlibrary.ui.ScholarBookDetailScreen
import org.muslim.app.feature.scholarlibrary.ui.ScholarLibraryDataManagerScreen
import org.muslim.app.feature.scholarlibrary.ui.ScholarLibraryScreen
import org.muslim.app.feature.scholarlibrary.ui.ScholarReviewCenterScreen
import org.muslim.app.feature.scholarlibrary.ui.ScholarStudyDeskScreen
import org.muslim.app.feature.scholarlibrary.ui.ScholarStudyPathScreen
import org.muslim.app.feature.scholarlibrary.ui.ScholarStudySessionScreen
import org.muslim.app.feature.settings.AccessibilityScreen
import org.muslim.app.feature.settings.AboutScreen
import org.muslim.app.feature.settings.AppearanceScreen
import org.muslim.app.feature.settings.NotificationSettingsScreen
import org.muslim.app.feature.settings.PermissionsScreen
import org.muslim.app.feature.settings.PrivacyScreen
import org.muslim.app.feature.settings.SettingsScreen
import org.muslim.app.feature.settings.SmartDevicesScreen
import org.muslim.app.feature.settings.update.UpdateScreen
import org.muslim.app.feature.tasbih.ui.TasbihScreen
import org.muslim.app.feature.finance.ui.IslamicFinanceScreen
import org.muslim.app.feature.zakat.ui.ZakatScreen

private data class Tab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
)

private val baseTabs = listOf(
    Tab("home", R.string.tab_home, Icons.Default.Home),
    Tab("quran", R.string.tab_quran, Icons.AutoMirrored.Filled.MenuBook),
    Tab("qibla", R.string.tab_qibla, Icons.Default.Explore),
    Tab("more", R.string.tab_more, Icons.Default.MoreHoriz),
)

private fun tabsForRamadan(isRamadan: Boolean): List<Tab> =
    if (!isRamadan) baseTabs else listOf(
        baseTabs[0],
        baseTabs[1],
        Tab(RAMADAN_ROUTE, R.string.tab_ramadan, Icons.Filled.NightsStay),
        baseTabs[2],
        baseTabs[3],
    )

private fun startDestinationFor(preferred: String, visibleTabs: List<Tab>): String =
    if (visibleTabs.any { it.route == preferred }) preferred else "home"

@Composable
private fun PrimaryNavigationBar(
    visibleTabs: List<Tab>,
    currentDestination: NavDestination?,
    onNavigate: (String) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(26.dp),
        color = glassSurfaceFill(),
        contentColor = glassContent(),
        border = BorderStroke(1.dp, glassBorder()),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val tabCount = visibleTabs.size.coerceAtLeast(1)
            val compactTabs = maxWidth / tabCount < 88.dp
            Box {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(glassCardSheenBrush()),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .padding(horizontal = 6.dp, vertical = if (compactTabs) 4.dp else 6.dp)
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    visibleTabs.forEach { tab ->
                        PrimaryNavigationTab(
                            tab = tab,
                            selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
                            compact = compactTabs,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(tab.route) },
                        )
                    }
                }
            }
        }
    }
}

private data class NavigationTabMetrics(
    val minHeight: Dp,
    val iconSize: Dp,
    val verticalPadding: Dp,
)

private fun navigationTabMetrics(compact: Boolean, rail: Boolean, dense: Boolean) = NavigationTabMetrics(
    minHeight = when {
        dense -> 48.dp
        rail -> 56.dp
        else -> 52.dp
    },
    iconSize = when {
        dense -> 18.dp
        compact && !rail -> 20.dp
        else -> 24.dp
    },
    verticalPadding = if (dense) 2.dp else if (rail || !compact) 6.dp else 4.dp,
)

@Composable
private fun PrimaryNavigationTab(
    tab: Tab,
    selected: Boolean,
    compact: Boolean,
    rail: Boolean = false,
    dense: Boolean = false,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val contentColor = navigationContentColor(selected)
    val twoLineLabel = (rail || compact) && !dense
    val metrics = navigationTabMetrics(compact = compact, rail = rail, dense = dense)
    Column(
        modifier = modifier
            .heightIn(min = metrics.minHeight)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) glassSelectedSurface() else Color.Transparent)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
            )
            .padding(
                horizontal = if (rail) 0.dp else 2.dp,
                vertical = metrics.verticalPadding,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(metrics.iconSize),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(tab.labelRes),
            maxLines = if (twoLineLabel) 2 else 1,
            softWrap = twoLineLabel,
            textAlign = TextAlign.Center,
            color = contentColor,
            style = navigationLabelStyle(compact = compact, rail = rail, dense = dense),
        )
    }
}

@Composable
private fun navigationContentColor(selected: Boolean) = if (selected) {
    glassSelectedContent()
} else {
    MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
private fun navigationLabelStyle(compact: Boolean, rail: Boolean, dense: Boolean) = when {
    dense -> MaterialTheme.typography.labelSmall.copy(lineHeight = 12.sp)
    compact && !rail -> MaterialTheme.typography.labelSmall.copy(lineHeight = 13.sp)
    compact || rail -> MaterialTheme.typography.labelSmall
    else -> MaterialTheme.typography.labelMedium
}

@Composable
private fun PrimaryNavigationRail(
    visibleTabs: List<Tab>,
    currentDestination: NavDestination?,
    onNavigate: (String) -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        val dense = maxHeight < 360.dp
        Surface(
            modifier = Modifier
                .width(if (dense) 96.dp else 88.dp)
                .fillMaxHeight(),
            shape = RoundedCornerShape(26.dp),
            color = glassSurfaceFill(),
            contentColor = glassContent(),
            border = BorderStroke(1.dp, glassBorder()),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(glassCardSheenBrush()),
                )
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(if (dense) 6.dp else 8.dp)
                        .selectableGroup(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        if (dense) 6.dp else 8.dp,
                        Alignment.CenterVertically,
                    ),
                ) {
                    visibleTabs.forEach { tab ->
                        PrimaryNavigationTab(
                            tab = tab,
                            selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
                            compact = false,
                            rail = true,
                            dense = dense,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigate(tab.route) },
                        )
                    }
                }
            }
        }
    }
}


private const val READER_ROUTE = "quran/reader"
private const val BOOKMARKS_ROUTE = "quran/bookmarks"
private const val SETTINGS_ROUTE = "settings"
private const val APPEARANCE_ROUTE = "settings/appearance"
private const val ACCESSIBILITY_ROUTE = "accessibility"
private const val SMART_DEVICES_ROUTE = "settings/smart-devices"
private const val PRAYER_SETTINGS_ROUTE = "settings/prayer"
private const val NOTIFICATIONS_ROUTE = "settings/notifications"
private const val PERMISSIONS_ROUTE = "settings/permissions"
private const val MORE_ORDER_ROUTE = "settings/more-order"
private const val ABOUT_ROUTE = "settings/about"
private const val PRIVACY_ROUTE = "settings/privacy"
private const val UPDATE_ROUTE = "settings/update"
private const val HADITH_ROUTE = "hadith"
private const val ADHKAR_ROUTE = "adhkar"
private const val TASBIH_ROUTE = "tasbih"
private const val RAMADAN_ROUTE = "ramadan"
private const val HABITS_ROUTE = "habits"
private const val ZAKAT_ROUTE = "zakat"
private const val ISLAMIC_FINANCE_ROUTE = "finance"
private const val LEARN_ROUTE = "learn"
private const val FAMILY_LIFE_ROUTE = "learn/family-life"
private const val FUNERAL_WILL_ROUTE = "learn/funeral-will"
private const val NOORANI_NEW_MUSLIM_ROUTE = "learn/noorani-new-muslim"
private const val TRAVELER_EXPAT_ROUTE = "learn/traveler-expat"
private const val REFERENCE_ROUTE = "reference"
private const val ISLAMIC_HISTORY_ROUTE = "history"
private const val QURAN_DOWNLOADS_ROUTE = "quran/downloads"
private const val SCHOLAR_LIBRARY_ROUTE = "scholar-library"
private const val SCHOLAR_LIBRARY_BOOK_ROUTE = "scholar-library/book"
private const val SCHOLAR_LIBRARY_STUDY_ROUTE = "scholar-library/study"
private const val SCHOLAR_LIBRARY_PATH_ROUTE = "scholar-library/path"
private const val SCHOLAR_LIBRARY_AUTHORS_ROUTE = "scholar-library/authors"
private const val SCHOLAR_LIBRARY_SESSION_ROUTE = "scholar-library/session"
private const val SCHOLAR_LIBRARY_REVIEW_ROUTE = "scholar-library/review"
private const val SCHOLAR_LIBRARY_DATA_ROUTE = "scholar-library/data"

@Composable
fun MuslimApp(
    modifier: Modifier = Modifier,
    initialRoute: String = "home",
    initialStartTab: String = "home",
    onLanguageChanged: () -> Unit = {},
) {
    val navController = rememberNavController()
    val viewModel: MainViewModel = hiltViewModel()
    val location by viewModel.location.collectAsStateWithLifecycle()
    val preferences by viewModel.appPreferences.collectAsStateWithLifecycle()
    val hijriAdjustment by viewModel.hijriAdjustment.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val today = rememberMidnightLocalDate()
    val isRamadan = RamadanNavigation.isRamadan(today, hijriAdjustment)
    val visibleTabs = tabsForRamadan(isRamadan)

    LaunchedEffect(initialRoute) {
        if (initialRoute != "home") {
            navController.navigate(initialRoute) {
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val activity = LocalActivity.current as? ComponentActivity
    val themeConfig = preferences.themeConfig
    val palette = remember(themeConfig, preferences.accessibilityHighContrast) {
        resolveThemePalette(themeConfig, preferences.accessibilityHighContrast)
    }
    MuslimGlassTheme(
        config = themeConfig,
        highContrast = preferences.accessibilityHighContrast,
        accessibilityReadingMode = preferences.accessibilityReadingMode,
        reduceAnimations = preferences.reduceAnimations,
    ) {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination
        val onPrimaryTab = visibleTabs.any { currentDestination?.route == it.route }
        LaunchedEffect(activity, palette) {
            // Platform-owned windows (MediaRouter, choosers) inherit this
            // activity theme; Compose colours themselves come from the palette.
            activity?.setTheme(
                if (palette.isLight) R.style.Theme_Muslim_Light else R.style.Theme_Muslim,
            )
            activity?.enableEdgeToEdge(
                statusBarStyle = palette.systemBarStyle(),
                navigationBarStyle = palette.systemBarStyle(),
            )
        }

        val navigatePrimaryTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        LiquidGlassScreen {
            BoxWithConstraints(modifier = modifier.fillMaxSize()) {
                val adaptiveSpec = IslamicLayout.adaptiveSpec(maxWidth)
                val showNavigationRail = adaptiveSpec.preferNavigationRail && onPrimaryTab
                Row(modifier = Modifier.fillMaxSize()) {
                    if (showNavigationRail) {
                        PrimaryNavigationRail(
                            visibleTabs = visibleTabs,
                            currentDestination = currentDestination,
                            onNavigate = navigatePrimaryTab,
                        )
                    }

                    MuslimAppScaffold(
                        modifier = Modifier.weight(1f),
                        floatingActionButton = {
                            if (preferences.voiceNavigationEnabled) {
                                VoiceNavigationButton(onTarget = { target ->
                                    when (target) {
                                        is VoiceNavigationTarget.Route -> navController.navigate(target.route) { launchSingleTop = true }
                                        is VoiceNavigationTarget.Reader -> navController.navigate("$READER_ROUTE/${target.surahNumber}") { launchSingleTop = true }
                                    }
                                })
                            }
                        },
                        bottomBar = {
                            if (!showNavigationRail && onPrimaryTab) {
                                PrimaryNavigationBar(
                                    visibleTabs = visibleTabs,
                                    currentDestination = currentDestination,
                                    onNavigate = navigatePrimaryTab,
                                )
                            }
                        },
                    ) { innerPadding ->
                        NavHost(
                            startDestination = startDestinationFor(initialStartTab, visibleTabs),
                            navController = navController,
                            modifier = Modifier.padding(innerPadding)
                                .testTag("uiux-route:${currentDestination?.route}")
                                .semantics { testTagsAsResourceId = true },
                        ) {
                            composable("home") {
                                HomeScreen(
                                    onSelectLocation = { navController.navigate("location") },
                                    onOpenMonthly = { navController.navigate("prayer/monthly") },
                                )
                            }
                            composable("prayer/monthly") {
                                MonthlyPrayerScreen(
                                    onBack = { navController.popBackStack() },
                                    onSelectLocation = { navController.navigate("location") },
                                )
                            }
                            composable("quran") {
                                SurahListScreen(
                                    onOpenSurah = { number -> navController.navigate("$READER_ROUTE/$number") },
                                    onPlaySurah = { number -> navController.navigate("$READER_ROUTE/$number?autoplay=true") },
                                    onOpenBookmarks = { navController.navigate(BOOKMARKS_ROUTE) },
                                    onResumeReading = { surah, global -> navController.navigate("$READER_ROUTE/$surah?ayah=$global") },
                                )
                            }
                            composable(BOOKMARKS_ROUTE) {
                                BookmarksScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenAyah = { surah, global -> navController.navigate("$READER_ROUTE/$surah?ayah=$global") },
                                )
                            }
                            composable(
                                route = "$READER_ROUTE/{surahNumber}?ayah={ayah}&autoplay={autoplay}",
                                arguments = listOf(
                                    navArgument("surahNumber") { type = NavType.IntType },
                                    navArgument("ayah") { type = NavType.IntType; defaultValue = -1 },
                                    navArgument("autoplay") { type = NavType.BoolType; defaultValue = false },
                                ),
                            ) {
                                QuranReaderScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenDownloads = { navController.navigate(QURAN_DOWNLOADS_ROUTE) },
                                )
                            }
                            composable("qibla") {
                                val selected = location
                                if (selected == null) {
                                    HomeScreen(
                                        onSelectLocation = { navController.navigate("location") },
                                        onOpenMonthly = { navController.navigate("prayer/monthly") },
                                    )
                                } else {
                                    QiblaScreen(latitude = selected.latitude, longitude = selected.longitude, locationName = selected.name)
                                }
                            }
                            composable("more") {
                                MoreScreen(
                                    onOpenSettings = { navController.navigate(SETTINGS_ROUTE) },
                                    onOpenHadith = { navController.navigate(HADITH_ROUTE) },
                                    onOpenAdhkar = { navController.navigate(ADHKAR_ROUTE) },
                                    onOpenTasbih = { navController.navigate(TASBIH_ROUTE) },
                                    onOpenRamadan = { navController.navigate(RAMADAN_ROUTE) },
                                    showRamadanShortcut = !isRamadan,
                                    onOpenHabits = { navController.navigate(HABITS_ROUTE) },
                                    onOpenZakat = { navController.navigate(ZAKAT_ROUTE) },
                                    onOpenIslamicFinance = { navController.navigate(ISLAMIC_FINANCE_ROUTE) },
                                    onOpenLearn = { navController.navigate(LEARN_ROUTE) },
                                    onOpenFamily = { navController.navigate(FAMILY_LIFE_ROUTE) },
                                    onOpenFuneralWill = { navController.navigate(FUNERAL_WILL_ROUTE) },
                                    onOpenNoorani = { navController.navigate(NOORANI_NEW_MUSLIM_ROUTE) },
                                    onOpenTraveler = { navController.navigate(TRAVELER_EXPAT_ROUTE) },
                                    onOpenReference = { navController.navigate(REFERENCE_ROUTE) },
                                    onOpenIslamicHistory = { navController.navigate(ISLAMIC_HISTORY_ROUTE) },
                                    onOpenScholarLibrary = { navController.navigate(SCHOLAR_LIBRARY_ROUTE) },
                                    onOpenAccessibility = { navController.navigate(ACCESSIBILITY_ROUTE) },
                                    onOpenDownloads = { navController.navigate(QURAN_DOWNLOADS_ROUTE) },
                                    onOpenMoreOrder = { navController.navigate(MORE_ORDER_ROUTE) },
                                    sectionOrder = preferences.moreSectionOrder,
                                    hiddenSections = preferences.hiddenMoreSections,
                                )
                            }
                            composable(SETTINGS_ROUTE) {
                                SettingsScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenPrayerSettings = { navController.navigate(PRAYER_SETTINGS_ROUTE) },
                                    onOpenNotifications = { navController.navigate(NOTIFICATIONS_ROUTE) },
                                    onOpenPermissions = { navController.navigate(PERMISSIONS_ROUTE) },
                                    onOpenAbout = { navController.navigate(ABOUT_ROUTE) },
                                    onOpenPrivacy = { navController.navigate(PRIVACY_ROUTE) },
                                    onOpenMoreOrder = { navController.navigate(MORE_ORDER_ROUTE) },
                                    onOpenUpdates = { navController.navigate(UPDATE_ROUTE) },
                                    onOpenAppearance = { navController.navigate(APPEARANCE_ROUTE) },
                                    onOpenAccessibility = { navController.navigate(ACCESSIBILITY_ROUTE) },
                                    onOpenSmartDevices = { navController.navigate(SMART_DEVICES_ROUTE) },
                                    onOpenDownloads = { navController.navigate(QURAN_DOWNLOADS_ROUTE) },
                                    onOpenScholarDataManager = { navController.navigate(SCHOLAR_LIBRARY_DATA_ROUTE) },
                                    onLanguageChanged = onLanguageChanged,
                                )
                            }
                            composable(APPEARANCE_ROUTE) { AppearanceScreen(onBack = { navController.popBackStack() }) }
                            composable(ACCESSIBILITY_ROUTE) { AccessibilityScreen(onBack = { navController.popBackStack() }) }
                            composable(SMART_DEVICES_ROUTE) { SmartDevicesScreen(onBack = { navController.popBackStack() }) }
                            composable(MORE_ORDER_ROUTE) { MoreOrderScreen(onBack = { navController.popBackStack() }) }
                            composable(NOTIFICATIONS_ROUTE) { NotificationSettingsScreen(onBack = { navController.popBackStack() }) }
                            composable(PERMISSIONS_ROUTE) { PermissionsScreen(onBack = { navController.popBackStack() }) }
                            composable(SCHOLAR_LIBRARY_ROUTE) {
                                ScholarLibraryScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenBook = { bookId -> navController.navigate("$SCHOLAR_LIBRARY_BOOK_ROUTE/$bookId") },
                                    onOpenStudyDesk = { navController.navigate(SCHOLAR_LIBRARY_STUDY_ROUTE) },
                                    onOpenStudyPath = { pathId -> navController.navigate("$SCHOLAR_LIBRARY_PATH_ROUTE/$pathId") },
                                    onOpenAuthors = { navController.navigate(SCHOLAR_LIBRARY_AUTHORS_ROUTE) },
                                    onOpenDataManager = { navController.navigate(SCHOLAR_LIBRARY_DATA_ROUTE) },
                                )
                            }
                            composable(SCHOLAR_LIBRARY_DATA_ROUTE) { ScholarLibraryDataManagerScreen(onBack = { navController.popBackStack() }) }
                            composable(route = "$SCHOLAR_LIBRARY_BOOK_ROUTE/{bookId}", arguments = listOf(navArgument("bookId") { type = NavType.StringType })) { entry ->
                                ScholarBookDetailScreen(bookId = entry.arguments?.getString("bookId").orEmpty(), onBack = { navController.popBackStack() })
                            }
                            composable(SCHOLAR_LIBRARY_STUDY_ROUTE) {
                                ScholarStudyDeskScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenSession = { pathId -> navController.navigate("$SCHOLAR_LIBRARY_SESSION_ROUTE/$pathId") },
                                    onOpenReviewCenter = { navController.navigate(SCHOLAR_LIBRARY_REVIEW_ROUTE) },
                                )
                            }
                            composable(SCHOLAR_LIBRARY_REVIEW_ROUTE) { ScholarReviewCenterScreen(onBack = { navController.popBackStack() }) }
                            composable(SCHOLAR_LIBRARY_AUTHORS_ROUTE) {
                                ScholarAuthorsScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenBook = { bookId -> navController.navigate("$SCHOLAR_LIBRARY_BOOK_ROUTE/$bookId") },
                                )
                            }
                            composable(route = "$SCHOLAR_LIBRARY_PATH_ROUTE/{pathId}", arguments = listOf(navArgument("pathId") { type = NavType.StringType })) { entry ->
                                ScholarStudyPathScreen(
                                    pathId = entry.arguments?.getString("pathId").orEmpty(),
                                    onBack = { navController.popBackStack() },
                                    onOpenBook = { bookId -> navController.navigate("$SCHOLAR_LIBRARY_BOOK_ROUTE/$bookId") },
                                    onOpenSession = { pathId -> navController.navigate("$SCHOLAR_LIBRARY_SESSION_ROUTE/$pathId") },
                                )
                            }
                            composable(route = "$SCHOLAR_LIBRARY_SESSION_ROUTE/{pathId}", arguments = listOf(navArgument("pathId") { type = NavType.StringType })) { entry ->
                                ScholarStudySessionScreen(pathId = entry.arguments?.getString("pathId").orEmpty(), onBack = { navController.popBackStack() })
                            }
                            composable(HADITH_ROUTE) { HadithScreen(onBack = { navController.popBackStack() }) }
                            composable(ADHKAR_ROUTE) { AdhkarScreen(onBack = { navController.popBackStack() }) }
                            composable(TASBIH_ROUTE) { TasbihScreen(onBack = { navController.popBackStack() }) }
                            composable(RAMADAN_ROUTE) { RamadanScreen(onBack = { navController.popBackStack() }) }
                            composable(HABITS_ROUTE) { HabitTrackerScreen(onBack = { navController.popBackStack() }) }
                            composable(ZAKAT_ROUTE) { ZakatScreen(onBack = { navController.popBackStack() }) }
                            composable(ISLAMIC_FINANCE_ROUTE) { IslamicFinanceScreen(onBack = { navController.popBackStack() }) }
                            composable(LEARN_ROUTE) {
                                LearnScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenFeature = { destination ->
                                        when (destination) {
                                            LearningFeatureDestination.FAMILY_LIFE -> navController.navigate(FAMILY_LIFE_ROUTE)
                                            LearningFeatureDestination.FINANCE -> navController.navigate(ISLAMIC_FINANCE_ROUTE)
                                        }
                                    },
                                )
                            }
                            composable(FAMILY_LIFE_ROUTE) {
                                FamilyLifeScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenQuran = { surahNumber, ayahNumber ->
                                        if (surahNumber == null) navController.navigate("quran") else {
                                            val globalAyah = ayahNumber?.let { QuranAyahIndex.globalNumber(surahNumber, it) }?.takeIf { it > 0 }
                                            if (globalAyah == null) navController.navigate("$READER_ROUTE/$surahNumber")
                                            else navController.navigate("$READER_ROUTE/$surahNumber?ayah=$globalAyah")
                                        }
                                    },
                                    onOpenHadith = { navController.navigate(HADITH_ROUTE) },
                                    onOpenAdhkar = { navController.navigate(ADHKAR_ROUTE) },
                                )
                            }
                            composable(FUNERAL_WILL_ROUTE) { FuneralWillScreen(onBack = { navController.popBackStack() }) }
                            composable(NOORANI_NEW_MUSLIM_ROUTE) { NooraniNewMuslimScreen(onBack = { navController.popBackStack() }) }
                            composable(TRAVELER_EXPAT_ROUTE) {
                                TravelerExpatsScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenPrayerSettings = { navController.navigate(PRAYER_SETTINGS_ROUTE) },
                                )
                            }
                            composable(REFERENCE_ROUTE) { ReferenceScreen(onBack = { navController.popBackStack() }) }
                            composable(ISLAMIC_HISTORY_ROUTE) { IslamicHistoryScreen(onBack = { navController.popBackStack() }) }
                            composable(QURAN_DOWNLOADS_ROUTE) { QuranDownloadsScreen(onBack = { navController.popBackStack() }) }
                            composable(
                                route = "$PRAYER_SETTINGS_ROUTE?alertPrayer={alertPrayer}",
                                arguments = listOf(navArgument("alertPrayer") { type = NavType.StringType; defaultValue = "" }),
                            ) { entry ->
                                val initialCustomizingPrayer = entry.arguments?.getString("alertPrayer")?.let { name -> runCatching { Prayer.valueOf(name) }.getOrNull() }
                                PrayerSettingsScreen(onOpenLocation = { navController.navigate("location") }, initialCustomizingPrayer = initialCustomizingPrayer)
                            }
                            composable(ABOUT_ROUTE) { AboutScreen(onBack = { navController.popBackStack() }, versionName = BuildConfig.VERSION_NAME) }
                            composable(PRIVACY_ROUTE) { PrivacyScreen(onBack = { navController.popBackStack() }) }
                            composable(UPDATE_ROUTE) { UpdateScreen(onBack = { navController.popBackStack() }) }
                            composable("location") { LocationScreen(onSaved = { navController.popBackStack() }) }
                        }
                    }
                }
            }
        }
        CrashReportDialog()
    }
}

@Composable
private fun rememberMidnightLocalDate(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            val zone = ZoneId.systemDefault()
            val now = ZonedDateTime.now(zone)
            val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(zone)
            val delayMillis = Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L)
            delay(delayMillis)
            today = LocalDate.now(zone)
        }
    }
    return today
}
