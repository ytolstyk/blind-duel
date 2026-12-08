package com.tolstykh.blindduel.ui.avatar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

enum class AvatarMood { IDLE, NERVOUS, HAPPY, DIZZY }

/** Left and right, for mirrored features; shared so painters don't allocate one per frame. */
internal val SIDES = floatArrayOf(-1f, 1f)

/**
 * Everything a painter needs to draw one frame.
 *
 * @property look where the avatar's eyes/lean point, each axis in -1..1 ([Offset.Zero] = ahead)
 * @property compact set wherever the avatar is small or shares the screen with gameplay (duel,
 * replay): no detaching particles and no whole-body fades
 * @property hit 1 at the instant of being hit, decaying to 0
 * @property rim body outline color, taken from the theme so pale avatars stay legible
 */
class AvatarFrame(
    val timeMs: Long,
    val seed: Int,
    val look: Offset,
    val mood: AvatarMood,
    val compact: Boolean,
    val hit: Float,
    val rim: Color,
)

/** Per-avatar-instance draw objects, reused so painting allocates no Path or Stroke per frame.
 * Never share one between two avatars drawn at different sizes. */
class AvatarScratch {
    val path = Path()
    val clip = Path()
    private var strokeRadius = -1f
    private var cachedRim = Stroke()
    private var cachedLine = Stroke()
    private var cachedLimb = Stroke()

    fun rimStroke(r: Float): Stroke = refresh(r).let { cachedRim }
    fun lineStroke(r: Float): Stroke = refresh(r).let { cachedLine }
    fun limbStroke(r: Float): Stroke = refresh(r).let { cachedLimb }

    private fun refresh(r: Float) {
        if (r == strokeRadius) return
        strokeRadius = r
        cachedRim = Stroke(width = r * 0.035f)
        cachedLine = Stroke(width = r * 0.06f, cap = StrokeCap.Round)
        cachedLimb = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
    }
}

// All painters work in a unit space centered on Offset.Zero whose bounds radius is `r`: every
// shape, including every moving part, must stay within 1.0 of the center.
internal fun at(x: Float, y: Float, r: Float): Offset = Offset(x * r, y * r)

internal fun DrawScope.disc(color: Color, x: Float, y: Float, radius: Float, r: Float) {
    drawCircle(color, radius = radius * r, center = at(x, y, r))
}

internal fun DrawScope.rimmedDisc(color: Color, x: Float, y: Float, radius: Float, r: Float, frame: AvatarFrame, scratch: AvatarScratch) {
    disc(color, x, y, radius, r)
    drawCircle(frame.rim, radius = radius * r, center = at(x, y, r), style = scratch.rimStroke(r))
}

internal fun DrawScope.oval(color: Color, x: Float, y: Float, halfWidth: Float, halfHeight: Float, r: Float) {
    drawOval(color, topLeft = at(x - halfWidth, y - halfHeight, r), size = Size(halfWidth * 2f * r, halfHeight * 2f * r))
}

internal fun DrawScope.rimmedOval(
    color: Color,
    x: Float,
    y: Float,
    halfWidth: Float,
    halfHeight: Float,
    r: Float,
    frame: AvatarFrame,
    scratch: AvatarScratch,
) {
    oval(color, x, y, halfWidth, halfHeight, r)
    drawOval(
        frame.rim,
        topLeft = at(x - halfWidth, y - halfHeight, r),
        size = Size(halfWidth * 2f * r, halfHeight * 2f * r),
        style = scratch.rimStroke(r),
    )
}

internal fun DrawScope.rimmedPath(path: Path, color: Color, r: Float, frame: AvatarFrame, scratch: AvatarScratch) {
    drawPath(path, color)
    drawPath(path, frame.rim, style = scratch.rimStroke(r))
}

internal fun DrawScope.line(color: Color, x1: Float, y1: Float, x2: Float, y2: Float, width: Float, r: Float) {
    drawLine(color, at(x1, y1, r), at(x2, y2, r), strokeWidth = width * r, cap = StrokeCap.Round)
}

internal fun Path.triangle(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, r: Float) {
    reset()
    moveTo(x1 * r, y1 * r)
    lineTo(x2 * r, y2 * r)
    lineTo(x3 * r, y3 * r)
    close()
}

internal val AvatarInk = Color(0xFF1B1830)

