package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BattingEntry
import com.example.data.model.BowlingEntry
import com.example.data.model.CricketMatch
import com.example.data.model.InningsScorecard
import com.example.data.model.MatchCategory
import com.example.ui.components.EmptyCricketState
import com.example.ui.components.FormatBadge
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.TeamCrest
import com.example.ui.theme.LocalCricketColors
import com.example.ui.theme.ScoreNumberTextStyle
import com.example.ui.theme.StatMonoTextStyle
import com.example.ui.viewmodel.MatchDetailUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    uiState: MatchDetailUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onTogglePin: () -> Unit,
    onSelectInnings: (Int) -> Unit,
    onPickMatchDreamXi: (CricketMatch) -> Unit,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    val match = uiState.match

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = match?.let { "${it.teamA.shortName} vs ${it.teamB.shortName}" }
                                ?: stringResource(R.string.detail_title),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!match?.seriesName.isNullOrBlank()) {
                            Text(
                                text = match?.seriesName.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back)
                        )
                    }
                },
                actions = {
                    if (match != null) {
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier.testTag("detail_pin_button")
                        ) {
                            Icon(
                                imageVector = if (match.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = stringResource(
                                    if (match.isPinned) R.string.cd_unpin_match else R.string.cd_pin_match
                                ),
                                tint = if (match.isPinned) cricketColors.lankaGold else Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("detail_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh_matches)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = cricketColors.lankaNavy,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("match_detail_list"),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.isLoading) {
                    item(key = "detail_loading") {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }

                if (match != null) {
                    item(key = "broadcast_banner") {
                        MatchBroadcastBanner(
                            match = match,
                            onPickDreamXi = if (match.isSriLankaMatch) {
                                { onPickMatchDreamXi(match) }
                            } else {
                                null
                            }
                        )
                    }
                }

                item(key = "detail_tabs") {
                    PrimaryTabRow(selectedTabIndex = activeTab) {
                        Tab(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            text = { Text(stringResource(R.string.detail_tab_scorecard)) },
                            modifier = Modifier.testTag("detail_tab_scorecard")
                        )
                        Tab(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            text = { Text(stringResource(R.string.detail_tab_summary)) },
                            modifier = Modifier.testTag("detail_tab_info")
                        )
                    }
                }

                if (activeTab == 0) {
                    if (uiState.inningsScorecards.isEmpty()) {
                        item(key = "scorecard_unavailable") {
                            EmptyCricketState(
                                title = stringResource(R.string.scorecard_unavailable_title),
                                body = uiState.noticeMessage
                                    ?: stringResource(R.string.scorecard_unavailable_body),
                                primaryActionLabel = stringResource(R.string.action_refresh_now),
                                onPrimaryAction = onRefresh,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        item(key = "innings_selector") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                itemsIndexed(uiState.inningsScorecards) { idx, inn ->
                                    FilterChip(
                                        selected = idx == uiState.selectedInningsIndex,
                                        onClick = { onSelectInnings(idx) },
                                        label = { Text(inn.inningName) },
                                        modifier = Modifier.testTag("innings_chip_$idx")
                                    )
                                }
                            }
                        }

                        val activeInnings = uiState.inningsScorecards.getOrNull(uiState.selectedInningsIndex)
                        if (activeInnings != null) {
                            item(key = "batting_table") {
                                BattingScorecardCard(
                                    innings = activeInnings,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }

                            if (activeInnings.fallOfWickets.isNotEmpty()) {
                                item(key = "fow_card") {
                                    FallOfWicketsCard(
                                        innings = activeInnings,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }

                            if (activeInnings.bowling.isNotEmpty()) {
                                item(key = "bowling_table") {
                                    BowlingScorecardCard(
                                        innings = activeInnings,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                } else if (match != null) {
                    // Tab 2: Match Info & Top Performers
                    if (uiState.inningsScorecards.isNotEmpty()) {
                        item(key = "top_performers") {
                            TopPerformersCard(
                                scorecards = uiState.inningsScorecards,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    item(key = "match_info_card") {
                        MatchInfoCard(
                            match = match,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchBroadcastBanner(
    match: CricketMatch,
    onPickDreamXi: (() -> Unit)? = null
) {
    val cricketColors = LocalCricketColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        cricketColors.lankaNavy,
                        cricketColors.lankaNavy.copy(alpha = 0.92f)
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (match.category == MatchCategory.LIVE) {
                    LivePulseBadge()
                }
                FormatBadge(format = match.format, rawLabel = match.matchType)
            }

            val latestRunRate = match.innings.lastOrNull()?.runRate
            if (!latestRunRate.isNullOrBlank()) {
                Surface(
                    color = cricketColors.lankaGold.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${stringResource(R.string.label_run_rate)} $latestRunRate",
                        style = StatMonoTextStyle,
                        color = cricketColors.lankaGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Team A
        BannerTeamLine(
            team = match.teamA,
            accentGold = cricketColors.lankaGold
        )
        // Team B
        BannerTeamLine(
            team = match.teamB,
            accentGold = cricketColors.lankaGold
        )

        Surface(
            color = Color.White.copy(alpha = 0.10f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = match.statusText,
                style = MaterialTheme.typography.titleSmall,
                color = cricketColors.lankaGold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
            )
        }

        if (onPickDreamXi != null) {
            Button(
                onClick = onPickDreamXi,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cricketColors.lankaGold,
                    contentColor = cricketColors.lankaNavy
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detail_pick_dream_xi_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.dream_xi_match_detail_cta),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun BannerTeamLine(
    team: com.example.data.model.TeamSummary,
    accentGold: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TeamCrest(team = team)
            Text(
                text = team.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (team.isSriLanka) accentGold else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = team.scoreText.ifBlank { "—" },
                style = ScoreNumberTextStyle,
                color = Color.White
            )
            if (team.oversText.isNotBlank()) {
                Text(
                    text = team.oversText,
                    style = StatMonoTextStyle,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }
    }
}

@Composable
private fun BattingScorecardCard(
    innings: InningsScorecard,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = innings.inningName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${innings.totalRuns}/${innings.totalWickets}" +
                        if (innings.totalOvers.isNotBlank()) " (${innings.totalOvers})" else "",
                    style = ScoreNumberTextStyle.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.col_batter),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(2.4f)
                )
                StatHeaderCell(stringResource(R.string.col_runs), Modifier.weight(0.75f))
                StatHeaderCell(stringResource(R.string.col_balls), Modifier.weight(0.75f))
                StatHeaderCell(stringResource(R.string.col_fours), Modifier.weight(0.65f))
                StatHeaderCell(stringResource(R.string.col_sixes), Modifier.weight(0.65f))
                StatHeaderCell(stringResource(R.string.col_sr), Modifier.weight(1.0f))
            }

            innings.batting.forEachIndexed { idx, batter ->
                BattingRow(batter = batter)
                if (idx < innings.batting.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                }
            }

            if (innings.extrasSummary.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.label_extras),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = innings.extrasSummary,
                        style = StatMonoTextStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, start = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.label_total),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${innings.totalRuns}/${innings.totalWickets}" +
                        if (innings.totalOvers.isNotBlank()) " (${innings.totalOvers} ov)" else "",
                    style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun BattingRow(batter: BattingEntry) {
    val cricketColors = LocalCricketColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(2.4f)) {
            Text(
                text = if (batter.isNotOut) "${batter.playerName} *" else batter.playerName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (batter.isNotOut || batter.runs >= 50) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (batter.isNotOut) cricketColors.pitchEmerald else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = batter.dismissalText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        StatValueCell(batter.runs.toString(), Modifier.weight(0.75f), bold = true)
        StatValueCell(batter.balls.toString(), Modifier.weight(0.75f))
        StatValueCell(batter.fours.toString(), Modifier.weight(0.65f))
        StatValueCell(batter.sixes.toString(), Modifier.weight(0.65f))
        StatValueCell(batter.strikeRate, Modifier.weight(1.0f))
    }
}

@Composable
private fun BowlingScorecardCard(
    innings: InningsScorecard,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.col_bowler),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(2.4f)
                )
                StatHeaderCell(stringResource(R.string.col_overs), Modifier.weight(0.8f))
                StatHeaderCell(stringResource(R.string.col_maidens), Modifier.weight(0.65f))
                StatHeaderCell(stringResource(R.string.col_runs), Modifier.weight(0.75f))
                StatHeaderCell(stringResource(R.string.col_wickets), Modifier.weight(0.65f))
                StatHeaderCell(stringResource(R.string.col_eco), Modifier.weight(0.95f))
            }

            innings.bowling.forEachIndexed { idx, bowler ->
                BowlingRow(bowler = bowler)
                if (idx < innings.bowling.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                }
            }
        }
    }
}

@Composable
private fun BowlingRow(bowler: BowlingEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = bowler.playerName,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (bowler.wickets >= 3) FontWeight.Bold else FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(2.4f)
        )
        StatValueCell(bowler.overs, Modifier.weight(0.8f))
        StatValueCell(bowler.maidens.toString(), Modifier.weight(0.65f))
        StatValueCell(bowler.runsConceded.toString(), Modifier.weight(0.75f))
        StatValueCell(bowler.wickets.toString(), Modifier.weight(0.65f), bold = bowler.wickets > 0)
        StatValueCell(bowler.economy, Modifier.weight(0.95f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FallOfWicketsCard(
    innings: InningsScorecard,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(R.string.label_fow),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                innings.fallOfWickets.forEach { fow ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${fow.scoreAtFall}-${fow.wicketNumber} (${fow.batterName}, ${fow.overNumber})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopPerformersCard(
    scorecards: List<InningsScorecard>,
    modifier: Modifier = Modifier
) {
    val topBatter = scorecards.flatMap { it.batting }.maxByOrNull { it.runs }
    val topBowler = scorecards.flatMap { it.bowling }.maxWithOrNull(
        compareBy<BowlingEntry> { it.wickets }.thenByDescending { -it.runsConceded }
    )
    if (topBatter == null && topBowler == null) return

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.label_key_performers),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (topBatter != null) {
                InfoRow(
                    label = "Top Batter",
                    value = "${topBatter.playerName} • ${topBatter.runs} (${topBatter.balls}b)"
                )
            }
            if (topBowler != null) {
                InfoRow(
                    label = "Top Bowler",
                    value = "${topBowler.playerName} • ${topBowler.wickets}/${topBowler.runsConceded} (${topBowler.overs} ov)"
                )
            }
        }
    }
}

@Composable
private fun MatchInfoCard(
    match: CricketMatch,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoRow(stringResource(R.string.label_series), match.seriesName.ifBlank { match.title })
            InfoRow(stringResource(R.string.label_format), match.matchType)
            if (!match.tossWinner.isNullOrBlank()) {
                val choice = match.tossChoice?.let { " opted to $it" }.orEmpty()
                InfoRow(stringResource(R.string.label_toss), "${match.tossWinner}$choice")
            }
            InfoRow(stringResource(R.string.label_result), match.statusText)
            if (match.venue.isNotBlank()) {
                InfoRow(stringResource(R.string.label_venue), match.venue)
            }
            if (match.dateTimeGmt.isNotBlank() || match.dateIso.isNotBlank()) {
                InfoRow(
                    stringResource(R.string.label_date_time),
                    match.dateTimeGmt.ifBlank { match.dateIso }
                )
            }
            InfoRow(stringResource(R.string.label_source), match.source)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.38f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.62f)
        )
    }
}

@Composable
private fun StatHeaderCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
        modifier = modifier
    )
}

@Composable
private fun StatValueCell(text: String, modifier: Modifier = Modifier, bold: Boolean = false) {
    Text(
        text = text,
        style = StatMonoTextStyle.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
        ),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.End,
        maxLines = 1,
        modifier = modifier
    )
}
