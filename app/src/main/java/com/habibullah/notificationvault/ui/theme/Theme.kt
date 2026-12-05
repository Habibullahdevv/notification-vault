package com.habibullah.notificationvault.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.habibullah.notificationvault.R

/** Aura Luxury palette. */
val Navy = Color(0xFF1A1A2E)
val Beige = Color(0xFFF5F1ED)
val Gold = Color(0xFFD4AF37)
val Ivory = Color(0xFFFFFFFF)

@OptIn(ExperimentalTextApi::class)
private fun playfair(weight: FontWeight, italic: Boolean = false) = Font(
    resId = if (italic) R.font.playfair_display_italic else R.font.playfair_display,
    weight = weight,
    style = if (italic) FontStyle.Italic else FontStyle.Normal,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

@OptIn(ExperimentalTextApi::class)
private fun jakarta(weight: FontWeight) = Font(
    resId = R.font.plus_jakarta_sans,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

val PlayfairDisplay = FontFamily(
    playfair(FontWeight.Normal),
    playfair(FontWeight.Normal, italic = true),
    playfair(FontWeight.Medium),
    playfair(FontWeight.Medium, italic = true),
    playfair(FontWeight.SemiBold),
    playfair(FontWeight.Bold),
    playfair(FontWeight.Bold, italic = true)
)

val PlusJakartaSans = FontFamily(
    jakarta(FontWeight.Light),
    jakarta(FontWeight.Normal),
    jakarta(FontWeight.Medium),
    jakarta(FontWeight.SemiBold),
    jakarta(FontWeight.Bold)
)

private val VaultTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 44.sp,
        lineHeight = 48.sp
    ),
    displayMedium = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 40.sp
    ),
    displaySmall = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 34.sp,
        fontStyle = FontStyle.Italic
    ),
    headlineLarge = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 21.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlayfairDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.02.em
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.05.em
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.18.em
    )
)

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Ivory,
    primaryContainer = Color(0xFFEDE6DC),
    onPrimaryContainer = Navy,
    secondary = Gold,
    onSecondary = Navy,
    secondaryContainer = Color(0xFFF3E7C3),
    onSecondaryContainer = Color(0xFF4A3B0A),
    tertiary = Color(0xFF7A6A2F),
    onTertiary = Ivory,
    tertiaryContainer = Color(0xFFF3E7C3),
    onTertiaryContainer = Color(0xFF4A3B0A),
    background = Beige,
    onBackground = Navy,
    surface = Ivory,
    onSurface = Navy,
    surfaceVariant = Color(0xFFEDE7DF),
    onSurfaceVariant = Color(0xFF6B6B7B),
    outline = Color(0xFFC9C2B8),
    outlineVariant = Color(0xFFE3DCD3),
    error = Color(0xFFB3261E),
    onError = Ivory
)

private val DarkColors = darkColorScheme(
    primary = Beige,
    onPrimary = Navy,
    primaryContainer = Color(0xFF2A2A45),
    onPrimaryContainer = Beige,
    secondary = Gold,
    onSecondary = Navy,
    secondaryContainer = Color(0xFF4A3F1C),
    onSecondaryContainer = Color(0xFFF3E7C3),
    tertiary = Gold,
    onTertiary = Navy,
    tertiaryContainer = Color(0xFF4A3F1C),
    onTertiaryContainer = Color(0xFFF3E7C3),
    background = Color(0xFF12121F),
    onBackground = Beige,
    surface = Color(0xFF1B1B2F),
    onSurface = Beige,
    surfaceVariant = Color(0xFF262640),
    onSurfaceVariant = Color(0xFFB9B4AC),
    outline = Color(0xFF8A857C),
    outlineVariant = Color(0xFF3A3A52),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun NotificationVaultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = VaultTypography,
        content = content
    )
}
