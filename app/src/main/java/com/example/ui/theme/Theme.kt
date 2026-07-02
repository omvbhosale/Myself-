package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Custom Elegant Dark Color Scheme matching the requested design
val ElegantDarkBackground = Color(0xFF1C1B1F)
val ElegantDarkSurface = Color(0xFF2B2930)
val ElegantDarkPrimary = Color(0xFFD0BCFF)
val ElegantDarkSecondary = Color(0xFFCCC2DC)
val ElegantDarkTertiary = Color(0xFFEFB8C8)
val ElegantDarkOutline = Color(0xFF49454F)
val ElegantDarkOnBackground = Color(0xFFE6E1E5)
val ElegantDarkOnSurface = Color(0xFFE6E1E5)
val ElegantDarkOnPrimary = Color(0xFF381E72)

private val DarkColorScheme = darkColorScheme(
    primary = ElegantDarkPrimary,
    secondary = ElegantDarkSecondary,
    tertiary = ElegantDarkTertiary,
    background = ElegantDarkBackground,
    surface = ElegantDarkSurface,
    onBackground = ElegantDarkOnBackground,
    onSurface = ElegantDarkOnSurface,
    onPrimary = ElegantDarkOnPrimary,
    outline = ElegantDarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6750A4),
    secondary = Color(0xFF625B71),
    tertiary = Color(0xFF7D5260),
    background = Color(0xFFFEF7FF),
    surface = Color(0xFFF3EDF7),
    onBackground = Color(0xFF1D1B20),
    onSurface = Color(0xFF1D1B20),
    outline = Color(0xFF79747E)
)

@Composable
fun LifeOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Enforce our custom colors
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

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

