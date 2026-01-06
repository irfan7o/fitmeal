package com.fitmeal.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Monochrome color scheme - Light theme
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF000000),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E0E0),
    onPrimaryContainer = Color(0xFF000000),
    
    secondary = Color(0xFF424242),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0E0E0),
    onSecondaryContainer = Color(0xFF212121),
    
    tertiary = Color(0xFF616161),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEEEEEE),
    onTertiaryContainer = Color(0xFF212121),
    
    error = Color(0xFF5C5C5C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFD3D3D3),
    onErrorContainer = Color(0xFF1C1C1C),
    
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF1C1C1C),
    
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1C1C),
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF424242),
    
    outline = Color(0xFFBDBDBD),
    outlineVariant = Color(0xFFE0E0E0),
    
    scrim = Color(0xFF000000),
    
    inverseSurface = Color(0xFF2F2F2F),
    inverseOnSurface = Color(0xFFF4F4F4),
    inversePrimary = Color(0xFFBDBDBD),
    
    surfaceTint = Color(0xFF000000)
)

// Monochrome color scheme - Dark theme
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF424242),
    onPrimaryContainer = Color(0xFFE0E0E0),
    
    secondary = Color(0xFFBDBDBD),
    onSecondary = Color(0xFF2C2C2C),
    secondaryContainer = Color(0xFF3E3E3E),
    onSecondaryContainer = Color(0xFFD9D9D9),
    
    tertiary = Color(0xFF9E9E9E),
    onTertiary = Color(0xFF303030),
    tertiaryContainer = Color(0xFF494949),
    onTertiaryContainer = Color(0xFFD9D9D9),
    
    error = Color(0xFFA3A3A3),
    onError = Color(0xFF2C2C2C),
    errorContainer = Color(0xFF3E3E3E),
    onErrorContainer = Color(0xFFCFCFCF),
    
    background = Color(0xFF121212),
    onBackground = Color(0xFFE3E3E3),
    
    surface = Color(0xFF1C1C1C),
    onSurface = Color(0xFFE3E3E3),
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFC7C7C7),
    
    outline = Color(0xFF757575),
    outlineVariant = Color(0xFF424242),
    
    scrim = Color(0xFF000000),
    
    inverseSurface = Color(0xFFE3E3E3),
    inverseOnSurface = Color(0xFF303030),
    inversePrimary = Color(0xFF5F5F5F),
    
    surfaceTint = Color(0xFFFFFFFF)
)

@Composable
fun FitMealTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
