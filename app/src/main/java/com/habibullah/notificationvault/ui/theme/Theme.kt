package com.habibullah.notificationvault.ui.theme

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

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FF),
    onPrimaryContainer = Color(0xFF001945),
    secondary = Color(0xFF52606D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6EEF7),
    onSecondaryContainer = Color(0xFF101D28),
    tertiary = Color(0xFF126B4E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFA9F2CF),
    onTertiaryContainer = Color(0xFF002116),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF191C20),
    surface = Color(0xFFF8FAFC),
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFE1E8EF),
    onSurfaceVariant = Color(0xFF424A52),
    outline = Color(0xFF727A83),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFAFC6FF),
    onPrimary = Color(0xFF002E6B),
    primaryContainer = Color(0xFF0B4398),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFFB9C8D6),
    onSecondary = Color(0xFF24313C),
    secondaryContainer = Color(0xFF3A4854),
    onSecondaryContainer = Color(0xFFD5E4F1),
    tertiary = Color(0xFF8DD6B6),
    onTertiary = Color(0xFF003826),
    tertiaryContainer = Color(0xFF005139),
    onTertiaryContainer = Color(0xFFA9F2CF),
    background = Color(0xFF0B1220),
    onBackground = Color(0xFFE2E8F0),
    surface = Color(0xFF0B1220),
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = Color(0xFF28323F),
    onSurfaceVariant = Color(0xFFC1CAD4),
    outline = Color(0xFF8B95A1),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun NotificationVaultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
