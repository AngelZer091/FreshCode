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
data class FreshCodeExtendedColors(
    val organicBadgeBg: Color,
    val organicBadgeContent: Color,
    val fruitTint: Color,
    val fruitContainer: Color,
    val vegetableTint: Color,
    val vegetableContainer: Color,
    val citrusTint: Color,
    val citrusContainer: Color,
    val berryTint: Color,
    val berryContainer: Color,
    val rootTint: Color,
    val rootContainer: Color,
    val subtleBorder: Color,
    val copiedSuccessBg: Color,
    val copiedSuccessContent: Color
)

private val LightExtendedColors = FreshCodeExtendedColors(
    organicBadgeBg = OrganicAmberContainer,
    organicBadgeContent = OrganicAmber,
    fruitTint = PersimmonAccent,
    fruitContainer = PersimmonContainer,
    vegetableTint = OrchardEmerald,
    vegetableContainer = OrchardEmeraldLight,
    citrusTint = CitrusGold,
    citrusContainer = CitrusGoldContainer,
    berryTint = BerryPlum,
    berryContainer = BerryPlumContainer,
    rootTint = RootEarth,
    rootContainer = RootEarthContainer,
    subtleBorder = HairlineBorder,
    copiedSuccessBg = OrchardEmerald,
    copiedSuccessContent = CrispSurface
)

private val DarkExtendedColors = FreshCodeExtendedColors(
    organicBadgeBg = DarkOrganicAmberContainer,
    organicBadgeContent = DarkOrganicAmber,
    fruitTint = DarkPersimmon,
    fruitContainer = DarkPersimmonContainer,
    vegetableTint = MintEmerald,
    vegetableContainer = MintEmeraldContainer,
    citrusTint = DarkOrganicAmber,
    citrusContainer = DarkOrganicAmberContainer,
    berryTint = Color(0xFFF3A7D2),
    berryContainer = Color(0xFF4A1D37),
    rootTint = Color(0xFFDDBB99),
    rootContainer = Color(0xFF3E2D1D),
    subtleBorder = DarkBorder,
    copiedSuccessBg = MintEmerald,
    copiedSuccessContent = DarkBackground
)

val LocalFreshCodeColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = OrchardEmerald,
    onPrimary = CrispSurface,
    primaryContainer = OrchardEmeraldLight,
    onPrimaryContainer = OrchardEmeraldDark,
    secondary = PersimmonAccent,
    onSecondary = CrispSurface,
    secondaryContainer = PersimmonContainer,
    onSecondaryContainer = Color(0xFF5A1B08),
    tertiary = OrganicAmber,
    onTertiary = CrispSurface,
    tertiaryContainer = OrganicAmberContainer,
    onTertiaryContainer = Color(0xFF432900),
    background = WarmParchment,
    onBackground = InkPrimary,
    surface = CrispSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftBotanicalSurface,
    onSurfaceVariant = InkSecondary,
    outline = HairlineBorder,
    outlineVariant = Color(0xFFE7EAE0)
)

private val DarkColorScheme = darkColorScheme(
    primary = MintEmerald,
    onPrimary = Color(0xFF05331E),
    primaryContainer = MintEmeraldContainer,
    onPrimaryContainer = Color(0xFFC2F5D8),
    secondary = DarkPersimmon,
    onSecondary = Color(0xFF441405),
    secondaryContainer = DarkPersimmonContainer,
    onSecondaryContainer = Color(0xFFFFD8CC),
    tertiary = DarkOrganicAmber,
    onTertiary = Color(0xFF3C2500),
    tertiaryContainer = DarkOrganicAmberContainer,
    onTertiaryContainer = Color(0xFFFFE5B4),
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF26332B)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FreshCodeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalFreshCodeColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
