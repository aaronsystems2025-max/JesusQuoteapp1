package com.example.jesusquoteapp1.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary = SacredBrown,
    onPrimary = HolyWhite,
    primaryContainer = SacredBrownLight,
    onPrimaryContainer = HolyWhiteDark,

    secondary = DivinePurple,
    onSecondary = HolyWhite,
    secondaryContainer = DivinePurpleLight,
    onSecondaryContainer = HolyWhiteDark,

    tertiary = SpiritualGold,
    onTertiary = SacredBrownDark,
    tertiaryContainer = SpiritualGoldLight,
    onTertiaryContainer = SacredBrownDark,

    background = HolyWhite,
    onBackground = SacredBrownDark,

    surface = HolyWhiteLight,
    onSurface = SacredBrownDark,
    surfaceVariant = HolyWhiteDark,
    onSurfaceVariant = SacredBrown,

    error = ErrorColor,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SpiritualGold,
    onPrimary = SacredBrownDark,
    primaryContainer = SacredBrown,
    onPrimaryContainer = SpiritualGoldLight,

    secondary = DivinePurpleLight,
    onSecondary = SacredBrownDark,
    secondaryContainer = DivinePurple,
    onSecondaryContainer = HolyWhiteLight,

    tertiary = SpiritualGoldLight,
    onTertiary = SacredBrownDark,
    tertiaryContainer = SpiritualGoldDark,
    onTertiaryContainer = HolyWhite,

    background = SacredBrownDark,
    onBackground = HolyWhiteLight,

    surface = Color(0xFF2C1F0E),
    onSurface = HolyWhiteLight,
    surfaceVariant = Color(0xFF3E2A1A),
    onSurfaceVariant = HolyWhite,

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun BibleAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val typography = Typography(
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp
        )
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}