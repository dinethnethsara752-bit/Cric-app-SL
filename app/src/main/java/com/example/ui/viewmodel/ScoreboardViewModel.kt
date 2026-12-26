package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AppThemeMode
import com.example.data.model.CricketMatch
import com.example.data.model.CricketSeries
import com.example.data.model.DataSourceMode
import com.example.data.model.InternationalTeamMatcher
import com.example.data.model.MatchCategory
import com.example.data.model.MatchFormat
import com.example.data.repository.CricketRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class MatchScope {
    SRI_LANKA,
    ALL_CRICKET
}

data class ScoreboardUiState(
    val matches: List<CricketMatch> = emptyList(),
    val allCachedMatchesCount: Int = 0,
    val sriLankaMatchesCount: Int = 0,
    val liveSriLankaCount: Int = 0,
    val series: List<CricketSeries> = emptyList(),
    val scope: MatchScope = MatchScope.SRI_LANKA,
    val selectedFormat: MatchFormat? = null,
    val liveOnly: Boolean = false,
    val selectedSeriesId: String? = null,
    val selectedSeriesName: String? = null,
    val isRefreshing: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val hasValidApiKey: Boolean = false,
    val sourceMode: DataSourceMode = DataSourceMode.PUBLIC_LIVE_FEED,
    val errorMessage: String? = null,
    val keylessBannerDismissed: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val secondsUntilAutoRefresh: Int = 0
) {
    val pinnedMatches: List<CricketMatch>
        get() = matches.filter { it.isPinned }

    val liveMatches: List<CricketMatch>
        get() = matches.filter { it.category == MatchCategory.LIVE && !it.isPinned }

    val resultMatches: List<CricketMatch>
        get() = matches.filter { it.category == MatchCategory.RESULT && !it.isPinned }

    val upcomingMatches: List<CricketMatch>
        get() = matches
            .filter { it.category == MatchCategory.UPCOMING && !it.isPinned }
            .sortedBy { it.dateTimeGmt.ifBlank { it.dateIso.ifBlank { "9999" } } }

    val hasActiveFilters: Boolean
        get() = selectedFormat != null || liveOnly || selectedSeriesId != null
}

private data class FilterState(
    val scope: MatchScope = MatchScope.SRI_LANKA,
    val selectedFormat: MatchFormat? = null,
    val liveOnly: Boolean = false,
    val selectedSeriesId: String? = null,
    val selectedSeriesName: String? = null,
    val keylessBannerDismissed: Boolean = false
)

private data class SyncUiState(
    val isRefreshing: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val sourceMode: DataSourceMode = DataSourceMode.PUBLIC_LIVE_FEED,
    val errorMessage: String? = null,
    val secondsUntilAutoRefresh: Int = 0
)

