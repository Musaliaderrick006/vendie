package com.musalia.vendie.core.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object VendiePalette {
    val EmeraldPrimary = Color(0xFF0F5C4A)
    val EmeraldDark = Color(0xFF093B30)
    val EmeraldSoft = Color(0xFFE3F1EC)
    val AmberAccent = Color(0xFFD97706)
    val AmberSoft = Color(0xFFFEF3C7)
    val SlateBg = Color(0xFFF3F5F7)
    val SurfaceWhite = Color(0xFFFFFFFF)
    val InkPrimary = Color(0xFF101828)
    val InkMuted = Color(0xFF667085)
    val OutlineSoft = Color(0xFFE4E7EC)
    val Danger = Color(0xFFD92D20)
    val DangerSoft = Color(0xFFFEE4E2)
}

private val LightColors = lightColorScheme(
    primary = VendiePalette.EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = VendiePalette.EmeraldSoft,
    onPrimaryContainer = VendiePalette.EmeraldDark,
    secondary = VendiePalette.AmberAccent,
    onSecondary = Color.White,
    secondaryContainer = VendiePalette.AmberSoft,
    onSecondaryContainer = Color(0xFF78350F),
    background = VendiePalette.SlateBg,
    onBackground = VendiePalette.InkPrimary,
    surface = VendiePalette.SurfaceWhite,
    onSurface = VendiePalette.InkPrimary,
    surfaceVariant = Color(0xFFEAECF0),
    onSurfaceVariant = VendiePalette.InkMuted,
    outline = VendiePalette.OutlineSoft,
    error = VendiePalette.Danger,
    errorContainer = VendiePalette.DangerSoft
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
    outline = Color(0xFF2B3B42)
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
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = VendieTypography,
        shapes = VendieShapes,
        content = content
    )
}