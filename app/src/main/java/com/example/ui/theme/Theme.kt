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
    val sageAccent: Color,
    val sageContainer: Color,
    val onSageContainer: Color,
    val brassAccent: Color,
    val brassContainer: Color,
    val onBrassContainer: Color,
    val terracottaAccent: Color,
    val inkLine: Color,
    val subtleGridLine: Color,
    val isDark: Boolean,
)

private val LightExtendedColors = LedgerExtendedColors(
    glassSurface = Color(0xCCFAF6F0),
    glassSurfaceStrong = Color(0xEBFAF6F0),
    glassBorder = Color(0x52C8BCB0),
    glassHighlight = Color(0x99FFFFFF),
    sageAccent = SageTertiary,
    sageContainer = SageContainer,
    onSageContainer = OnSageContainer,
    brassAccent = BrassSecondary,
    brassContainer = BrassContainer,
    onBrassContainer = OnBrassContainer,
    terracottaAccent = TerracottaPrimary,
    inkLine = Color(0x1F1B1614),
    subtleGridLine = Color(0x121B1614),
    isDark = false,
)

private val DarkExtendedColors = LedgerExtendedColors(
    glassSurface = Color(0xC71E1917),
    glassSurfaceStrong = Color(0xEB221D1A),
    glassBorder = Color(0x3DF5EFE6),
    glassHighlight = Color(0x24FFFFFF),
    sageAccent = SageBright,
    sageContainer = SageDarkContainer,
    onSageContainer = OnSageDarkContainer,
    brassAccent = BrassBright,
    brassContainer = BrassDarkContainer,
    onBrassContainer = OnBrassDarkContainer,
    terracottaAccent = TerracottaBright,
    inkLine = Color(0x26F5EFE6),
    subtleGridLine = Color(0x14F5EFE6),
    isDark = true,
)

val LocalLedgerColors = staticCompositionLocalOf { LightExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaBright,
    onPrimary = OnTerracottaBright,
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = OnTerracottaDarkContainer,
    secondary = BrassBright,
    onSecondary = OnBrassBright,
    secondaryContainer = BrassDarkContainer,
    onSecondaryContainer = OnBrassDarkContainer,
    tertiary = SageBright,
    onTertiary = OnSageBright,
    tertiaryContainer = SageDarkContainer,
    onTertiaryContainer = OnSageDarkContainer,
    background = ObsidianBg,
    onBackground = BoneInk,
    surface = ObsidianSurface,
    onSurface = BoneInk,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = BoneMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = Color(0xFF3E342F),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = Color(0xFF470C07),
    errorContainer = DarkErrorContainer,
    onErrorContainer = OnDarkErrorContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = BrassSecondary,
    onSecondary = Color.White,
    secondaryContainer = BrassContainer,
    onSecondaryContainer = OnBrassContainer,
    tertiary = SageTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = OnSageContainer,
    background = PaperCream,
    onBackground = EspressoInk,
    surface = PaperCream,
    onSurface = EspressoInk,
    surfaceVariant = PaperAlabaster,
    onSurfaceVariant = EspressoMuted,
    surfaceContainerLowest = Color(0xFFFFFCF7),
    surfaceContainerLow = PaperAlabaster,
    surfaceContainer = PaperLinen,
    surfaceContainerHigh = PaperSand,
    surfaceContainerHighest = Color(0xFFD0C3AE),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = Color.White,
    errorContainer = LightErrorContainer,
    onErrorContainer = OnLightErrorContainer,
)

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

@Composable
fun GoonerLedgerTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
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
