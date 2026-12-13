package com.nixelapps.offlineinterviewassistant.ui.theme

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

private val Option01LightColorScheme = lightColorScheme(
    primary = SlateBlue600,
    onPrimary = Color.White,
    primaryContainer = SlateBlue50,
    onPrimaryContainer = SlateBlue700,
    secondary = Slate600,
    onSecondary = Color.White,
    secondaryContainer = Slate100,
    onSecondaryContainer = Slate800,
    tertiary = Sky500,
    onTertiary = Color.White,
    tertiaryContainer = Sky100,
    onTertiaryContainer = Sky700,
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    surfaceTint = SlateBlue600,
    outline = Slate300,
    outlineVariant = Slate200,
    error = Red600,
    onError = Color.White,
    errorContainer = Red100,
    onErrorContainer = Red700,
)

private val Option01DarkColorScheme = darkColorScheme(
    primary = SlateBlue400,
    onPrimary = Slate900,
    primaryContainer = SlateBlue900,
    onPrimaryContainer = SlateBlue100,
    secondary = Slate400,
    onSecondary = Slate900,
    secondaryContainer = Slate700,
    onSecondaryContainer = Slate100,
    tertiary = Sky400,
    onTertiary = Slate900,
    tertiaryContainer = Sky700,
    onTertiaryContainer = Sky100,
    background = SlateBlack,
    onBackground = Slate50,
    surface = Slate900,
    onSurface = Slate50,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    surfaceTint = SlateBlue400,
    outline = Slate700,
    outlineVariant = Slate800,
    error = Red400,
    onError = Color(0xFF450A0A),
    errorContainer = Red900,
    onErrorContainer = Color(0xFFFECACA)
)

@Composable
fun OfflineInterviewAssistantTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disabled by default to preserve Option 01 Minimal Professional Identity
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> Option01DarkColorScheme
        else -> Option01LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
