package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.IccRankingsDirectory
import com.example.data.model.RankingFormat
import com.example.data.model.TeamRankingEntry
import com.example.data.model.TeamSummary
import com.example.ui.components.TeamCrest
import com.example.ui.theme.LocalCricketColors
import com.example.ui.theme.ScoreNumberTextStyle
import com.example.ui.theme.StatMonoTextStyle
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RankingsScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFormat by rememberSaveable { mutableStateOf(RankingFormat.T20I) }

    val table = remember(selectedFormat) {
        IccRankingsDirectory.tableFor(selectedFormat)
    }
    val sriLankaEntry = remember(table) { table.firstOrNull { it.isSriLanka } }
    val teamAboveSriLanka = remember(table, sriLankaEntry) {
        sriLankaEntry?.let { sl -> table.firstOrNull { it.position == sl.position - 1 } }
    }
    val maxRating = remember(table) { table.maxOfOrNull { it.rating }?.coerceAtLeast(1) ?: 100 }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .statusBarsPadding()
                .testTag("rankings_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item(key = "rankings_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.rankings_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.rankings_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("rankings_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Format Switcher: T20I | ODI | Test
            item(key = "rankings_format_selector") {
                val formats = RankingFormat.entries
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rankings_format_segmented")
                ) {
                    formats.forEachIndexed { idx, fmt ->
                        SegmentedButton(
                            selected = selectedFormat == fmt,
                            onClick = { selectedFormat = fmt },
                            shape = SegmentedButtonDefaults.itemShape(idx, formats.size),
                            modifier = Modifier.testTag("rankings_fmt_${fmt.name.lowercase()}")
                        ) {
                            Text(fmt.shortLabel)
                        }
                    }
                }
            }

            // Sri Lanka Standing Spotlight Card
            if (sriLankaEntry != null) {
                item(key = "sl_rank_spotlight") {
                    SriLankaRankSpotlightCard(
                        format = selectedFormat,
                        entry = sriLankaEntry,
                        teamAbove = teamAboveSriLanka
                    )
                }
            }

            // Full Ranking Table Card
            item(key = "rankings_table_card") {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rankings_table_${selectedFormat.name.lowercase()}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedFormat.fullTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.rankings_top_10),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Table Column Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.col_rank_pos),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(30.dp)
                            )
                            Text(
                                text = stringResource(R.string.col_rank_team),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(2.2f)
                            )
                            Text(
                                text = stringResource(R.string.col_rank_matches),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.55f)
                            )
                            Text(
                                text = stringResource(R.string.col_rank_points),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.95f)
                            )
                            Text(
                                text = stringResource(R.string.col_rank_rating),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.75f)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        table.forEachIndexed { idx, entry ->
                            TeamRankingRow(
                                entry = entry,
                                maxRating = maxRating
                            )
                            if (idx < table.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "rankings_footer_note") {
                Text(
                    text = IccRankingsDirectory.LAST_UPDATED_LABEL,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SriLankaRankSpotlightCard(
    format: RankingFormat,
    entry: TeamRankingEntry,
    teamAbove: TeamRankingEntry?
) {
    val cricketColors = LocalCricketColors.current
    val numberFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    Surface(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.3.dp, cricketColors.lankaGold.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            cricketColors.lankaNavy,
                            cricketColors.lankaNavy.copy(alpha = 0.88f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    TeamCrest(
                        team = TeamSummary(
                            name = "Sri Lanka",
                            shortName = "SL",
                            isSriLanka = true
                        )
                    )
                    Column {
                        Text(
                            text = "SRI LANKA • ${format.shortLabel.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = cricketColors.lankaGold
                        )
                        Text(
                            text = "Ranked #${entry.position} in the World",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                Surface(
                    color = cricketColors.lankaGold,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "#${entry.position}",
                            style = ScoreNumberTextStyle,
                            color = cricketColors.lankaNavy
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpotlightStatBox(
                    label = stringResource(R.string.col_rank_matches),
                    value = entry.matches.toString(),
                    modifier = Modifier.weight(1f)
                )
                SpotlightStatBox(
                    label = stringResource(R.string.col_rank_points),
                    value = numberFmt.format(entry.points),
                    modifier = Modifier.weight(1f)
                )
                SpotlightStatBox(
                    label = stringResource(R.string.col_rank_rating),
                    value = entry.rating.toString(),
                    highlight = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (teamAbove != null) {
                val gap = (teamAbove.rating - entry.rating).coerceAtLeast(0)
                val gapText = if (gap == 0) {
                    "Level on rating with #${teamAbove.position} ${teamAbove.teamName}"
                } else {
                    "$gap rating ${if (gap == 1) "pt" else "pts"} behind #${teamAbove.position} ${teamAbove.teamName}"
                }
                Text(
                    text = gapText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f)
                )
            }
        }
    }
}

@Composable
private fun SpotlightStatBox(
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    Surface(
        color = Color.White.copy(alpha = 0.11f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f)
            )
            Text(
                text = value,
                style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                color = if (highlight) cricketColors.lankaGold else Color.White
            )
        }
    }
}

@Composable
private fun TeamRankingRow(
    entry: TeamRankingEntry,
    maxRating: Int
) {
    val cricketColors = LocalCricketColors.current
    val numberFmt = remember { NumberFormat.getNumberInstance(Locale.US) }
    val rowBg = if (entry.isSriLanka) {
        cricketColors.lankaGold.copy(alpha = 0.16f)
    } else {
        Color.Transparent
    }

    val posBadgeBg = when {
        entry.isSriLanka -> cricketColors.lankaNavy
        entry.position == 1 -> cricketColors.lankaGold
        entry.position == 2 -> Color(0xFFB8C4D4)
        entry.position == 3 -> Color(0xFFD08C54)
        else -> Color.Transparent
    }
    val posBadgeFg = when {
        entry.isSriLanka -> cricketColors.lankaGold
        entry.position in 1..3 -> Color(0xFF0B1F4B)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val fraction = (entry.rating.toFloat() / maxRating.toFloat()).coerceIn(0.08f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(rowBg)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag("rank_row_${entry.shortName.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Position pill
        Box(
            modifier = Modifier.width(30.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(posBadgeBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.position.toString(),
                    style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = posBadgeFg
                )
            }
        }

        // Flag + Team Name + Rating Strength Bar
        Row(
            modifier = Modifier.weight(2.2f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            TeamCrest(
                team = TeamSummary(
                    name = entry.teamName,
                    shortName = entry.shortName,
                    isSriLanka = entry.isSriLanka
                ),
                modifier = Modifier.size(width = 34.dp, height = 24.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = entry.teamName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (entry.isSriLanka || entry.position <= 3) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (entry.isSriLanka) cricketColors.lankaGold else MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                            )
                    )
                }
            }
        }

        // Matches
        Text(
            text = entry.matches.toString(),
            style = StatMonoTextStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.55f)
        )

        // Points
        Text(
            text = numberFmt.format(entry.points),
            style = StatMonoTextStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.95f)
        )

        // Rating
        Box(
            modifier = Modifier.weight(0.75f),
            contentAlignment = Alignment.CenterEnd
        ) {
            Surface(
                color = if (entry.isSriLanka) {
                    cricketColors.lankaNavy
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                },
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = entry.rating.toString(),
                    style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = if (entry.isSriLanka) {
                        cricketColors.lankaGold
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}
