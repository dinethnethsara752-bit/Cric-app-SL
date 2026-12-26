package com.example.data.model

import kotlinx.serialization.Serializable

enum class MatchFormat(val label: String) {
    T20("T20"),
    ODI("ODI"),
    TEST("TEST"),
    OTHER("CRICKET");

    companion object {
        fun fromRaw(raw: String?): MatchFormat {
            val normalized = raw?.trim()?.lowercase().orEmpty()
            return when {
                normalized.contains("t20") || normalized.contains("twenty") || normalized.contains("hundred") -> T20
                normalized.contains("odi") || normalized.contains("one day") || normalized.contains("list a") -> ODI
                normalized.contains("test") || normalized.contains("first-class") || normalized.contains("fc") -> TEST
                else -> OTHER
            }
        }
    }
}

enum class MatchCategory {
    LIVE,
    UPCOMING,
    RESULT
}

enum class DataSourceMode {
    CRICAPI_LIVE,
    PUBLIC_LIVE_FEED,
    OFFLINE_CACHE
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Serializable
data class InningsScore(
    val inningName: String,
    val runs: Int = 0,
    val wickets: Int = 0,
    val overs: String = "",
    val formattedScore: String = ""
) {
    val displayScore: String
        get() = if (formattedScore.isNotBlank()) {
            formattedScore
        } else {
            val wicketsPart = if (wickets >= 10) "" else "/$wickets"
            "$runs$wicketsPart"
        }

    val runRate: String?
        get() {
            val oversDecimal = overs.toDoubleOrNull() ?: return null
            if (oversDecimal <= 0.0 || runs <= 0) return null
            val wholeOvers = oversDecimal.toInt()
            val ballsPart = ((oversDecimal - wholeOvers) * 10.0).toInt().coerceIn(0, 5)
            val totalOvers = wholeOvers + (ballsPart / 6.0)
            if (totalOvers <= 0.0) return null
            return String.format(java.util.Locale.US, "%.2f", runs / totalOvers)
        }
}

data class TeamSummary(
    val name: String,
    val shortName: String,
    val logoUrl: String? = null,
    val scoreText: String = "",
    val oversText: String = "",
    val isBatting: Boolean = false,
    val isWinner: Boolean = false,
    val isSriLanka: Boolean = false
)

data class CricketMatch(
    val id: String,
    val seriesId: String = "",
    val seriesName: String = "",
    val title: String,
    val matchType: String,
    val format: MatchFormat,
    val category: MatchCategory,
    val statusText: String,
    val venue: String = "",
    val dateIso: String = "",
    val dateTimeGmt: String = "",
    val teamA: TeamSummary,
    val teamB: TeamSummary,
    val innings: List<InningsScore> = emptyList(),
    val tossWinner: String? = null,
    val tossChoice: String? = null,
    val matchWinner: String? = null,
    val isSriLankaMatch: Boolean = false,
    val isSriLankaPrimary: Boolean = false,
    val source: String = "PUBLIC",
    val isPinned: Boolean = false,
    val lastUpdatedEpochMs: Long = System.currentTimeMillis(),
    val externalUrl: String? = null
)

@Serializable
data class BattingEntry(
    val playerName: String,
    val dismissalText: String,
    val runs: Int,
    val balls: Int,
    val fours: Int,
    val sixes: Int,
    val strikeRate: String,
    val isNotOut: Boolean = false
)

@Serializable
data class BowlingEntry(
    val playerName: String,
    val overs: String,
    val maidens: Int,
    val runsConceded: Int,
    val wickets: Int,
    val economy: String
)

@Serializable
data class FallOfWicket(
    val wicketNumber: Int,
    val scoreAtFall: String,
    val overNumber: String,
    val batterName: String
)

@Serializable
data class InningsScorecard(
    val inningName: String,
    val totalRuns: Int,
    val totalWickets: Int,
    val totalOvers: String,
    val extrasSummary: String = "",
    val batting: List<BattingEntry> = emptyList(),
    val bowling: List<BowlingEntry> = emptyList(),
    val fallOfWickets: List<FallOfWicket> = emptyList()
)

data class MatchScorecardDetail(
    val match: CricketMatch,
    val inningsScorecards: List<InningsScorecard> = emptyList(),
    val squadTeamA: List<String> = emptyList(),
    val squadTeamB: List<String> = emptyList(),
    val noticeMessage: String? = null
)

data class CricketSeries(
    val id: String,
    val name: String,
    val startDate: String,
    val endDate: String,
    val odiCount: Int = 0,
    val t20Count: Int = 0,
    val testCount: Int = 0,
    val totalMatches: Int = 0,
    val isSriLankaSeries: Boolean = false
)

object SriLankaMatcher {
    private val nationalTeamKeywords = listOf(
        "sri lanka",
        "srilanka"
    )

