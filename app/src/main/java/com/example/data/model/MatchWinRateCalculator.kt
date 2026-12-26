package com.example.data.model

import kotlin.math.exp
import kotlin.math.roundToInt

data class MatchWinRate(
    val teamAPercent: Int,
    val teamBPercent: Int,
    val basisNote: String
)

object MatchWinRateCalculator {

    private val associateRatingsByKey: Map<String, Triple<Int, Int, Int>> = mapOf(
        // key -> Triple(T20I, ODI, Test)
        "ireland" to Triple(194, 52, 24),
        "netherlands" to Triple(186, 48, 18),
        "scotland" to Triple(190, 50, 18),
        "zimbabwe" to Triple(196, 54, 21),
        "namibia" to Triple(178, 42, 16),
        "united arab emirates" to Triple(176, 40, 16),
        "uae" to Triple(176, 40, 16),
        "nepal" to Triple(174, 41, 16),
        "united states" to Triple(172, 43, 16),
        "usa" to Triple(172, 43, 16),
        "oman" to Triple(164, 36, 15),
        "canada" to Triple(158, 34, 15),
        "papua new guinea" to Triple(148, 30, 14),
        "uganda" to Triple(146, 28, 14),
        "hong kong" to Triple(144, 28, 14),
        "singapore" to Triple(132, 24, 12),
        "malaysia" to Triple(134, 24, 12),
        "kenya" to Triple(138, 26, 12),
        "bermuda" to Triple(128, 22, 12),
        "italy" to Triple(140, 26, 12),
        "jersey" to Triple(138, 25, 12)
    )

    private val homeVenuesByTeam: Map<String, List<String>> = mapOf(
        "sri lanka" to listOf("colombo", "premadasa", "pallekele", "galle", "dambulla", "hambantota", "kandy", "sri lanka", "ssc", "moratuwa"),
        "india" to listOf("mumbai", "wankhede", "delhi", "bengaluru", "bangalore", "chennai", "chepauk", "ahmedabad", "kolkata", "eden gardens", "hyderabad", "pune", "nagpur", "rajkot", "visakhapatnam", "thiruvananthapuram", "trivandrum", "guwahati", "mohali", "lucknow", "indore", "dharamsala", "jaipur", "india"),
        "australia" to listOf("melbourne", "mcg", "sydney", "scg", "perth", "brisbane", "gabba", "adelaide", "hobart", "canberra", "australia"),
        "england" to listOf("london", "lord's", "lords", "oval", "edgbaston", "birmingham", "manchester", "old trafford", "leeds", "headingley", "nottingham", "trent bridge", "southampton", "cardiff", "bristol", "chester-le-street", "england"),
        "new zealand" to listOf("auckland", "eden park", "wellington", "basin reserve", "christchurch", "hagley", "hamilton", "seddon", "mount maunganui", "bay oval", "dunedin", "napier", "nelson", "queenstown", "new zealand"),
        "pakistan" to listOf("lahore", "gaddafi", "karachi", "rawalpindi", "multan", "faisalabad", "pakistan"),
        "south africa" to listOf("cape town", "newlands", "johannesburg", "wanderers", "centurion", "durban", "kingsmead", "gqeberha", "port elizabeth", "paarl", "bloemfontein", "potchefstroom", "east london", "south africa"),
        "bangladesh" to listOf("dhaka", "mirpur", "chattogram", "chittagong", "sylhet", "khulna", "bangladesh"),
        "west indies" to listOf("barbados", "bridgetown", "kensington oval", "jamaica", "kingston", "sabina", "trinidad", "port of spain", "tarouba", "guyana", "providence", "st lucia", "gros islet", "antigua", "north sound", "grenada", "st kitts", "dominica", "west indies"),
        "zimbabwe" to listOf("harare", "bulawayo", "queens sports", "zimbabwe"),
        "ireland" to listOf("dublin", "malahide", "belfast", "stormont", "ireland"),
        "afghanistan" to listOf("sharjah", "abu dhabi", "greater noida", "dehradun"),
        "netherlands" to listOf("amstelveen", "rotterdam", "the hague", "voorburg", "utrecht", "netherlands"),
        "scotland" to listOf("edinburgh", "grange", "glasgow", "aberdeen", "scotland"),
        "united arab emirates" to listOf("dubai", "sharjah", "abu dhabi", "uae"),
        "nepal" to listOf("kirtipur", "kathmandu", "pokhara", "nepal"),
        "united states" to listOf("dallas", "grand prairie", "lauderhill", "new york", "morrisville", "houston", "usa")
    )

