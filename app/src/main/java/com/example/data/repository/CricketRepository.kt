package com.example.data.repository

import com.example.data.local.CricketDao
import com.example.data.local.ScorecardCacheEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.decodeScorecards
import com.example.data.local.encodeScorecards
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.CricketMatch
import com.example.data.model.CricketSeries
import com.example.data.model.DataSourceMode
import com.example.data.model.MatchScorecardDetail
import com.example.data.model.SriLankaOfficialSchedule
import com.example.data.remote.CricketRemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class SyncOutcome(
    val sourceMode: DataSourceMode,
    val matchCount: Int,
    val warningMessage: String? = null
)

class CricketRepository(
    private val remoteDataSource: CricketRemoteDataSource,
    private val cricketDao: CricketDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    val hasValidApiKey: Boolean
        get() = remoteDataSource.hasValidApiKey

    val matchesFlow: Flow<List<CricketMatch>> = cricketDao.observeAllMatches()
        .map { entities -> mergeWithOfficialUpcomingFixtures(entities.map { it.toDomain() }) }

    val seriesFlow: Flow<List<CricketSeries>> = cricketDao.observeAllSeries()
        .map { entities -> mergeWithOfficialUpcomingSeries(entities.map { it.toDomain() }) }

    fun observeMatch(matchId: String): Flow<CricketMatch?> =
        cricketDao.observeMatchById(matchId).map { entity ->
            entity?.toDomain() ?: SriLankaOfficialSchedule.upcomingFixtures.firstOrNull { it.id == matchId }
        }

    suspend fun refreshMatches(): SyncOutcome {
        val feed = remoteDataSource.fetchMatchesAndSeries()
        val now = System.currentTimeMillis()
        val pinnedIds = cricketDao.getPinnedMatchIds().toSet()

        // Seed official upcoming Sri Lanka fixtures into Room if not already superseded by live API
        val combinedMatches = mergeWithOfficialUpcomingFixtures(feed.matches)
        if (combinedMatches.isNotEmpty()) {
            val entities = combinedMatches.map { match ->
                match.copy(
                    isPinned = pinnedIds.contains(match.id),
                    lastUpdatedEpochMs = now
                ).toEntity()
            }
            cricketDao.upsertMatches(entities)
            preferencesRepository.setLastSyncTimestamp(now)
        }

        val combinedSeries = mergeWithOfficialUpcomingSeries(feed.series)
        if (combinedSeries.isNotEmpty()) {
            cricketDao.upsertSeries(combinedSeries.map { it.toEntity() })
        }

        return SyncOutcome(
            sourceMode = feed.sourceMode,
            matchCount = combinedMatches.size,
            warningMessage = feed.warningMessage
        )
    }

    suspend fun refreshSeriesMatches(series: CricketSeries): Int {
        val seriesMatches = remoteDataSource.fetchMatchesForSeries(series)
        if (seriesMatches.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val pinnedIds = cricketDao.getPinnedMatchIds().toSet()
            val entities = seriesMatches.map { match ->
                match.copy(
                    isPinned = pinnedIds.contains(match.id),
                    lastUpdatedEpochMs = now
                ).toEntity()
            }
            cricketDao.upsertMatches(entities)
        }
        return seriesMatches.size
    }

    suspend fun loadMatchDetail(matchId: String): MatchScorecardDetail? {
        val cachedMatch = cricketDao.getMatchById(matchId)?.toDomain()
            ?: SriLankaOfficialSchedule.upcomingFixtures.firstOrNull { it.id == matchId }
            ?: return null

        if (cachedMatch.source == "SLC_SCHEDULE") {
            return MatchScorecardDetail(
                match = cachedMatch,
                inningsScorecards = emptyList(),
                noticeMessage = "This Sri Lanka international fixture has not started yet. Live ball-by-ball scorecard will activate once play begins — you can pick your Match-Day Dream XI now!"
            )
        }

        val remoteDetail = remoteDataSource.fetchMatchDetail(cachedMatch)

        cricketDao.upsertMatches(
            listOf(
                remoteDetail.match.copy(
                    isPinned = cachedMatch.isPinned,
                    lastUpdatedEpochMs = System.currentTimeMillis()
                ).toEntity()
            )
        )

        if (remoteDetail.inningsScorecards.isNotEmpty()) {
            cricketDao.upsertScorecard(
                ScorecardCacheEntity(
                    matchId = matchId,
                    inningsScorecardsJson = encodeScorecards(remoteDetail.inningsScorecards),
                    updatedAtMs = System.currentTimeMillis()
                )
            )
            return remoteDetail
        }

        val cachedScorecard = cricketDao.getCachedScorecard(matchId)
        return if (cachedScorecard != null) {
            remoteDetail.copy(
                inningsScorecards = decodeScorecards(cachedScorecard.inningsScorecardsJson),
                noticeMessage = null
            )
        } else {
            remoteDetail
        }
    }

    suspend fun togglePin(matchId: String, currentlyPinned: Boolean) {
        val existing = cricketDao.getMatchById(matchId)
        if (existing == null) {
            val official = SriLankaOfficialSchedule.upcomingFixtures.firstOrNull { it.id == matchId }
            if (official != null) {
                cricketDao.upsertMatches(listOf(official.copy(isPinned = !currentlyPinned).toEntity()))
                return
            }
        }
        cricketDao.setMatchPinned(matchId, !currentlyPinned)
    }

    suspend fun clearLocalCache() {
        cricketDao.clearMatches()
        cricketDao.clearSeries()
        cricketDao.clearScorecards()
        preferencesRepository.setLastSyncTimestamp(0L)
    }

    /**
     * Merges live/cached matches with Sri Lanka's official upcoming international schedule,
     * skipping any official fixture that is already represented by a live API match on the
     * same date & format between the same teams.
     */
    private fun mergeWithOfficialUpcomingFixtures(sourceMatches: List<CricketMatch>): List<CricketMatch> {
        val result = sourceMatches.toMutableList()
        val existingIds = sourceMatches.map { it.id }.toSet()

        for (scheduled in SriLankaOfficialSchedule.upcomingFixtures) {
            if (scheduled.id in existingIds) continue
            val alreadyCoveredByLive = sourceMatches.any { live ->
                live.isSriLankaMatch &&
                    live.format == scheduled.format &&
                    live.dateIso == scheduled.dateIso &&
                    teamsOverlap(live, scheduled)
            }
            if (!alreadyCoveredByLive) {
                result.add(scheduled)
            }
        }
        return result
    }

    private fun mergeWithOfficialUpcomingSeries(sourceSeries: List<CricketSeries>): List<CricketSeries> {
        val result = sourceSeries.toMutableList()
        val existingIds = sourceSeries.map { it.id }.toSet()
        for (official in SriLankaOfficialSchedule.upcomingSeries) {
            if (official.id in existingIds) continue
            val similarExists = sourceSeries.any { s ->
                s.name.contains(official.name.substringBefore(" 20"), ignoreCase = true)
            }
            if (!similarExists) {
                result.add(official)
            }
        }
        return result
    }

    private fun teamsOverlap(a: CricketMatch, b: CricketMatch): Boolean {
        val aNames = setOf(a.teamA.name.lowercase(), a.teamB.name.lowercase())
        val bNames = setOf(b.teamA.name.lowercase(), b.teamB.name.lowercase())
        return aNames.any { it in bNames } && bNames.all { bn ->
            aNames.any { an -> an.contains(bn) || bn.contains(an) }
        }
    }
}
