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

@Immutable
data class LedgerExtendedColors(
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val coralAccent: Color,
    val coralContainer: Color,
    val amberAccent: Color,
    val amberContainer: Color,
    val limeAccent: Color,
    val limeContainer: Color,
    val forestAccent: Color,
    val lavenderAccent: Color,
    val lavenderContainer: Color,
    val skyAccent: Color,
    val skyContainer: Color,
    val plumSurface: Color,
    val inkLine: Color,
    val subtleGridLine: Color,
    val isDark: Boolean,
)

private val DarkExtendedColors = LedgerExtendedColors(
    glassSurface = Color(0xC224222D),
    glassSurfaceStrong = Color(0xE0262330),
    glassBorder = Color(0x3DF3EBDD),
    glassHighlight = Color(0x28FFFFFF),
    coralAccent = Coral,
    coralContainer = CoralContainerDark,
    amberAccent = Amber,
    amberContainer = AmberContainerDark,
    limeAccent = ElectricLime,
    limeContainer = LimeContainerDark,
    forestAccent = ForestGreenBright,
    lavenderAccent = Lavender,
    lavenderContainer = LavenderContainerDark,
    skyAccent = SkyBlue,
    skyContainer = SkyContainerDark,
    plumSurface = PlumSurfaceDark,
    inkLine = Color(0x22F3EBDD),
    subtleGridLine = Color(0x11F3EBDD),
    isDark = true,
)

private val LightExtendedColors = LedgerExtendedColors(
    glassSurface = Color(0xD4F8F2E7),
    glassSurfaceStrong = Color(0xECFBF6EE),
    glassBorder = Color(0x4718171D),
    glassHighlight = Color(0xB8FFFFFF),
    coralAccent = CoralDark,
    coralContainer = CoralContainerLight,
    amberAccent = AmberDark,
    amberContainer = AmberContainerLight,
    limeAccent = LimeDark,
    limeContainer = LimeContainerLight,
    forestAccent = ForestGreen,
    lavenderAccent = LavenderDark,
    lavenderContainer = LavenderContainerLight,
    skyAccent = SkyDark,
    skyContainer = SkyContainerLight,
    plumSurface = PlumContainerLight,
    inkLine = Color(0x1E18171D),
    subtleGridLine = Color(0x0E18171D),
    isDark = false,
)

val LocalLedgerColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = Coral,
    onPrimary = Color(0xFF28080A),
    primaryContainer = CoralContainerDark,
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Amber,
    onSecondary = Color(0xFF2B1C00),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = Color(0xFFFFE5BE),
    tertiary = Lavender,
    onTertiary = Color(0xFF231147),
    tertiaryContainer = LavenderContainerDark,
    onTertiaryContainer = Color(0xFFECE2FF),
    background = InkCharcoal,
    onBackground = WarmCream,
    surface = InkCharcoal,
    onSurface = WarmCream,
    surfaceVariant = InkSurface,
    onSurfaceVariant = WarmCreamMuted,
    surfaceContainerLowest = InkDeep,
    surfaceContainerLow = InkSurfaceLow,
    surfaceContainer = InkSurface,
    surfaceContainerHigh = InkSurfaceHigh,
    surfaceContainerHighest = InkSurfaceHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFFF897D),
    onError = Color(0xFF3F0607),
    errorContainer = Color(0xFF5E1B1A),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val LightColorScheme = lightColorScheme(
    primary = CoralDark,
    onPrimary = Color.White,
    primaryContainer = CoralContainerLight,
    onPrimaryContainer = Color(0xFF410E0B),
    secondary = AmberDark,
    onSecondary = Color.White,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = Color(0xFF332100),
    tertiary = LavenderDark,
    onTertiary = Color.White,
    tertiaryContainer = LavenderContainerLight,
    onTertiaryContainer = Color(0xFF261252),
    background = CreamBg,
    onBackground = InkCharcoal,
    surface = CreamBg,
    onSurface = InkCharcoal,
    surfaceVariant = CreamLow,
    onSurfaceVariant = InkMutedLight,
    surfaceContainerLowest = CreamLowest,
    surfaceContainerLow = CreamLow,
    surfaceContainer = CreamMid,
    surfaceContainerHigh = CreamHigh,
    surfaceContainerHighest = CreamHighest,
    outline = InkOutlineLight,
    outlineVariant = InkOutlineVariantLight,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(topStart = 30.dp, topEnd = 12.dp, bottomEnd = 30.dp, bottomStart = 14.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

enum class ThemePreference {
    DARK,
    LIGHT,
    SYSTEM,
}

@Composable
fun GoonerLedgerTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalLedgerColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = ExpressiveShapes,
            content = content,
        )
    }
}
