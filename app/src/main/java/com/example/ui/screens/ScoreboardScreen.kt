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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.data.model.MatchCategory
import com.example.data.model.SquadFormat
import com.example.ui.theme.LocalCricketColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CricketMatch
import com.example.data.model.MatchFormat
import com.example.ui.components.CricketMatchCard
import com.example.ui.components.EmptyCricketState
import com.example.ui.components.KeylessNoticeBanner
import com.example.ui.components.StadiumHeroHeader
import com.example.ui.viewmodel.MatchScope
import com.example.ui.viewmodel.ScoreboardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreboardScreen(
    uiState: ScoreboardUiState,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onScopeChange: (MatchScope) -> Unit,
    onFormatChange: (MatchFormat?) -> Unit,
    onToggleLiveOnly: () -> Unit,
    onClearSeriesFilter: () -> Unit,
    onClearAllFilters: () -> Unit,
    onDismissKeylessBanner: () -> Unit,
    onMatchClick: (CricketMatch) -> Unit,
    onTogglePin: (CricketMatch) -> Unit,
    onOpenDreamXi: (format: SquadFormat, matchId: String?, matchTitle: String) -> Unit,
    modifier: Modifier = Modifier
) {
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
                    .testTag("scoreboard_list"),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "hero_header") {
                    StadiumHeroHeader(
                        liveSriLankaCount = uiState.liveSriLankaCount,
                        sourceMode = uiState.sourceMode,
                        lastSyncEpochMs = uiState.preferences.lastSyncEpochMs,
                        secondsUntilRefresh = uiState.secondsUntilAutoRefresh,
                        isRefreshing = uiState.isRefreshing,
                        onRefreshClick = onRefresh,
                        onSettingsClick = onOpenSettings
                    )
                }

                if (uiState.isRefreshing && !uiState.hasLoadedOnce) {
                    item(key = "loading_bar") {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                    }
                }

                // Scope selector: Sri Lanka vs All Cricket
                item(key = "scope_selector") {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("scope_segmented_control")
                    ) {
                        SegmentedButton(
                            selected = uiState.scope == MatchScope.SRI_LANKA,
                            onClick = { onScopeChange(MatchScope.SRI_LANKA) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.SportsCricket,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("scope_sri_lanka_btn")
                        ) {
                            Text(
                                text = "${stringResource(R.string.scope_sri_lanka)} (${uiState.sriLankaMatchesCount})",
                                maxLines = 1
                            )
                        }
                        SegmentedButton(
                            selected = uiState.scope == MatchScope.ALL_CRICKET,
                            onClick = { onScopeChange(MatchScope.ALL_CRICKET) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("scope_all_cricket_btn")
                        ) {
                            Text(
                                text = "${stringResource(R.string.scope_all_cricket)} (${uiState.allCachedMatchesCount})",
                                maxLines = 1
                            )
                        }
                    }
                }

                // Match-Day Dream XI Banner Card
                item(key = "match_day_dream_xi_banner") {
                    val featuredSlMatch = uiState.matches.firstOrNull {
                        it.isSriLankaMatch && (it.category == MatchCategory.LIVE || it.category == MatchCategory.UPCOMING)
                    }
                    val targetFormat = featuredSlMatch?.let { SquadFormat.fromMatchFormat(it.format) }
                        ?: SquadFormat.T20I
                    MatchDayDreamXiBanner(
                        featuredMatch = featuredSlMatch,
                        onPickDreamXi = {
                            onOpenDreamXi(
                                targetFormat,
                                featuredSlMatch?.id,
                                featuredSlMatch?.title.orEmpty()
                            )
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Format filter chips
                item(key = "format_filters") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = uiState.selectedFormat == null && !uiState.liveOnly,
                                onClick = {
                                    onFormatChange(null)
                                    if (uiState.liveOnly) onToggleLiveOnly()
                                },
                                label = { Text(stringResource(R.string.filter_all)) },
                                modifier = Modifier.testTag("chip_filter_all")
                            )
                        }
                        item {
                            FilterChip(
                                selected = uiState.liveOnly,
                                onClick = onToggleLiveOnly,
                                label = { Text(stringResource(R.string.filter_live_only)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                                    selectedLabelColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.testTag("chip_filter_live")
                            )
                        }
                        listOf(MatchFormat.T20, MatchFormat.ODI, MatchFormat.TEST).forEach { format ->
                            item {
                                FilterChip(
                                    selected = uiState.selectedFormat == format,
                                    onClick = {
                                        onFormatChange(if (uiState.selectedFormat == format) null else format)
                                    },
                                    label = { Text(format.label) },
                                    modifier = Modifier.testTag("chip_filter_${format.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // Active Series filter indicator
                if (!uiState.selectedSeriesName.isNullOrBlank()) {
                    item(key = "active_series_chip") {
                        Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                            InputChip(
                                selected = true,
                                onClick = onClearSeriesFilter,
                                label = { Text(uiState.selectedSeriesName) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear series filter",
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("active_series_filter_chip")
                            )
                        }
                    }
                }

                // Keyless live notice banner (only if no CRICAPI_KEY and not dismissed)
                if (!uiState.hasValidApiKey && !uiState.keylessBannerDismissed) {
                    item(key = "keyless_banner") {
                        KeylessNoticeBanner(
                            onDismiss = onDismissKeylessBanner,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Error notice banner
                if (!uiState.errorMessage.isNullOrBlank()) {
                    item(key = "error_banner") {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "${stringResource(R.string.error_banner_prefix)} ${uiState.errorMessage}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Empty State
                if (uiState.matches.isEmpty() && uiState.hasLoadedOnce) {
                    item(key = "empty_state") {
                        val isFiltered = uiState.hasActiveFilters
                        EmptyCricketState(
                            title = stringResource(R.string.empty_sl_live_title),
                            body = stringResource(R.string.empty_sl_live_body),
                            primaryActionLabel = if (isFiltered) {
                                stringResource(R.string.action_clear_filters)
                            } else {
                                stringResource(R.string.action_refresh_now)
                            },
                            onPrimaryAction = if (isFiltered) onClearAllFilters else onRefresh,
                            secondaryActionLabel = if (uiState.scope == MatchScope.SRI_LANKA && uiState.allCachedMatchesCount > 0) {
                                stringResource(R.string.action_view_all_cricket)
                            } else {
                                null
                            },
                            onSecondaryAction = if (uiState.scope == MatchScope.SRI_LANKA && uiState.allCachedMatchesCount > 0) {
                                { onScopeChange(MatchScope.ALL_CRICKET) }
                            } else {
                                null
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    // Pinned Section
                    if (uiState.pinnedMatches.isNotEmpty()) {
                        item(key = "header_pinned") {
                            SectionHeader(
                                title = stringResource(R.string.section_pinned),
                                count = uiState.pinnedMatches.size
                            )
                        }
                        items(uiState.pinnedMatches, key = { "pinned_${it.id}" }) { match ->
                            CricketMatchCard(
                                match = match,
                                onClick = { onMatchClick(match) },
                                onTogglePin = { onTogglePin(match) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Live Matches
                    if (uiState.liveMatches.isNotEmpty()) {
                        item(key = "header_live") {
                            SectionHeader(
                                title = stringResource(R.string.section_live_now),
                                count = uiState.liveMatches.size
                            )
                        }
                        items(uiState.liveMatches, key = { "live_${it.id}" }) { match ->
                            CricketMatchCard(
                                match = match,
                                onClick = { onMatchClick(match) },
                                onTogglePin = { onTogglePin(match) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Recent Results
                    if (uiState.resultMatches.isNotEmpty()) {
                        item(key = "header_results") {
                            SectionHeader(
                                title = stringResource(R.string.section_recent_results),
                                count = uiState.resultMatches.size
                            )
                        }
                        items(uiState.resultMatches, key = { "result_${it.id}" }) { match ->
                            CricketMatchCard(
                                match = match,
                                onClick = { onMatchClick(match) },
                                onTogglePin = { onTogglePin(match) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Upcoming Fixtures
                    if (uiState.upcomingMatches.isNotEmpty()) {
                        item(key = "header_upcoming") {
                            SectionHeader(
                                title = stringResource(R.string.section_upcoming_matches),
                                count = uiState.upcomingMatches.size
                            )
                        }
                        items(uiState.upcomingMatches, key = { "upcoming_${it.id}" }) { match ->
                            CricketMatchCard(
                                match = match,
                                onClick = { onMatchClick(match) },
                                onTogglePin = { onTogglePin(match) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MatchDayDreamXiBanner(
    featuredMatch: CricketMatch?,
    onPickDreamXi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    Surface(
        onClick = onPickDreamXi,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.2.dp, cricketColors.lankaGold.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_day_dream_xi_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            cricketColors.lankaNavy,
                            cricketColors.lankaNavy.copy(alpha = 0.88f)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = cricketColors.lankaGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (featuredMatch != null) {
                            stringResource(R.string.dream_xi_match_day_badge)
                        } else {
                            stringResource(R.string.dream_xi_banner_eyebrow)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = cricketColors.lankaGold
                    )
                }
                Text(
                    text = featuredMatch?.let { "Pick Dream XI: ${it.teamA.shortName} vs ${it.teamB.shortName}" }
                        ?: stringResource(R.string.dream_xi_banner_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.dream_xi_banner_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.80f)
                )
            }

            Surface(
                color = cricketColors.lankaGold,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.dream_xi_pick_cta),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = cricketColors.lankaNavy,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}