    fun isSriLankaNationalTeam(text: String?): Boolean {
        if (text.isNullOrBlank()) return false
        val lower = text.trim().lowercase()
        if (lower == "sl" || lower == "sl men") return true
        val containsSl = nationalTeamKeywords.any { lower.contains(it) }
        val isSubTeam = lower.contains("women") || lower.contains("u19") ||
            lower.contains("under-19") || lower.contains("sri lanka a") ||
            lower.contains("legends") || lower.contains("champions") ||
            lower.contains("emerging") || lower.contains("xi")
        return containsSl && !isSubTeam
    }

    fun isAnySriLankaTeamOrTournament(vararg texts: String?): Boolean {
        val combined = texts.filterNotNull().joinToString(" ").lowercase()
        if (combined.isBlank()) return false
        if (InternationalTeamMatcher.isLeagueOrFranchiseText(combined)) return false
        if (nationalTeamKeywords.any { combined.contains(it) }) return true
        val tokens = combined.split(Regex("[^a-z0-9-]+"))
        return tokens.any { it == "sl" || it == "slw" || it == "sl-w" || it == "sl-a" || it == "slu19" }
    }

    fun isPrimarySriLankaMatch(vararg texts: String?): Boolean {
        return texts.any { isSriLankaNationalTeam(it) }
    }

    fun makeShortName(teamName: String): String {
        val clean = teamName.trim()
        if (clean.isBlank()) return "TBC"
        val lower = clean.lowercase()
        return when {
            lower == "sri lanka" -> "SL"
            lower.startsWith("sri lanka women") -> "SL-W"
            lower.startsWith("sri lanka u19") || lower.startsWith("sri lanka under-19") -> "SL19"
            lower.startsWith("sri lanka a") -> "SL-A"
            lower == "india" -> "IND"
            lower == "australia" -> "AUS"
            lower == "england" -> "ENG"
            lower == "pakistan" -> "PAK"
            lower == "new zealand" -> "NZ"
            lower == "south africa" -> "SA"
            lower == "west indies" -> "WI"
            lower == "bangladesh" -> "BAN"
            lower == "afghanistan" -> "AFG"
            lower == "zimbabwe" -> "ZIM"
            lower == "ireland" -> "IRE"
            lower == "netherlands" -> "NED"
            lower == "scotland" -> "SCO"
            else -> {
                val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
                if (words.size >= 2) {
                    words.take(3).map { it.first().uppercaseChar() }.joinToString("")
                } else {
                    clean.take(3).uppercase()
                }
            }
        }
    }
}

object InternationalTeamMatcher {
    private val nationalTeamRoots = setOf(
        "sri lanka", "india", "australia", "england", "new zealand",
        "pakistan", "south africa", "west indies", "bangladesh",
        "afghanistan", "zimbabwe", "ireland", "netherlands", "scotland",
        "united states", "usa", "united arab emirates", "uae", "nepal",
        "oman", "namibia", "canada", "papua new guinea", "uganda",
        "hong kong", "singapore", "malaysia", "kenya", "bermuda",
        "italy", "jersey", "guernsey", "kuwait", "bahrain", "qatar",
        "saudi arabia", "tanzania", "nigeria", "rwanda", "ghana",
        "japan", "thailand", "bhutan", "maldives", "denmark", "germany",
        "spain", "france", "belgium", "austria", "norway", "sweden",
        "fiji", "samoa", "vanuatu", "philippines", "indonesia", "china",
        "south korea", "myanmar", "cayman islands", "bahamas", "argentina",
        "brazil", "chile", "mexico", "peru", "botswana", "malawi",
        "mozambique", "sierra leone", "cameroon", "eswatini", "lesotho"
    )

