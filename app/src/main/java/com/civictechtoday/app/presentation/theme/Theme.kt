package com.civictechtoday.app.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CivicBlue80,
    onPrimary = CivicBlue20,
    primaryContainer = CivicBlue30,
    onPrimaryContainer = CivicBlue90,
    secondary = CivicTeal80,
    onSecondary = CivicTeal20,
    secondaryContainer = CivicTeal30,
    onSecondaryContainer = CivicTeal90,
    tertiary = CivicGold80,
    onTertiary = CivicGold20,
    tertiaryContainer = CivicGold30,
    onTertiaryContainer = CivicGold90,
    error = Error80,
    onError = Error20,
    errorContainer = Error30,
    onErrorContainer = Error90,
    background = Color(0xFF0E1117),
    onBackground = Neutral90,
    surface = Color(0xFF141820),
    onSurface = Neutral90,
    surfaceVariant = Neutral30,
    onSurfaceVariant = Neutral80,
    outline = Neutral60,
    outlineVariant = Neutral30,
)

private val LightColorScheme = lightColorScheme(
    primary = CivicBlue40,
    onPrimary = Color.White,
    primaryContainer = CivicBlue90,
    onPrimaryContainer = CivicBlue10,
    secondary = CivicTeal40,
    onSecondary = Color.White,
    secondaryContainer = CivicTeal90,
    onSecondaryContainer = CivicTeal10,
    tertiary = CivicGold40,
    onTertiary = Color.White,
    tertiaryContainer = CivicGold90,
    onTertiaryContainer = CivicGold10,
    error = Error40,
    onError = Color.White,
    errorContainer = Error90,
    onErrorContainer = Error10,
    background = Color(0xFFFDFBFF),
    onBackground = Neutral10,
    surface = Color(0xFFFDFBFF),
    onSurface = Neutral10,
    surfaceVariant = Neutral95,
    onSurfaceVariant = Neutral30,
    outline = Neutral50,
    outlineVariant = Neutral80,
)

@Composable
fun CivicTechTodayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Opt-out by default to maintain brand
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = UswdsShapes,
        content = content
    )
}
