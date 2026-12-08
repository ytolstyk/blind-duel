package com.tolstykh.blindduel.ui.avatar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.sin

// Floating, glowing avatars. Coordinates are fractions of the bounds radius (see at()).

private val GhostBody = Color(0xFFEEF0FF)
private val GhostBlush = Color(0x66B9A6FF)

internal fun DrawScope.drawGhost(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val bob = AvatarMotion.wave(t, 2_800L) * 0.055f
    val flicker = AvatarMotion.eventProgress(t, 8_000L, 900L, frame.seed + 41)
    // A stutter in and out of visibility — never below GHOST_MIN_ALPHA, and not where compact.
    val alpha = if (frame.compact || flicker == null) {
        1f
    } else {
        1f - (1f - GHOST_MIN_ALPHA) * AvatarMotion.swell(flicker) * (0.5f + 0.5f * sin(flicker * 14f * PI.toFloat()))
    }
    val boo = AvatarMotion.hold(AvatarMotion.eventProgress(t, 6_200L, 800L, frame.seed + 2), 0.25f)
    val body = GhostBody.copy(alpha = alpha)

    translate(top = bob * r) {
        for (side in SIDES) {
            val wave = AvatarMotion.wave(t, 1_400L, if (side > 0) 0.4f else 0f) * 0.07f
            rimmedOval(body, side * 0.6f, 0.12f - wave - 0.18f * boo, 0.17f, 0.11f, r, frame, scratch)
        }
        scratch.path.reset()
        scratch.path.moveTo(-0.57f * r, 0.55f * r)
        scratch.path.lineTo(-0.57f * r, -0.15f * r)
        scratch.path.cubicTo(-0.57f * r, -0.92f * r, 0.57f * r, -0.92f * r, 0.57f * r, -0.15f * r)
        scratch.path.lineTo(0.57f * r, 0.55f * r)
        val scallop = 1.14f / GHOST_SCALLOPS
        for (i in 0 until GHOST_SCALLOPS) {
            val start = 0.57f - i * scallop
            val dip = 0.7f + AvatarMotion.wave(t, 900L, i * 0.27f) * 0.08f
            scratch.path.quadraticTo((start - scallop * 0.5f) * r, dip * r, (start - scallop) * r, 0.52f * r)
        }
        scratch.path.close()
        rimmedPath(scratch.path, body, r, frame, scratch)

        // Eyes wander on their own whenever there's nothing to look at.
        val wander = if (frame.look == Offset.Zero) AvatarMotion.wave(t, 5_300L) * 0.045f else 0f
        translate(left = wander * r) {
            eyePair(0.2f, -0.18f, 0.135f, r, frame, AvatarMotion.eyeOpenness(t, frame.seed), EyeStyle(white = null))
        }
        for (side in SIDES) oval(GhostBlush, side * 0.37f, 0.04f, 0.09f, 0.05f, r)
        if (boo > 0f && frame.mood == AvatarMood.IDLE) {
            oval(AvatarInk, 0f, 0.15f, 0.07f + 0.06f * boo, 0.05f + 0.13f * boo, r)
        } else {
            mouth(0.1f, 0.09f, r, frame)
        }
    }
}

private val JellyBell = Color(0xE6A78BFA)
private val JellyBellInner = Color(0x66E9DDFF)
private val JellyTentacle = Color(0xFF8FB4FF)
private val JellyGlow = Color(0xFF9FFBFF)

internal fun DrawScope.drawJellyfish(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val pulse = AvatarMotion.wave(t, 1_700L)
    val glow = AvatarMotion.swell(AvatarMotion.eventProgress(t, 6_000L, 1_300L, frame.seed + 23))
    val halfWidth = 0.6f * (1f + 0.08f * pulse)
    val top = -0.68f * (1f - 0.07f * pulse)
    val rimY = 0.08f

    translate(top = -pulse * 0.035f * r) {
        if (glow > 0f) disc(JellyGlow.copy(alpha = 0.22f * glow), 0f, -0.15f, 0.78f, r)

        for (i in 0 until TENTACLE_COUNT) {
            val rootX = (i - (TENTACLE_COUNT - 1) / 2f) * 0.19f
            var previousX = rootX
            var previousY = rimY
            for (segment in 1..TENTACLE_SEGMENTS) {
                val depth = segment.toFloat() / TENTACLE_SEGMENTS
                val x = rootX + AvatarMotion.wave(t, 1_500L, i * 0.19f - depth * 0.7f) * 0.1f * depth
                val y = rimY + depth * (if (i % 2 == 0) 0.72f else 0.62f)
                line(JellyTentacle, previousX, previousY, x, y, 0.075f * (1.2f - depth), r)
                previousX = x
                previousY = y
            }
            if (glow > 0f) disc(JellyGlow.copy(alpha = glow), previousX, previousY, 0.035f, r)
        }

        scratch.path.reset()
        scratch.path.moveTo(-halfWidth * r, rimY * r)
        scratch.path.cubicTo(-halfWidth * r, (top - 0.2f) * r, halfWidth * r, (top - 0.2f) * r, halfWidth * r, rimY * r)
        val scallop = halfWidth * 2f / BELL_SCALLOPS
        for (i in 0 until BELL_SCALLOPS) {
            val start = halfWidth - i * scallop
            scratch.path.quadraticTo((start - scallop / 2f) * r, (rimY + 0.14f) * r, (start - scallop) * r, rimY * r)
        }
        scratch.path.close()
        rimmedPath(scratch.path, JellyBell, r, frame, scratch)
        oval(JellyBellInner, 0f, top * 0.55f, halfWidth * 0.62f, 0.17f, r)
        for (i in -1..1) {
            disc(JellyGlow.copy(alpha = 0.35f + 0.65f * glow), i * 0.2f, top * 0.7f + kotlin.math.abs(i) * 0.06f, 0.045f, r)
        }
        eyePair(0.21f, -0.18f, 0.115f, r, frame, AvatarMotion.eyeOpenness(t, frame.seed), EyeStyle(white = null))
        mouth(-0.02f, 0.08f, r, frame)
    }
}

