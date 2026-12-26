package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CricketMatch
import com.example.data.model.MatchCategory
import com.example.ui.components.CricketMatchCard
import com.example.ui.components.EmptyCricketState
import com.example.ui.viewmodel.MatchScope
import com.example.ui.viewmodel.ScoreboardUiState

private enum class ScheduleTab {
    UPCOMING,
    RESULTS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    uiState: ScoreboardUiState,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onScopeChange: (MatchScope) -> Unit,
    onMatchClick: (CricketMatch) -> Unit,
    onTogglePin: (CricketMatch) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(ScheduleTab.UPCOMING) }

    val upcomingMatches = remember(uiState.matches) {
        uiState.matches
            .filter { it.category == MatchCategory.UPCOMING || it.category == MatchCategory.LIVE }
            .sortedBy { it.dateTimeGmt.ifBlank { it.dateIso.ifBlank { "9999" } } }
    }

    val resultMatches = remember(uiState.matches) {
        uiState.matches
            .filter { it.category == MatchCategory.RESULT }
            .sortedByDescending { it.dateTimeGmt.ifBlank { it.dateIso } }
    }

    val displayedMatches = when (selectedTab) {
        ScheduleTab.UPCOMING -> upcomingMatches
        ScheduleTab.RESULTS -> resultMatches
    }

    val groupedByDate = remember(displayedMatches) {
        displayedMatches.groupBy { match ->
            match.dateIso.ifBlank { "Scheduled" }
        }
    }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .statusBarsPadding()
                    .testTag("schedule_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "schedule_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.nav_fixtures),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (uiState.scope == MatchScope.SRI_LANKA) {
                                    "Sri Lanka upcoming fixtures & recent results"
                                } else {
                                    "International national team fixtures & results"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier.testTag("schedule_refresh_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = stringResource(R.string.cd_refresh_matches),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("schedule_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = stringResource(R.string.cd_open_settings),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Scope toggle: Sri Lanka vs All Cricket right on Fixtures screen
                item(key = "fixtures_scope_selector") {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fixtures_scope_segmented")
                    ) {
                        SegmentedButton(
                            selected = uiState.scope == MatchScope.SRI_LANKA,
                            onClick = { onScopeChange(MatchScope.SRI_LANKA) },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.SportsCricket,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        ) {
                            Text(
                                text = "${stringResource(R.string.scope_sri_lanka)} (${uiState.sriLankaMatchesCount})",
                                maxLines = 1
                            )
                        }
                        SegmentedButton(
                            selected = uiState.scope == MatchScope.ALL_CRICKET,
                            onClick = { onScopeChange(MatchScope.ALL_CRICKET) },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        ) {
                            Text(
                                text = "${stringResource(R.string.scope_all_cricket)} (${uiState.allCachedMatchesCount})",
                                maxLines = 1
                            )
                        }
                    }
                }

                item(key = "schedule_tab_selector") {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("schedule_tab_segmented")
                    ) {
                        SegmentedButton(
                            selected = selectedTab == ScheduleTab.UPCOMING,
                            onClick = { selectedTab = ScheduleTab.UPCOMING },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("schedule_upcoming_tab")
                        ) {
                            Text("${stringResource(R.string.tab_upcoming)} (${upcomingMatches.size})")
                        }
                        SegmentedButton(
                            selected = selectedTab == ScheduleTab.RESULTS,
                            onClick = { selectedTab = ScheduleTab.RESULTS },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("schedule_results_tab")
                        ) {
                            Text("${stringResource(R.string.tab_results)} (${resultMatches.size})")
                        }
                    }
                }

                if (displayedMatches.isEmpty() && uiState.hasLoadedOnce) {
                    item(key = "schedule_empty") {
                        Spacer(modifier = Modifier.height(6.dp))
                        EmptyCricketState(
                            title = stringResource(R.string.empty_fixtures_title),
                            body = stringResource(R.string.empty_fixtures_body),
                            primaryActionLabel = stringResource(R.string.action_refresh_now),
                            onPrimaryAction = onRefresh,
                            secondaryActionLabel = if (uiState.scope == MatchScope.SRI_LANKA && uiState.allCachedMatchesCount > 0) {
                                stringResource(R.string.action_view_all_cricket)
                            } else {
                                null
                            },
                            onSecondaryAction = if (uiState.scope == MatchScope.SRI_LANKA && uiState.allCachedMatchesCount > 0) {
                                { onScopeChange(MatchScope.ALL_CRICKET) }
                            } else {
                                null
                            }
                        )
                    }
                } else {
                    groupedByDate.forEach { (dateLabel, matchesForDate) ->
                        item(key = "date_hdr_${selectedTab.name}_$dateLabel") {
                            SectionHeader(
                                title = dateLabel,
                                count = matchesForDate.size
                            )
                        }
                        items(matchesForDate, key = { "sched_${selectedTab.name}_${it.id}" }) { match ->
                            CricketMatchCard(
                                match = match,
                                onClick = { onMatchClick(match) },
                                onTogglePin = { onTogglePin(match) },
                                showWinRate = true
                            )
                        }
                    }
                }
            }
        }
    }
}
