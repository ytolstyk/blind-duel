package com.tolstykh.blindduel.ui.avatar

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Furry, feathered and finned avatars. Coordinates are fractions of the bounds radius (see at()).

private val CatFur = Color(0xFFA6A0CC)
private val CatEarInner = Color(0xFFE7B6DA)
private val CatIris = Color(0xFFB5EC63)

internal fun DrawScope.drawCat(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val shiver = AvatarMotion.shiver(t, periodMs = 6_500L, durationMs = 900L, seed = frame.seed)
    val bristle = abs01(shiver)
    val breath = AvatarMotion.wave(t, 2_600L) * 0.015f

    // Tail, swaying behind the head.
    val sway = AvatarMotion.wave(t, 2_100L) * 0.12f
    scratch.path.reset()
    scratch.path.moveTo(0.3f * r, 0.55f * r)
    scratch.path.quadraticTo(0.85f * r, 0.62f * r, (0.78f + sway * 0.4f) * r, (0.18f - sway * 0.5f) * r)
    drawPath(scratch.path, CatFur, style = scratch.limbStroke(r))

    translate(left = shiver * 0.05f * r) {
        val twitch = AvatarMotion.eventProgress(t, 4_300L, 450L, frame.seed + 11)
        val twitchDegrees = AvatarMotion.swell(twitch) * sin((twitch ?: 0f) * 6f * PI.toFloat()) * 16f
        for (side in SIDES) {
            rotate(degrees = if (side > 0) twitchDegrees else 0f, pivot = at(side * 0.34f, -0.36f, r)) {
                scratch.path.triangle(side * 0.57f, -0.12f, side * 0.47f, -0.79f, side * 0.1f, -0.46f, r)
                rimmedPath(scratch.path, CatFur, r, frame, scratch)
                scratch.path.triangle(side * 0.47f, -0.34f, side * 0.45f, -0.66f, side * 0.24f, -0.47f, r)
                drawPath(scratch.path, CatEarInner)
            }
        }
        if (bristle > 0f) {
            for (i in 0 until BRISTLE_COUNT) {
                val angle = (i.toFloat() / BRISTLE_COUNT) * 2f * PI.toFloat()
                val length = 0.62f + 0.13f * bristle
                line(CatFur, cos(angle) * 0.58f, 0.05f + sin(angle) * 0.56f, cos(angle) * length, 0.05f + sin(angle) * length, 0.04f, r)
            }
        }
        rimmedOval(CatFur, 0f, 0.05f, 0.62f, 0.57f + breath, r, frame, scratch)

        eyePair(0.25f, -0.05f, 0.155f, r, frame, AvatarMotion.eyeOpenness(t, frame.seed), EyeStyle(iris = CatIris))
        scratch.path.triangle(-0.07f, 0.17f, 0.07f, 0.17f, 0f, 0.25f, r)
        drawPath(scratch.path, CatEarInner)
        mouth(0.32f, 0.1f, r, frame)
        val whiskerLift = AvatarMotion.wave(t, 1_700L) * 0.02f
        for (side in SIDES) {
            line(frame.rim, side * 0.3f, 0.2f, side * 0.84f, 0.11f - whiskerLift, 0.022f, r)
            line(frame.rim, side * 0.3f, 0.28f, side * 0.83f, 0.33f + whiskerLift, 0.022f, r)
        }
    }
}

private val OwlBody = Color(0xFF8E7266)
private val OwlWing = Color(0xFF6F564D)
private val OwlBelly = Color(0xFFDCCFC6)
private val OwlIris = Color(0xFF6FCBB0)
private val OwlBeak = Color(0xFFD9C09C)

internal fun DrawScope.drawOwl(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val tilt = AvatarMotion.eventProgress(t, OWL_TILT_PERIOD_MS, 1_400L, frame.seed + 3)
    val tiltDirection = if ((t / OWL_TILT_PERIOD_MS) % 2L == 0L) 1f else -1f
    val ruffle = AvatarMotion.eventProgress(t, 5_600L, 700L, frame.seed + 29)
    val flap = AvatarMotion.swell(ruffle) * (14f + 8f * sin((ruffle ?: 0f) * 8f * PI.toFloat()))
    val breath = AvatarMotion.wave(t, 3_000L) * 0.015f

    for (side in SIDES) {
        line(OwlBeak, side * 0.2f, 0.72f, side * 0.2f, 0.82f, 0.09f, r)
    }
    rotate(degrees = AvatarMotion.hold(tilt, 0.25f) * tiltDirection * 12f, pivot = at(0f, 0.25f, r)) {
        for (side in SIDES) {
            scratch.path.triangle(side * 0.56f, -0.35f, side * 0.46f, -0.76f, side * 0.16f, -0.56f, r)
            rimmedPath(scratch.path, OwlBody, r, frame, scratch)
        }
        rimmedOval(OwlBody, 0f, 0.07f, 0.6f, 0.69f + breath, r, frame, scratch)
        for (side in SIDES) {
            rotate(degrees = -side * flap, pivot = at(side * 0.5f, 0f, r)) {
                rimmedOval(OwlWing, side * 0.54f, 0.27f, 0.15f, 0.34f, r, frame, scratch)
            }
        }
        oval(OwlBelly, 0f, 0.37f, 0.33f, 0.33f, r)
        for (row in 0..2) {
            for (column in -1..1) {
                val x = column * 0.17f
                val y = 0.25f + row * 0.13f
                line(OwlBody, x - 0.05f, y, x, y + 0.05f, 0.028f, r)
                line(OwlBody, x, y + 0.05f, x + 0.05f, y, 0.028f, r)
            }
        }
        // A slow, deliberate blink rather than the quick default.
        val openness = AvatarMotion.eyeOpenness(t, frame.seed, periodMs = 4_800L, durationMs = 520L)
        for (side in SIDES) disc(OwlBelly, side * 0.25f, -0.18f, 0.28f, r)
        eyePair(0.25f, -0.18f, 0.215f, r, frame, openness, EyeStyle(iris = OwlIris))
        scratch.path.triangle(-0.09f, 0.01f, 0.09f, 0.01f, 0f, 0.19f, r)
        rimmedPath(scratch.path, OwlBeak, r, frame, scratch)
    }
}

