package com.alpha.mtgsketchpad.ui.theme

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
    primary = Color.White,        // main text / accents
    onPrimary = Color.Black,      // text on top of primary
    secondary = Color.LightGray,  // secondary accents
    onSecondary = Color.Black,
    tertiary = Color.Gray,        // extra accents
    onTertiary = Color.Black,
    background = Color.Black,     // background
    onBackground = Color.White,   // text on background
    surface = Color.Black,        // card/button surfaces
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF48540C),      // Deep green
    onPrimary = Color.White,           // Text/icons on primary
    secondary = Color(0xFF183D03),    // Medium green
    onSecondary = Color.White,         // Text/icons on secondary
    tertiary = Color(0xFFAEC440),     // Light lime-green
    onTertiary = Color.Black,          // Text/icons on tertiary
    background = Color(0xFFFBFFF8),          // Main background
    onBackground = Color.Black,        // Text on background
    surface = Color.White,             // Cards, sheets
    onSurface = Color.Black,           // Text on surface
    error = Color(0xFFB00020),        // Default error red
    onError = Color.White
)

@Composable
fun MTGSketchPadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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