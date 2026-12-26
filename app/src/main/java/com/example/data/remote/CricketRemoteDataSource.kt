package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.BattingEntry
import com.example.data.model.BowlingEntry
import com.example.data.model.CricketMatch
import com.example.data.model.CricketSeries
import com.example.data.model.DataSourceMode
import com.example.data.model.FallOfWicket
import com.example.data.model.InningsScore
import com.example.data.model.InningsScorecard
import com.example.data.model.InternationalTeamMatcher
import com.example.data.model.MatchCategory
import com.example.data.model.MatchFormat
import com.example.data.model.MatchScorecardDetail
import com.example.data.model.SriLankaMatcher
import com.example.data.model.TeamSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query
import java.io.StringReader
import java.util.Locale
import java.util.concurrent.TimeUnit

interface CricApiService {
    @GET("v1/currentMatches")
    suspend fun getCurrentMatches(
        @Query("apikey") apiKey: String,
        @Query("offset") offset: Int = 0
    ): Response<ResponseBody>

    @GET("v1/cricScore")
    suspend fun getCricScore(
        @Query("apikey") apiKey: String
    ): Response<ResponseBody>

    @GET("v1/matches")
    suspend fun getMatches(
        @Query("apikey") apiKey: String,
        @Query("offset") offset: Int = 0
    ): Response<ResponseBody>

    @GET("v1/series")
    suspend fun getSeries(
        @Query("apikey") apiKey: String,
        @Query("offset") offset: Int = 0,
        @Query("search") search: String = "Sri Lanka"
    ): Response<ResponseBody>

    @GET("v1/series_info")
    suspend fun getSeriesInfo(
        @Query("apikey") apiKey: String,
        @Query("id") seriesId: String
    ): Response<ResponseBody>

    @GET("v1/match_info")
    suspend fun getMatchInfo(
        @Query("apikey") apiKey: String,
        @Query("id") matchId: String
    ): Response<ResponseBody>

    @GET("v1/match_scorecard")
    suspend fun getMatchScorecard(
        @Query("apikey") apiKey: String,
        @Query("id") matchId: String
    ): Response<ResponseBody>
}

data class RemoteFeedResult(
    val matches: List<CricketMatch>,
    val series: List<CricketSeries>,
    val sourceMode: DataSourceMode,
    val warningMessage: String? = null
)

