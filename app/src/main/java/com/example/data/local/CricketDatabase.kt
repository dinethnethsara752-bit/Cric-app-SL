package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CricketMatch
import com.example.data.model.CricketSeries
import com.example.data.model.InningsScore
import com.example.data.model.InningsScorecard
import com.example.data.model.MatchCategory
import com.example.data.model.MatchFormat
import com.example.data.model.TeamSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "cached_matches")
data class MatchEntity(
    @PrimaryKey val id: String,
    val seriesId: String,
    val seriesName: String,
    val title: String,
    val matchType: String,
    val formatName: String,
    val categoryName: String,
    val statusText: String,
    val venue: String,
    val dateIso: String,
    val dateTimeGmt: String,
    val teamAName: String,
    val teamAShort: String,
    val teamALogo: String?,
    val teamAScore: String,
    val teamAOvers: String,
    val teamABatting: Boolean,
    val teamAWinner: Boolean,
    val teamASriLanka: Boolean,
    val teamBName: String,
    val teamBShort: String,
    val teamBLogo: String?,
    val teamBScore: String,
    val teamBOvers: String,
    val teamBBatting: Boolean,
    val teamBWinner: Boolean,
    val teamBSriLanka: Boolean,
    val inningsJson: String,
    val tossWinner: String?,
    val tossChoice: String?,
    val matchWinner: String?,
    val isSriLankaMatch: Boolean,
    val isSriLankaPrimary: Boolean,
    val source: String,
    val isPinned: Boolean,
    val lastUpdatedEpochMs: Long,
    val externalUrl: String?
)

@Entity(tableName = "cached_series")
data class SeriesEntity(
    @PrimaryKey val id: String,
    val name: String,
    val startDate: String,
    val endDate: String,
    val odiCount: Int,
    val t20Count: Int,
    val testCount: Int,
    val totalMatches: Int,
    val isSriLankaSeries: Boolean
)

@Entity(tableName = "cached_scorecards")
data class ScorecardCacheEntity(
    @PrimaryKey val matchId: String,
    val inningsScorecardsJson: String,
    val updatedAtMs: Long
)

@Entity(tableName = "dream_xi_lineups")
data class DreamXiEntity(
    @PrimaryKey val lineupKey: String,
    val formatName: String,
    val matchTitle: String,
    val playerIdsJson: String,
    val captainId: String?,
    val viceCaptainId: String?,
    val updatedAtMs: Long
)

@Dao
interface CricketDao {
    @Query("SELECT * FROM cached_matches ORDER BY isPinned DESC, lastUpdatedEpochMs DESC")
    fun observeAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM cached_matches WHERE id = :matchId LIMIT 1")
    fun observeMatchById(matchId: String): Flow<MatchEntity?>

    @Query("SELECT * FROM cached_matches WHERE id = :matchId LIMIT 1")
    suspend fun getMatchById(matchId: String): MatchEntity?

    @Query("SELECT id FROM cached_matches WHERE isPinned = 1")
    suspend fun getPinnedMatchIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatches(matches: List<MatchEntity>)

    @Query("UPDATE cached_matches SET isPinned = :pinned WHERE id = :matchId")
    suspend fun setMatchPinned(matchId: String, pinned: Boolean)

    @Query("SELECT * FROM cached_series ORDER BY isSriLankaSeries DESC, startDate DESC")
    fun observeAllSeries(): Flow<List<SeriesEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSeries(series: List<SeriesEntity>)

    @Query("SELECT * FROM cached_scorecards WHERE matchId = :matchId LIMIT 1")
    suspend fun getCachedScorecard(matchId: String): ScorecardCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScorecard(scorecard: ScorecardCacheEntity)

    @Query("DELETE FROM cached_matches")
    suspend fun clearMatches()

    @Query("DELETE FROM cached_series")
    suspend fun clearSeries()

    @Query("DELETE FROM cached_scorecards")
    suspend fun clearScorecards()

    @Query("SELECT * FROM dream_xi_lineups WHERE lineupKey = :lineupKey LIMIT 1")
    fun observeDreamXi(lineupKey: String): Flow<DreamXiEntity?>

    @Query("SELECT * FROM dream_xi_lineups ORDER BY updatedAtMs DESC")
    fun observeAllDreamXis(): Flow<List<DreamXiEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDreamXi(lineup: DreamXiEntity)

    @Query("DELETE FROM dream_xi_lineups WHERE lineupKey = :lineupKey")
    suspend fun deleteDreamXi(lineupKey: String)
}

