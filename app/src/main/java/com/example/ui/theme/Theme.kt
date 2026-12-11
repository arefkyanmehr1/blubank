package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val DarkColorScheme = darkColorScheme(
    primary = BluPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF172554),
    onPrimaryContainer = Color(0xFF93C5FD),
    secondary = BluMint,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFF6EE7B7),
    tertiary = BluAmber,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkDivider,
    outlineVariant = Color(0xFF334155),
    error = BluRose,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = BluPrimary,
    onPrimary = Color.White,
    primaryContainer = BluSoft,
    onPrimaryContainer = BluPrimary,
    secondary = BluMint,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6F8F3),
    onSecondaryContainer = BluMintDark,
    tertiary = BluAmber,
    background = LightBg,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    surfaceVariant = LightBg,
    onSurfaceVariant = LightMuted,
    outline = LightDivider,
    outlineVariant = BluBorder,
    error = BluRose,
    onError = Color.White
)

@Composable
fun BluAgentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontChoice: BluFontChoice = BluFontChoice.IRANYEKAN_X,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = remember(fontChoice) { buildBluTypography(fontChoice) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
