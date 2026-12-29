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
import com.example.data.ThemeMode

@Immutable
data class ExtendedColors(
    val cardBorder: Color,
    val subtleSurface: Color,
    val emeraldSoft: Color,
    val emeraldAccentText: Color,
    val amberAccent: Color,
    val amberContainer: Color,
    val prohibitedAccent: Color,
    val prohibitedContainer: Color,
    val nafalAccent: Color,
    val nafalContainer: Color,
    val heroTint: Color,
)

private val LightExtendedColors = ExtendedColors(
    cardBorder = Slate200,
    subtleSurface = Slate100,
    emeraldSoft = Emerald50,
    emeraldAccentText = Emerald700,
    amberAccent = Amber600,
    amberContainer = Amber50,
    prohibitedAccent = Rose600,
    prohibitedContainer = Rose50,
    nafalAccent = Teal600,
    nafalContainer = Teal50,
    heroTint = Emerald800,
)

private val DarkExtendedColors = ExtendedColors(
    cardBorder = Slate700,
    subtleSurface = Color(0xFF253247),
    emeraldSoft = Color(0xFF0A3A2D),
    emeraldAccentText = Emerald400,
    amberAccent = Amber500,
    amberContainer = Amber900Container,
    prohibitedAccent = Rose400,
    prohibitedContainer = Rose900Container,
    nafalAccent = Color(0xFF2DD4BF),
    nafalContainer = Teal900Container,
    heroTint = Emerald900,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = Emerald600,
    onPrimary = PureWhite,
    primaryContainer = Emerald100,
    onPrimaryContainer = Emerald900,
    secondary = Amber600,
    onSecondary = PureWhite,
    secondaryContainer = Amber100,
    onSecondaryContainer = Color(0xFF78350F),
    background = Slate50,
    onBackground = Slate900,
    surface = PureWhite,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate300,
    outlineVariant = Slate200,
    error = Rose600,
    onError = PureWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = Emerald500,
    onPrimary = Color(0xFF022C22),
    primaryContainer = Emerald900,
    onPrimaryContainer = Emerald100,
    secondary = Amber500,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Amber900Container,
    onSecondaryContainer = Amber100,
    background = Slate900,
    onBackground = Slate50,
    surface = Slate800,
    onSurface = Slate50,
    surfaceVariant = Color(0xFF253247),
    onSurfaceVariant = Slate300,
    outline = Slate600,
    outlineVariant = Slate700,
    error = Rose400,
    onError = Rose900Container,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NamajerShomoyTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (useDarkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

val MaterialTheme.extendedColors: ExtendedColors
    @Composable
    get() = LocalExtendedColors.current
