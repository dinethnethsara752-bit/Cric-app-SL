package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CricketDao
import com.example.data.local.DreamXiEntity
import com.example.data.local.decodeStringList
import com.example.data.local.encodeStringList
import com.example.data.model.PlayerRole
import com.example.data.model.SquadFormat
import com.example.data.model.SquadPlayer
import com.example.data.model.SriLankaSquadDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DreamXiUiState(
    val lineupKey: String = "format_T20I",
    val format: SquadFormat = SquadFormat.T20I,
    val matchId: String? = null,
    val matchTitle: String = "",
    val squadPool: List<SquadPlayer> = emptyList(),
    val selectedPlayerIds: List<String> = emptyList(),
    val captainId: String? = null,
    val viceCaptainId: String? = null,
    val statusNotice: String? = null
) {
    val selectedPlayers: List<SquadPlayer>
        get() = selectedPlayerIds.mapNotNull { id ->
            squadPool.firstOrNull { it.id == id } ?: SriLankaSquadDirectory.playerById(id)
        }

    val selectedCount: Int get() = selectedPlayerIds.size
    val isComplete: Boolean get() = selectedPlayerIds.size == 11
    val hasCaptainAndVc: Boolean get() = captainId != null && viceCaptainId != null
    val wkCount: Int get() = selectedPlayers.count { it.role == PlayerRole.WICKETKEEPER || it.isWicketKeeper }
    val batterCount: Int get() = selectedPlayers.count { it.role == PlayerRole.BATTER }
    val allRounderCount: Int get() = selectedPlayers.count { it.role == PlayerRole.ALL_ROUNDER }
    val bowlerCount: Int get() = selectedPlayers.count { it.role == PlayerRole.BOWLER }

    fun buildShareableText(): String {
        val header = if (matchTitle.isNotBlank()) {
            "Sri Lanka Dream XI — $matchTitle (${format.shortLabel})"
        } else {
            "My Sri Lanka ${format.shortLabel} Dream XI (${format.cycleLabel})"
        }
        val lines = selectedPlayers.mapIndexed { idx, p ->
            val tags = buildList {
                if (p.id == captainId) add("C")
                if (p.id == viceCaptainId) add("VC")
                if (p.isWicketKeeper) add("WK")
            }
            val suffix = if (tags.isNotEmpty()) " (${tags.joinToString("/")})" else ""
            "${idx + 1}. ${p.name}$suffix"
        }
        return buildString {
            appendLine(header)
            appendLine("-------------------------")
            lines.forEach { appendLine(it) }
            appendLine("-------------------------")
            append("Picked on Lanka Score")
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DreamXiViewModel(
    private val cricketDao: CricketDao,
    initialFormat: SquadFormat,
    private val matchId: String?,
    private val matchTitle: String
) : ViewModel() {

    private val activeFormat = MutableStateFlow(initialFormat)
    private val noticeFlow = MutableStateFlow<String?>(null)

    private fun computeLineupKey(format: SquadFormat): String {
        return if (!matchId.isNullOrBlank()) "match_$matchId" else "format_${format.name}"
    }

    val uiState: StateFlow<DreamXiUiState> = activeFormat
        .flatMapLatest { fmt ->
            val key = computeLineupKey(fmt)
            cricketDao.observeDreamXi(key).map { saved ->
                val pool = SriLankaSquadDirectory.playersForFormat(fmt)
                val poolIds = pool.map { it.id }.toSet()
                val rawIds = saved?.let { decodeStringList(it.playerIdsJson) }.orEmpty()
                    .filter { it in poolIds }
                    .distinct()
                    .take(11)
                val cap = saved?.captainId?.takeIf { it in rawIds }
                val vc = saved?.viceCaptainId?.takeIf { it in rawIds && it != cap }
                DreamXiUiState(
                    lineupKey = key,
                    format = fmt,
                    matchId = matchId,
                    matchTitle = matchTitle.ifBlank { saved?.matchTitle.orEmpty() },
                    squadPool = pool,
                    selectedPlayerIds = rawIds,
                    captainId = cap,
                    viceCaptainId = vc,
                    statusNotice = noticeFlow.value
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DreamXiUiState(
                lineupKey = computeLineupKey(initialFormat),
                format = initialFormat,
                matchId = matchId,
                matchTitle = matchTitle,
                squadPool = SriLankaSquadDirectory.playersForFormat(initialFormat)
            )
        )

    fun switchFormat(format: SquadFormat) {
        if (matchId.isNullOrBlank()) {
            noticeFlow.value = null
            activeFormat.value = format
        }
    }

    fun togglePlayer(playerId: String) {
        val current = uiState.value
        val updated = current.selectedPlayerIds.toMutableList()
        if (playerId in updated) {
            updated.remove(playerId)
            val newCap = if (current.captainId == playerId) null else current.captainId
            val newVc = if (current.viceCaptainId == playerId) null else current.viceCaptainId
            persist(current.format, updated, newCap, newVc)
        } else {
            if (updated.size >= 11) {
                noticeFlow.update { "Playing XI is full (11/11). Tap a selected player to swap." }
                return
            }
            updated.add(playerId)
            var newCap = current.captainId
            var newVc = current.viceCaptainId
            val player = SriLankaSquadDirectory.playerById(playerId)
            if (newCap == null && player != null && current.format in player.isCaptainIn) {
                newCap = playerId
            } else if (newVc == null && player != null && current.format in player.isViceCaptainIn && newCap != playerId) {
                newVc = playerId
            }
            noticeFlow.value = null
            persist(current.format, updated, newCap, newVc)
        }
    }

    fun setCaptain(playerId: String) {
        val current = uiState.value
        if (playerId !in current.selectedPlayerIds) return
        val newVc = if (current.viceCaptainId == playerId) null else current.viceCaptainId
        persist(current.format, current.selectedPlayerIds, playerId, newVc)
    }

    fun setViceCaptain(playerId: String) {
        val current = uiState.value
        if (playerId !in current.selectedPlayerIds) return
        val newCap = if (current.captainId == playerId) null else current.captainId
        persist(current.format, current.selectedPlayerIds, newCap, playerId)
    }

    fun autoPickBalancedXi() {
        val current = uiState.value
        val suggested = SriLankaSquadDirectory.suggestedBalancedXi(current.format)
        val defaultCap = suggested.firstOrNull { id ->
            SriLankaSquadDirectory.playerById(id)?.isCaptainIn?.contains(current.format) == true
        } ?: suggested.firstOrNull()
        val defaultVc = suggested.firstOrNull { id ->
            id != defaultCap &&
                SriLankaSquadDirectory.playerById(id)?.isViceCaptainIn?.contains(current.format) == true
        } ?: suggested.getOrNull(1)
        noticeFlow.value = null
        persist(current.format, suggested, defaultCap, defaultVc)
    }

    fun clearXi() {
        val current = uiState.value
        noticeFlow.value = null
        viewModelScope.launch {
            cricketDao.deleteDreamXi(current.lineupKey)
        }
    }

    private fun persist(
        format: SquadFormat,
        playerIds: List<String>,
        captainId: String?,
        viceCaptainId: String?
    ) {
        val key = computeLineupKey(format)
        viewModelScope.launch {
            cricketDao.upsertDreamXi(
                DreamXiEntity(
                    lineupKey = key,
                    formatName = format.name,
                    matchTitle = matchTitle,
                    playerIdsJson = encodeStringList(playerIds),
                    captainId = captainId,
                    viceCaptainId = viceCaptainId,
                    updatedAtMs = System.currentTimeMillis()
                )
            )
        }
    }

    class Factory(
        private val cricketDao: CricketDao,
        private val initialFormat: SquadFormat,
        private val matchId: String?,
        private val matchTitle: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DreamXiViewModel(cricketDao, initialFormat, matchId, matchTitle) as T
        }
    }
}
