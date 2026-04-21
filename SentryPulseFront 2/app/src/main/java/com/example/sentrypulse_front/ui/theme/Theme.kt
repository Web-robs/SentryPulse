package com.example.sentrypulse_front.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SentryColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Divider
)

@Composable
fun SentryPulseFrontTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SentryColorScheme,
        typography = Typography,
        content = content
    )
}
