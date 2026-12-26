package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode

@Immutable
data class CricketSemanticColors(
    val livePulse: Color,
    val liveContainer: Color,
    val lankaGold: Color,
    val lankaNavy: Color,
    val pitchEmerald: Color,
    val heroScrimTop: Color,
    val heroScrimBottom: Color,
    val slCardBorder: Color
)

private val LightCricketSemantic = CricketSemanticColors(
    livePulse = LiveCrimson,
    liveContainer = Color(0xFFFFE4EA),
    lankaGold = LankaGold,
    lankaNavy = LankaNavy,
    pitchEmerald = PitchEmerald,
    heroScrimTop = Color(0x55071022),
    heroScrimBottom = Color(0xEE071022),
    slCardBorder = Color(0x66D49A00)
)

private val DarkCricketSemantic = CricketSemanticColors(
    livePulse = LiveCrimsonBright,
    liveContainer = Color(0x38FF4D6D),
    lankaGold = LankaGoldBright,
    lankaNavy = LankaNavy,
    pitchEmerald = PitchEmeraldBright,
    heroScrimTop = Color(0x66071022),
    heroScrimBottom = Color(0xF5071022),
    slCardBorder = Color(0x77FFC42E)
)

val LocalCricketColors = staticCompositionLocalOf { LightCricketSemantic }

private val DarkColorScheme = darkColorScheme(
    primary = LankaGoldBright,
    onPrimary = LankaGoldOnLight,
    primaryContainer = LankaNavyContainer,
    onPrimaryContainer = InkPrimaryDark,
    secondary = CeylonBlueAccent,
    onSecondary = LankaNavyDeep,
    secondaryContainer = CeylonBlueContainerDark,
    onSecondaryContainer = InkPrimaryDark,
    tertiary = PitchEmeraldBright,
    onTertiary = LankaNavyDeep,
    background = LankaNavyDeep,
    onBackground = InkPrimaryDark,
    surface = LankaNavyElevated,
    onSurface = InkPrimaryDark,
    surfaceVariant = LankaNavySurfaceVariant,
    onSurfaceVariant = InkSecondaryDark,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1F3057),
    error = LiveCrimsonBright,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LankaNavy,
    onPrimary = Color.White,
    primaryContainer = CeylonBlueContainerLight,
    onPrimaryContainer = CeylonBlueOnContainerLight,
    secondary = LankaGoldDeep,
    onSecondary = Color.White,
    secondaryContainer = LankaGoldContainerLight,
    onSecondaryContainer = LankaGoldOnLight,
    tertiary = PitchEmerald,
    onTertiary = Color.White,
    background = PavilionBackground,
    onBackground = InkPrimaryLight,
    surface = PavilionSurface,
    onSurface = InkPrimaryLight,
    surfaceVariant = PavilionSurfaceVariant,
    onSurfaceVariant = InkSecondaryLight,
    outline = PavilionOutline,
    outlineVariant = Color(0xFFDCE4F2),
    error = LiveCrimson,
    onError = Color.White
)

private val LankaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LankaScoreTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val semanticColors = if (useDark) DarkCricketSemantic else LightCricketSemantic

    CompositionLocalProvider(LocalCricketColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = LankaShapes,
            content = content
        )
    }
}
