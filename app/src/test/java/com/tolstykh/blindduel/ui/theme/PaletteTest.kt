package com.tolstykh.blindduel.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import com.tolstykh.blindduel.data.ColorTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Keeps every color scheme playable. NEBULA is the original look and the baseline: it predates
 * these rules (its "self" ember is very close to incoming-danger red), so it isn't held to them.
 */
class PaletteTest {

    private val newSchemes = ColorTheme.entries - ColorTheme.NEBULA
    private val gameplayColors = mapOf(
        "danger" to DuelIncomingDanger,
        "laser" to DuelLaserBeam,
        "crate" to DuelCrateAccent,
        "reload" to DuelReloadPerfectZone,
    )

    /** WCAG relative contrast ratio. */
    private fun contrast(a: Color, b: Color): Float {
        val high = maxOf(a.luminance(), b.luminance())
        val low = minOf(a.luminance(), b.luminance())
        return (high + 0.05f) / (low + 0.05f)
    }

    /** CIE76 color difference. */
    private fun deltaE(a: Color, b: Color): Float {
        val x = a.convert(ColorSpaces.CieLab)
        val y = b.convert(ColorSpaces.CieLab)
        val l = x.red - y.red
        val aa = x.green - y.green
        val bb = x.blue - y.blue
        return sqrt(l * l + aa * aa + bb * bb)
    }

    private fun forEachNewPalette(check: (name: String, dark: Boolean, palette: DuelPalette, stop: Color) -> Unit) {
        for (theme in newSchemes) {
            for (dark in listOf(true, false)) {
                val palette = theme.palette(dark)
                for (stop in listOf(palette.backgroundTop, palette.backgroundBottom)) {
                    check("$theme ${if (dark) "dark" else "light"}", dark, palette, stop)
                }
            }
        }
    }

    @Test
    fun `NEBULA keeps the original flat backdrop and accents`() {
        for (dark in listOf(true, false)) {
            val palette = ColorTheme.NEBULA.palette(dark)
            assertEquals(palette.backgroundTop, palette.backgroundBottom)
            assertEquals(DuelAccentViolet, palette.accent)
            assertEquals(DuelAccentEmber, palette.self)
            assertEquals(DuelParticle, palette.particle)
        }
    }

    @Test
    fun `text, aim and self colors are legible on both backdrop stops`() = forEachNewPalette { name, _, palette, stop ->
        assertTrue("$name text ${contrast(palette.onBackground, stop)}", contrast(palette.onBackground, stop) >= 4.5f)
        assertTrue("$name accent ${contrast(palette.accent, stop)}", contrast(palette.accent, stop) >= 3f)
        assertTrue("$name self ${contrast(palette.self, stop)}", contrast(palette.self, stop) >= 3f)
        assertTrue("$name button text", contrast(palette.onAccent, palette.accent) >= 3f)
    }

    @Test
    fun `gameplay signals are never harder to see than on the original backdrop`() =
        forEachNewPalette { name, dark, _, stop ->
            val baseline = ColorTheme.NEBULA.palette(dark).backgroundTop
            for ((label, color) in gameplayColors) {
                val required = min(3f, 0.9f * contrast(color, baseline))
                assertTrue("$name $label ${contrast(color, stop)} < $required", contrast(color, stop) >= required)
            }
        }

    @Test
    fun `scheme colors can't be mistaken for danger, laser or crate`() = forEachNewPalette { name, _, palette, _ ->
        val own = mapOf("accent" to palette.accent, "self" to palette.self, "particle" to palette.particle)
        for ((ownName, color) in own) {
            for (label in listOf("danger", "laser", "crate")) {
                val difference = deltaE(color, gameplayColors.getValue(label))
                assertTrue("$name $ownName vs $label: $difference", difference >= 25f)
            }
        }
    }
}
