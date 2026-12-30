package com.epiccrown.directstream.showcase.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val ink = Color(0xFF181818)
private val paper = Color(0xFFF5F5F5)

val LightColors =
    lightColorScheme(
        primary = ink,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE7E7E7),
        onPrimaryContainer = ink,
        secondary = Color(0xFF484848),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEAEAEA),
        onSecondaryContainer = ink,
        tertiary = Color(0xFF525252),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE0E0E0),
        onTertiaryContainer = ink,
        background = Color(0xFFF7F7F7),
        onBackground = ink,
        surface = Color.White,
        onSurface = ink,
        surfaceVariant = Color(0xFFEAEAEA),
        onSurfaceVariant = Color(0xFF595959),
        surfaceBright = Color.White,
        surfaceDim = Color(0xFFD8D8D8),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = paper,
        surfaceContainer = Color(0xFFF0F0F0),
        surfaceContainerHigh = Color(0xFFEAEAEA),
        surfaceContainerHighest = Color(0xFFE4E4E4),
        outline = Color(0xFF757575),
        outlineVariant = Color(0xFFDADADA),
        inverseSurface = ink,
        inverseOnSurface = paper,
        inversePrimary = paper,
        surfaceTint = ink,
    )

val DarkColors =
    darkColorScheme(
        primary = paper,
        onPrimary = ink,
        primaryContainer = Color(0xFF343434),
        onPrimaryContainer = paper,
        secondary = Color(0xFFCECECE),
        onSecondary = ink,
        secondaryContainer = Color(0xFF303030),
        onSecondaryContainer = paper,
        tertiary = Color(0xFFBDBDBD),
        onTertiary = ink,
        tertiaryContainer = Color(0xFF383838),
        onTertiaryContainer = paper,
        background = Color(0xFF101010),
        onBackground = paper,
        surface = Color(0xFF1C1C1C),
        onSurface = paper,
        surfaceVariant = Color(0xFF373737),
        onSurfaceVariant = Color(0xFFBDBDBD),
        surfaceBright = Color(0xFF383838),
        surfaceDim = Color(0xFF101010),
        surfaceContainerLowest = Color(0xFF0B0B0B),
        surfaceContainerLow = ink,
        surfaceContainer = Color(0xFF212121),
        surfaceContainerHigh = Color(0xFF2A2A2A),
        surfaceContainerHighest = Color(0xFF343434),
        outline = Color(0xFF969696),
        outlineVariant = Color(0xFF414141),
        inverseSurface = paper,
        inverseOnSurface = ink,
        inversePrimary = ink,
        surfaceTint = paper,
    )
