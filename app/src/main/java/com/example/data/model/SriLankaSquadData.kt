package com.example.data.model

enum class SquadFormat(
    val shortLabel: String,
    val title: String,
    val cycleLabel: String,
    val tourSubtitle: String,
    val captainName: String,
    val viceCaptainName: String
) {
    TEST(
        shortLabel = "Test",
        title = "Sri Lanka Test Squad",
        cycleLabel = "Nov 2026 • Pakistan Tour",
        tourSubtitle = "ICC World Test Championship • 15-Member Squad",
        captainName = "Kusal Mendis",
        viceCaptainName = "Kamindu Mendis"
    ),
    ODI(
        shortLabel = "ODI",
        title = "Sri Lanka ODI Squad",
        cycleLabel = "Dec 2026 • India Tour",
        tourSubtitle = "3-Match ODI Series • 15-Member Squad",
        captainName = "Kusal Mendis",
        viceCaptainName = "Kamindu Mendis"
    ),
    T20I(
        shortLabel = "T20I",
        title = "Sri Lanka T20I Squad",
        cycleLabel = "Dec 2026 • India Tour",
        tourSubtitle = "3-Match T20I Series • 15-Member Squad",
        captainName = "Kusal Mendis",
        viceCaptainName = "Dasun Shanaka"
    );

    companion object {
        fun fromMatchFormat(format: MatchFormat): SquadFormat = when (format) {
            MatchFormat.TEST -> TEST
            MatchFormat.ODI -> ODI
            MatchFormat.T20, MatchFormat.OTHER -> T20I
        }
    }
}

enum class PlayerRole(val label: String, val shortCode: String, val pluralLabel: String) {
    WICKETKEEPER("Wicketkeeper", "WK", "Wicketkeepers"),
    BATTER("Batter", "BAT", "Batters"),
    ALL_ROUNDER("All-Rounder", "AR", "All-Rounders"),
    BOWLER("Bowler", "BOWL", "Bowlers")
}

data class SquadPlayer(
    val id: String,
    val name: String,
    val shortName: String,
    val initials: String,
    val jerseyNumber: Int?,
    val role: PlayerRole,
    val battingStyle: String,
    val bowlingStyle: String,
    val formats: Set<SquadFormat>,
    val isCaptainIn: Set<SquadFormat> = emptySet(),
    val isViceCaptainIn: Set<SquadFormat> = emptySet(),
    val isWicketKeeper: Boolean = false
)

object SriLankaSquadDirectory {

