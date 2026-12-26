package com.example.data.model

enum class RankingFormat(val shortLabel: String, val fullTitle: String) {
    T20I("T20I", "ICC Men's T20I Team Rankings"),
    ODI("ODI", "ICC Men's ODI Team Rankings"),
    TEST("Test", "ICC Men's Test Team Rankings")
}

data class TeamRankingEntry(
    val position: Int,
    val teamName: String,
    val shortName: String,
    val matches: Int,
    val points: Int,
    val rating: Int,
    val isSriLanka: Boolean = false
)

object IccRankingsDirectory {

    const val LAST_UPDATED_LABEL = "ICC Men's Rankings • Dec 2026"

    private val t20iTable = listOf(
        TeamRankingEntry(1, "England", "ENG", 46, 12369, 269),
        TeamRankingEntry(2, "India", "IND", 77, 20545, 267),
        TeamRankingEntry(3, "Australia", "AUS", 43, 11161, 260),
        TeamRankingEntry(4, "New Zealand", "NZ", 55, 13638, 248),
        TeamRankingEntry(5, "South Africa", "SA", 54, 13153, 244),
        TeamRankingEntry(6, "Pakistan", "PAK", 62, 14883, 240),
        TeamRankingEntry(7, "West Indies", "WI", 60, 14155, 236),
        TeamRankingEntry(8, "Bangladesh", "BAN", 56, 12413, 222),
        TeamRankingEntry(9, "Sri Lanka", "SL", 53, 11700, 221, isSriLanka = true),
        TeamRankingEntry(10, "Afghanistan", "AFG", 44, 9679, 220)
    )

    private val odiTable = listOf(
        TeamRankingEntry(1, "India", "IND", 43, 4988, 116),
        TeamRankingEntry(2, "New Zealand", "NZ", 39, 4172, 107),
        TeamRankingEntry(3, "South Africa", "SA", 37, 3937, 106),
        TeamRankingEntry(4, "Pakistan", "PAK", 37, 3838, 104),
        TeamRankingEntry(5, "Australia", "AUS", 38, 3796, 100),
        TeamRankingEntry(6, "England", "ENG", 41, 3886, 95),
        TeamRankingEntry(7, "Sri Lanka", "SL", 47, 4440, 94, isSriLanka = true),
        TeamRankingEntry(8, "Afghanistan", "AFG", 31, 2926, 94),
        TeamRankingEntry(9, "West Indies", "WI", 37, 2924, 79),
        TeamRankingEntry(10, "Bangladesh", "BAN", 44, 3469, 79)
    )

    private val testTable = listOf(
        TeamRankingEntry(1, "South Africa", "SA", 26, 3262, 125),
        TeamRankingEntry(2, "Australia", "AUS", 31, 3787, 122),
        TeamRankingEntry(3, "New Zealand", "NZ", 22, 2326, 106),
        TeamRankingEntry(4, "India", "IND", 29, 3042, 105),
        TeamRankingEntry(5, "England", "ENG", 36, 3658, 102),
        TeamRankingEntry(6, "West Indies", "WI", 30, 2339, 78),
        TeamRankingEntry(7, "Pakistan", "PAK", 26, 1948, 75),
        TeamRankingEntry(8, "Bangladesh", "BAN", 31, 2227, 72),
        TeamRankingEntry(9, "Sri Lanka", "SL", 22, 1547, 70, isSriLanka = true),
        TeamRankingEntry(10, "Zimbabwe", "ZIM", 16, 338, 21)
    )

    fun tableFor(format: RankingFormat): List<TeamRankingEntry> = when (format) {
        RankingFormat.T20I -> t20iTable
        RankingFormat.ODI -> odiTable
        RankingFormat.TEST -> testTable
    }
}
