package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

data class CountryFlagInfo(
    val flagUrl: String? = null,
    val emoji: String? = null,
    @DrawableRes val localDrawableRes: Int? = null,
    val fallbackBg: Color? = null,
    val fallbackFg: Color? = null
)

object CountryFlagMapper {

    fun resolve(teamName: String, shortName: String = ""): CountryFlagInfo {
        val name = teamName.trim().lowercase()
        val code = shortName.trim().lowercase()
        val nameTokens = name.split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }

        fun match(names: List<String>, codes: List<String> = emptyList()): Boolean {
            if (code.isNotBlank() && codes.any { code == it }) return true
            if (codes.any { name == it }) return true
            return names.any { country ->
                if (country.contains(' ')) {
                    name == country ||
                        name.startsWith("$country ") ||
                        name.contains(" $country ") ||
                        name.endsWith(" $country")
                } else {
                    name == country || nameTokens.contains(country)
                }
            }
        }

        return when {
            // Check West Indies before India and use token-safe matching to prevent "indies" -> "ind" collisions
            match(
                names = listOf("west indies", "windies"),
                codes = listOf("wi", "win", "wi-w", "wiw", "wi-a", "wiu19")
            ) -> CountryFlagInfo(
                localDrawableRes = R.drawable.ic_flag_west_indies,
                fallbackBg = Color(0xFF7B002C),
                fallbackFg = Color(0xFFFFD166)
            )
            match(
                names = listOf("sri lanka", "srilanka"),
                codes = listOf("sl", "srl", "sl-w", "slw", "sl-a", "slu19")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/lk.png", emoji = "\uD83C\uDDF1\uD83C\uDDF0")
            match(
                names = listOf("india"),
                codes = listOf("ind", "ind-w", "indw", "ind-a", "indu19")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/in.png", emoji = "\uD83C\uDDEE\uD83C\uDDF3")
            match(
                names = listOf("new zealand"),
                codes = listOf("nz", "nzl", "nz-w", "nzw", "nz-a")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/nz.png", emoji = "\uD83C\uDDF3\uD83C\uDDFF")
            match(
                names = listOf("australia"),
                codes = listOf("aus", "aus-w", "ausw", "aus-a")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/au.png", emoji = "\uD83C\uDDE6\uD83C\uDDFA")
            match(
                names = listOf("england"),
                codes = listOf("eng", "eng-w", "engw", "eng-a")
            ) -> CountryFlagInfo(
                flagUrl = "https://flagcdn.com/w160/gb-eng.png",
                emoji = "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC65\uDB40\uDC6E\uDB40\uDC67\uDB40\uDC7F"
            )
            match(
                names = listOf("pakistan"),
                codes = listOf("pak", "pak-w", "pakw", "pak-a")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/pk.png", emoji = "\uD83C\uDDF5\uD83C\uDDF0")
            match(
                names = listOf("south africa"),
                codes = listOf("rsa", "sa", "sa-w", "saw", "sa-a")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/za.png", emoji = "\uD83C\uDDFF\uD83C\uDDE6")
            match(
                names = listOf("bangladesh"),
                codes = listOf("ban", "ban-w", "banw", "ban-a")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/bd.png", emoji = "\uD83C\uDDE7\uD83C\uDDE9")
            match(
                names = listOf("afghanistan"),
                codes = listOf("afg", "afg-a")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/af.png", emoji = "\uD83C\uDDE6\uD83C\uDDEB")
            match(
                names = listOf("zimbabwe"),
                codes = listOf("zim", "zim-w", "zim-a")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/zw.png", emoji = "\uD83C\uDDFF\uD83C\uDDFC")
            match(
                names = listOf("ireland"),
                codes = listOf("ire", "irl", "ire-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/ie.png", emoji = "\uD83C\uDDEE\uD83C\uDDEA")
            match(
                names = listOf("netherlands"),
                codes = listOf("ned", "nl", "ned-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/nl.png", emoji = "\uD83C\uDDF3\uD83C\uDDF1")
            match(
                names = listOf("scotland"),
                codes = listOf("sco", "sco-w")
            ) -> CountryFlagInfo(
                flagUrl = "https://flagcdn.com/w160/gb-sct.png",
                emoji = "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC73\uDB40\uDC63\uDB40\uDC74\uDB40\uDC7F"
            )
            match(
                names = listOf("united states", "usa"),
                codes = listOf("usa", "us", "usa-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/us.png", emoji = "\uD83C\uDDFA\uD83C\uDDF8")
            match(
                names = listOf("united arab emirates", "uae"),
                codes = listOf("uae", "uae-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/ae.png", emoji = "\uD83C\uDDE6\uD83C\uDDEA")
            match(
                names = listOf("nepal"),
                codes = listOf("nep", "nep-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/np.png", emoji = "\uD83C\uDDF3\uD83C\uDDF5")
            match(
                names = listOf("oman"),
                codes = listOf("omn", "oma")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/om.png", emoji = "\uD83C\uDDF4\uD83C\uDDF2")
            match(
                names = listOf("namibia"),
                codes = listOf("nam", "nam-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/na.png", emoji = "\uD83C\uDDF3\uD83C\uDDE6")
            match(
                names = listOf("canada"),
                codes = listOf("can", "can-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/ca.png", emoji = "\uD83C\uDDE8\uD83C\uDDE6")
            match(
                names = listOf("papua new guinea"),
                codes = listOf("png", "png-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/pg.png", emoji = "\uD83C\uDDF5\uD83C\uDDEC")
            match(
                names = listOf("uganda"),
                codes = listOf("uga", "uga-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/ug.png", emoji = "\uD83C\uDDFA\uD83C\uDDEC")
            match(
                names = listOf("hong kong"),
                codes = listOf("hk", "hkg")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/hk.png", emoji = "\uD83C\uDDED\uD83C\uDDF0")
            match(
                names = listOf("singapore"),
                codes = listOf("sgp", "sin")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/sg.png", emoji = "\uD83C\uDDF8\uD83C\uDDEC")
            match(
                names = listOf("malaysia"),
                codes = listOf("mas", "mly")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/my.png", emoji = "\uD83C\uDDF2\uD83C\uDDFE")
            match(
                names = listOf("kenya"),
                codes = listOf("ken", "ken-w")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/ke.png", emoji = "\uD83C\uDDF0\uD83C\uDDEA")
            match(
                names = listOf("bermuda"),
                codes = listOf("ber")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/bm.png", emoji = "\uD83C\uDDE7\uD83C\uDDF2")
            match(
                names = listOf("italy"),
                codes = listOf("ita")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/it.png", emoji = "\uD83C\uDDEE\uD83C\uDDF9")
            match(
                names = listOf("jersey"),
                codes = listOf("jer", "jsy")
            ) -> CountryFlagInfo(flagUrl = "https://flagcdn.com/w160/je.png", emoji = "\uD83C\uDDEF\uD83C\uDDEA")
            else -> CountryFlagInfo()
        }
    }
}
