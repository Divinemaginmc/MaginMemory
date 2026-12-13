package me.mudkip.moememos.ui.theme

import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TimelessDarkColorScheme = darkColorScheme(
    primary = TimelessDarkPrimary,
    onPrimary = TimelessDarkOnPrimary,
    primaryContainer = TimelessDarkPrimaryContainer,
    onPrimaryContainer = TimelessDarkOnPrimaryContainer,
    secondary = TimelessDarkSecondary,
    onSecondary = TimelessDarkOnSecondary,
    secondaryContainer = TimelessDarkSecondaryContainer,
    onSecondaryContainer = TimelessDarkOnSecondaryContainer,
    tertiary = TimelessDarkTertiary,
    onTertiary = TimelessDarkOnTertiary,
    tertiaryContainer = TimelessDarkTertiaryContainer,
    onTertiaryContainer = TimelessDarkOnTertiaryContainer,
    error = TimelessDarkError,
    errorContainer = TimelessDarkErrorContainer,
    onError = TimelessDarkOnError,
    onErrorContainer = TimelessDarkOnErrorContainer,
    background = TimelessDarkBackground,
    onBackground = TimelessDarkText,
    surface = TimelessDarkSurface,
    onSurface = TimelessDarkText,
    surfaceVariant = TimelessDarkSurfaceVariant,
    onSurfaceVariant = TimelessDarkTextSecondary,
    outline = TimelessDarkOutline,
    inverseOnSurface = TimelessDarkInverseOnSurface,
    inverseSurface = TimelessDarkInverseSurface,
    inversePrimary = TimelessDarkInversePrimary,
    surfaceTint = TimelessDarkPrimary,
    surfaceDim = TimelessDarkSurfaceDim,
    surfaceBright = TimelessDarkSurfaceBright,
    surfaceContainerLowest = TimelessDarkBackground,
    surfaceContainerLow = TimelessDarkSurfaceContainerLow,
    surfaceContainer = TimelessDarkSurfaceContainer,
    surfaceContainerHigh = TimelessDarkSurfaceContainerHigh,
    surfaceContainerHighest = TimelessDarkSurfaceContainerHighest,
    outlineVariant = TimelessDarkOutlineVariant,
)

private val TimelessLightColorScheme = lightColorScheme(
    primary = TimelessLightPrimary,
    onPrimary = TimelessLightOnPrimary,
    primaryContainer = TimelessLightPrimaryContainer,
    onPrimaryContainer = TimelessLightOnPrimaryContainer,
    secondary = TimelessLightSecondary,
    onSecondary = TimelessLightOnSecondary,
    secondaryContainer = TimelessLightSecondaryContainer,
    onSecondaryContainer = TimelessLightOnSecondaryContainer,
    tertiary = TimelessLightTertiary,
    onTertiary = TimelessLightOnTertiary,
    tertiaryContainer = TimelessLightTertiaryContainer,
    onTertiaryContainer = TimelessLightOnTertiaryContainer,
    error = TimelessLightError,
    errorContainer = TimelessLightErrorContainer,
    onError = TimelessLightOnError,
    onErrorContainer = TimelessLightOnErrorContainer,
    background = TimelessLightBackground,
    onBackground = TimelessLightText,
    surface = TimelessLightSurface,
    onSurface = TimelessLightText,
    surfaceVariant = TimelessLightSurfaceVariant,
    onSurfaceVariant = TimelessLightTextSecondary,
    outline = TimelessLightOutline,
    inverseOnSurface = TimelessLightInverseOnSurface,
    inverseSurface = TimelessLightInverseSurface,
    inversePrimary = TimelessLightInversePrimary,
    surfaceTint = TimelessLightPrimary,
    surfaceDim = TimelessLightSurfaceDim,
    surfaceBright = TimelessLightSurfaceBright,
    surfaceContainerLowest = TimelessLightSurface,
    surfaceContainerLow = TimelessLightSurfaceContainerLow,
    surfaceContainer = TimelessLightSurfaceContainer,
    surfaceContainerHigh = TimelessLightSurfaceContainerHigh,
    surfaceContainerHighest = TimelessLightSurfaceContainerHighest,
    outlineVariant = TimelessLightOutlineVariant,
)

@Composable
fun MoeMemosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // TIMELESS uses its own brand palette by default. Dynamic color is opt-in.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Keep dynamic color available for callers, but the Timeless identity is the default.
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            if (darkTheme) {
                androidx.compose.material3.dynamicDarkColorScheme(context)
            } else {
                androidx.compose.material3.dynamicLightColorScheme(context)
            }
        }
        darkTheme -> TimelessDarkColorScheme
        else -> TimelessLightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as ComponentActivity
            activity.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            )
            val window = activity.window
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TimelessTypography,
        content = content
    )
}
