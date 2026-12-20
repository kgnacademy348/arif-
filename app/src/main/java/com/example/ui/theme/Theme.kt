package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalNavy,
    onPrimary = Color.White,
    primaryContainer = NavyMist,
    onPrimaryContainer = RoyalNavy,
    secondary = AcademyGold,
    onSecondary = Color.White,
    secondaryContainer = AcademyGoldContainer,
    onSecondaryContainer = OnAcademyGoldContainer,
    tertiary = EmeraldJade,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceVariantWarm,
    onSurfaceVariant = InkSecondary,
    outline = OutlineStrong,
    outlineVariant = OutlineSubtle,
    error = CrimsonRed,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonRed
)

private val DarkColorScheme = darkColorScheme(
    primary = AcademyGoldLight,
    onPrimary = RoyalNavyDark,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = AcademyGoldContainer,
    secondary = AcademyGold,
    onSecondary = RoyalNavyDark,
    secondaryContainer = Color(0xFF3E2B08),
    onSecondaryContainer = AcademyGoldLight,
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF134E4A),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1A3147),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val AcademyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KgmAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AcademyShapes,
        content = content
    )
}
