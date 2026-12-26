package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PlayerRole
import com.example.data.model.SquadFormat
import com.example.data.model.SquadPlayer
import com.example.ui.theme.LocalCricketColors
import com.example.ui.theme.StatMonoTextStyle
import com.example.ui.viewmodel.DreamXiUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DreamXiScreen(
    uiState: DreamXiUiState,
    onBack: () -> Unit,
    onSwitchFormat: (SquadFormat) -> Unit,
    onTogglePlayer: (String) -> Unit,
    onSetCaptain: (String) -> Unit,
    onSetViceCaptain: (String) -> Unit,
    onAutoPick: () -> Unit,
    onClearXi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cricketColors = LocalCricketColors.current
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    var roleFilter by rememberSaveable { mutableStateOf<PlayerRole?>(null) }

    val filteredPool = remember(uiState.squadPool, roleFilter) {
        if (roleFilter == null) uiState.squadPool else uiState.squadPool.filter { it.role == roleFilter }
    }

    fun shareXi() {
        val text = uiState.buildShareableText()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Sri Lanka Dream XI")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.dream_xi_share_chooser)))
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.dream_xi_title),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = uiState.matchTitle.ifBlank { uiState.format.title },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("dream_xi_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { shareXi() },
                        enabled = uiState.selectedCount > 0,
                        modifier = Modifier.testTag("dream_xi_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.dream_xi_share)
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
                    .testTag("dream_xi_scroll"),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Selection Progress Header
                item(key = "dream_xi_progress_header") {
                    DreamXiProgressHeader(
                        uiState = uiState,
                        onAutoPick = onAutoPick,
                        onClearXi = onClearXi
                    )
                }

                // Format Switcher when not bound to a specific match
                if (uiState.matchId.isNullOrBlank()) {
                    item(key = "dream_xi_format_picker") {
                        val formats = SquadFormat.entries
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("dream_xi_format_segmented")
                        ) {
                            formats.forEachIndexed { idx, fmt ->
                                SegmentedButton(
                                    selected = uiState.format == fmt,
                                    onClick = { onSwitchFormat(fmt) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, formats.size),
                                    modifier = Modifier.testTag("dream_xi_fmt_${fmt.name.lowercase()}")
                                ) {
                                    Text(fmt.shortLabel)
                                }
                            }
                        }
                    }
                }

                // Pick Squad vs Pitch View tabs
                item(key = "dream_xi_mode_tabs") {
                    PrimaryTabRow(selectedTabIndex = activeTab) {
                        Tab(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            text = { Text(stringResource(R.string.dream_xi_tab_pick)) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Groups,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("dream_xi_tab_pick")
                        )
                        Tab(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            text = { Text("${stringResource(R.string.dream_xi_tab_pitch)} (${uiState.selectedCount}/11)") },
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Stadium,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("dream_xi_tab_pitch")
                        )
                    }
                }

                if (!uiState.statusNotice.isNullOrBlank()) {
                    item(key = "dream_xi_notice") {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = uiState.statusNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                if (activeTab == 0) {
                    // Role filter chips
                    item(key = "dream_xi_role_chips") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = roleFilter == null,
                                    onClick = { roleFilter = null },
                                    label = { Text("${stringResource(R.string.filter_all)} (${uiState.squadPool.size})") }
                                )
                            }
                            items(PlayerRole.entries) { role ->
                                val count = uiState.squadPool.count { it.role == role }
                                FilterChip(
                                    selected = roleFilter == role,
                                    onClick = { roleFilter = if (roleFilter == role) null else role },
                                    label = { Text("${role.shortCode} ($count)") }
                                )
                            }
                        }
                    }

                    // Selectable 15-man squad player cards
                    items(filteredPool, key = { "pick_${it.id}" }) { player ->
                        val isSelected = player.id in uiState.selectedPlayerIds
                        val isCaptain = uiState.captainId == player.id
                        val isViceCaptain = uiState.viceCaptainId == player.id
                        val slotNumber = uiState.selectedPlayerIds.indexOf(player.id) + 1

                        DreamXiPlayerPickCard(
                            player = player,
                            isSelected = isSelected,
                            slotNumber = if (isSelected) slotNumber else null,
                            isCaptain = isCaptain,
                            isViceCaptain = isViceCaptain,
                            onToggleSelect = { onTogglePlayer(player.id) },
                            onSelectCaptain = { onSetCaptain(player.id) },
                            onSelectViceCaptain = { onSetViceCaptain(player.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    // Pitch Formation View + Batting Order List
                    item(key = "dream_xi_pitch_canvas") {
                        CricketPitchFormationCard(
                            selectedPlayers = uiState.selectedPlayers,
                            captainId = uiState.captainId,
                            viceCaptainId = uiState.viceCaptainId,
                            formatLabel = uiState.format.shortLabel,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    if (uiState.selectedPlayers.isNotEmpty()) {
                        item(key = "dream_xi_share_action") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { shareXi() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pitch_share_xi_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.dream_xi_share))
                                }
                                OutlinedButton(
                                    onClick = { activeTab = 0 },
                                    modifier = Modifier.testTag("pitch_edit_xi_btn")
                                ) {
                                    Text(stringResource(R.string.dream_xi_edit_xi))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DreamXiProgressHeader(
    uiState: DreamXiUiState,
    onAutoPick: () -> Unit,
    onClearXi: () -> Unit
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
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.dream_xi_selected_count, uiState.selectedCount),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                val hint = when {
                    uiState.selectedCount < 11 -> "Pick ${11 - uiState.selectedCount} more players from the 2026 ${uiState.format.shortLabel} squad"
                    !uiState.hasCaptainAndVc -> "XI locked! Tap C & VC on your selected players"
                    else -> "Match-Day Sri Lanka Playing XI ready!"
                }
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (uiState.isComplete) cricketColors.lankaGold else Color.White.copy(alpha = 0.78f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = onAutoPick,
                    color = cricketColors.lankaGold,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dream_xi_auto_pick_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = cricketColors.lankaNavy,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.dream_xi_auto_pick),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = cricketColors.lankaNavy
                        )
                    }
                }

                if (uiState.selectedCount > 0) {
                    IconButton(
                        onClick = onClearXi,
                        modifier = Modifier.testTag("dream_xi_clear_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.dream_xi_clear),
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // 11-slot progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (slot in 1..11) {
                val filled = slot <= uiState.selectedCount
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (filled) cricketColors.lankaGold else Color.White.copy(alpha = 0.18f)
                        )
                )
            }
        }

        // Role Balance Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BalancePill("WK ${uiState.wkCount}", uiState.wkCount >= 1, Modifier.weight(1f))
            BalancePill("BAT ${uiState.batterCount}", uiState.batterCount >= 2, Modifier.weight(1f))
            BalancePill("AR ${uiState.allRounderCount}", uiState.allRounderCount >= 1, Modifier.weight(1f))
            BalancePill("BOWL ${uiState.bowlerCount}", uiState.bowlerCount >= 3, Modifier.weight(1f))
        }
    }
}

@Composable
private fun BalancePill(label: String, good: Boolean, modifier: Modifier = Modifier) {
    val cricketColors = LocalCricketColors.current
    Surface(
        color = if (good) cricketColors.pitchEmerald.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f),
        border = BorderStroke(
            width = 1.dp,
            color = if (good) cricketColors.pitchEmerald.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DreamXiPlayerPickCard(
    player: SquadPlayer,
    isSelected: Boolean,
    slotNumber: Int?,
    isCaptain: Boolean,
    isViceCaptain: Boolean,
    onToggleSelect: () -> Unit,
    onSelectCaptain: () -> Unit,
    onSelectViceCaptain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current

    Card(
        onClick = onToggleSelect,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = if (isSelected) cricketColors.lankaGold else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("dream_xi_player_${player.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selection indicator circle
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) cricketColors.lankaNavy else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) cricketColors.lankaGold else MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected && slotNumber != null) {
                    Text(
                        text = slotNumber.toString(),
                        style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = cricketColors.lankaGold
                    )
                } else {
                    Text(
                        text = player.initials,
                        style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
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
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Text(
                            text = player.role.shortCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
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
            }

            if (isSelected) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LeaderToggleButton(
                        label = "C",
                        selected = isCaptain,
                        selectedBg = cricketColors.lankaGold,
                        selectedFg = cricketColors.lankaNavy,
                        onClick = onSelectCaptain,
                        testTag = "cap_btn_${player.id}"
                    )
                    LeaderToggleButton(
                        label = "VC",
                        selected = isViceCaptain,
                        selectedBg = cricketColors.lankaNavy,
                        selectedFg = cricketColors.lankaGold,
                        onClick = onSelectViceCaptain,
                        testTag = "vc_btn_${player.id}"
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Select player",
                    tint = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun LeaderToggleButton(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .background(if (selected) selectedBg else MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = 1.dp,
                color = if (selected) selectedBg else MaterialTheme.colorScheme.outline,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CricketPitchFormationCard(
    selectedPlayers: List<SquadPlayer>,
    captainId: String?,
    viceCaptainId: String?,
    formatLabel: String,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    val keepers = selectedPlayers.filter { it.role == PlayerRole.WICKETKEEPER }
    val batters = selectedPlayers.filter { it.role == PlayerRole.BATTER }
    val allRounders = selectedPlayers.filter { it.role == PlayerRole.ALL_ROUNDER }
    val bowlers = selectedPlayers.filter { it.role == PlayerRole.BOWLER }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(2.dp, cricketColors.lankaGold.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp)
        ) {
            // Custom Stadium Turf Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stripeCount = 10
                val stripeHeight = size.height / stripeCount
                val grassDark = Color(0xFF0C5C3D)
                val grassLight = Color(0xFF106F4A)
                for (i in 0 until stripeCount) {
                    drawRect(
                        color = if (i % 2 == 0) grassDark else grassLight,
                        topLeft = Offset(0f, i * stripeHeight),
                        size = Size(size.width, stripeHeight + 1f)
                    )
                }

                // Boundary rope oval
                drawOval(
                    color = Color.White.copy(alpha = 0.35f),
                    topLeft = Offset(size.width * 0.05f, size.height * 0.04f),
                    size = Size(size.width * 0.90f, size.height * 0.92f),
                    style = Stroke(width = 3f)
                )

                // 30-yard inner circle
                drawOval(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(size.width * 0.22f, size.height * 0.22f),
                    size = Size(size.width * 0.56f, size.height * 0.56f),
                    style = Stroke(
                        width = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                    )
                )

                // Center cricket pitch strip
                val pitchW = size.width * 0.12f
                val pitchH = size.height * 0.22f
                drawRoundRect(
                    color = Color(0xFFD9C096).copy(alpha = 0.85f),
                    topLeft = Offset((size.width - pitchW) / 2f, (size.height - pitchH) / 2f),
                    size = Size(pitchW, pitchH),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }

            if (selectedPlayers.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.dream_xi_pitch_empty_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.dream_xi_pitch_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SRI LANKA $formatLabel DREAM XI",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = cricketColors.lankaGold
                    )

                    if (keepers.isNotEmpty()) {
                        PitchRoleRow("WICKETKEEPERS", keepers, captainId, viceCaptainId)
                    }
                    if (batters.isNotEmpty()) {
                        PitchRoleRow("BATTERS", batters, captainId, viceCaptainId)
                    }
                    if (allRounders.isNotEmpty()) {
                        PitchRoleRow("ALL-ROUNDERS", allRounders, captainId, viceCaptainId)
                    }
                    if (bowlers.isNotEmpty()) {
                        PitchRoleRow("BOWLERS", bowlers, captainId, viceCaptainId)
                    }
                }
            }
        }
    }
}

@Composable
private fun PitchRoleRow(
    roleLabel: String,
    players: List<SquadPlayer>,
    captainId: String?,
    viceCaptainId: String?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = roleLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White.copy(alpha = 0.78f)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            players.take(5).forEach { player ->
                PitchPlayerNode(
                    player = player,
                    isCaptain = player.id == captainId,
                    isViceCaptain = player.id == viceCaptainId,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
        }
    }
}

@Composable
private fun PitchPlayerNode(
    player: SquadPlayer,
    isCaptain: Boolean,
    isViceCaptain: Boolean,
    modifier: Modifier = Modifier
) {
    val cricketColors = LocalCricketColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(horizontal = 3.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(cricketColors.lankaNavy)
                    .border(
                        width = if (isCaptain || isViceCaptain) 2.dp else 1.2.dp,
                        color = cricketColors.lankaGold,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = player.jerseyNumber?.let { "$it" } ?: player.initials,
                    style = StatMonoTextStyle.copy(fontWeight = FontWeight.Bold),
                    color = cricketColors.lankaGold
                )
            }
            if (isCaptain || isViceCaptain) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (isCaptain) cricketColors.lankaGold else Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isCaptain) "C" else "VC",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = cricketColors.lankaNavy
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        Surface(
            color = cricketColors.lankaNavy.copy(alpha = 0.92f),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = player.shortName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
