package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.SportsCricket
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.R
import com.example.data.local.CricketDao
import com.example.data.model.SquadFormat
import com.example.data.repository.CricketRepository
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.DreamXiScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.RankingsScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.ScoreboardScreen
import com.example.ui.screens.SeriesScreen
import com.example.ui.screens.SquadsScreen
import com.example.ui.viewmodel.DreamXiViewModel
import com.example.ui.viewmodel.MatchDetailViewModel
import com.example.ui.viewmodel.ScoreboardViewModel
import kotlinx.serialization.Serializable

@Serializable
object ScoreboardRoute

@Serializable
object ScheduleRoute

@Serializable
object SquadsRoute

@Serializable
object RankingsRoute

@Serializable
object SeriesRoute

@Serializable
data class MatchDetailRoute(val matchId: String)

@Serializable
data class DreamXiRoute(
    val formatName: String = SquadFormat.T20I.name,
    val matchId: String? = null,
    val matchTitle: String = ""
)

private data class TopLevelDestination(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = ScoreboardRoute,
        labelRes = R.string.nav_scoreboard,
        selectedIcon = Icons.Filled.SportsCricket,
        unselectedIcon = Icons.Outlined.SportsCricket,
        testTag = "nav_scoreboard"
    ),
    TopLevelDestination(
        route = ScheduleRoute,
        labelRes = R.string.nav_fixtures,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_schedule"
    ),
    TopLevelDestination(
        route = SquadsRoute,
        labelRes = R.string.nav_squads,
        selectedIcon = Icons.Filled.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_squads"
    ),
    TopLevelDestination(
        route = RankingsRoute,
        labelRes = R.string.nav_rankings,
        selectedIcon = Icons.Filled.Leaderboard,
        unselectedIcon = Icons.Outlined.Leaderboard,
        testTag = "nav_rankings"
    ),
    TopLevelDestination(
        route = SeriesRoute,
        labelRes = R.string.nav_series,
        selectedIcon = Icons.Filled.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_series"
    )
)

