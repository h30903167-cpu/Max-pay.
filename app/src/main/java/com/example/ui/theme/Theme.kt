package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MaxPayLightColorScheme = lightColorScheme(
    primary = MaxBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = MaxBluePressed,
    secondary = MaxCyanAccent,
    onSecondary = Color.White,
    secondaryContainer = MaxSurfaceGlass,
    onSecondaryContainer = MaxTextPrimary,
    tertiary = MaxGoldText,
    onTertiary = Color.White,
    background = MaxBgDark,
    onBackground = MaxTextPrimary,
    surface = MaxSurfaceDark,
    onSurface = MaxTextPrimary,
    surfaceVariant = MaxSurfaceGlass,
    onSurfaceVariant = MaxTextSecondary,
    outline = MaxBorderDark,
    outlineVariant = MaxDividerDark,
    error = MaxPriceRed,
    onError = Color.White
)

private val MaxPayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun MaxPayTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = MaxPayLightColorScheme,
        typography = MaxPayTypography,
        shapes = MaxPayShapes,
        content = content
    )
}
