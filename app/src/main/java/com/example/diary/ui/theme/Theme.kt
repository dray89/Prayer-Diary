package com.example.diary.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4B281E),
    onPrimaryContainer = TerracottaSoft,
    secondary = Sage,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF283A2C),
    onSecondaryContainer = SageSoft,
    tertiary = BohoTeal,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF1E3B3D),
    onTertiaryContainer = BohoTealSoft,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = TerracottaSoft,
    onPrimaryContainer = TerracottaDark,
    secondary = Sage,
    onSecondary = Color.White,
    secondaryContainer = SageSoft,
    onSecondaryContainer = Color(0xFF29402E),
    tertiary = BohoTeal,
    onTertiary = Color.White,
    tertiaryContainer = BohoTealSoft,
    onTertiaryContainer = Color(0xFF1A4346),
    background = CreamBackground,
    onBackground = EspressoText,
    surface = CreamSurface,
    onSurface = EspressoText,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = WarmMutedText,
    outline = WarmOutline
)

@Composable
fun DiaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