/** Colors for one pair of eyes. A null [white] means a solid dark eye with no sclera. */
internal class EyeStyle(val white: Color? = Color.White, val iris: Color = AvatarInk)

/** One eye, honoring mood and reactions: crosses when dizzy, arcs when happy, a flat squint while
 * freshly hit or mid-blink, otherwise an open eye whose pupil follows [AvatarFrame.look]. */
internal fun DrawScope.eye(x: Float, y: Float, radius: Float, r: Float, frame: AvatarFrame, openness: Float, style: EyeStyle = EyeStyle()) {
    val strokeWidth = radius * 0.36f
    when {
        frame.mood == AvatarMood.DIZZY -> {
            style.white?.let { disc(it, x, y, radius, r) }
            val d = radius * 0.6f
            line(AvatarInk, x - d, y - d, x + d, y + d, strokeWidth, r)
            line(AvatarInk, x - d, y + d, x + d, y - d, strokeWidth, r)
        }
        frame.mood == AvatarMood.HAPPY -> {
            style.white?.let { disc(it, x, y, radius, r) }
            line(AvatarInk, x - radius * 0.7f, y + radius * 0.25f, x, y - radius * 0.4f, strokeWidth, r)
            line(AvatarInk, x, y - radius * 0.4f, x + radius * 0.7f, y + radius * 0.25f, strokeWidth, r)
        }
        frame.hit > SQUINT_HIT_THRESHOLD || openness < CLOSED_EYE_THRESHOLD -> {
            line(AvatarInk, x - radius * 0.85f, y, x + radius * 0.85f, y, strokeWidth, r)
        }
        else -> {
            val white = style.white
            if (white == null) {
                oval(style.iris, x + frame.look.x * radius * 0.3f, y + frame.look.y * radius * 0.3f, radius * 0.75f, radius * openness, r)
                disc(Color.White, x - radius * 0.2f + frame.look.x * radius * 0.3f, y - radius * 0.35f, radius * 0.22f, r)
            } else {
                oval(white, x, y, radius, radius * openness, r)
                val px = x + frame.look.x * radius * 0.42f
                val py = y + frame.look.y * radius * 0.42f * openness
                oval(style.iris, px, py, radius * 0.55f, radius * 0.55f * openness, r)
                oval(AvatarInk, px, py, radius * 0.3f, radius * 0.3f * openness, r)
                disc(Color.White, px - radius * 0.15f, py - radius * 0.18f * openness, radius * 0.13f, r)
            }
        }
    }
}

internal fun DrawScope.eyePair(spacing: Float, y: Float, radius: Float, r: Float, frame: AvatarFrame, openness: Float, style: EyeStyle = EyeStyle()) {
    eye(-spacing, y, radius, r, frame, openness, style)
    eye(spacing, y, radius, r, frame, openness, style)
}

/** A small mouth: smile when happy, a round "o" when hit or dizzy, a flat wobble when nervous. */
internal fun DrawScope.mouth(y: Float, halfWidth: Float, r: Float, frame: AvatarFrame) {
    val width = halfWidth * 0.38f
    when {
        frame.hit > SQUINT_HIT_THRESHOLD || frame.mood == AvatarMood.DIZZY -> disc(AvatarInk, 0f, y, halfWidth * 0.65f, r)
        frame.mood == AvatarMood.NERVOUS -> {
            line(AvatarInk, -halfWidth, y, -halfWidth * 0.33f, y - width, width, r)
            line(AvatarInk, -halfWidth * 0.33f, y - width, halfWidth * 0.33f, y, width, r)
            line(AvatarInk, halfWidth * 0.33f, y, halfWidth, y - width, width, r)
        }
        else -> {
            val depth = if (frame.mood == AvatarMood.HAPPY) halfWidth * 0.9f else halfWidth * 0.4f
            line(AvatarInk, -halfWidth, y, -halfWidth * 0.4f, y + depth, width, r)
            line(AvatarInk, -halfWidth * 0.4f, y + depth, halfWidth * 0.4f, y + depth, width, r)
            line(AvatarInk, halfWidth * 0.4f, y + depth, halfWidth, y, width, r)
        }
    }
}

private const val SQUINT_HIT_THRESHOLD = 0.35f
private const val CLOSED_EYE_THRESHOLD = 0.2f
