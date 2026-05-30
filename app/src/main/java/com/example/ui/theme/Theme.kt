package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = AmethystPrimaryDark,
    secondary = AmethystPrimaryDark,
    tertiary = MoneyGreenDark,
    background = MinimalBgDark,
    surface = MinimalSurfaceDark,
    onPrimary = AmethystOnPrimaryDark,
    onSecondary = AmethystOnPrimaryDark,
    onTertiary = Color.White,
    onBackground = MinimalOnBgDark,
    onSurface = MinimalOnSurfaceDark,
    outline = MinimalBorderDark,
    surfaceVariant = MinimalSurfaceVariantDark,
    onSurfaceVariant = MinimalOnSurfaceVariantDark,
    primaryContainer = AmethystContainerDark,
    onPrimaryContainer = AmethystOnContainerDark
)

private val LightColorScheme = lightColorScheme(
    primary = AmethystPrimary,
    secondary = AmethystPrimary,
    tertiary = MoneyGreen,
    background = MinimalBgLight,
    surface = MinimalSurfaceLight,
    onPrimary = AmethystOnPrimary,
    onSecondary = AmethystOnPrimary,
    onTertiary = Color.White,
    onBackground = MinimalOnBgLight,
    onSurface = MinimalOnSurfaceLight,
    outline = MinimalBorderOutlineLight,
    surfaceVariant = MinimalSurfaceVariantLight,
    onSurfaceVariant = MinimalOnSurfaceVariantLight,
    primaryContainer = AmethystContainer,
    onPrimaryContainer = AmethystOnContainer
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamicColor default to false so that the YouTube style is prominent and beautifully consistent
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