class CricketRemoteDataSource(
    private val okHttpClient: OkHttpClient = defaultOkHttpClient()
) {
    private val cricApiService: CricApiService = Retrofit.Builder()
        .baseUrl("https://api.cricapi.com/")
        .client(okHttpClient)
        .build()
        .create(CricApiService::class.java)

    val configuredApiKey: String
        get() = runCatching { BuildConfig.CRICAPI_KEY.trim() }.getOrDefault("")

    val hasValidApiKey: Boolean
        get() = configuredApiKey.isNotBlank() &&
            !configuredApiKey.equals("MY_CRICAPI_KEY", ignoreCase = true) &&
            !configuredApiKey.equals("null", ignoreCase = true)

    suspend fun fetchMatchesAndSeries(): RemoteFeedResult = withContext(Dispatchers.IO) {
        val mergedMatches = LinkedHashMap<String, CricketMatch>()
        val mergedSeries = LinkedHashMap<String, CricketSeries>()
        var warning: String? = null

        if (hasValidApiKey) {
            val apiKey = configuredApiKey
            var cricApiFailureReason: String? = null

            val currentBody = safeCallBody { cricApiService.getCurrentMatches(apiKey, 0) }
            if (currentBody != null) {
                extractCricApiFailureReason(currentBody)?.let { cricApiFailureReason = it }
                parseCricApiMatchesPayload(currentBody).forEach { m ->
                    mergedMatches[m.id] = m
                }
            }

            val cricScoreBody = safeCallBody { cricApiService.getCricScore(apiKey) }
            if (cricScoreBody != null) {
                if (cricApiFailureReason == null) {
                    extractCricApiFailureReason(cricScoreBody)?.let { cricApiFailureReason = it }
                }
                parseCricScorePayload(cricScoreBody).forEach { m ->
                    val existing = mergedMatches[m.id]
                    if (existing == null) {
                        mergedMatches[m.id] = m
                    } else if (existing.teamA.scoreText.isBlank() && m.teamA.scoreText.isNotBlank()) {
                        mergedMatches[m.id] = existing.copy(
                            teamA = existing.teamA.copy(
                                scoreText = m.teamA.scoreText,
                                logoUrl = existing.teamA.logoUrl ?: m.teamA.logoUrl
                            ),
                            teamB = existing.teamB.copy(
                                scoreText = m.teamB.scoreText,
                                logoUrl = existing.teamB.logoUrl ?: m.teamB.logoUrl
                            ),
                            statusText = m.statusText.ifBlank { existing.statusText },
                            category = m.category
                        )
                    }
                }
            }

            val scheduleBody = safeCallBody { cricApiService.getMatches(apiKey, 0) }
            if (scheduleBody != null) {
                parseCricApiMatchesPayload(scheduleBody).forEach { m ->
                    if (!mergedMatches.containsKey(m.id)) {
                        mergedMatches[m.id] = m
                    }
                }
            }

            val seriesBody = safeCallBody { cricApiService.getSeries(apiKey, 0, "Sri Lanka") }
            if (seriesBody != null) {
                val parsedSeries = parseCricApiSeriesPayload(seriesBody)
                    .filter { InternationalTeamMatcher.isNationalTeamSeries(it.name) }
                parsedSeries.forEach { s ->
                    mergedSeries[s.id] = s
                }
                // Prioritize 2027 & 2026 Sri Lanka national series without alphabetical month distortion
                val prioritySeries = parsedSeries
                    .sortedByDescending { seriesRecencyScore(it) }
                    .take(5)
                for (series in prioritySeries) {
                    val infoBody = safeCallBody { cricApiService.getSeriesInfo(apiKey, series.id) }
                    if (infoBody != null) {
                        parseCricApiSeriesInfoMatches(infoBody, series).forEach { m ->
                            val existing = mergedMatches[m.id]
                            if (existing == null) {
                                mergedMatches[m.id] = m
                            } else if (existing.seriesName.isBlank() || existing.seriesId.isBlank()) {
                                mergedMatches[m.id] = existing.copy(
                                    seriesId = series.id,
                                    seriesName = series.name,
                                    isSriLankaMatch = existing.isSriLankaMatch || m.isSriLankaMatch
                                )
                            }
                        }
                    }
                }
            }

            if (mergedMatches.isNotEmpty() || mergedSeries.isNotEmpty()) {
                val nationalMatches = mergedMatches.values.filter { m ->
                    InternationalTeamMatcher.isNationalTeamMatch(
                        teamAName = m.teamA.name,
                        teamBName = m.teamB.name,
                        seriesName = m.seriesName,
                        title = m.title
                    )
                }
                val nationalSeries = mergedSeries.values.filter { s ->
                    InternationalTeamMatcher.isNationalTeamSeries(s.name)
                }
                return@withContext RemoteFeedResult(
                    matches = nationalMatches,
                    series = nationalSeries,
                    sourceMode = DataSourceMode.CRICAPI_LIVE,
                    warningMessage = null
                )
            } else {
                warning = cricApiFailureReason?.let { "CricketData API: $it" }
                    ?: "CricketData API returned no active rows; using public feed & official schedule."
            }
        }

        // Keyless public live feeds (ESPNcricinfo RSS + public consumer JSON)
        val espnJsonMatches = fetchEspnPublicCurrentMatches()
        espnJsonMatches.forEach { m -> mergedMatches[m.id] = m }

        val rssMatches = fetchEspnRssLiveScores()
        rssMatches.forEach { m ->
            if (!mergedMatches.containsKey(m.id)) {
                mergedMatches[m.id] = m
            }
        }

        val nationalMatches = mergedMatches.values.filter { m ->
            InternationalTeamMatcher.isNationalTeamMatch(
                teamAName = m.teamA.name,
                teamBName = m.teamB.name,
                seriesName = m.seriesName,
                title = m.title
            )
        }

        // Derive series list from fetched national matches if series API wasn't available
        nationalMatches
            .filter { it.seriesName.isNotBlank() && InternationalTeamMatcher.isNationalTeamSeries(it.seriesName) }
            .groupBy { it.seriesId.ifBlank { it.seriesName } }
            .forEach { (sid, list) ->
                if (!mergedSeries.containsKey(sid)) {
                    val sample = list.first()
                    mergedSeries[sid] = CricketSeries(
                        id = sid,
                        name = sample.seriesName,
                        startDate = list.mapNotNull { it.dateIso.takeIf(String::isNotBlank) }.minOrNull().orEmpty(),
                        endDate = list.mapNotNull { it.dateIso.takeIf(String::isNotBlank) }.maxOrNull().orEmpty(),
                        odiCount = list.count { it.format == MatchFormat.ODI },
                        t20Count = list.count { it.format == MatchFormat.T20 },
                        testCount = list.count { it.format == MatchFormat.TEST },
                        totalMatches = list.size,
                        isSriLankaSeries = list.any { it.isSriLankaMatch } ||
                            SriLankaMatcher.isAnySriLankaTeamOrTournament(sample.seriesName)
                    )
                }
            }

        RemoteFeedResult(
            matches = nationalMatches,
            series = mergedSeries.values.filter { InternationalTeamMatcher.isNationalTeamSeries(it.name) },
            sourceMode = if (nationalMatches.isNotEmpty()) DataSourceMode.PUBLIC_LIVE_FEED else DataSourceMode.OFFLINE_CACHE,
            warningMessage = warning
        )
    }

    suspend fun fetchMatchesForSeries(series: CricketSeries): List<CricketMatch> = withContext(Dispatchers.IO) {
        if (!hasValidApiKey) return@withContext emptyList()
        if (!InternationalTeamMatcher.isNationalTeamSeries(series.name)) return@withContext emptyList()
        val infoBody = safeCallBody { cricApiService.getSeriesInfo(configuredApiKey, series.id) }
            ?: return@withContext emptyList()
        parseCricApiSeriesInfoMatches(infoBody, series).filter { m ->
            InternationalTeamMatcher.isNationalTeamMatch(
                teamAName = m.teamA.name,
                teamBName = m.teamB.name,
                seriesName = m.seriesName,
                title = m.title
            )
        }
    }

    suspend fun fetchMatchDetail(baseMatch: CricketMatch): MatchScorecardDetail = withContext(Dispatchers.IO) {
        if (hasValidApiKey && baseMatch.source == "CRICAPI") {
            val apiKey = configuredApiKey
            val scorecardBody = safeCallBody { cricApiService.getMatchScorecard(apiKey, baseMatch.id) }
            if (scorecardBody != null) {
                val parsed = parseCricApiScorecard(scorecardBody, baseMatch)
                if (parsed != null) return@withContext parsed
            }
            val infoBody = safeCallBody { cricApiService.getMatchInfo(apiKey, baseMatch.id) }
            if (infoBody != null) {
                val updatedMatch = parseCricApiMatchInfo(infoBody, baseMatch)
                return@withContext MatchScorecardDetail(
                    match = updatedMatch,
                    inningsScorecards = emptyList(),
                    noticeMessage = "Full ball-by-ball scorecard is not yet published for this fixture."
                )
            }
        }

        if (baseMatch.source == "ESPN_JSON" && baseMatch.seriesId.isNotBlank()) {
            val espnScorecard = fetchEspnPublicScorecard(baseMatch)
            if (espnScorecard != null) return@withContext espnScorecard
        }

        MatchScorecardDetail(
            match = baseMatch,
            inningsScorecards = emptyList(),
            noticeMessage = if (!hasValidApiKey) {
                "Configure CRICAPI_KEY in AI Studio Secrets for full player-by-player scorecards and fall-of-wickets data."
            } else {
                "Detailed innings scorecard is currently unavailable for this match."
            }
        )
    }

    private suspend fun safeCallBody(call: suspend () -> Response<ResponseBody>): String? {
        return try {
            val response = call()
            if (response.isSuccessful) {
                response.body()?.string()
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractCricApiFailureReason(rawJson: String): String? {
        return try {
            val root = JSONObject(rawJson)
            if (root.optString("status").equals("failure", ignoreCase = true)) {
                root.optString("reason").takeIf { it.isNotBlank() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun seriesRecencyScore(series: CricketSeries): Int {
        val text = "${series.startDate} ${series.endDate} ${series.name}"
        val yearMatch = Regex("(20\\d{2})").findAll(text).mapNotNull { it.groupValues[1].toIntOrNull() }.maxOrNull() ?: 2000
        val isoBonus = if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(series.startDate)) {
            series.startDate.replace("-", "").toIntOrNull()?.rem(10000) ?: 0
        } else {
            0
        }
        return (yearMatch * 10000) + isoBonus
    }

    private fun parseCricApiMatchesPayload(rawJson: String): List<CricketMatch> {
        val result = mutableListOf<CricketMatch>()
        try {
            val root = JSONObject(rawJson)
            if (!root.optString("status").equals("success", ignoreCase = true)) return emptyList()
            val data = root.optJSONArray("data") ?: return emptyList()
            for (i in 0 until data.length()) {
                val obj = data.optJSONObject(i) ?: continue
                parseSingleCricApiMatch(obj)?.let(result::add)
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return result
    }

    private fun parseSingleCricApiMatch(obj: JSONObject): CricketMatch? {
        val id = obj.optString("id").trim()
        if (id.isBlank()) return null
        val name = obj.optString("name", "Cricket Match").trim()
        val matchTypeRaw = obj.optString("matchType", "").trim()
        val format = MatchFormat.fromRaw(matchTypeRaw.ifBlank { name })
        val statusText = obj.optString("status", "").trim()
        val venue = obj.optString("venue", "").trim()
        val dateIso = obj.optString("date", "").trim()
        val dateTimeGmt = obj.optString("dateTimeGMT", "").trim()
        val seriesId = obj.optString("series_id", "").trim()
        val matchStarted = obj.optBoolean("matchStarted", false)
        val matchEnded = obj.optBoolean("matchEnded", false)
        val tossWinner = obj.optString("tossWinner").takeIf { it.isNotBlank() && it != "null" }
        val tossChoice = obj.optString("tossChoice").takeIf { it.isNotBlank() && it != "null" }
        val matchWinner = obj.optString("matchWinner").takeIf { it.isNotBlank() && it != "null" }

        val teamsArr = obj.optJSONArray("teams")
        val teamInfoArr = obj.optJSONArray("teamInfo")

        val team1Name = teamInfoArr?.optJSONObject(0)?.optString("name")?.takeIf { it.isNotBlank() }
            ?: teamsArr?.optString(0)?.takeIf { it.isNotBlank() }
            ?: name.split(" vs ", ignoreCase = true).getOrNull(0)?.trim()
            ?: "Team A"
        val team2Name = teamInfoArr?.optJSONObject(1)?.optString("name")?.takeIf { it.isNotBlank() }
            ?: teamsArr?.optString(1)?.takeIf { it.isNotBlank() }
            ?: name.split(" vs ", ignoreCase = true).getOrNull(1)?.substringBefore(",")?.trim()
            ?: "Team B"

        val team1Short = teamInfoArr?.optJSONObject(0)?.optString("shortname")?.takeIf { it.isNotBlank() }
            ?: SriLankaMatcher.makeShortName(team1Name)
        val team2Short = teamInfoArr?.optJSONObject(1)?.optString("shortname")?.takeIf { it.isNotBlank() }
            ?: SriLankaMatcher.makeShortName(team2Name)
        val team1Img = teamInfoArr?.optJSONObject(0)?.optString("img")?.takeIf { it.startsWith("http") }
        val team2Img = teamInfoArr?.optJSONObject(1)?.optString("img")?.takeIf { it.startsWith("http") }

        val innings = mutableListOf<InningsScore>()
        val scoreArr = obj.optJSONArray("score")
        if (scoreArr != null) {
            for (j in 0 until scoreArr.length()) {
                val s = scoreArr.optJSONObject(j) ?: continue
                val runs = if (s.has("r")) s.optInt("r", 0) else s.optInt("runs", 0)
                val wickets = if (s.has("w")) s.optInt("w", 0) else s.optInt("wickets", 0)
                val oversVal = if (s.has("o")) s.optString("o", "") else s.optString("overs", "")
                val inningName = s.optString("inning", "Innings ${j + 1}")
                innings.add(
                    InningsScore(
                        inningName = inningName,
                        runs = runs,
                        wickets = wickets,
                        overs = oversVal.removeSuffix(".0")
                    )
                )
            }
        }

        val team1Innings = innings.filter { it.inningName.contains(team1Name, ignoreCase = true) }
        val team2Innings = innings.filter { it.inningName.contains(team2Name, ignoreCase = true) }

        val team1ScoreText = team1Innings.joinToString(" & ") { it.displayScore }
        val team1OversText = team1Innings.lastOrNull()?.overs?.takeIf { it.isNotBlank() }?.let { "($it ov)" }.orEmpty()
        val team2ScoreText = team2Innings.joinToString(" & ") { it.displayScore }
        val team2OversText = team2Innings.lastOrNull()?.overs?.takeIf { it.isNotBlank() }?.let { "($it ov)" }.orEmpty()

        val category = inferCategory(matchStarted, matchEnded, statusText, innings.isNotEmpty())
        val isSlMatch = SriLankaMatcher.isAnySriLankaTeamOrTournament(team1Name, team2Name, name)
        val isSlPrimary = SriLankaMatcher.isPrimarySriLankaMatch(team1Name, team2Name)

        return CricketMatch(
            id = id,
            seriesId = seriesId,
            seriesName = name.substringAfter(", ", "").trim(),
            title = name,
            matchType = matchTypeRaw.uppercase(Locale.US).ifBlank { format.label },
            format = format,
            category = category,
            statusText = statusText.ifBlank {
                when (category) {
                    MatchCategory.LIVE -> "Match in progress"
                    MatchCategory.UPCOMING -> "Scheduled"
                    MatchCategory.RESULT -> "Completed"
                }
            },
            venue = venue,
            dateIso = dateIso,
            dateTimeGmt = dateTimeGmt,
            teamA = TeamSummary(
                name = team1Name,
                shortName = team1Short,
                logoUrl = team1Img,
                scoreText = team1ScoreText,
                oversText = team1OversText,
                isWinner = matchWinner != null && matchWinner.equals(team1Name, ignoreCase = true),
                isSriLanka = SriLankaMatcher.isAnySriLankaTeamOrTournament(team1Name)
            ),
            teamB = TeamSummary(
                name = team2Name,
                shortName = team2Short,
                logoUrl = team2Img,
                scoreText = team2ScoreText,
                oversText = team2OversText,
                isWinner = matchWinner != null && matchWinner.equals(team2Name, ignoreCase = true),
                isSriLanka = SriLankaMatcher.isAnySriLankaTeamOrTournament(team2Name)
            ),
            innings = innings,
            tossWinner = tossWinner,
            tossChoice = tossChoice,
            matchWinner = matchWinner,
            isSriLankaMatch = isSlMatch,
            isSriLankaPrimary = isSlPrimary,
            source = "CRICAPI"
        )
    }

    private fun parseCricScorePayload(rawJson: String): List<CricketMatch> {
        val result = mutableListOf<CricketMatch>()
        try {
            val root = JSONObject(rawJson)
            if (!root.optString("status").equals("success", ignoreCase = true)) return emptyList()
            val data = root.optJSONArray("data") ?: return emptyList()
            for (i in 0 until data.length()) {
                val obj = data.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                if (id.isBlank()) continue
                val t1Raw = obj.optString("t1").ifBlank { obj.optString("t", "Team A") }
                val t2Raw = obj.optString("t2", "Team B")
                val team1Name = t1Raw.substringBefore(" [").trim()
                val team2Name = t2Raw.substringBefore(" [").trim()
                val team1Short = extractBracketCode(t1Raw) ?: SriLankaMatcher.makeShortName(team1Name)
                val team2Short = extractBracketCode(t2Raw) ?: SriLankaMatcher.makeShortName(team2Name)
                val t1Score = obj.optString("t1s", "").trim()
                val t2Score = obj.optString("t2s", "").trim()
                val statusText = obj.optString("status", "").trim()
                val ms = obj.optString("ms", "").lowercase(Locale.US)
                val series = obj.optString("series", "").trim()
                val matchType = obj.optString("matchType", "").trim()
                val format = MatchFormat.fromRaw(matchType.ifBlank { series })
                val dateTimeGmt = obj.optString("dateTimeGMT", "").trim()

                val category = when (ms) {
                    "live" -> MatchCategory.LIVE
                    "result" -> MatchCategory.RESULT
                    "fixture" -> MatchCategory.UPCOMING
                    else -> inferCategory(
                        started = t1Score.isNotBlank() || t2Score.isNotBlank(),
                        ended = statusText.contains("won", ignoreCase = true),
                        status = statusText,
                        hasScore = t1Score.isNotBlank()
                    )
                }

                val isSlMatch = SriLankaMatcher.isAnySriLankaTeamOrTournament(team1Name, team2Name, series)
                val isSlPrimary = SriLankaMatcher.isPrimarySriLankaMatch(team1Name, team2Name)

                result.add(
                    CricketMatch(
                        id = id,
                        seriesName = series,
                        title = "$team1Name vs $team2Name",
                        matchType = matchType.uppercase(Locale.US).ifBlank { format.label },
                        format = format,
                        category = category,
                        statusText = statusText.ifBlank { ms.uppercase(Locale.US) },
                        dateIso = dateTimeGmt.take(10),
                        dateTimeGmt = dateTimeGmt,
                        teamA = TeamSummary(
                            name = team1Name,
                            shortName = team1Short,
                            logoUrl = obj.optString("t1img").takeIf { it.startsWith("http") },
                            scoreText = t1Score.substringBefore(" (").trim(),
                            oversText = if (t1Score.contains("(")) "(${t1Score.substringAfter("(")}" else "",
                            isSriLanka = SriLankaMatcher.isAnySriLankaTeamOrTournament(team1Name)
                        ),
                        teamB = TeamSummary(
                            name = team2Name,
                            shortName = team2Short,
                            logoUrl = obj.optString("t2img").takeIf { it.startsWith("http") },
                            scoreText = t2Score.substringBefore(" (").trim(),
                            oversText = if (t2Score.contains("(")) "(${t2Score.substringAfter("(")}" else "",
                            isSriLanka = SriLankaMatcher.isAnySriLankaTeamOrTournament(team2Name)
                        ),
                        isSriLankaMatch = isSlMatch,
                        isSriLankaPrimary = isSlPrimary,
                        source = "CRICAPI"
                    )
                )
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return result
    }

    private fun parseCricApiSeriesPayload(rawJson: String): List<CricketSeries> {
        val result = mutableListOf<CricketSeries>()
        try {
            val root = JSONObject(rawJson)
            if (!root.optString("status").equals("success", ignoreCase = true)) return emptyList()
            val data = root.optJSONArray("data") ?: return emptyList()
            for (i in 0 until data.length()) {
                val obj = data.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val name = obj.optString("name").trim()
                if (id.isBlank() || name.isBlank()) continue
                result.add(
                    CricketSeries(
                        id = id,
                        name = name,
                        startDate = obj.optString("startDate", ""),
                        endDate = obj.optString("endDate", ""),
                        odiCount = obj.optInt("odi", 0),
                        t20Count = obj.optInt("t20", 0),
                        testCount = obj.optInt("test", 0),
                        totalMatches = obj.optInt("matches", 0),
                        isSriLankaSeries = SriLankaMatcher.isAnySriLankaTeamOrTournament(name)
                    )
                )
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return result
    }

    private fun parseCricApiSeriesInfoMatches(
        rawJson: String,
        series: CricketSeries
    ): List<CricketMatch> {
        val result = mutableListOf<CricketMatch>()
        try {
            val root = JSONObject(rawJson)
            if (!root.optString("status").equals("success", ignoreCase = true)) return emptyList()
            val data = root.optJSONObject("data") ?: return emptyList()
            val matchList = data.optJSONArray("matchList") ?: return emptyList()
            for (i in 0 until matchList.length()) {
                val obj = matchList.optJSONObject(i) ?: continue
                val parsed = parseSingleCricApiMatch(obj) ?: continue
                val isSl = parsed.isSriLankaMatch || series.isSriLankaSeries
                result.add(
                    parsed.copy(
                        seriesId = series.id,
                        seriesName = series.name,
                        isSriLankaMatch = isSl
                    )
                )
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return result
    }

    private fun parseCricApiMatchInfo(rawJson: String, fallback: CricketMatch): CricketMatch {
        return try {
            val root = JSONObject(rawJson)
            val data = root.optJSONObject("data") ?: return fallback
            parseSingleCricApiMatch(data)?.copy(isPinned = fallback.isPinned) ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }

    private fun parseCricApiScorecard(rawJson: String, baseMatch: CricketMatch): MatchScorecardDetail? {
        return try {
            val root = JSONObject(rawJson)
            if (!root.optString("status").equals("success", ignoreCase = true)) return null
            val data = root.optJSONObject("data") ?: return null
            val updatedMatch = parseSingleCricApiMatch(data)?.copy(isPinned = baseMatch.isPinned) ?: baseMatch
            val scorecardArr = data.optJSONArray("scorecard") ?: JSONArray()
            val inningsCards = mutableListOf<InningsScorecard>()

            for (i in 0 until scorecardArr.length()) {
                val inn = scorecardArr.optJSONObject(i) ?: continue
                val inningName = inn.optString("inning", "Innings ${i + 1}")
                val battingList = mutableListOf<BattingEntry>()
                val battingArr = inn.optJSONArray("batting") ?: JSONArray()
                for (bIdx in 0 until battingArr.length()) {
                    val b = battingArr.optJSONObject(bIdx) ?: continue
                    val batsmanObj = b.optJSONObject("batsman")
                    val playerName = batsmanObj?.optString("name")
                        ?.takeIf { it.isNotBlank() }
                        ?: b.optString("name", "Batter")
                    val dismissal = b.optString("dismissal-text")
                        .ifBlank { b.optString("dismissal", "not out") }
                    val runs = if (b.has("r")) b.optInt("r", 0) else b.optInt("runs", 0)
                    val balls = if (b.has("b")) b.optInt("b", 0) else b.optInt("balls", 0)
                    val fours = if (b.has("4s")) b.optInt("4s", 0) else b.optInt("fours", 0)
                    val sixes = if (b.has("6s")) b.optInt("6s", 0) else b.optInt("sixes", 0)
                    val srVal = b.optDouble("sr", if (balls > 0) (runs * 100.0 / balls) else 0.0)
                    val isNotOut = dismissal.contains("not out", ignoreCase = true) || dismissal.isBlank()
                    battingList.add(
                        BattingEntry(
                            playerName = playerName,
                            dismissalText = dismissal.ifBlank { "not out" },
                            runs = runs,
                            balls = balls,
                            fours = fours,
                            sixes = sixes,
                            strikeRate = String.format(Locale.US, "%.1f", srVal),
                            isNotOut = isNotOut
                        )
                    )
                }

                val bowlingList = mutableListOf<BowlingEntry>()
                val bowlingArr = inn.optJSONArray("bowling") ?: JSONArray()
                for (bwIdx in 0 until bowlingArr.length()) {
                    val bw = bowlingArr.optJSONObject(bwIdx) ?: continue
                    val bowlerObj = bw.optJSONObject("bowler")
                    val playerName = bowlerObj?.optString("name")
                        ?.takeIf { it.isNotBlank() }
                        ?: bw.optString("name", "Bowler")
                    val overs = if (bw.has("o")) bw.optString("o", "0") else bw.optString("overs", "0")
                    val maidens = if (bw.has("m")) bw.optInt("m", 0) else bw.optInt("maidens", 0)
                    val runsConceded = if (bw.has("r")) bw.optInt("r", 0) else bw.optInt("runs", 0)
                    val wickets = if (bw.has("w")) bw.optInt("w", 0) else bw.optInt("wickets", 0)
                    val eco = bw.optDouble("eco", 0.0)
                    bowlingList.add(
                        BowlingEntry(
                            playerName = playerName,
                            overs = overs.removeSuffix(".0"),
                            maidens = maidens,
                            runsConceded = runsConceded,
                            wickets = wickets,
                            economy = String.format(Locale.US, "%.2f", eco)
                        )
                    )
                }

                val fowList = mutableListOf<FallOfWicket>()
                val fowArr = inn.optJSONArray("fow") ?: JSONArray()
                for (fIdx in 0 until fowArr.length()) {
                    val f = fowArr.optJSONObject(fIdx) ?: continue
                    fowList.add(
                        FallOfWicket(
                            wicketNumber = f.optInt("wicketNum", fIdx + 1),
                            scoreAtFall = f.optString("scoreAtFall", ""),
                            overNumber = f.optString("overNum", ""),
                            batterName = f.optString("batsman", "")
                        )
                    )
                }

                val extrasObj = inn.optJSONObject("extras")
                val extrasSummary = if (extrasObj != null) {
                    val total = extrasObj.optInt("r", extrasObj.optInt("total", 0))
                    val b = extrasObj.optInt("b", extrasObj.optInt("byes", 0))
                    val lb = extrasObj.optInt("lb", extrasObj.optInt("legByes", 0))
                    val w = extrasObj.optInt("w", extrasObj.optInt("wides", 0))
                    val nb = extrasObj.optInt("nb", extrasObj.optInt("noBalls", 0))
                    "$total (b $b, lb $lb, w $w, nb $nb)"
                } else {
                    ""
                }

                val totalsObj = inn.optJSONObject("totals")
                val totalRuns = totalsObj?.optInt("R", totalsObj.optInt("runs", 0))
                    ?: updatedMatch.innings.getOrNull(i)?.runs
                    ?: battingList.sumOf { it.runs }
                val totalWickets = totalsObj?.optInt("W", totalsObj.optInt("wickets", 0))
                    ?: updatedMatch.innings.getOrNull(i)?.wickets
                    ?: battingList.count { !it.isNotOut }
                val totalOvers = totalsObj?.optString("O")
                    ?.takeIf { it.isNotBlank() }
                    ?: totalsObj?.optString("overs")
                    ?.takeIf { it.isNotBlank() }
                    ?: updatedMatch.innings.getOrNull(i)?.overs
                    ?: ""

                inningsCards.add(
                    InningsScorecard(
                        inningName = inningName,
                        totalRuns = totalRuns,
                        totalWickets = totalWickets,
                        totalOvers = totalOvers,
                        extrasSummary = extrasSummary,
                        batting = battingList,
                        bowling = bowlingList,
                        fallOfWickets = fowList
                    )
                )
            }

            MatchScorecardDetail(
                match = updatedMatch,
                inningsScorecards = inningsCards
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchEspnPublicCurrentMatches(): List<CricketMatch> {
        val url = "https://hs-consumer-api.espncricinfo.com/v1/pages/matches/current?lang=en&latest=true"
        val body = executeGet(url) ?: return emptyList()
        val matches = mutableListOf<CricketMatch>()
        try {
            val root = JSONObject(body)
            val arr = root.optJSONArray("matches")
                ?: root.optJSONObject("content")?.optJSONArray("matches")
                ?: return emptyList()

            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("objectId").ifBlank { obj.optString("id") }
                if (id.isBlank()) continue
                val seriesObj = obj.optJSONObject("series")
                val seriesId = seriesObj?.optString("objectId").orEmpty()
                val seriesName = seriesObj?.optString("name").orEmpty()
                val title = obj.optString("title").ifBlank { obj.optString("matchLabel", "") }
                val formatStr = obj.optString("format", "")
                val format = MatchFormat.fromRaw(formatStr.ifBlank { title })
                val state = obj.optString("state", "").uppercase(Locale.US)
                val statusText = obj.optString("statusText").ifBlank { obj.optString("status", "") }
                val groundObj = obj.optJSONObject("ground") ?: obj.optJSONObject("venue")
                val venue = listOfNotNull(
                    groundObj?.optString("name")?.takeIf { it.isNotBlank() },
                    groundObj?.optString("town")?.takeIf { it.isNotBlank() && !it.startsWith("{") }
                        ?: groundObj?.optJSONObject("town")?.optString("name")?.takeIf { it.isNotBlank() }
                ).joinToString(", ")
                val startTime = obj.optString("startTime", "")
                val teamsArr = obj.optJSONArray("teams") ?: continue
                if (teamsArr.length() < 2) continue

                val t1Wrap = teamsArr.optJSONObject(0) ?: continue
                val t2Wrap = teamsArr.optJSONObject(1) ?: continue
                val t1Obj = t1Wrap.optJSONObject("team") ?: t1Wrap
                val t2Obj = t2Wrap.optJSONObject("team") ?: t2Wrap

                val t1Name = t1Obj.optString("longName").ifBlank { t1Obj.optString("name", "Team A") }
                val t2Name = t2Obj.optString("longName").ifBlank { t2Obj.optString("name", "Team B") }
                val t1Short = t1Obj.optString("abbreviation").ifBlank { SriLankaMatcher.makeShortName(t1Name) }
                val t2Short = t2Obj.optString("abbreviation").ifBlank { SriLankaMatcher.makeShortName(t2Name) }
                val t1Score = t1Wrap.optString("score", "").trim()
                val t1Info = t1Wrap.optString("scoreInfo", "").trim()
                val t2Score = t2Wrap.optString("score", "").trim()
                val t2Info = t2Wrap.optString("scoreInfo", "").trim()

                val category = when {
                    state == "LIVE" || statusText.contains("trail", true) ||
                        statusText.contains("need", true) || statusText.contains("chose to", true) -> MatchCategory.LIVE
                    state == "POST" || state == "FINISHED" || statusText.contains("won", true) ||
                        statusText.contains("drawn", true) || statusText.contains("tied", true) -> MatchCategory.RESULT
                    else -> MatchCategory.UPCOMING
                }

                val isSlMatch = SriLankaMatcher.isAnySriLankaTeamOrTournament(t1Name, t2Name, seriesName, title)
                val isSlPrimary = SriLankaMatcher.isPrimarySriLankaMatch(t1Name, t2Name)

                matches.add(
                    CricketMatch(
                        id = "espn_$id",
                        seriesId = seriesId,
                        seriesName = seriesName,
                        title = if (title.isNotBlank()) "$t1Name vs $t2Name, $title" else "$t1Name vs $t2Name",
                        matchType = formatStr.uppercase(Locale.US).ifBlank { format.label },
                        format = format,
                        category = category,
                        statusText = statusText.ifBlank { state },
                        venue = venue,
                        dateIso = startTime.take(10),
                        dateTimeGmt = startTime,
                        teamA = TeamSummary(
                            name = t1Name,
                            shortName = t1Short,
                            scoreText = t1Score,
                            oversText = t1Info,
                            isBatting = t1Wrap.optBoolean("isLive", false),
                            isWinner = t1Wrap.optBoolean("isWinner", false),
                            isSriLanka = SriLankaMatcher.isAnySriLankaTeamOrTournament(t1Name)
                        ),
                        teamB = TeamSummary(
                            name = t2Name,
                            shortName = t2Short,
                            scoreText = t2Score,
                            oversText = t2Info,
                            isBatting = t2Wrap.optBoolean("isLive", false),
                            isWinner = t2Wrap.optBoolean("isWinner", false),
                            isSriLanka = SriLankaMatcher.isAnySriLankaTeamOrTournament(t2Name)
                        ),
                        isSriLankaMatch = isSlMatch,
                        isSriLankaPrimary = isSlPrimary,
                        source = "ESPN_JSON"
                    )
                )
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return matches
    }

    private fun fetchEspnPublicScorecard(baseMatch: CricketMatch): MatchScorecardDetail? {
        val rawMatchId = baseMatch.id.removePrefix("espn_")
        val url = "https://hs-consumer-api.espncricinfo.com/v1/pages/match/scorecard?lang=en&seriesId=${baseMatch.seriesId}&matchId=$rawMatchId"
        val body = executeGet(url) ?: return null
        return try {
            val root = JSONObject(body)
            val scorecardObj = root.optJSONObject("content")?.optJSONObject("scorecard")
                ?: root.optJSONObject("scorecard")
                ?: return null
            val inningsArr = scorecardObj.optJSONArray("innings") ?: return null
            val inningsCards = mutableListOf<InningsScorecard>()
            for (i in 0 until inningsArr.length()) {
                val inn = inningsArr.optJSONObject(i) ?: continue
                val teamName = inn.optJSONObject("team")?.optString("longName")
                    ?: inn.optJSONObject("team")?.optString("name")
                    ?: "Innings ${i + 1}"
                val battingList = mutableListOf<BattingEntry>()
                val batsmenArr = inn.optJSONArray("inningBatsmen") ?: inn.optJSONArray("batsmen") ?: JSONArray()
                for (bIdx in 0 until batsmenArr.length()) {
                    val b = batsmenArr.optJSONObject(bIdx) ?: continue
                    if (b.has("batted") && !b.optBoolean("batted", true)) continue
                    val pName = b.optJSONObject("player")?.optString("longName")
                        ?: b.optJSONObject("player")?.optString("name")
                        ?: b.optString("name", "Batter")
                    val dismissal = b.optJSONObject("dismissalText")?.optString("long")
                        ?: b.optString("dismissalText").takeIf { !it.startsWith("{") }
                        ?: if (b.optBoolean("isOut", true)) "out" else "not out"
                    battingList.add(
                        BattingEntry(
                            playerName = pName,
                            dismissalText = dismissal.ifBlank { "not out" },
                            runs = b.optInt("runs", 0),
                            balls = b.optInt("balls", 0),
                            fours = b.optInt("fours", 0),
                            sixes = b.optInt("sixes", 0),
                            strikeRate = String.format(Locale.US, "%.1f", b.optDouble("strikerate", b.optDouble("strikeRate", 0.0))),
                            isNotOut = !b.optBoolean("isOut", false)
                        )
                    )
                }

                val bowlingList = mutableListOf<BowlingEntry>()
                val bowlersArr = inn.optJSONArray("inningBowlers") ?: inn.optJSONArray("bowlers") ?: JSONArray()
                for (bwIdx in 0 until bowlersArr.length()) {
                    val bw = bowlersArr.optJSONObject(bwIdx) ?: continue
                    val pName = bw.optJSONObject("player")?.optString("longName")
                        ?: bw.optJSONObject("player")?.optString("name")
                        ?: bw.optString("name", "Bowler")
                    bowlingList.add(
                        BowlingEntry(
                            playerName = pName,
                            overs = bw.optString("overs", "0"),
                            maidens = bw.optInt("maidens", 0),
                            runsConceded = bw.optInt("conceded", bw.optInt("runs", 0)),
                            wickets = bw.optInt("wickets", 0),
                            economy = String.format(Locale.US, "%.2f", bw.optDouble("economy", 0.0))
                        )
                    )
                }

                inningsCards.add(
                    InningsScorecard(
                        inningName = "$teamName Innings ${inn.optInt("inningNumber", i + 1)}",
                        totalRuns = inn.optInt("runs", inn.optInt("total", 0)),
                        totalWickets = inn.optInt("wickets", 0),
                        totalOvers = inn.optString("overs", ""),
                        extrasSummary = "${inn.optInt("extras", 0)}",
                        batting = battingList,
                        bowling = bowlingList
                    )
                )
            }
            MatchScorecardDetail(match = baseMatch, inningsScorecards = inningsCards)
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchEspnRssLiveScores(): List<CricketMatch> {
        val body = executeGet("https://static.cricinfo.com/rss/livescores.xml")
            ?: executeGet("http://static.cricinfo.com/rss/livescores.xml")
            ?: return emptyList()
        val matches = mutableListOf<CricketMatch>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(body))
            var eventType = parser.eventType
            var insideItem = false
            var currentTag = ""
            var title = ""
            var description = ""
            var link = ""
            var guid = ""

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        currentTag = parser.name.lowercase(Locale.US)
                        if (currentTag == "item") {
                            insideItem = true
                            title = ""
                            description = ""
                            link = ""
                            guid = ""
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (insideItem) {
                            when (currentTag) {
                                "title" -> title += parser.text
                                "description" -> description += parser.text
                                "link" -> link += parser.text
                                "guid" -> guid += parser.text
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                            insideItem = false
                            parseRssItem(title.trim(), description.trim(), link.trim(), guid.trim())
                                ?.let(matches::add)
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return matches
    }

    private fun parseRssItem(title: String, description: String, link: String, guid: String): CricketMatch? {
        if (title.isBlank()) return null
        val parts = title.split(Regex("\\s+v\\s+", RegexOption.IGNORE_CASE), limit = 2)
        if (parts.size < 2) return null

        val (team1Name, team1Score, team1Batting) = splitRssTeamAndScore(parts[0])
        val (team2Name, team2Score, team2Batting) = splitRssTeamAndScore(parts[1])
        val idFromUrl = Regex("(\\d+)\\.html").find(guid.ifBlank { link })?.groupValues?.getOrNull(1)
            ?: "rss_${title.hashCode()}"
        val isLive = title.contains("*") || (!team1Score.isBlank() && !description.contains("won", true))
        val category = when {
            title.contains("*") -> MatchCategory.LIVE
            team1Score.isBlank() && team2Score.isBlank() -> MatchCategory.UPCOMING
            isLive -> MatchCategory.LIVE
            else -> MatchCategory.RESULT
        }
        val isSlMatch = SriLankaMatcher.isAnySriLankaTeamOrTournament(team1Name, team2Name, title)
        val isSlPrimary = SriLankaMatcher.isPrimarySriLankaMatch(team1Name, team2Name)

        return CricketMatch(
            id = "rss_$idFromUrl",
            seriesName = "Live Cricket Feed",
            title = "$team1Name vs $team2Name",
            matchType = "INTL",
            format = MatchFormat.fromRaw(title),
            category = category,
            statusText = if (team1Batting) {
                "$team1Name batting"
            } else if (team2Batting) {
                "$team2Name batting"
            } else if (description.isNotBlank() && description != title) {
                description
            } else {
                if (category == MatchCategory.LIVE) "Live in progress" else "Match update"
            },
            teamA = TeamSummary(
                name = team1Name,
                shortName = SriLankaMatcher.makeShortName(team1Name),
                scoreText = team1Score,
                isBatting = team1Batting,
                isSriLanka = SriLankaMatcher.isAnySriLankaTeamOrTournament(team1Name)
            ),
            teamB = TeamSummary(
                name = team2Name,
                shortName = SriLankaMatcher.makeShortName(team2Name),
                scoreText = team2Score,
                isBatting = team2Batting,
                isSriLanka = SriLankaMatcher.isAnySriLankaTeamOrTournament(team2Name)
            ),
            isSriLankaMatch = isSlMatch,
            isSriLankaPrimary = isSlPrimary,
            source = "ESPN_RSS",
            externalUrl = link.ifBlank { guid.takeIf { it.startsWith("http") } }
        )
    }

    private fun splitRssTeamAndScore(rawPart: String): Triple<String, String, Boolean> {
        val trimmed = rawPart.trim()
        val isBatting = trimmed.contains("*")
        val clean = trimmed.replace("*", "").trim()
        val match = Regex("^(.*?)\\s+(\\d+(?:/\\d+)?(?:\\s*&\\s*\\d+(?:/\\d+)?)?.*)$").find(clean)
        return if (match != null) {
            Triple(match.groupValues[1].trim(), match.groupValues[2].trim(), isBatting)
        } else {
            Triple(clean, "", isBatting)
        }
    }

    private fun executeGet(url: String): String? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131.0 Mobile Safari/537.36")
                .header("Accept", "application/json, application/xml, text/xml, */*")
                .build()
            okHttpClient.newCall(request).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractBracketCode(raw: String): String? {
        val m = Regex("\\[([^\\]]+)]").find(raw) ?: return null
        return m.groupValues[1].trim().takeIf { it.isNotBlank() }
    }

    private fun inferCategory(
        started: Boolean,
        ended: Boolean,
        status: String,
        hasScore: Boolean
    ): MatchCategory {
        val lower = status.lowercase(Locale.US)
        if (ended || lower.contains("won by") || lower.contains("match tied") ||
            lower.contains("match drawn") || lower.contains("no result") || lower.contains("abandoned")
        ) {
            return MatchCategory.RESULT
        }
        if (started || hasScore || lower.contains("need") || lower.contains("trail") ||
            lower.contains("lead by") || lower.contains("opt to") || lower.contains("chose to") ||
            lower.contains("stumps") || lower.contains("innings break") || lower.contains("rain")
        ) {
            return MatchCategory.LIVE
        }
        return MatchCategory.UPCOMING
    }

    companion object {
        fun defaultOkHttpClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .followRedirects(true)
                .build()
        }
    }
}
