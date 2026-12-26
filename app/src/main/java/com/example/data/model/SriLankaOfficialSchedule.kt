package com.example.data.model

/**
 * Official published Sri Lanka Cricket (SLC / ICC FTP) upcoming international fixtures
 * for December 2026 – February 2027. Used to guarantee upcoming Sri Lanka fixtures
 * remain visible in the Fixtures & Series views even when live API windows only return
 * immediate active matches; live API updates automatically supersede matching fixtures.
 */
object SriLankaOfficialSchedule {

    val upcomingSeries: List<CricketSeries> = listOf(
        CricketSeries(
            id = "slc_ind_tour_dec_2026",
            name = "Sri Lanka Tour of India 2026",
            startDate = "2026-12-13",
            endDate = "2026-12-27",
            odiCount = 3,
            t20Count = 3,
            testCount = 0,
            totalMatches = 6,
            isSriLankaSeries = true
        ),
        CricketSeries(
            id = "slc_nz_tour_jan_2027",
            name = "Sri Lanka Tour of New Zealand 2027",
            startDate = "2027-01-16",
            endDate = "2027-02-16",
            odiCount = 3,
            t20Count = 3,
            testCount = 2,
            totalMatches = 8,
            isSriLankaSeries = true
        ),
        CricketSeries(
            id = "slc_sa_tour_sl_2027",
            name = "South Africa Tour of Sri Lanka 2027 (ICC WTC)",
            startDate = "2027-02-24",
            endDate = "2027-03-14",
            odiCount = 0,
            t20Count = 0,
            testCount = 2,
            totalMatches = 2,
            isSriLankaSeries = true
        )
    )

