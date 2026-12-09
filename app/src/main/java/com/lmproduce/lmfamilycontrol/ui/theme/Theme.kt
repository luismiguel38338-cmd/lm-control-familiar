package com.lmproduce.lmfamilycontrol.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Identidad LM Produce: negro profundo, rojo brillante, blanco.
val LmRed = Color(0xFFE10600)
val LmRedBright = Color(0xFFFF3B30)
val LmBackground = Color(0xFF050505)
val LmSurface = Color(0xFF101114)
val LmCard = Color(0xFF15171C)
val LmCardBorder = Color(0xFF26282F)
val LmMuted = Color(0xFF9BA0A8)
val LmOk = Color(0xFF2ECC71)
val LmWarn = Color(0xFFFFB020)

private val LmColors = darkColorScheme(
    primary = LmRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A0503),
    onPrimaryContainer = Color.White,
    secondary = LmRedBright,
    onSecondary = Color.White,
    background = LmBackground,
    onBackground = Color.White,
    surface = LmSurface,
    onSurface = Color.White,
    surfaceVariant = LmCard,
    onSurfaceVariant = Color(0xFFD7DADE),
    outline = LmCardBorder,
    error = Color(0xFFFF5252),
    onError = Color.White
)

@Composable
fun LMFamilyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LmColors, content = content)
}