@Database(
    entities = [
        MatchEntity::class,
        SeriesEntity::class,
        ScorecardCacheEntity::class,
        DreamXiEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CricketDatabase : RoomDatabase() {
    abstract fun cricketDao(): CricketDao

    companion object {
        @Volatile
        private var INSTANCE: CricketDatabase? = null

        fun getInstance(context: Context): CricketDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CricketDatabase::class.java,
                    "lanka_score_cache.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

private val cacheJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

fun CricketMatch.toEntity(): MatchEntity = MatchEntity(
    id = id,
    seriesId = seriesId,
    seriesName = seriesName,
    title = title,
    matchType = matchType,
    formatName = format.name,
    categoryName = category.name,
    statusText = statusText,
    venue = venue,
    dateIso = dateIso,
    dateTimeGmt = dateTimeGmt,
    teamAName = teamA.name,
    teamAShort = teamA.shortName,
    teamALogo = teamA.logoUrl,
    teamAScore = teamA.scoreText,
    teamAOvers = teamA.oversText,
    teamABatting = teamA.isBatting,
    teamAWinner = teamA.isWinner,
    teamASriLanka = teamA.isSriLanka,
    teamBName = teamB.name,
    teamBShort = teamB.shortName,
    teamBLogo = teamB.logoUrl,
    teamBScore = teamB.scoreText,
    teamBOvers = teamB.oversText,
    teamBBatting = teamB.isBatting,
    teamBWinner = teamB.isWinner,
    teamBSriLanka = teamB.isSriLanka,
    inningsJson = cacheJson.encodeToString(innings),
    tossWinner = tossWinner,
    tossChoice = tossChoice,
    matchWinner = matchWinner,
    isSriLankaMatch = isSriLankaMatch,
    isSriLankaPrimary = isSriLankaPrimary,
    source = source,
    isPinned = isPinned,
    lastUpdatedEpochMs = lastUpdatedEpochMs,
    externalUrl = externalUrl
)

fun MatchEntity.toDomain(): CricketMatch {
    val parsedInnings = runCatching {
        cacheJson.decodeFromString<List<InningsScore>>(inningsJson)
    }.getOrDefault(emptyList())

    return CricketMatch(
        id = id,
        seriesId = seriesId,
        seriesName = seriesName,
        title = title,
        matchType = matchType,
        format = runCatching { MatchFormat.valueOf(formatName) }.getOrDefault(MatchFormat.OTHER),
        category = runCatching { MatchCategory.valueOf(categoryName) }.getOrDefault(MatchCategory.UPCOMING),
        statusText = statusText,
        venue = venue,
        dateIso = dateIso,
        dateTimeGmt = dateTimeGmt,
        teamA = TeamSummary(
            name = teamAName,
            shortName = teamAShort,
            logoUrl = teamALogo,
            scoreText = teamAScore,
            oversText = teamAOvers,
            isBatting = teamABatting,
            isWinner = teamAWinner,
            isSriLanka = teamASriLanka
        ),
        teamB = TeamSummary(
            name = teamBName,
            shortName = teamBShort,
            logoUrl = teamBLogo,
            scoreText = teamBScore,
            oversText = teamBOvers,
            isBatting = teamBBatting,
            isWinner = teamBWinner,
            isSriLanka = teamBSriLanka
        ),
        innings = parsedInnings,
        tossWinner = tossWinner,
        tossChoice = tossChoice,
        matchWinner = matchWinner,
        isSriLankaMatch = isSriLankaMatch,
        isSriLankaPrimary = isSriLankaPrimary,
        source = source,
        isPinned = isPinned,
        lastUpdatedEpochMs = lastUpdatedEpochMs,
        externalUrl = externalUrl
    )
}

fun CricketSeries.toEntity(): SeriesEntity = SeriesEntity(
    id = id,
    name = name,
    startDate = startDate,
    endDate = endDate,
    odiCount = odiCount,
    t20Count = t20Count,
    testCount = testCount,
    totalMatches = totalMatches,
    isSriLankaSeries = isSriLankaSeries
)

fun SeriesEntity.toDomain(): CricketSeries = CricketSeries(
    id = id,
    name = name,
    startDate = startDate,
    endDate = endDate,
    odiCount = odiCount,
    t20Count = t20Count,
    testCount = testCount,
    totalMatches = totalMatches,
    isSriLankaSeries = isSriLankaSeries
)

fun encodeScorecards(scorecards: List<InningsScorecard>): String =
    cacheJson.encodeToString(scorecards)

fun decodeScorecards(raw: String): List<InningsScorecard> =
    runCatching { cacheJson.decodeFromString<List<InningsScorecard>>(raw) }.getOrDefault(emptyList())

fun encodeStringList(items: List<String>): String =
    cacheJson.encodeToString(items)

fun decodeStringList(raw: String): List<String> =
    runCatching { cacheJson.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
