package com.venrapido.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LocalIsDarkTheme = staticCompositionLocalOf { true }
val LocalToggleTheme = staticCompositionLocalOf<() -> Unit> { {} }

private val DarkColorScheme = darkColorScheme(
    primary = GreenBright,
    onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF14532D),
    onPrimaryContainer = GreenSoft,
    secondary = TealBright,
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFA3E635),
    onTertiary = Color(0xFF1A2E05),
    background = Night,
    onBackground = InkDark,
    surface = NightSoft,
    onSurface = InkDark,
    surfaceVariant = NightPanel,
    onSurfaceVariant = MutedDark,
    outline = NightBorder,
    error = DangerDark,
    onError = Color(0xFF2A0A10),
)

private val LightColorScheme = lightColorScheme(
    primary = Green,
    onPrimary = White,
    primaryContainer = GreenSoft,
    onPrimaryContainer = Color(0xFF052E16),
    secondary = Teal,
    onSecondary = White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = Lime,
    onTertiary = White,
    background = Paper,
    onBackground = InkLight,
    surface = White,
    onSurface = InkLight,
    surfaceVariant = PaperHigh,
    onSurfaceVariant = MutedLight,
    outline = PaperBorder,
    error = DangerColor,
    onError = White,
)

@Composable
fun VenRapidoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    onToggleTheme: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalToggleTheme provides onToggleTheme,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
