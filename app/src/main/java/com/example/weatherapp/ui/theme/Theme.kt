package com.example.weatherapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = AtmosPrimary,
    secondary = AtmosSecondary,
    background = AtmosBackground,
    surface = AtmosSurface,
    surfaceVariant = AtmosSurfaceHigh,
    onBackground = AtmosOnBackground,
    onSurface = AtmosOnBackground
)

private val LightColorScheme = lightColorScheme(
    primary = AtmosPrimary,
    secondary = AtmosSecondary,
    background = AtmosBackground,
    surface = AtmosSurface,
    surfaceVariant = AtmosSurfaceHigh,
    onBackground = AtmosOnBackground,
    onSurface = AtmosOnBackground
)

private val AtmosShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun WeatherAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
        shapes = AtmosShapes,
        content = content
    )
}