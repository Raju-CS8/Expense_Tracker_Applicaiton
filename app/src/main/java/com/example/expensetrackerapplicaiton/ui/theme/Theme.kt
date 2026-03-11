package com.example.expensetrackerapplicaiton.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary            = IndigoVariant,
    onPrimary          = Color.White,
    primaryContainer   = IndigoDark,
    onPrimaryContainer = IndigoLight,
    background         = BackgroundDark,
    surface            = SurfaceDark,
    surfaceVariant     = CardDark,
    onBackground       = Color.White,
    onSurface          = Color.White,
    error              = ExpenseRed
)

private val LightColorScheme = lightColorScheme(
    primary            = IndigoPrimary,
    onPrimary          = Color.White,
    primaryContainer   = IndigoContainer,
    onPrimaryContainer = IndigoDark,
    background         = BackgroundLight,
    surface            = SurfaceLight,
    surfaceVariant     = Color(0xFFF0F2FF),
    onBackground       = TextPrimary,
    onSurface          = TextPrimary,
    error              = ExpenseRed
)

@Composable
fun ExpenseTrackerApplicaitonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
