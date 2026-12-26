package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CricketMatch
import com.example.data.model.InningsScorecard
import com.example.data.repository.CricketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatchDetailUiState(
    val match: CricketMatch? = null,
    val inningsScorecards: List<InningsScorecard> = emptyList(),
    val selectedInningsIndex: Int = 0,
    val isLoading: Boolean = true,
    val noticeMessage: String? = null
)

class MatchDetailViewModel(
    private val matchId: String,
    private val repository: CricketRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchDetailUiState())
    val uiState: StateFlow<MatchDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeMatch(matchId).collectLatest { cached ->
                if (cached != null) {
                    _uiState.update { it.copy(match = cached) }
                }
            }
        }
        refreshScorecard()
    }

    fun refreshScorecard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val detail = repository.loadMatchDetail(matchId)
                if (detail != null) {
                    _uiState.update { current ->
                        val clampedIdx = current.selectedInningsIndex
                            .coerceIn(0, (detail.inningsScorecards.size - 1).coerceAtLeast(0))
                        current.copy(
                            match = detail.match,
                            inningsScorecards = detail.inningsScorecards,
                            selectedInningsIndex = clampedIdx,
                            isLoading = false,
                            noticeMessage = detail.noticeMessage
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            noticeMessage = "Match record was not found in local cache."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        noticeMessage = e.localizedMessage ?: "Failed to load scorecard"
                    )
                }
            }
        }
    }

    fun selectInnings(index: Int) {
        _uiState.update { it.copy(selectedInningsIndex = index) }
    }

    fun togglePin() {
        val current = _uiState.value.match ?: return
        viewModelScope.launch {
            repository.togglePin(current.id, current.isPinned)
        }
    }

    class Factory(
        private val matchId: String,
        private val repository: CricketRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MatchDetailViewModel(matchId, repository) as T
        }
    }
}