// Deliberately a cool blue flame: warm ones would be mistaken for incoming shots and sparks.
private val WispOuter = Color(0xFF4C6FE8)
private val WispMiddle = Color(0xFF55C4F2)
private val WispCore = Color(0xFFE4FBFF)

internal fun DrawScope.drawWisp(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val flare = AvatarMotion.swell(AvatarMotion.eventProgress(t, 5_400L, 800L, frame.seed + 31))
    val flicker = AvatarMotion.wave(t, 230L) * 0.035f + AvatarMotion.wave(t, 370L) * 0.03f
    val lean = AvatarMotion.wave(t, 1_900L) * 0.1f + frame.look.x * 0.08f

    if (!frame.compact && flare > 0f) disc(WispMiddle.copy(alpha = 0.22f * flare), 0f, 0.05f, 0.92f, r)

    for (side in SIDES) {
        val lick = AvatarMotion.wave(t, 610L, if (side > 0) 0.5f else 0f)
        scratch.path.triangle(side * 0.28f, 0.3f, side * (0.66f + 0.06f * lick), -0.28f - 0.16f * flare - 0.07f * lick, side * 0.55f, 0.3f, r)
        drawPath(scratch.path, WispOuter)
    }
    flameShape(scratch, r, halfWidth = 0.6f, tipX = lean, tipY = -0.78f - flicker - 0.13f * flare, baseY = 0.28f)
    rimmedPath(scratch.path, WispOuter, r, frame, scratch)
    flameShape(scratch, r, halfWidth = 0.46f, tipX = -lean * 0.6f, tipY = -0.5f + flicker - 0.14f * flare, baseY = 0.3f)
    drawPath(scratch.path, WispMiddle)
    flameShape(scratch, r, halfWidth = 0.31f, tipX = lean * 0.4f, tipY = -0.2f - flicker, baseY = 0.31f)
    drawPath(scratch.path, WispCore.copy(alpha = 0.85f + 0.15f * flare))

    for (i in 0 until EMBER_COUNT) {
        val phase = AvatarMotion.cycle(t + i * 430L, 1_700L)
        val x = AvatarMotion.wave(t, 1_100L, i * 0.31f) * 0.34f
        // Embers drift up and away in showcase sizes; where compact they stay inside the flame.
        val y = if (frame.compact) 0.35f - phase * 0.7f else 0.1f - phase * 0.95f
        disc(WispCore.copy(alpha = 1f - phase), x, y, 0.03f, r)
    }
    eyePair(0.15f, 0.17f, 0.095f, r, frame, AvatarMotion.eyeOpenness(t, frame.seed), EyeStyle(white = null))
    mouth(0.34f, 0.07f, r, frame)
}

private fun flameShape(scratch: AvatarScratch, r: Float, halfWidth: Float, tipX: Float, tipY: Float, baseY: Float) {
    val bulge = baseY + halfWidth * 0.78f
    scratch.path.reset()
    scratch.path.moveTo(tipX * r, tipY * r)
    scratch.path.cubicTo((tipX + 0.08f) * r, (tipY + 0.34f) * r, halfWidth * r, (baseY - 0.34f) * r, halfWidth * r, baseY * r)
    scratch.path.cubicTo(halfWidth * r, bulge * r, -halfWidth * r, bulge * r, -halfWidth * r, baseY * r)
    scratch.path.cubicTo(-halfWidth * r, (baseY - 0.34f) * r, (tipX - 0.08f) * r, (tipY + 0.34f) * r, tipX * r, tipY * r)
    scratch.path.close()
}

private const val GHOST_MIN_ALPHA = 0.55f
private const val GHOST_SCALLOPS = 4
private const val TENTACLE_COUNT = 5
private const val TENTACLE_SEGMENTS = 6
private const val BELL_SCALLOPS = 5
private const val EMBER_COUNT = 4