@Composable
fun LankaScoreApp(
    scoreboardViewModel: ScoreboardViewModel,
    repository: CricketRepository,
    cricketDao: CricketDao
) {
    val navController = rememberNavController()
    val uiState by scoreboardViewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }

    val showTopLevelChrome = currentDestination?.let { dest ->
        dest.hasRoute(ScoreboardRoute::class) ||
            dest.hasRoute(ScheduleRoute::class) ||
            dest.hasRoute(SquadsRoute::class) ||
            dest.hasRoute(RankingsRoute::class) ||
            dest.hasRoute(SeriesRoute::class)
    } ?: true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showTopLevelChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hasRoute(dest.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hasRoute(dest.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ScoreboardRoute
                    ) {
                        composable<ScoreboardRoute> {
                            ScoreboardScreen(
                                uiState = uiState,
                                onRefresh = { scoreboardViewModel.refreshMatches() },
                                onOpenSettings = { showSettingsSheet = true },
                                onScopeChange = scoreboardViewModel::setScope,
                                onFormatChange = scoreboardViewModel::setFormat,
                                onToggleLiveOnly = scoreboardViewModel::toggleLiveOnly,
                                onClearSeriesFilter = scoreboardViewModel::clearSeriesFilter,
                                onClearAllFilters = scoreboardViewModel::clearAllFilters,
                                onDismissKeylessBanner = scoreboardViewModel::dismissKeylessBanner,
                                onMatchClick = { match ->
                                    navController.navigate(MatchDetailRoute(match.id))
                                },
                                onTogglePin = { match ->
                                    scoreboardViewModel.togglePin(match.id, match.isPinned)
                                },
                                onOpenDreamXi = { fmt, mId, mTitle ->
                                    navController.navigate(
                                        DreamXiRoute(
                                            formatName = fmt.name,
                                            matchId = mId,
                                            matchTitle = mTitle
                                        )
                                    )
                                }
                            )
                        }

                        composable<ScheduleRoute> {
                            ScheduleScreen(
                                uiState = uiState,
                                onRefresh = { scoreboardViewModel.refreshMatches() },
                                onOpenSettings = { showSettingsSheet = true },
                                onScopeChange = scoreboardViewModel::setScope,
                                onMatchClick = { match ->
                                    navController.navigate(MatchDetailRoute(match.id))
                                },
                                onTogglePin = { match ->
                                    scoreboardViewModel.togglePin(match.id, match.isPinned)
                                }
                            )
                        }

                        composable<SquadsRoute> {
                            SquadsScreen(
                                onOpenSettings = { showSettingsSheet = true },
                                onOpenDreamXi = { fmt ->
                                    navController.navigate(
                                        DreamXiRoute(formatName = fmt.name)
                                    )
                                }
                            )
                        }

                        composable<RankingsRoute> {
                            RankingsScreen(
                                onOpenSettings = { showSettingsSheet = true }
                            )
                        }

                        composable<SeriesRoute> {
                            SeriesScreen(
                                uiState = uiState,
                                onRefresh = { scoreboardViewModel.refreshMatches() },
                                onOpenSettings = { showSettingsSheet = true },
                                onSeriesClick = { series ->
                                    scoreboardViewModel.filterBySeries(series)
                                    navigateTopLevel(ScoreboardRoute)
                                }
                            )
                        }

                        composable<MatchDetailRoute> { entry ->
                            val args = entry.toRoute<MatchDetailRoute>()
                            val detailViewModel: MatchDetailViewModel = viewModel(
                                key = "match_detail_${args.matchId}",
                                factory = MatchDetailViewModel.Factory(args.matchId, repository)
                            )
                            val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()

                            MatchDetailScreen(
                                uiState = detailState,
                                onBack = { navController.popBackStack() },
                                onRefresh = { detailViewModel.refreshScorecard() },
                                onTogglePin = { detailViewModel.togglePin() },
                                onSelectInnings = { detailViewModel.selectInnings(it) },
                                onPickMatchDreamXi = { match ->
                                    navController.navigate(
                                        DreamXiRoute(
                                            formatName = SquadFormat.fromMatchFormat(match.format).name,
                                            matchId = match.id,
                                            matchTitle = match.title
                                        )
                                    )
                                }
                            )
                        }

                        composable<DreamXiRoute> { entry ->
                            val args = entry.toRoute<DreamXiRoute>()
                            val initialFmt = runCatching {
                                SquadFormat.valueOf(args.formatName)
                            }.getOrDefault(SquadFormat.T20I)
                            val dreamXiViewModel: DreamXiViewModel = viewModel(
                                key = "dream_xi_${args.matchId ?: args.formatName}",
                                factory = DreamXiViewModel.Factory(
                                    cricketDao = cricketDao,
                                    initialFormat = initialFmt,
                                    matchId = args.matchId,
                                    matchTitle = args.matchTitle
                                )
                            )
                            val dreamState by dreamXiViewModel.uiState.collectAsStateWithLifecycle()

                            DreamXiScreen(
                                uiState = dreamState,
                                onBack = { navController.popBackStack() },
                                onSwitchFormat = dreamXiViewModel::switchFormat,
                                onTogglePlayer = dreamXiViewModel::togglePlayer,
                                onSetCaptain = dreamXiViewModel::setCaptain,
                                onSetViceCaptain = dreamXiViewModel::setViceCaptain,
                                onAutoPick = dreamXiViewModel::autoPickBalancedXi,
                                onClearXi = dreamXiViewModel::clearXi
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            preferences = uiState.preferences,
            hasValidApiKey = uiState.hasValidApiKey,
            sourceMode = uiState.sourceMode,
            onThemeModeChange = scoreboardViewModel::setThemeMode,
            onAutoRefreshChange = scoreboardViewModel::setAutoRefreshInterval,
            onIncludeDomesticChange = scoreboardViewModel::setIncludeDomestic,
            onClearCache = scoreboardViewModel::clearCache,
            onDismiss = { showSettingsSheet = false }
        )
    }
}
