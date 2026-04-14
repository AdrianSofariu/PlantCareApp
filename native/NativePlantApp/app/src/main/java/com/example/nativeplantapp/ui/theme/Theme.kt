package com.example.nativeplantapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// --- Light Color Scheme ---
private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreenLight,
    onPrimary = Color.White,
    secondary = SecondaryGreen,
    onSecondary = Color.Black,
    tertiary = WarningOrange,
    background = Color(0xFFF7F7F7),
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    error = ErrorRed,
    onError = Color.White,
    onSurfaceVariant = Color.Gray
)

// --- Dark Color Scheme ---
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGreenDark,
    onPrimary = Color.Black,
    secondary = SecondaryGreen,
    onSecondary = Color.Black,
    tertiary = WarningOrange,
    background = Color(0xFF121212),
    onBackground = Color.White,
    surface = Color(0xFF1E1E1E),
    onSurface = Color.White,
    error = ErrorRedDark,
    onError = Color.Black,
    onSurfaceVariant = Color(0xFFB0B0B0)
)

@Composable
fun NativePlantAppTheme(
    // Determines if Dark or Light theme should be used based on system settings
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