    val upcomingFixtures: List<CricketMatch> = listOf(
        // Sri Lanka Tour of India — Remaining Dec 2026 Fixture
        fixture(
            id = "slc_ind_3rd_t20i_2026_12_27",
            seriesId = "slc_ind_tour_dec_2026",
            seriesName = "Sri Lanka Tour of India 2026",
            title = "India vs Sri Lanka, 3rd T20I",
            matchType = "T20I",
            format = MatchFormat.T20,
            dateIso = "2026-12-27",
            dateTimeGmt = "2026-12-27T13:30:00",
            statusText = "Starts 27 Dec 2026 • 7:00 PM IST/SLST",
            venue = "Maharashtra Cricket Association Stadium, Pune",
            opponentName = "India",
            opponentShort = "IND",
            sriLankaFirst = false
        ),

        // Sri Lanka Tour of New Zealand — ODIs (Jan 2027)
        fixture(
            id = "slc_nz_1st_odi_2027_01_16",
            seriesId = "slc_nz_tour_jan_2027",
            seriesName = "Sri Lanka Tour of New Zealand 2027",
            title = "New Zealand vs Sri Lanka, 1st ODI",
            matchType = "ODI",
            format = MatchFormat.ODI,
            dateIso = "2027-01-16",
            dateTimeGmt = "2027-01-16T01:00:00",
            statusText = "Starts 16 Jan 2027 • 6:30 AM SLST",
            venue = "McLean Park, Napier",
            opponentName = "New Zealand",
            opponentShort = "NZ",
            sriLankaFirst = false
        ),
        fixture(
            id = "slc_nz_2nd_odi_2027_01_19",
            seriesId = "slc_nz_tour_jan_2027",
            seriesName = "Sri Lanka Tour of New Zealand 2027",
            title = "New Zealand vs Sri Lanka, 2nd ODI",
            matchType = "ODI",
            format = MatchFormat.ODI,
            dateIso = "2027-01-19",
            dateTimeGmt = "2027-01-19T01:00:00",
            statusText = "Starts 19 Jan 2027 • 6:30 AM SLST",
            venue = "Sky Stadium, Wellington",
            opponentName = "New Zealand",
            opponentShort = "NZ",
            sriLankaFirst = false
        ),
        fixture(
            id = "slc_nz_3rd_odi_2027_01_22",
            seriesId = "slc_nz_tour_jan_2027",
            seriesName = "Sri Lanka Tour of New Zealand 2027",
            title = "New Zealand vs Sri Lanka, 3rd ODI",
            matchType = "ODI",
            format = MatchFormat.ODI,
            dateIso = "2027-01-22",
            dateTimeGmt = "2027-01-22T01:00:00",
            statusText = "Starts 22 Jan 2027 • 6:30 AM SLST",
            venue = "University Oval, Dunedin",
            opponentName = "New Zealand",
            opponentShort = "NZ",
            sriLankaFirst = false
        ),

        // Sri Lanka Tour of New Zealand — T20Is (Jan 2027)
        fixture(
            id = "slc_nz_1st_t20i_2027_01_26",
            seriesId = "slc_nz_tour_jan_2027",
            seriesName = "Sri Lanka Tour of New Zealand 2027",
            title = "New Zealand vs Sri Lanka, 1st T20I",
            matchType = "T20I",
            format = MatchFormat.T20,
            dateIso = "2027-01-26",
            dateTimeGmt = "2027-01-26T06:15:00",
            statusText = "Starts 26 Jan 2027 • 11:45 AM SLST",
            venue = "Hagley Oval, Christchurch",
            opponentName = "New Zealand",
            opponentShort = "NZ",
            sriLankaFirst = false
        ),
        fixture(
            id = "slc_nz_2nd_t20i_2027_01_29",
            seriesId = "slc_nz_tour_jan_2027",
            seriesName = "Sri Lanka Tour of New Zealand 2027",
            title = "New Zealand vs Sri Lanka, 2nd T20I",
            matchType = "T20I",
            format = MatchFormat.T20,
            dateIso = "2027-01-29",
            dateTimeGmt = "2027-01-29T06:15:00",
            statusText = "Starts 29 Jan 2027 • 11:45 AM SLST",
            venue = "Saxton Oval, Nelson",
            opponentName = "New Zealand",
            opponentShort = "NZ",
            sriLankaFirst = false
        ),
        fixture(
            id = "slc_nz_3rd_t20i_2027_01_31",
            seriesId = "slc_nz_tour_jan_2027",
            seriesName = "Sri Lanka Tour of New Zealand 2027",
            title = "New Zealand vs Sri Lanka, 3rd T20I",
            matchType = "T20I",
            format = MatchFormat.T20,
            dateIso = "2027-01-31",
            dateTimeGmt = "2027-01-31T06:15:00",
            statusText = "Starts 31 Jan 2027 • 11:45 AM SLST",
            venue = "Saxton Oval, Nelson",
            opponentName = "New Zealand",
            opponentShort = "NZ",
            sriLankaFirst = false
        ),

        // Sri Lanka Tour of New Zealand — ICC WTC Tests (Feb 2027)
        fixture(
            id = "slc_nz_1st_test_2027_02_04",
            seriesId = "slc_nz_tour_jan_2027",
            seriesName = "Sri Lanka Tour of New Zealand 2027",
            title = "New Zealand vs Sri Lanka, 1st Test (WTC)",
            matchType = "TEST",
            format = MatchFormat.TEST,
            dateIso = "2027-02-04",
            dateTimeGmt = "2027-02-03T22:00:00",
            statusText = "4–8 Feb 2027 • Day 1 starts 3:30 AM SLST",
            venue = "Bay Oval, Mount Maunganui, Tauranga",
            opponentName = "New Zealand",
            opponentShort = "NZ",
            sriLankaFirst = false
        ),
        fixture(
            id = "slc_nz_2nd_test_2027_02_12",
            seriesId = "slc_nz_tour_jan_2027",
            seriesName = "Sri Lanka Tour of New Zealand 2027",
            title = "New Zealand vs Sri Lanka, 2nd Test (WTC)",
            matchType = "TEST",
            format = MatchFormat.TEST,
            dateIso = "2027-02-12",
            dateTimeGmt = "2027-02-11T22:00:00",
            statusText = "12–16 Feb 2027 • Day 1 starts 3:30 AM SLST",
            venue = "Seddon Park, Hamilton",
            opponentName = "New Zealand",
            opponentShort = "NZ",
            sriLankaFirst = false
        )
    )

    private fun fixture(
        id: String,
        seriesId: String,
        seriesName: String,
        title: String,
        matchType: String,
        format: MatchFormat,
        dateIso: String,
        dateTimeGmt: String,
        statusText: String,
        venue: String,
        opponentName: String,
        opponentShort: String,
        sriLankaFirst: Boolean
    ): CricketMatch {
        val slTeam = TeamSummary(
            name = "Sri Lanka",
            shortName = "SL",
            isSriLanka = true
        )
        val oppTeam = TeamSummary(
            name = opponentName,
            shortName = opponentShort,
            isSriLanka = false
        )
        return CricketMatch(
            id = id,
            seriesId = seriesId,
            seriesName = seriesName,
            title = title,
            matchType = matchType,
            format = format,
            category = MatchCategory.UPCOMING,
            statusText = statusText,
            venue = venue,
            dateIso = dateIso,
            dateTimeGmt = dateTimeGmt,
            teamA = if (sriLankaFirst) slTeam else oppTeam,
            teamB = if (sriLankaFirst) oppTeam else slTeam,
            isSriLankaMatch = true,
            isSriLankaPrimary = true,
            source = "SLC_SCHEDULE"
        )
    }
}