class ScoreboardViewModel(
    private val repository: CricketRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(FilterState())
    private val syncState = MutableStateFlow(
        SyncUiState(
            sourceMode = if (repository.hasValidApiKey) {
                DataSourceMode.CRICAPI_LIVE
            } else {
                DataSourceMode.PUBLIC_LIVE_FEED
            }
        )
    )

    val uiState: StateFlow<ScoreboardUiState> = combine(
        repository.matchesFlow,
        repository.seriesFlow,
        preferencesRepository.preferencesFlow,
        filterState,
        syncState
    ) { allMatchesRaw, allSeriesRaw, prefs, filters, sync ->
        val allMatches = allMatchesRaw.filter { match ->
            InternationalTeamMatcher.isNationalTeamMatch(
                teamAName = match.teamA.name,
                teamBName = match.teamB.name,
                seriesName = match.seriesName,
                title = match.title
            )
        }
        val allSeries = allSeriesRaw.filter { series ->
            InternationalTeamMatcher.isNationalTeamSeries(series.name)
        }

        val slFiltered = allMatches.filter { match ->
            if (prefs.includeDomesticAndAgeGroups) {
                match.isSriLankaMatch
            } else {
                match.isSriLankaPrimary
            }
        }

        val scopedMatches = when (filters.scope) {
            MatchScope.SRI_LANKA -> slFiltered
            MatchScope.ALL_CRICKET -> allMatches
        }

        val finalMatches = scopedMatches
            .asSequence()
            .filter { filters.selectedFormat == null || it.format == filters.selectedFormat }
            .filter { !filters.liveOnly || it.category == MatchCategory.LIVE }
            .filter {
                filters.selectedSeriesId == null ||
                    it.seriesId == filters.selectedSeriesId ||
                    it.seriesName.equals(filters.selectedSeriesName, ignoreCase = true)
            }
            .sortedWith(
                compareByDescending<CricketMatch> { it.isPinned }
                    .thenBy { categorySortRank(it.category) }
                    .thenByDescending { it.isSriLankaPrimary }
                    .thenByDescending { it.isSriLankaMatch }
                    .thenByDescending { it.dateTimeGmt }
            )
            .toList()

        val sortedSeries = allSeries.sortedWith(
            compareByDescending<CricketSeries> { it.isSriLankaSeries }
                .thenByDescending { it.startDate }
        )

        ScoreboardUiState(
            matches = finalMatches,
            allCachedMatchesCount = allMatches.size,
            sriLankaMatchesCount = slFiltered.size,
            liveSriLankaCount = slFiltered.count { it.category == MatchCategory.LIVE },
            series = sortedSeries,
            scope = filters.scope,
            selectedFormat = filters.selectedFormat,
            liveOnly = filters.liveOnly,
            selectedSeriesId = filters.selectedSeriesId,
            selectedSeriesName = filters.selectedSeriesName,
            isRefreshing = sync.isRefreshing,
            hasLoadedOnce = sync.hasLoadedOnce,
            hasValidApiKey = repository.hasValidApiKey,
            sourceMode = sync.sourceMode,
            errorMessage = sync.errorMessage,
            keylessBannerDismissed = filters.keylessBannerDismissed,
            preferences = prefs,
            secondsUntilAutoRefresh = sync.secondsUntilAutoRefresh
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ScoreboardUiState(hasValidApiKey = repository.hasValidApiKey)
    )

    init {
        refreshMatches()
        startAutoRefreshTicker()
    }

    private fun startAutoRefreshTicker() {
        viewModelScope.launch {
            var remaining = 30
            while (isActive) {
                delay(1000L)
                val interval = uiState.value.preferences.autoRefreshIntervalSec
                if (interval <= 0) {
                    if (syncState.value.secondsUntilAutoRefresh != 0) {
                        syncState.update { it.copy(secondsUntilAutoRefresh = 0) }
                    }
                    remaining = 30
                    continue
                }
                if (remaining > interval) remaining = interval
                remaining -= 1
                if (remaining <= 0) {
                    remaining = interval
                    if (!syncState.value.isRefreshing) {
                        refreshMatches(silent = true)
                    }
                }
                syncState.update { it.copy(secondsUntilAutoRefresh = remaining) }
            }
        }
    }

    fun refreshMatches(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) {
                syncState.update { it.copy(isRefreshing = true, errorMessage = null) }
            }
            try {
                val outcome = repository.refreshMatches()
                syncState.update {
                    it.copy(
                        isRefreshing = false,
                        hasLoadedOnce = true,
                        sourceMode = outcome.sourceMode,
                        errorMessage = outcome.warningMessage
                    )
                }
            } catch (e: Exception) {
                syncState.update {
                    it.copy(
                        isRefreshing = false,
                        hasLoadedOnce = true,
                        sourceMode = DataSourceMode.OFFLINE_CACHE,
                        errorMessage = e.localizedMessage ?: "Unable to reach live cricket servers"
                    )
                }
            }
        }
    }

    fun setScope(scope: MatchScope) {
        filterState.update { it.copy(scope = scope) }
    }

    fun setFormat(format: MatchFormat?) {
        filterState.update { it.copy(selectedFormat = format) }
    }

    fun toggleLiveOnly() {
        filterState.update { it.copy(liveOnly = !it.liveOnly) }
    }

    fun filterBySeries(series: CricketSeries) {
        filterState.update {
            it.copy(
                scope = if (series.isSriLankaSeries) MatchScope.SRI_LANKA else MatchScope.ALL_CRICKET,
                selectedSeriesId = series.id,
                selectedSeriesName = series.name,
                selectedFormat = null,
                liveOnly = false
            )
        }
        viewModelScope.launch {
            syncState.update { it.copy(isRefreshing = true) }
            runCatching { repository.refreshSeriesMatches(series) }
            syncState.update { it.copy(isRefreshing = false) }
        }
    }

    fun clearSeriesFilter() {
        filterState.update { it.copy(selectedSeriesId = null, selectedSeriesName = null) }
    }

    fun clearAllFilters() {
        filterState.update {
            it.copy(selectedFormat = null, liveOnly = false, selectedSeriesId = null, selectedSeriesName = null)
        }
    }

    fun dismissKeylessBanner() {
        filterState.update { it.copy(keylessBannerDismissed = true) }
    }

    fun togglePin(matchId: String, currentlyPinned: Boolean) {
        viewModelScope.launch {
            repository.togglePin(matchId, currentlyPinned)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setAutoRefreshInterval(seconds: Int) {
        viewModelScope.launch { preferencesRepository.setAutoRefreshInterval(seconds) }
    }

    fun setIncludeDomestic(include: Boolean) {
        viewModelScope.launch { preferencesRepository.setIncludeDomestic(include) }
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearLocalCache()
            refreshMatches()
        }
    }

    private fun categorySortRank(category: MatchCategory): Int = when (category) {
        MatchCategory.LIVE -> 0
        MatchCategory.RESULT -> 1
        MatchCategory.UPCOMING -> 2
    }

    class Factory(
        private val repository: CricketRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ScoreboardViewModel(repository, preferencesRepository) as T
        }
    }
}