private val PufferBody = Color(0xFF79D2C0)
private val PufferBelly = Color(0xFFE6FAF4)
private val PufferSpike = Color(0xFF2F8C84)

internal fun DrawScope.drawPufferfish(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val puff = AvatarMotion.hold(AvatarMotion.eventProgress(t, 7_000L, 1_500L, frame.seed + 5), 0.18f)
    val bob = AvatarMotion.wave(t, 2_400L) * 0.04f
    val body = 0.52f + 0.2f * puff
    val spikeLength = 0.07f + 0.13f * puff
    val flap = AvatarMotion.wave(t, 520L) * 22f

    translate(top = bob * r) {
        for (side in SIDES) {
            val reach = minOf(body + 0.24f, 0.9f)
            rotate(degrees = side * flap * 0.6f, pivot = at(side * body, 0.06f, r)) {
                scratch.path.triangle(side * (body - 0.08f), 0.06f, side * reach, -0.14f, side * reach, 0.26f, r)
                rimmedPath(scratch.path, PufferSpike, r, frame, scratch)
            }
        }
        for (i in 0 until SPIKE_COUNT) {
            val angle = (i + 0.5f) / SPIKE_COUNT * 2f * PI.toFloat()
            line(
                PufferSpike,
                cos(angle) * body * 0.92f, sin(angle) * body * 0.92f,
                cos(angle) * (body + spikeLength), sin(angle) * (body + spikeLength),
                0.065f, r,
            )
        }
        rimmedDisc(PufferBody, 0f, 0f, body, r, frame, scratch)
        oval(PufferBelly, 0f, body * 0.45f, body * 0.68f, body * 0.45f, r)
        for (i in -1..1) disc(PufferSpike, i * body * 0.3f, -body * 0.68f + abs01(i.toFloat()) * 0.06f, 0.035f, r)
        eyePair(body * 0.42f, -body * 0.18f, 0.15f + 0.03f * puff, r, frame, AvatarMotion.eyeOpenness(t, frame.seed))
        if (puff > 0.4f && frame.mood != AvatarMood.DIZZY) {
            disc(AvatarInk, 0f, body * 0.36f, 0.075f, r)
        } else {
            mouth(body * 0.32f, 0.1f, r, frame)
        }
    }
}

private val SlimeBody = Color(0xFF86DD74)
private val SlimeShade = Color(0xFF55B85A)
private val SlimeShine = Color(0x99FFFFFF)

internal fun DrawScope.drawSlime(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val hopProgress = AvatarMotion.eventProgress(t, 5_200L, 700L, frame.seed + 17)
    val hop = AvatarMotion.swell(hopProgress)
    val jiggle = AvatarMotion.wave(t, 1_300L)
    val halfWidth = 0.68f * (1f + 0.055f * jiggle - 0.14f * hop)
    val height = 0.74f * (1f - 0.08f * jiggle + 0.1f * hop)
    val base = 0.5f - hop * 0.15f

    // Puddle shadow stays on the "ground" while the body hops.
    oval(SlimeShade.copy(alpha = 0.45f), 0f, 0.64f, 0.58f - 0.2f * hop, 0.07f, r)

    scratch.path.reset()
    scratch.path.moveTo(-halfWidth * r, base * r)
    scratch.path.cubicTo(-halfWidth * r, (base - height * 1.5f) * r, halfWidth * r, (base - height * 1.5f) * r, halfWidth * r, base * r)
    scratch.path.quadraticTo(halfWidth * 0.8f * r, (base + 0.16f) * r, 0f, (base + 0.13f) * r)
    scratch.path.quadraticTo(-halfWidth * 0.8f * r, (base + 0.16f) * r, -halfWidth * r, base * r)
    scratch.path.close()
    rimmedPath(scratch.path, SlimeBody, r, frame, scratch)

    for (i in 0 until BUBBLE_COUNT) {
        val rise = AvatarMotion.cycle(t + i * 900L, 2_700L)
        val x = (i - 1) * 0.28f + AvatarMotion.wave(t, 1_500L, i * 0.3f) * 0.04f
        disc(SlimeShine.copy(alpha = 0.55f * (1f - rise)), x, base - rise * height * 0.4f, 0.035f + 0.015f * i, r)
    }
    oval(SlimeShine, -halfWidth * 0.45f, base - height * 0.72f, 0.11f, 0.065f, r)
    // The one bubble that escapes, on a hop — only where there's room for it.
    if (!frame.compact && hopProgress != null) {
        disc(SlimeBody.copy(alpha = 1f - hopProgress), 0.5f, -0.35f - 0.3f * hopProgress, 0.075f, r)
    }
    eyePair(0.22f, base - height * 0.44f, 0.12f, r, frame, AvatarMotion.eyeOpenness(t, frame.seed), EyeStyle(white = null))
    mouth(base - height * 0.2f, 0.11f, r, frame)
}

private fun abs01(value: Float): Float = kotlin.math.abs(value).coerceAtMost(1f)

private const val OWL_TILT_PERIOD_MS = 7_200L
private const val BRISTLE_COUNT = 22
private const val SPIKE_COUNT = 16
private const val BUBBLE_COUNT = 3
