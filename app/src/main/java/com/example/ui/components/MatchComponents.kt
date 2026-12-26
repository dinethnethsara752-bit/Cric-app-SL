package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CountryFlagMapper
import com.example.data.model.CricketMatch
import com.example.data.model.DataSourceMode
import com.example.data.model.MatchCategory
import com.example.data.model.MatchFormat
import com.example.data.model.MatchWinRateCalculator
import com.example.data.model.TeamSummary
import com.example.ui.theme.LocalCricketColors
import com.example.ui.theme.ScoreNumberTextStyle
import com.example.ui.theme.StatMonoTextStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StadiumHeroHeader(
    liveSriLankaCount: Int,
    sourceMode: DataSourceMode,
    lastSyncEpochMs: Long,
    secondsUntilRefresh: Int,
    isRefreshing: Boolean,
    onRefreshClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_stadium_hero_1798227575323)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_stadium_hero_1798227575323,
            contentDescription = stringResource(R.string.cd_stadium_hero),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            cricketColors.heroScrimTop,
                            cricketColors.heroScrimBottom
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = cricketColors.lankaGold.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, cricketColors.lankaGold.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsCricket,
                            contentDescription = null,
                            tint = cricketColors.lankaGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.hero_badge_slc),
                            style = MaterialTheme.typography.labelMedium,
                            color = cricketColors.lankaGold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRefreshClick,
                        enabled = !isRefreshing,
                        modifier = Modifier.testTag("hero_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh_matches),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.testTag("hero_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (liveSriLankaCount > 0) {
                        LivePulseBadge(label = "$liveSriLankaCount SL LIVE")
                    }

                    val sourceLabel = when (sourceMode) {
                        DataSourceMode.CRICAPI_LIVE -> stringResource(R.string.feed_mode_cricapi)
                        DataSourceMode.PUBLIC_LIVE_FEED -> stringResource(R.string.feed_mode_public)
                        DataSourceMode.OFFLINE_CACHE -> stringResource(R.string.feed_mode_cached)
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    if (secondsUntilRefresh > 0) {
                        Text(
                            text = stringResource(R.string.auto_refresh_active, secondsUntilRefresh),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (lastSyncEpochMs > 0L) {
                        Text(
                            text = stringResource(R.string.last_updated_format, formatClockTime(lastSyncEpochMs)),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LivePulseBadge(
    label: String = stringResource(R.string.status_live),
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        color = cricketColors.livePulse,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(Color.White)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
    }
}

@Composable
fun FormatBadge(format: MatchFormat, rawLabel: String? = null) {
    val cricketColors = LocalCricketColors.current
    val bgColor = when (format) {
        MatchFormat.T20 -> MaterialTheme.colorScheme.secondaryContainer
        MatchFormat.ODI -> MaterialTheme.colorScheme.primaryContainer
        MatchFormat.TEST -> cricketColors.pitchEmerald.copy(alpha = 0.16f)
        MatchFormat.OTHER -> MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = when (format) {
        MatchFormat.T20 -> MaterialTheme.colorScheme.onSecondaryContainer
        MatchFormat.ODI -> MaterialTheme.colorScheme.onPrimaryContainer
        MatchFormat.TEST -> cricketColors.pitchEmerald
        MatchFormat.OTHER -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = (rawLabel?.takeIf { it.isNotBlank() && it.length <= 6 } ?: format.label),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = textColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun TeamCrest(
    team: TeamSummary,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    val flagInfo = CountryFlagMapper.resolve(team.name, team.shortName)
    val flagShape = RoundedCornerShape(7.dp)
    val borderColor = if (team.isSriLanka) cricketColors.lankaGold else MaterialTheme.colorScheme.outlineVariant
    val bgColor = flagInfo.fallbackBg
        ?: if (team.isSriLanka) cricketColors.lankaNavy else MaterialTheme.colorScheme.surfaceVariant
    val textColor = flagInfo.fallbackFg
        ?: if (team.isSriLanka) cricketColors.lankaGold else MaterialTheme.colorScheme.onSurface

    val imageModel = flagInfo.flagUrl ?: team.logoUrl

    Box(
        modifier = modifier
            .width(42.dp)
            .height(29.dp)
            .clip(flagShape)
            .background(bgColor)
            .border(
                width = if (team.isSriLanka) 1.5.dp else 1.dp,
                color = borderColor,
                shape = flagShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (flagInfo.localDrawableRes != null) {
            Image(
                painter = painterResource(id = flagInfo.localDrawableRes),
                contentDescription = stringResource(R.string.cd_team_logo, team.name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(flagShape)
            )
        } else {
            // Instant emoji or monogram fallback underneath while network flag loads (or offline)
            if (!flagInfo.emoji.isNullOrBlank()) {
                Text(
                    text = flagInfo.emoji,
                    fontSize = 18.sp,
                    maxLines = 1
                )
            } else {
                Text(
                    text = team.shortName.take(3),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                    maxLines = 1
                )
            }

            if (!imageModel.isNullOrBlank()) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = stringResource(R.string.cd_team_logo, team.name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(flagShape)
                )
            }
        }
    }
}

@Composable
fun CricketMatchCard(
    match: CricketMatch,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    showWinRate: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    val borderStroke = if (match.isSriLankaMatch) {
        BorderStroke(1.2.dp, cricketColors.slCardBorder)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (match.category == MatchCategory.LIVE) 3.dp else 1.dp),
        border = borderStroke,
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_card_${match.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top bar: format, series title, status badge, pin icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (match.category == MatchCategory.LIVE) {
                        LivePulseBadge()
                    } else {
                        val chipLabel = if (match.category == MatchCategory.RESULT) {
                            stringResource(R.string.status_result)
                        } else {
                            stringResource(R.string.status_upcoming)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    FormatBadge(format = match.format, rawLabel = match.matchType)

                    if (match.seriesName.isNotBlank()) {
                        Text(
                            text = match.seriesName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }

                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("pin_match_${match.id}")
                ) {
                    Icon(
                        imageVector = if (match.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = stringResource(
                            if (match.isPinned) R.string.cd_unpin_match else R.string.cd_pin_match
                        ),
                        tint = if (match.isPinned) cricketColors.lankaGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Team A row
            TeamScoreRow(team = match.teamA)
            Spacer(modifier = Modifier.height(10.dp))
            // Team B row
            TeamScoreRow(team = match.teamB)

            if (showWinRate) {
                Spacer(modifier = Modifier.height(12.dp))
                MatchWinRateSection(match = match)
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            // Status summary line
            val statusColor = when (match.category) {
                MatchCategory.LIVE -> cricketColors.livePulse
                MatchCategory.RESULT -> cricketColors.pitchEmerald
                MatchCategory.UPCOMING -> MaterialTheme.colorScheme.primary
            }

            Text(
                text = match.statusText,
                style = MaterialTheme.typography.labelLarge,
                color = statusColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (match.venue.isNotBlank() || match.dateIso.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (match.venue.isNotBlank()) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = match.venue,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (match.dateIso.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = match.dateIso,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchWinRateSection(
    match: CricketMatch,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    val winRate = remember(match.id, match.format, match.venue, match.teamA.name, match.teamB.name) {
        MatchWinRateCalculator.calculate(match)
    }

    val teamAColor = if (match.teamA.isSriLanka) {
        cricketColors.lankaGold
    } else {
        MaterialTheme.colorScheme.primary
    }
    val teamBColor = if (match.teamB.isSriLanka) {
        cricketColors.lankaGold
    } else {
        cricketColors.pitchEmerald
    }
    val teamATextColor = if (match.teamA.isSriLanka) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val teamBTextColor = if (match.teamB.isSriLanka) {
        MaterialTheme.colorScheme.primary
    } else {
        cricketColors.pitchEmerald
    }

    val headerLabel = if (match.category == MatchCategory.RESULT) {
        stringResource(R.string.pre_match_win_rate_label)
    } else {
        stringResource(R.string.win_rate_label)
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("win_rate_bar_${match.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(teamAColor)
                    )
                    Text(
                        text = "${match.teamA.shortName} ${winRate.teamAPercent}%",
                        style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = teamATextColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = headerLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "${winRate.teamBPercent}% ${match.teamB.shortName}",
                        style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = teamBTextColor
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(teamBColor)
                    )
                }
            }

            // Dual split win-rate bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(winRate.teamAPercent.coerceAtLeast(1).toFloat())
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 2.dp, bottomEnd = 2.dp))
                        .background(teamAColor)
                )
                Box(
                    modifier = Modifier
                        .weight(winRate.teamBPercent.coerceAtLeast(1).toFloat())
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 2.dp, bottomStart = 2.dp, topEnd = 4.dp, bottomEnd = 4.dp))
                        .background(teamBColor)
                )
            }

            Text(
                text = winRate.basisNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TeamScoreRow(team: TeamSummary) {
    val cricketColors = LocalCricketColors.current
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
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = team.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (team.isSriLanka || team.isWinner || team.isBatting) {
                                FontWeight.Bold
                            } else {
                                FontWeight.SemiBold
                            }
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (team.isBatting) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(cricketColors.livePulse)
                        )
                    }
                }
                if (team.isSriLanka) {
                    Text(
                        text = team.shortName,
                        style = MaterialTheme.typography.labelSmall,
                        color = cricketColors.lankaGold
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = team.scoreText.ifBlank { "—" },
                style = ScoreNumberTextStyle,
                color = if (team.scoreText.isNotBlank()) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            if (team.oversText.isNotBlank()) {
                Text(
                    text = team.oversText,
                    style = StatMonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun KeylessNoticeBanner(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.keyless_notice_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.keyless_notice_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_keyless_banner")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Dismiss notice",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyCricketState(
    title: String,
    body: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_pitch_empty_1798227575158)
    } else {
        null
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = R.drawable.img_pitch_empty_1798227575158,
                contentDescription = stringResource(R.string.cd_empty_pitch),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .aspectRatio(4f / 3f)
                    .clip(MaterialTheme.shapes.medium)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPrimaryAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("empty_state_primary_btn")
                ) {
                    Text(primaryActionLabel)
                }
                if (secondaryActionLabel != null && onSecondaryAction != null) {
                    OutlinedButton(
                        onClick = onSecondaryAction,
                        modifier = Modifier.testTag("empty_state_secondary_btn")
                    ) {
                        Text(secondaryActionLabel)
                    }
                }
            }
        }
    }
}

fun formatClockTime(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    return fmt.format(Date(epochMs))
}
