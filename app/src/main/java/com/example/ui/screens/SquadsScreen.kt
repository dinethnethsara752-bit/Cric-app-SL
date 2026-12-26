package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PlayerRole
import com.example.data.model.SquadFormat
import com.example.data.model.SquadPlayer
import com.example.data.model.SriLankaSquadDirectory
import com.example.ui.theme.LocalCricketColors
import com.example.ui.theme.StatMonoTextStyle

@Composable
fun SquadsScreen(
    onOpenSettings: () -> Unit,
    onOpenDreamXi: (SquadFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFormat by rememberSaveable { mutableStateOf(SquadFormat.TEST) }
    var selectedRole by rememberSaveable { mutableStateOf<PlayerRole?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedPlayer by remember { mutableStateOf<SquadPlayer?>(null) }

    val formatSquad = remember(selectedFormat) {
        SriLankaSquadDirectory.playersForFormat(selectedFormat)
    }

    val filteredPlayers = remember(formatSquad, selectedRole, searchQuery) {
        val query = searchQuery.trim().lowercase()
        formatSquad.filter { player ->
            val matchesRole = selectedRole == null || player.role == selectedRole
            val matchesQuery = query.isBlank() ||
                player.name.lowercase().contains(query) ||
                player.battingStyle.lowercase().contains(query) ||
                player.bowlingStyle.lowercase().contains(query)
            matchesRole && matchesQuery
        }
    }

    val groupedByRole = remember(filteredPlayers) {
        PlayerRole.entries
            .map { role -> role to filteredPlayers.filter { it.role == role } }
            .filter { it.second.isNotEmpty() }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .statusBarsPadding()
                .testTag("squads_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item(key = "squads_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.squads_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.squads_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("squads_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 3-Format Switcher: Test / ODI / T20I
            item(key = "format_switcher") {
                val formats = SquadFormat.entries
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("squad_format_segmented")
                ) {
                    formats.forEachIndexed { idx, format ->
                        val count = SriLankaSquadDirectory.playersForFormat(format).size
                        SegmentedButton(
                            selected = selectedFormat == format,
                            onClick = { selectedFormat = format },
                            shape = SegmentedButtonDefaults.itemShape(idx, formats.size),
                            modifier = Modifier.testTag("squad_format_${format.name.lowercase()}")
                        ) {
                            Text(
                                text = "${format.shortLabel} ($count)",
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Format Banner Card
            item(key = "squad_overview_banner") {
                SquadOverviewBanner(
                    format = selectedFormat,
                    squad = formatSquad,
                    onBuildDreamXi = { onOpenDreamXi(selectedFormat) }
                )
            }

            // Search Field
            item(key = "squad_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.squads_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("squad_search_clear")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("squad_search_input")
                )
            }

            // Role Filter Chips
            item(key = "role_filters") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedRole == null,
                            onClick = { selectedRole = null },
                            label = { Text(stringResource(R.string.filter_all)) },
                            modifier = Modifier.testTag("role_chip_all")
                        )
                    }
                    items(PlayerRole.entries) { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = {
                                selectedRole = if (selectedRole == role) null else role
                            },
                            label = { Text(role.pluralLabel) },
                            modifier = Modifier.testTag("role_chip_${role.name.lowercase()}")
                        )
                    }
                }
            }

            if (groupedByRole.isEmpty()) {
                item(key = "no_matching_players") {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = stringResource(R.string.squads_no_results),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                groupedByRole.forEach { (role, players) ->
                    item(key = "role_header_${role.name}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = role.pluralLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${players.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(players, key = { "${selectedFormat.name}_${it.id}" }) { player ->
                        SquadPlayerCard(
                            player = player,
                            activeFormat = selectedFormat,
                            onClick = { selectedPlayer = player }
                        )
                    }
                }
            }
        }
    }

    selectedPlayer?.let { player ->
        PlayerProfileBottomSheet(
            player = player,
            onDismiss = { selectedPlayer = null }
        )
    }
}

@Composable
private fun SquadOverviewBanner(
    format: SquadFormat,
    squad: List<SquadPlayer>,
    onBuildDreamXi: () -> Unit
) {
    val cricketColors = LocalCricketColors.current
    val battersCount = squad.count { it.role == PlayerRole.BATTER }
    val wkCount = squad.count { it.role == PlayerRole.WICKETKEEPER }
    val allRoundersCount = squad.count { it.role == PlayerRole.ALL_ROUNDER }
    val bowlersCount = squad.count { it.role == PlayerRole.BOWLER }

    Surface(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.2.dp, cricketColors.lankaGold.copy(alpha = 0.55f)),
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = cricketColors.lankaGold.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = format.cycleLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = cricketColors.lankaGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = format.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = format.tourSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }

                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = squad.size.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = cricketColors.lankaGold
                        )
                        Text(
                            text = stringResource(R.string.squads_players_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Captain & Vice-Captain strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LeadershipPill(
                    badge = "C",
                    label = stringResource(R.string.squads_captain_label),
                    name = format.captainName,
                    badgeColor = cricketColors.lankaGold,
                    badgeTextColor = cricketColors.lankaNavy,
                    modifier = Modifier.weight(1f)
                )
                LeadershipPill(
                    badge = "VC",
                    label = stringResource(R.string.squads_vice_captain_label),
                    name = format.viceCaptainName,
                    badgeColor = Color.White.copy(alpha = 0.22f),
                    badgeTextColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }

            // Role breakdown pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SquadMetricChip("BAT $battersCount", Modifier.weight(1f))
                SquadMetricChip("WK $wkCount", Modifier.weight(1f))
                SquadMetricChip("AR $allRoundersCount", Modifier.weight(1f))
                SquadMetricChip("BOWL $bowlersCount", Modifier.weight(1f))
            }

            Button(
                onClick = onBuildDreamXi,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cricketColors.lankaGold,
                    contentColor = cricketColors.lankaNavy
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("squad_build_dream_xi_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.dream_xi_build_format_cta, format.shortLabel),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun LeadershipPill(
    badge: String,
    label: String,
    name: String,
    badgeColor: Color,
    badgeTextColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.10f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = badgeTextColor
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.70f),
                    maxLines = 1
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SquadMetricChip(label: String, modifier: Modifier = Modifier) {
    Surface(
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SquadPlayerCard(
    player: SquadPlayer,
    activeFormat: SquadFormat,
    onClick: () -> Unit
) {
    val cricketColors = LocalCricketColors.current
    val isCaptain = activeFormat in player.isCaptainIn
    val isViceCaptain = activeFormat in player.isViceCaptainIn

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isCaptain) 1.4.dp else 1.dp,
            color = if (isCaptain) cricketColors.slCardBorder else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCaptain) 2.dp else 0.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("squad_player_${player.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Jersey / Initials Badge
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(cricketColors.lankaNavy)
                    .border(
                        width = if (isCaptain || isViceCaptain) 2.dp else 1.dp,
                        color = if (isCaptain || isViceCaptain) cricketColors.lankaGold else cricketColors.lankaGold.copy(alpha = 0.45f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = player.jerseyNumber?.let { "#$it" } ?: player.initials,
                    style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = cricketColors.lankaGold,
                    maxLines = 1
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isCaptain) {
                        RoleTagPill(
                            text = "C",
                            bg = cricketColors.lankaGold,
                            fg = cricketColors.lankaNavy
                        )
                    } else if (isViceCaptain) {
                        RoleTagPill(
                            text = "VC",
                            bg = MaterialTheme.colorScheme.primaryContainer,
                            fg = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (player.isWicketKeeper) {
                        RoleTagPill(
                            text = "WK",
                            bg = cricketColors.pitchEmerald.copy(alpha = 0.16f),
                            fg = cricketColors.pitchEmerald
                        )
                    }
                }

                Text(
                    text = "${player.battingStyle} • ${player.bowlingStyle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // 3-Format Selection Badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(top = 3.dp)
                ) {
                    SquadFormat.entries.forEach { fmt ->
                        val selectedInFmt = fmt in player.formats
                        Surface(
                            color = if (selectedInFmt) {
                                if (fmt == activeFormat) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                }
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = fmt.shortLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selectedInFmt) {
                                    if (fmt == activeFormat) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    }
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleTagPill(text: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(5.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerProfileBottomSheet(
    player: SquadPlayer,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cricketColors = LocalCricketColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(cricketColors.lankaNavy)
                        .border(2.dp, cricketColors.lankaGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = player.jerseyNumber?.let { "#$it" } ?: player.initials,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = cricketColors.lankaGold
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Sri Lanka • ${player.role.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            PlayerDetailLine(
                icon = Icons.Filled.SportsCricket,
                label = stringResource(R.string.squads_batting_style),
                value = player.battingStyle
            )
            PlayerDetailLine(
                icon = Icons.Filled.Shield,
                label = stringResource(R.string.squads_bowling_style),
                value = player.bowlingStyle
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.squads_selected_formats),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SquadFormat.entries.forEach { fmt ->
                        val active = fmt in player.formats
                        val roleSuffix = when {
                            fmt in player.isCaptainIn -> " (C)"
                            fmt in player.isViceCaptainIn -> " (VC)"
                            else -> ""
                        }
                        Surface(
                            color = if (active) {
                                cricketColors.lankaNavy
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (active) {
                                BorderStroke(1.dp, cricketColors.lankaGold)
                            } else {
                                null
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${fmt.shortLabel}$roleSuffix",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) {
                                        cricketColors.lankaGold
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun PlayerDetailLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
