package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BarberGoldPrimary,
    onPrimary = BarberDarkBg,
    secondary = BarberBronze,
    onSecondary = BarberCream,
    tertiary = BarberOatmeal,
    onTertiary = BarberDarkBg,
    background = BarberDarkBg,
    onBackground = BarberCream,
    surface = BarberSurface,
    onSurface = BarberCream,
    surfaceVariant = BarberSurfaceVariant,
    onSurfaceVariant = BarberOatmeal,
    outline = BarberDivider,
    error = BarberRust
)

private val LightColorScheme = lightColorScheme(
    primary = BarberBronze,
    onPrimary = BarberCream,
    secondary = BarberGoldPrimary,
    onSecondary = BarberDarkBg,
    tertiary = BarberSurfaceVariant,
    background = BarberCream,
    onBackground = BarberDarkBg,
    surface = BarberCream,
    onSurface = BarberDarkBg,
    surfaceVariant = BarberOatmeal,
    onSurfaceVariant = BarberDarkBg,
    outline = BarberDivider,
    error = BarberRust
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default for industrial premium aesthetic
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
