
package com.musalia.vendie.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PrimaryColor,
    onPrimary = WhiteColor,         // Color of text/icons on top of primary
    secondary = SecondaryColor,
    onSecondary = WhiteColor,       // Color of text/icons on top of secondary
    background = BackgroundColor,
    onBackground = TextColor,       // Color of text/icons on top of background
    surface = SurfaceColor,
    onSurface = TextColor,          // Color of text/icons on top of surface
    error = ErrorColor,
    onError = WhiteColor,           // Color of text/icons on top of error
    tertiary = AccentGreen,         // Example of using another accent color
    onTertiary = WhiteColor,        // Color of text/icons on top of tertiary
    // You can continue mapping other colors like:
    // primaryContainer = ...,
    // onPrimaryContainer = ...,
    // secondaryContainer = ...,
    // onSecondaryContainer = ...,
    // surfaceVariant = ...,
    // onSurfaceVariant = ...,
    // outline = ...,
)

private val DarkColors = darkColorScheme(
    primary = PrimaryColor,
    onPrimary = WhiteColor,
    secondary = SecondaryColor,
    onSecondary = WhiteColor,
    background = DarkBackgroundColor,
    onBackground = WhiteColor,
    surface = DarkSurfaceColor,
    onSurface = WhiteColor,
    error = ErrorColor,
    onError = WhiteColor,
    tertiary = AccentGreen,
    onTertiary = WhiteColor,
    // ... map dark theme specific colors here
)

@Composable
fun VendieTheme(
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(), // Consider system dark mode
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColors
    } else {
        LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography, // Make sure you have this defined
        shapes = AppShapes,       // Make sure you have this defined
        content = content
    )
}