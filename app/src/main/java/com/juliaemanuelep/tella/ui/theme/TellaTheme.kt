package com.juliaemanuelep.tella.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TellaLightColors = lightColorScheme(
    primary = Color(0xFFFFD60A),
    onPrimary = Color(0xFF111111),
    secondary = Color(0xFF34C518),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF4F4F4),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFE3E3E3),
    onSurfaceVariant = Color(0xFF777777),
    outline = Color(0xFFE4E4E4)
)

private val TellaDarkColors = darkColorScheme(
    primary = Color(0xFFFFD60A),
    onPrimary = Color(0xFF111111),
    secondary = Color(0xFF34C518),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFF0D0D0D),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF1B1B1B),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFF8D8D8D),
    outline = Color(0xFF2A2A2A)
)

@Composable
fun TellaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) TellaDarkColors else TellaLightColors,
        content = content
    )
}