    // Official Late-2026 Sri Lanka National Squads:
    // - Test (15): Nov 2026 Tour of Pakistan
    // - ODI (15): Dec 2026 Tour of India
    // - T20I (15): Dec 2026 Tour of India
    val allPlayers: List<SquadPlayer> = listOf(
        // Wicketkeepers
        SquadPlayer(
            id = "kusal_mendis",
            name = "Kusal Mendis",
            shortName = "K. Mendis",
            initials = "KM",
            jerseyNumber = 13,
            role = PlayerRole.WICKETKEEPER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Wicketkeeper",
            formats = setOf(SquadFormat.TEST, SquadFormat.ODI, SquadFormat.T20I),
            isCaptainIn = setOf(SquadFormat.TEST, SquadFormat.ODI, SquadFormat.T20I),
            isWicketKeeper = true
        ),
        SquadPlayer(
            id = "anjala_bandara",
            name = "Anjala Bandara",
            shortName = "A. Bandara",
            initials = "AB",
            jerseyNumber = null,
            role = PlayerRole.WICKETKEEPER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Wicketkeeper",
            formats = setOf(SquadFormat.TEST),
            isWicketKeeper = true
        ),

        // Batters
        SquadPlayer(
            id = "pathum_nissanka",
            name = "Pathum Nissanka",
            shortName = "P. Nissanka",
            initials = "PN",
            jerseyNumber = 18,
            role = PlayerRole.BATTER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm medium",
            formats = setOf(SquadFormat.TEST, SquadFormat.ODI, SquadFormat.T20I)
        ),
        SquadPlayer(
            id = "dinesh_chandimal",
            name = "Dinesh Chandimal",
            shortName = "D. Chandimal",
            initials = "DC",
            jerseyNumber = 17,
            role = PlayerRole.BATTER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Occasional WK",
            formats = setOf(SquadFormat.TEST),
            isWicketKeeper = true
        ),
        SquadPlayer(
            id = "avishka_fernando",
            name = "Avishka Fernando",
            shortName = "A. Fernando",
            initials = "AF",
            jerseyNumber = 28,
            role = PlayerRole.BATTER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm medium",
            formats = setOf(SquadFormat.ODI)
        ),
        SquadPlayer(
            id = "pasindu_sooriyabandara",
            name = "Pasindu Sooriyabandara",
            shortName = "P. Sooriyabandara",
            initials = "PS",
            jerseyNumber = null,
            role = PlayerRole.BATTER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm offbreak",
            formats = setOf(SquadFormat.TEST)
        ),
        SquadPlayer(
            id = "pavan_rathnayake",
            name = "Pavan Rathnayake",
            shortName = "P. Rathnayake",
            initials = "PR",
            jerseyNumber = 41,
            role = PlayerRole.BATTER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm offbreak",
            formats = setOf(SquadFormat.ODI)
        ),
        SquadPlayer(
            id = "lahiru_udara",
            name = "Lahiru Udara",
            shortName = "L. Udara",
            initials = "LU",
            jerseyNumber = 14,
            role = PlayerRole.BATTER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Occasional WK",
            formats = setOf(SquadFormat.T20I),
            isWicketKeeper = true
        ),
        SquadPlayer(
            id = "sineth_jayawardena",
            name = "Sineth Jayawardena",
            shortName = "S. Jayawardena",
            initials = "SJ",
            jerseyNumber = null,
            role = PlayerRole.BATTER,
            battingStyle = "Left-hand bat",
            bowlingStyle = "Right-arm offbreak",
            formats = setOf(SquadFormat.T20I)
        ),
        SquadPlayer(
            id = "janith_liyanage",
            name = "Janith Liyanage",
            shortName = "J. Liyanage",
            initials = "JL",
            jerseyNumber = 67,
            role = PlayerRole.BATTER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm fast-medium",
            formats = setOf(SquadFormat.ODI, SquadFormat.T20I)
        ),

        // All-Rounders
        SquadPlayer(
            id = "kamindu_mendis",
            name = "Kamindu Mendis",
            shortName = "Ka. Mendis",
            initials = "KM",
            jerseyNumber = 21,
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Left-hand bat",
            bowlingStyle = "Ambidextrous spin",
            formats = setOf(SquadFormat.TEST, SquadFormat.ODI, SquadFormat.T20I),
            isViceCaptainIn = setOf(SquadFormat.TEST, SquadFormat.ODI)
        ),
        SquadPlayer(
            id = "dhananjaya_de_silva",
            name = "Dhananjaya de Silva",
            shortName = "D. de Silva",
            initials = "DS",
            jerseyNumber = 75,
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm offbreak",
            formats = setOf(SquadFormat.TEST)
        ),
        SquadPlayer(
            id = "dasun_shanaka",
            name = "Dasun Shanaka",
            shortName = "D. Shanaka",
            initials = "DS",
            jerseyNumber = 7,
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm medium",
            formats = setOf(SquadFormat.ODI, SquadFormat.T20I),
            isViceCaptainIn = setOf(SquadFormat.T20I)
        ),
        SquadPlayer(
            id = "wanindu_hasaranga",
            name = "Wanindu Hasaranga",
            shortName = "W. Hasaranga",
            initials = "WH",
            jerseyNumber = 49,
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm legbreak",
            formats = setOf(SquadFormat.ODI)
        ),
        SquadPlayer(
            id = "dunith_wellalage",
            name = "Dunith Wellalage",
            shortName = "D. Wellalage",
            initials = "DW",
            jerseyNumber = 1,
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Left-hand bat",
            bowlingStyle = "Slow left-arm orthodox",
            formats = setOf(SquadFormat.ODI)
        ),
        SquadPlayer(
            id = "sonal_dinusha",
            name = "Sonal Dinusha",
            shortName = "S. Dinusha",
            initials = "SD",
            jerseyNumber = null,
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Left-hand bat",
            bowlingStyle = "Slow left-arm orthodox",
            formats = setOf(SquadFormat.TEST, SquadFormat.ODI)
        ),
        SquadPlayer(
            id = "chamindu_wickramasinghe",
            name = "Chamindu Wickramasinghe",
            shortName = "C. Wickramasinghe",
            initials = "CW",
            jerseyNumber = 9,
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Left-hand bat",
            bowlingStyle = "Right-arm medium-fast",
            formats = setOf(SquadFormat.T20I)
        ),
        SquadPlayer(
            id = "tharindu_rathnayake",
            name = "Tharindu Rathnayake",
            shortName = "T. Rathnayake",
            initials = "TR",
            jerseyNumber = null,
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Left-hand bat",
            bowlingStyle = "Ambidextrous spin",
            formats = setOf(SquadFormat.T20I)
        ),

        // Bowlers (Spin & Pace)
        SquadPlayer(
            id = "prabath_jayasuriya",
            name = "Prabath Jayasuriya",
            shortName = "P. Jayasuriya",
            initials = "PJ",
            jerseyNumber = 77,
            role = PlayerRole.BOWLER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Slow left-arm orthodox",
            formats = setOf(SquadFormat.TEST)
        ),
        SquadPlayer(
            id = "maheesh_theekshana",
            name = "Maheesh Theekshana",
            shortName = "M. Theekshana",
            initials = "MT",
            jerseyNumber = 61,
            role = PlayerRole.BOWLER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm offbreak",
            formats = setOf(SquadFormat.ODI, SquadFormat.T20I)
        ),
        SquadPlayer(
            id = "vijayakanth_viyaskanth",
            name = "Vijayakanth Viyaskanth",
            shortName = "V. Viyaskanth",
            initials = "VV",
            jerseyNumber = 47,
            role = PlayerRole.BOWLER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm legbreak",
            formats = setOf(SquadFormat.T20I)
        ),
        SquadPlayer(
            id = "dushmantha_chameera",
            name = "Dushmantha Chameera",
            shortName = "D. Chameera",
            initials = "DC",
            jerseyNumber = 5,
            role = PlayerRole.BOWLER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm fast",
            formats = setOf(SquadFormat.ODI, SquadFormat.T20I)
        ),
        SquadPlayer(
            id = "asitha_fernando",
            name = "Asitha Fernando",
            shortName = "As. Fernando",
            initials = "AF",
            jerseyNumber = 71,
            role = PlayerRole.BOWLER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm medium-fast",
            formats = setOf(SquadFormat.TEST, SquadFormat.ODI)
        ),
        SquadPlayer(
            id = "dilshan_madushanka",
            name = "Dilshan Madushanka",
            shortName = "D. Madushanka",
            initials = "DM",
            jerseyNumber = 98,
            role = PlayerRole.BOWLER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Left-arm fast-medium",
            formats = setOf(SquadFormat.TEST, SquadFormat.ODI)
        ),
        SquadPlayer(
            id = "eshan_malinga",
            name = "Eshan Malinga",
            shortName = "E. Malinga",
            initials = "EM",
            jerseyNumber = 97,
            role = PlayerRole.BOWLER,
            battingStyle = "Left-hand bat",
            bowlingStyle = "Right-arm fast-medium",
            formats = setOf(SquadFormat.TEST, SquadFormat.ODI, SquadFormat.T20I)
        ),
        SquadPlayer(
            id = "milan_rathnayake",
            name = "Milan Rathnayake",
            shortName = "M. Rathnayake",
            initials = "MR",
            jerseyNumber = 29,
            role = PlayerRole.BOWLER,
            battingStyle = "Left-hand bat",
            bowlingStyle = "Right-arm fast-medium",
            formats = setOf(SquadFormat.TEST)
        ),
        SquadPlayer(
            id = "lahiru_kumara",
            name = "Lahiru Kumara",
            shortName = "L. Kumara",
            initials = "LK",
            jerseyNumber = 8,
            role = PlayerRole.BOWLER,
            battingStyle = "Left-hand bat",
            bowlingStyle = "Right-arm fast",
            formats = setOf(SquadFormat.TEST)
        ),
        SquadPlayer(
            id = "keshara_nuwantha",
            name = "Keshara Nuwantha",
            shortName = "K. Nuwantha",
            initials = "KN",
            jerseyNumber = null,
            role = PlayerRole.BOWLER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm medium-fast",
            formats = setOf(SquadFormat.TEST)
        ),
        SquadPlayer(
            id = "binura_fernando",
            name = "Binura Fernando",
            shortName = "B. Fernando",
            initials = "BF",
            jerseyNumber = 71,
            role = PlayerRole.BOWLER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Left-arm medium-fast",
            formats = setOf(SquadFormat.T20I)
        ),
        SquadPlayer(
            id = "nuwan_thushara",
            name = "Nuwan Thushara",
            shortName = "N. Thushara",
            initials = "NT",
            jerseyNumber = 53,
            role = PlayerRole.BOWLER,
            battingStyle = "Right-hand bat",
            bowlingStyle = "Right-arm medium-fast",
            formats = setOf(SquadFormat.T20I)
        )
    )

