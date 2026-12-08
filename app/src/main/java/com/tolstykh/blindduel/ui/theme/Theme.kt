package com.tolstykh.blindduel.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.tolstykh.blindduel.data.ColorTheme

private const val CONTAINER_TINT = 0.28f
private const val VARIANT_TINT = 0.10f
private const val OUTLINE_TINT = 0.45f

private fun materialScheme(theme: ColorTheme, palette: DuelPalette, dark: Boolean): ColorScheme {
    val base = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = palette.accent,
        secondary = palette.self,
        tertiary = palette.particle,
        background = palette.backgroundTop,
        surface = palette.surface,
        onBackground = palette.onBackground,
        onSurface = palette.onBackground,
    )
    // NEBULA is the original look, which left every other slot (containers, onPrimary...) at
    // Material's defaults. Newer schemes derive those too, or chips and sheets would stay violet.
    if (theme == ColorTheme.NEBULA) return base
    val container = lerp(palette.surface, palette.accent, CONTAINER_TINT)
    val variant = lerp(palette.surface, palette.onBackground, VARIANT_TINT)
    return base.copy(
        onPrimary = palette.onAccent,
        primaryContainer = container,
        onPrimaryContainer = palette.onBackground,
        secondaryContainer = container,
        onSecondaryContainer = palette.onBackground,
        surfaceVariant = variant,
        onSurfaceVariant = palette.onBackground,
        surfaceContainerLowest = palette.surface,
        surfaceContainerLow = palette.surface,
        surfaceContainer = palette.surface,
        surfaceContainerHigh = variant,
        surfaceContainerHighest = variant,
        surfaceTint = palette.accent,
        outline = lerp(palette.surface, palette.onBackground, OUTLINE_TINT),
        outlineVariant = variant,
    )
}

@Composable
fun BlindDuelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorTheme: ColorTheme = ColorTheme.NEBULA,
    content: @Composable () -> Unit,
) {
    val palette = colorTheme.palette(darkTheme)
    val colorScheme = remember(colorTheme, darkTheme) { materialScheme(colorTheme, palette, darkTheme) }
    CompositionLocalProvider(LocalDuelPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = {
                Box(Modifier.fillMaxSize().duelBackdrop(palette)) {
                    // MaterialTheme alone doesn't set LocalContentColor — without this Surface,
                    // every Text() using its default color falls back to a hardcoded black, which
                    // is unreadable against a dark scheme. Transparent so the backdrop shows.
                    Surface(color = Color.Transparent, contentColor = colorScheme.onBackground) {
                        content()
                    }
                }
            },
        )
    }
}