    private val leagueOrDomesticBlockedKeywords = listOf(
        "premier league", "super league", "big bash", "bbl", "wbbl",
        "ipl", "wpl", "psl", "cpl", "bpl", "lpl", "sa20", "ilt20", "mlc",
        "the hundred", "super smash", "vitality blast", "t20 blast",
        "county", "sheffield shield", "ranji", "plunket shield", "ford trophy",
        "one-day cup", "domestic", "major clubs", "legends", "masters",
        "t10", "strikers", "sixers", "scorchers", "hurricanes", "renegades",
        "thunder", "heat", "stars", "kings", "royals", "knights", "capitals",
        "titans", "giants", "sunrisers", "warriors", "falcons", "marvels",
        "gladiators", "qalandars", "zalmi", "sultans", "united", "riders",
        "patriots", "tallawahs", "invincibles", "rockets", "spirit",
        "originals", "phoenix", "brave", "aces", "firebirds", "volts",
        "canterbury", "auckland", "wellington", "otago", "northern districts",
        "central stags", "dolphins", "lions", "knights", "cobras",
        "sports club", "cricket club", "victoria", "queensland", "tasmania",
        "new south wales", "western australia", "south australia",
        "yorkshire", "lancashire", "surrey", "kent", "essex", "somerset",
        "warwickshire", "hampshire", "middlesex", "sussex", "nottinghamshire",
        "glamorgan", "durham", "derbyshire", "leicestershire", "worcestershire",
        "gloucestershire", "northamptonshire", "mumbai", "delhi", "chennai",
        "kolkata", "bengaluru", "bangalore", "hyderabad", "punjab", "rajasthan",
        "gujarat", "lucknow", "karachi", "lahore", "islamabad", "peshawar",
        "multan", "quetta", "dhaka", "chattogram", "sylhet", "rangpur",
        "khulna", "barishal", "comilla", "colombo", "galle", "jaffna",
        "kandy", "dambulla", "mi ", "csk", "rcb", "kkr", "srh", "dc", "pbks", "lsg", "gt"
    )

    fun isLeagueOrFranchiseText(rawText: String?): Boolean {
        if (rawText.isNullOrBlank()) return false
        val lower = " ${rawText.trim().lowercase()} "
        return leagueOrDomesticBlockedKeywords.any { kw ->
            if (kw.length <= 4 && !kw.contains(" ")) {
                Regex("[^a-z0-9]${Regex.escape(kw)}[^a-z0-9]").containsMatchIn(lower)
            } else {
                lower.contains(kw)
            }
        }
    }

    fun isNationalTeamName(teamName: String?): Boolean {
        if (teamName.isNullOrBlank()) return false
        val clean = teamName.trim().lowercase()
        if (isLeagueOrFranchiseText(clean)) return false
        // Strip standard national squad suffixes (Women, A, U19, Under-19, Men, XI)
        val stripped = clean
            .replace(Regex("\\s+(women|men|a|u19|under-19|under 19|w|emerging)$"), "")
            .trim()
        return stripped in nationalTeamRoots || nationalTeamRoots.any { root ->
            clean == root || clean.startsWith("$root women") ||
                clean.startsWith("$root a") || clean.startsWith("$root u19") ||
                clean.startsWith("$root under-19") || clean.startsWith("$root under 19") ||
                clean.startsWith("$root men")
        }
    }

    fun isNationalTeamMatch(
        teamAName: String,
        teamBName: String,
        seriesName: String = "",
        title: String = ""
    ): Boolean {
        if (isLeagueOrFranchiseText(seriesName) || isLeagueOrFranchiseText(title)) return false
        return isNationalTeamName(teamAName) && isNationalTeamName(teamBName)
    }

    fun isNationalTeamSeries(seriesName: String): Boolean {
        if (seriesName.isBlank()) return false
        if (isLeagueOrFranchiseText(seriesName)) return false
        val lower = seriesName.lowercase()
        return lower.contains("tour of") ||
            lower.contains("icc") ||
            lower.contains("world cup") ||
            lower.contains("asia cup") ||
            lower.contains("champions trophy") ||
            lower.contains("tri-series") ||
            lower.contains("tri series") ||
            lower.contains("t20i") ||
            lower.contains("odi") ||
            lower.contains("test") ||
            nationalTeamRoots.any { lower.contains(it) }
    }
}