    fun calculate(match: CricketMatch): MatchWinRate {
        val rankingFormat = when (match.format) {
            MatchFormat.T20 -> RankingFormat.T20I
            MatchFormat.ODI -> RankingFormat.ODI
            MatchFormat.TEST -> RankingFormat.TEST
            MatchFormat.OTHER -> RankingFormat.T20I
        }

        val canonicalA = canonicalTeamKey(match.teamA.name, match.teamA.shortName)
        val canonicalB = canonicalTeamKey(match.teamB.name, match.teamB.shortName)

        var ratingA = ratingFor(canonicalA, rankingFormat).toDouble()
        var ratingB = ratingFor(canonicalB, rankingFormat).toDouble()

        val homeBonus = when (rankingFormat) {
            RankingFormat.TEST -> 10.0
            RankingFormat.ODI -> 6.0
            RankingFormat.T20I -> 5.0
        }

        val venueLower = match.venue.lowercase()
        val aIsHome = isHomeVenue(canonicalA, venueLower)
        val bIsHome = isHomeVenue(canonicalB, venueLower)
        val homeLabel = when {
            aIsHome && !bIsHome -> {
                ratingA += homeBonus
                match.teamA.shortName
            }
            bIsHome && !aIsHome -> {
                ratingB += homeBonus
                match.teamB.shortName
            }
            else -> null
        }

        val scale = when (rankingFormat) {
            RankingFormat.T20I -> 38.0
            RankingFormat.ODI -> 24.0
            RankingFormat.TEST -> 30.0
        }

        val diff = ratingA - ratingB
        val rawProbA = 1.0 / (1.0 + exp(-diff / scale))
        val pctA = (rawProbA * 100.0).roundToInt().coerceIn(14, 86)
        val pctB = 100 - pctA

        val basis = if (homeLabel != null) {
            "ICC ${rankingFormat.shortLabel} ratings • Home edge: $homeLabel"
        } else {
            "Based on ICC ${rankingFormat.shortLabel} ratings"
        }

        return MatchWinRate(
            teamAPercent = pctA,
            teamBPercent = pctB,
            basisNote = basis
        )
    }

    private fun ratingFor(canonicalKey: String, format: RankingFormat): Int {
        val table = IccRankingsDirectory.tableFor(format)
        val ranked = table.firstOrNull { it.teamName.equals(canonicalKey, ignoreCase = true) }
        if (ranked != null) return ranked.rating

        val assoc = associateRatingsByKey[canonicalKey]
        if (assoc != null) {
            return when (format) {
                RankingFormat.T20I -> assoc.first
                RankingFormat.ODI -> assoc.second
                RankingFormat.TEST -> assoc.third
            }
        }

        return when (format) {
            RankingFormat.T20I -> 180
            RankingFormat.ODI -> 60
            RankingFormat.TEST -> 40
        }
    }

    private fun isHomeVenue(canonicalTeam: String, venueLower: String): Boolean {
        if (venueLower.isBlank()) return false
        val keywords = homeVenuesByTeam[canonicalTeam] ?: return false
        return keywords.any { venueLower.contains(it) }
    }

    private fun canonicalTeamKey(teamName: String, shortName: String): String {
        val lower = teamName.trim().lowercase()
        val code = shortName.trim().lowercase()
        val tokens = lower.split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }

        fun matches(names: List<String>, codes: List<String>): Boolean {
            if (code.isNotBlank() && codes.contains(code)) return true
            if (codes.contains(lower)) return true
            return names.any { n ->
                if (n.contains(' ')) lower.contains(n) else tokens.contains(n)
            }
        }

        return when {
            matches(listOf("west indies", "windies"), listOf("wi", "win", "wi-w")) -> "west indies"
            matches(listOf("sri lanka", "srilanka"), listOf("sl", "srl", "sl-w", "sl-a")) -> "sri lanka"
            matches(listOf("india"), listOf("ind", "ind-w", "ind-a")) -> "india"
            matches(listOf("australia"), listOf("aus", "aus-w")) -> "australia"
            matches(listOf("england"), listOf("eng", "eng-w")) -> "england"
            matches(listOf("new zealand"), listOf("nz", "nzl", "nz-w")) -> "new zealand"
            matches(listOf("south africa"), listOf("sa", "rsa", "sa-w")) -> "south africa"
            matches(listOf("pakistan"), listOf("pak", "pak-w")) -> "pakistan"
            matches(listOf("bangladesh"), listOf("ban", "ban-w")) -> "bangladesh"
            matches(listOf("afghanistan"), listOf("afg")) -> "afghanistan"
            matches(listOf("zimbabwe"), listOf("zim")) -> "zimbabwe"
            matches(listOf("ireland"), listOf("ire", "irl")) -> "ireland"
            matches(listOf("netherlands"), listOf("ned", "nl")) -> "netherlands"
            matches(listOf("scotland"), listOf("sco")) -> "scotland"
            matches(listOf("united states", "usa"), listOf("usa", "us")) -> "united states"
            matches(listOf("united arab emirates", "uae"), listOf("uae")) -> "united arab emirates"
            matches(listOf("nepal"), listOf("nep")) -> "nepal"
            matches(listOf("oman"), listOf("omn", "oma")) -> "oman"
            matches(listOf("namibia"), listOf("nam")) -> "namibia"
            matches(listOf("canada"), listOf("can")) -> "canada"
            matches(listOf("papua new guinea"), listOf("png")) -> "papua new guinea"
            matches(listOf("uganda"), listOf("uga")) -> "uganda"
            matches(listOf("hong kong"), listOf("hk", "hkg")) -> "hong kong"
            matches(listOf("singapore"), listOf("sgp")) -> "singapore"
            matches(listOf("malaysia"), listOf("mas")) -> "malaysia"
            matches(listOf("kenya"), listOf("ken")) -> "kenya"
            matches(listOf("bermuda"), listOf("ber")) -> "bermuda"
            matches(listOf("italy"), listOf("ita")) -> "italy"
            matches(listOf("jersey"), listOf("jer")) -> "jersey"
            else -> lower
        }
    }
}
