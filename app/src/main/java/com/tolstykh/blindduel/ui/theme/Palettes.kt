package com.tolstykh.blindduel.ui.theme

import androidx.compose.foundation.background
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.tolstykh.blindduel.data.ColorTheme

/**
 * Every scheme-dependent color. Gameplay-semantic colors (incoming danger, laser, crate, reload
 * perfect zone) are deliberately NOT here: they mean the same thing in every scheme, and
 * PaletteTest checks each scheme stays legible against them.
 *
 * @property accent aim indicators, primary buttons, and the "Match" projectile trail
 * @property self the local player's own health, ammo and replay token
 */
data class DuelPalette(
    val accent: Color,
    val onAccent: Color,
    val self: Color,
    val particle: Color,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val surface: Color,
    val onBackground: Color,
    val trailTail: Color,
)

// NEBULA is the original look: a flat backdrop (top == bottom) and the pre-scheme accent colors.
// onAccent mirrors Material 3's own default onPrimary, which NEBULA leaves untouched (see Theme.kt).
private val NebulaDark = DuelPalette(
    accent = DuelAccentViolet, onAccent = Color(0xFF381E72), self = DuelAccentEmber, particle = DuelParticle,
    backgroundTop = DuelBackgroundDark, backgroundBottom = DuelBackgroundDark, surface = DuelSurfaceDark,
    onBackground = DuelOnBackgroundDark, trailTail = DuelAccentVioletDim,
)
private val NebulaLight = DuelPalette(
    accent = DuelAccentViolet, onAccent = Color.White, self = DuelAccentEmber, particle = DuelParticle,
    backgroundTop = DuelBackgroundLight, backgroundBottom = DuelBackgroundLight, surface = DuelSurfaceLight,
    onBackground = DuelOnBackgroundLight, trailTail = DuelAccentVioletDim,
)

private val SunsetDark = DuelPalette(
    accent = Color(0xFFD58CFF), onAccent = Color(0xFF2A0A3D), self = Color(0xFFFFB59A), particle = Color(0xFFFFA8D0),
    backgroundTop = Color(0xFF1B0F33), backgroundBottom = Color(0xFF3B1830), surface = Color(0xFF331A3F),
    onBackground = Color(0xFFFFEFF2), trailTail = Color(0xFF5A2E6B),
)
private val SunsetLight = DuelPalette(
    accent = Color(0xFF8A2BC2), onAccent = Color.White, self = Color(0xFFA85210), particle = Color(0xFFB0489A),
    backgroundTop = Color(0xFFFFF6EF), backgroundBottom = Color(0xFFFBEAF3), surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF331427), trailTail = Color(0xFFD9B3EE),
)

private val AbyssDark = DuelPalette(
    accent = Color(0xFF35D0E6), onAccent = Color(0xFF00282F), self = Color(0xFF7CF2B8), particle = Color(0xFF6FC9FF),
    backgroundTop = Color(0xFF06303F), backgroundBottom = Color(0xFF020C14), surface = Color(0xFF0A2A38),
    onBackground = Color(0xFFE2F7FB), trailTail = Color(0xFF0E4A57),
)
private val AbyssLight = DuelPalette(
    accent = Color(0xFF00708A), onAccent = Color.White, self = Color(0xFF0A7350), particle = Color(0xFF1C7FB0),
    backgroundTop = Color(0xFFF0FAFC), backgroundBottom = Color(0xFFE1F2F8), surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF08262F), trailTail = Color(0xFFA6DCE8),
)

private val GroveDark = DuelPalette(
    accent = Color(0xFF8FD66B), onAccent = Color(0xFF12300A), self = Color(0xFFF2E6C4), particle = Color(0xFFB8E986),
    backgroundTop = Color(0xFF12281A), backgroundBottom = Color(0xFF060F0A), surface = Color(0xFF172E1F),
    onBackground = Color(0xFFEDF7E8), trailTail = Color(0xFF2C4A20),
)
private val GroveLight = DuelPalette(
    accent = Color(0xFF356E18), onAccent = Color.White, self = Color(0xFF6E5030), particle = Color(0xFF4E8F3A),
    backgroundTop = Color(0xFFF5F9EE), backgroundBottom = Color(0xFFE9F2DF), surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF18290F), trailTail = Color(0xFFBEDCAE),
)

private val SynthwaveDark = DuelPalette(
    accent = Color(0xFF00E5FF), onAccent = Color(0xFF00262B), self = Color(0xFFB6FF3C), particle = Color(0xFFC56BFF),
    backgroundTop = Color(0xFF0D0628), backgroundBottom = Color(0xFF32093F), surface = Color(0xFF241048),
    onBackground = Color(0xFFF6E9FF), trailTail = Color(0xFF5B1E8C),
)
private val SynthwaveLight = DuelPalette(
    accent = Color(0xFF6A1FD0), onAccent = Color.White, self = Color(0xFF00707A), particle = Color(0xFF9A2BC0),
    backgroundTop = Color(0xFFF9F1FF), backgroundBottom = Color(0xFFEDF1FF), surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1E0B3A), trailTail = Color(0xFFCDB2F2),
)

private val InkDark = DuelPalette(
    accent = Color(0xFFE8E8E8), onAccent = Color(0xFF141414), self = Color(0xFF9FD8FF), particle = Color(0xFFBDBDBD),
    backgroundTop = Color(0xFF222222), backgroundBottom = Color(0xFF0E0E0E), surface = Color(0xFF262626),
    onBackground = Color(0xFFF2F2F2), trailTail = Color(0xFF555555),
)
private val InkLight = DuelPalette(
    accent = Color(0xFF222222), onAccent = Color.White, self = Color(0xFF1F5C8A), particle = Color(0xFF777777),
    backgroundTop = Color(0xFFFCFCF8), backgroundBottom = Color(0xFFF0F0EA), surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF141414), trailTail = Color(0xFFC4C4C4),
)

fun ColorTheme.palette(dark: Boolean): DuelPalette = when (this) {
    ColorTheme.NEBULA -> if (dark) NebulaDark else NebulaLight
    ColorTheme.SUNSET -> if (dark) SunsetDark else SunsetLight
    ColorTheme.ABYSS -> if (dark) AbyssDark else AbyssLight
    ColorTheme.GROVE -> if (dark) GroveDark else GroveLight
    ColorTheme.SYNTHWAVE -> if (dark) SynthwaveDark else SynthwaveLight
    ColorTheme.INK -> if (dark) InkDark else InkLight
}

/** The active palette, provided by [BlindDuelTheme]. Static: it only changes when the player
 * switches scheme, at which point recomposing everything is exactly what's wanted. */
val LocalDuelPalette = staticCompositionLocalOf { NebulaDark }

/** The scheme's full-screen backdrop: a vertical gradient (flat when both stops match). */
fun Modifier.duelBackdrop(palette: DuelPalette): Modifier =
    background(Brush.verticalGradient(listOf(palette.backgroundTop, palette.backgroundBottom)))