    fun playersForFormat(format: SquadFormat): List<SquadPlayer> {
        return allPlayers
            .filter { format in it.formats }
            .sortedWith(
                compareByDescending<SquadPlayer> { format in it.isCaptainIn }
                    .thenByDescending { format in it.isViceCaptainIn }
                    .thenBy { it.role.ordinal }
                    .thenBy { it.name }
            )
    }

    fun playerById(id: String): SquadPlayer? = allPlayers.firstOrNull { it.id == id }

    fun suggestedBalancedXi(format: SquadFormat): List<String> {
        val pool = playersForFormat(format)
        val picked = LinkedHashSet<String>()

        // 1 WK (prefer captain Kusal Mendis)
        pool.filter { it.role == PlayerRole.WICKETKEEPER }.take(1).forEach { picked.add(it.id) }
        // 3-4 Batters
        pool.filter { it.role == PlayerRole.BATTER }.take(3).forEach { picked.add(it.id) }
        // 3 All-rounders
        pool.filter { it.role == PlayerRole.ALL_ROUNDER }.take(3).forEach { picked.add(it.id) }
        // 4 Bowlers
        pool.filter { it.role == PlayerRole.BOWLER }.take(4).forEach { picked.add(it.id) }

        // Fill up to 11 if any bucket had fewer
        for (p in pool) {
            if (picked.size >= 11) break
            picked.add(p.id)
        }
        return picked.take(11)
    }
}
