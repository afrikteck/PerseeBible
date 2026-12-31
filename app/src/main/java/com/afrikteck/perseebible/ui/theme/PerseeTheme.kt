package com.afrikteck.perseebible.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ForestDeep = Color(0xFF071A14)
val ForestNight = Color(0xFF0B241C)
val ForestSurface = Color(0xFF102F26)
val ForestEmerald = Color(0xFF1F6F54)
val LeafGreen = Color(0xFF3FA37C)
val Gold = Color(0xFFD6B36A)
val GoldLight = Color(0xFFF0D9A6)
// Blanc-gris doux, légèrement désaturé pour un rendu plus calme et agréable à lire
val SoftWhite = Color(0xFFD7DAD6)
val MutedSage = Color(0xFF9DB8AA)
val ForestOutline = Color(0xFF2A5A48)
val Danger = Color(0xFFE07A6A)

private val PerseeColors = darkColorScheme(
    primary = Gold,
    onPrimary = ForestDeep,
    primaryContainer = ForestEmerald,
    onPrimaryContainer = SoftWhite,
    secondary = LeafGreen,
    onSecondary = ForestDeep,
    secondaryContainer = ForestEmerald,
    onSecondaryContainer = SoftWhite,
    tertiary = GoldLight,
    onTertiary = ForestDeep,
    background = ForestDeep,
    onBackground = SoftWhite,
    surface = ForestSurface,
    onSurface = SoftWhite,
    surfaceVariant = ForestNight,
    onSurfaceVariant = MutedSage,
    outline = ForestOutline,
    outlineVariant = ForestOutline,
    error = Danger,
    onError = ForestDeep,
)

private val PerseeTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 18.sp,
        lineHeight = 28.sp,
    ),
    bodyMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 0.6.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.4.sp,
    ),
)

@Composable
fun PerseeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PerseeColors,
        typography = PerseeTypography,
        content = content,
    )
}
