package com.musalia.vendie.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Colours follow the phone's light or dark setting. [isDark] is set by [VendieTheme]. */
object VendiePalette {
    var isDark by mutableStateOf(false)

    // Green header cards keep white text, so they stay deep green in both modes.
    val HeroStart = Color(0xFF0F5C4A)
    val HeroEnd = Color(0xFF093B30)

    val EmeraldPrimary get() = if (isDark) Color(0xFF4ADE80) else Color(0xFF0F5C4A)
    val EmeraldDark get() = if (isDark) Color(0xFFBBF7D0) else Color(0xFF093B30)
    val EmeraldSoft get() = if (isDark) Color(0xFF12372C) else Color(0xFFE3F1EC)
    val AmberAccent get() = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val AmberSoft get() = if (isDark) Color(0xFF3D2A0B) else Color(0xFFFEF3C7)
    val SlateBg get() = if (isDark) Color(0xFF0B1215) else Color(0xFFF3F5F7)
    val SurfaceWhite get() = if (isDark) Color(0xFF131D21) else Color(0xFFFFFFFF)
    val InkPrimary get() = if (isDark) Color(0xFFF2F4F7) else Color(0xFF101828)
    val InkMuted get() = if (isDark) Color(0xFF98A2B3) else Color(0xFF667085)
    val OutlineSoft get() = if (isDark) Color(0xFF2B3B42) else Color(0xFFE4E7EC)
    val Danger get() = if (isDark) Color(0xFFF97066) else Color(0xFFD92D20)
    val DangerSoft get() = if (isDark) Color(0xFF4A1C19) else Color(0xFFFEE4E2)
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F5C4A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F1EC),
    onPrimaryContainer = Color(0xFF093B30),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = Color(0xFFF3F5F7),
    onBackground = Color(0xFF101828),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101828),
    surfaceVariant = Color(0xFFEAECF0),
    onSurfaceVariant = Color(0xFF667085),
    outline = Color(0xFFE4E7EC),
    error = Color(0xFFD92D20),
    errorContainer = Color(0xFFFEE4E2)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4ADE80),
    onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF14532D),
    onPrimaryContainer = Color(0xFFDCFCE7),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    background = Color(0xFF0B1215),
    onBackground = Color(0xFFF2F4F7),
    surface = Color(0xFF131D21),
    onSurface = Color(0xFFF2F4F7),
    surfaceVariant = Color(0xFF1E2B31),
    onSurfaceVariant = Color(0xFF98A2B3),
    outline = Color(0xFF2B3B42),
    secondaryContainer = Color(0xFF3D2A0B),
    onSecondaryContainer = Color(0xFFFEF3C7),
    error = Color(0xFFF97066),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF4A1C19),
    onErrorContainer = Color(0xFFFEE4E2)
)

private val VendieTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
)

private val VendieShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun VendieTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    VendiePalette.isDark = darkTheme
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = VendieTypography,
        shapes = VendieShapes,
        content = content
    )
}