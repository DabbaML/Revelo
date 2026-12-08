package com.example.revelo.ui.theme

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
    primary = RelicDarkPrimary,
    onPrimary = RelicDarkOnPrimary,
    primaryContainer = RelicDarkPrimaryContainer,
    onPrimaryContainer = RelicDarkOnPrimaryContainer,
    secondary = RelicDarkSecondary,
    onSecondary = RelicDarkOnSecondary,
    secondaryContainer = RelicDarkSecondaryContainer,
    onSecondaryContainer = RelicDarkOnSecondaryContainer,
    background = RelicDarkBackground,
    onBackground = RelicDarkOnBackground,
    surface = RelicDarkSurface,
    onSurface = RelicDarkOnSurface,
    surfaceVariant = RelicDarkSurfaceVariant,
    onSurfaceVariant = RelicDarkOnSurfaceVariant,
    outline = RelicDarkOutline,
    outlineVariant = RelicDarkOutlineVariant,
    error = RelicDarkError,
    errorContainer = RelicDarkErrorContainer,
    onErrorContainer = RelicDarkOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = RelicLightPrimary,
    onPrimary = RelicLightOnPrimary,
    primaryContainer = RelicLightPrimaryContainer,
    onPrimaryContainer = RelicLightOnPrimaryContainer,
    secondary = RelicLightSecondary,
    onSecondary = RelicLightOnSecondary,
    secondaryContainer = RelicLightSecondaryContainer,
    onSecondaryContainer = RelicLightOnSecondaryContainer,
    background = RelicLightBackground,
    onBackground = RelicLightOnBackground,
    surface = RelicLightSurface,
    onSurface = RelicLightOnSurface,
    surfaceVariant = RelicLightSurfaceVariant,
    onSurfaceVariant = RelicLightOnSurfaceVariant,
    outline = RelicLightOutline,
    outlineVariant = RelicLightOutlineVariant,
    error = RelicLightError,
    errorContainer = RelicLightErrorContainer,
    onErrorContainer = RelicLightOnErrorContainer
)

@Composable
fun ReveloTheme(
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
        content = content
    )
}
