package com.omarzarifa.currencygold.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.omarzarifa.currencygold.data.model.ThemeMode

val Gold = Color(0xFFD4AF37)
val GoldLight = Color(0xFFF5C542)
val Gain = Color(0xFF10B981)
val Loss = Color(0xFFF2635B)

private val DarkScheme = darkColorScheme(
    primary = GoldLight,
    onPrimary = Color(0xFF1A1400),
    secondary = Gold,
    background = Color(0xFF0B1220),
    surface = Color(0xFF111A2E),
    surfaceVariant = Color(0xFF1B2640),
    onBackground = Color(0xFFE6EAF2),
    onSurface = Color(0xFFE6EAF2),
    onSurfaceVariant = Color(0xFFA9B3C7),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF8A6D00),
    onPrimary = Color.White,
    secondary = Gold,
    background = Color(0xFFF7F8FB),
    surface = Color.White,
    surfaceVariant = Color(0xFFECEFF5),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF51607A),
)

@Composable
fun CurrencyGoldTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, content = content)
}
