package com.tolstykh.blindduel.ui.avatar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Orbiting and mechanical avatars. Coordinates are fractions of the bounds radius (see at()).

private val AtomProton = Color(0xFF5B8CFF)
private val AtomNeutron = Color(0xFF63D9BE)
private val AtomCore = Color(0xFF86A8FF)
private val AtomElectron = Color(0xFF6FE3FF)

private val ORBIT_TILTS_DEGREES = floatArrayOf(0f, 60f, 120f)
private val ORBIT_PERIODS_MS = longArrayOf(1_900L, 2_500L, 3_100L)
private const val ORBIT_RADIUS_X = 0.91f
private const val ORBIT_RADIUS_Y = 0.33f
private const val ELECTRON_TRAIL = 4
private const val ELECTRON_TRAIL_SPACING_RADIANS = 0.17f

internal fun DrawScope.drawAtom(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val excitedProgress = AvatarMotion.eventProgress(t, 6_800L, 1_300L, frame.seed + 13)
    val excited = AvatarMotion.swell(excitedProgress)
    // An excited atom whips its electrons through one extra lap, easing in and out.
    val extraLap = excitedProgress?.let { it * it * (3f - 2f * it) * 2f * PI.toFloat() } ?: 0f

    ORBIT_TILTS_DEGREES.forEach { tilt ->
        rotate(degrees = tilt, pivot = Offset.Zero) {
            drawOval(
                color = frame.rim.copy(alpha = 0.35f + 0.3f * excited),
                topLeft = at(-ORBIT_RADIUS_X, -ORBIT_RADIUS_Y, r),
                size = Size(ORBIT_RADIUS_X * 2f * r, ORBIT_RADIUS_Y * 2f * r),
                style = scratch.rimStroke(r),
            )
        }
    }
    drawElectrons(frame, r, extraLap, front = false)

    if (excited > 0f) disc(AtomElectron.copy(alpha = 0.28f * excited), 0f, 0f, 0.62f, r)
    val pulse = 1f + 0.06f * AvatarMotion.wave(t, 1_200L) + 0.08f * excited
    for (i in 0 until NUCLEON_COUNT) {
        val angle = (i.toFloat() / NUCLEON_COUNT + AvatarMotion.cycle(t, 9_000L)) * 2f * PI.toFloat()
        val jiggle = AvatarMotion.wave(t, 420L, i * 0.17f) * 0.022f
        val reach = (0.27f + jiggle) * pulse
        rimmedDisc(if (i % 2 == 0) AtomProton else AtomNeutron, cos(angle) * reach, sin(angle) * reach, 0.16f, r, frame, scratch)
    }
    disc(AtomCore, 0f, 0f, 0.31f * pulse, r)
    eyePair(0.12f, -0.05f, 0.095f, r, frame, AvatarMotion.eyeOpenness(t, frame.seed))
    mouth(0.12f, 0.075f, r, frame)

    drawElectrons(frame, r, extraLap, front = true)
}

/** Electrons on the far half of their orbit are drawn before the nucleus and the near half after
 * it, which is what sells the orbits as three-dimensional. */
private fun DrawScope.drawElectrons(frame: AvatarFrame, r: Float, extraLap: Float, front: Boolean) {
    for (orbit in ORBIT_TILTS_DEGREES.indices) {
        val head = AvatarMotion.cycle(frame.timeMs, ORBIT_PERIODS_MS[orbit]) * 2f * PI.toFloat() + extraLap + orbit * 2.1f
        rotate(degrees = ORBIT_TILTS_DEGREES[orbit], pivot = Offset.Zero) {
            for (i in ELECTRON_TRAIL downTo 0) {
                val angle = head - i * ELECTRON_TRAIL_SPACING_RADIANS
                if ((sin(angle) >= 0f) != front) continue
                val fade = 1f - i.toFloat() / (ELECTRON_TRAIL + 1)
                val depth = 1f + 0.2f * sin(angle)
                val x = cos(angle) * ORBIT_RADIUS_X
                val y = sin(angle) * ORBIT_RADIUS_Y
                if (i == 0) {
                    disc(AtomElectron.copy(alpha = 0.35f), x, y, 0.085f * depth, r)
                    disc(Color.White, x, y, 0.04f * depth, r)
                } else {
                    disc(AtomElectron.copy(alpha = 0.6f * fade), x, y, 0.045f * fade * depth, r)
                }
            }
        }
    }
}

private val PlanetBody = Color(0xFF4FA9C8)
private val PlanetBandLight = Color(0xFF8CD0DE)
private val PlanetBandDark = Color(0xFF3A7FA6)
private val PlanetRing = Color(0xFFCDBEEC)
private val PlanetMoon = Color(0xFFD3D7E0)
private val PlanetCrater = Color(0xFFA3A9B8)

internal fun DrawScope.drawPlanet(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val wobbleProgress = AvatarMotion.eventProgress(t, 6_400L, 1_200L, frame.seed + 19)
    val wobble = AvatarMotion.swell(wobbleProgress) * sin((wobbleProgress ?: 0f) * 6f * PI.toFloat())
    val ringTilt = -17f + wobble * 13f
    val moonAngle = AvatarMotion.cycle(t, 4_600L) * 2f * PI.toFloat()
    val moonInFront = sin(moonAngle) >= 0f

    if (!moonInFront) drawMoon(frame, r, scratch, moonAngle)
    drawRingHalf(r, ringTilt, startAngle = 180f, scratch)

    rimmedDisc(PlanetBody, 0f, 0f, 0.52f, r, frame, scratch)
    scratch.clip.reset()
    scratch.clip.addOval(Rect(Offset.Zero, 0.5f * r))
    clipPath(scratch.clip) {
        oval(PlanetBandLight, 0f, -0.34f, 0.62f, 0.075f, r)
        oval(PlanetBandDark, 0f, 0.3f, 0.62f, 0.095f, r)
        oval(PlanetBandLight, 0f, 0.45f, 0.5f, 0.045f, r)
        // A storm spot circling the globe.
        val storm = AvatarMotion.cycle(t, 7_500L) * 2.4f - 1.2f
        oval(PlanetBandLight, storm * 0.55f, 0.29f, 0.12f, 0.06f, r)
    }
    eyePair(0.19f, -0.12f, 0.12f, r, frame, AvatarMotion.eyeOpenness(t, frame.seed))
    mouth(0.1f, 0.1f, r, frame)

    drawRingHalf(r, ringTilt, startAngle = 0f, scratch)
    if (moonInFront) drawMoon(frame, r, scratch, moonAngle)
    if (!frame.compact) drawShootingStar(frame, r)
}

private fun DrawScope.drawRingHalf(r: Float, tiltDegrees: Float, startAngle: Float, scratch: AvatarScratch) {
    rotate(degrees = tiltDegrees, pivot = Offset.Zero) {
        drawArc(
            color = PlanetRing,
            startAngle = startAngle,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = at(-0.87f, -0.24f, r),
            size = Size(1.74f * r, 0.48f * r),
            style = scratch.limbStroke(r),
        )
    }
}

private fun DrawScope.drawMoon(frame: AvatarFrame, r: Float, scratch: AvatarScratch, angle: Float) {
    val x = cos(angle) * 0.82f
    val y = sin(angle) * 0.46f + cos(angle) * 0.22f
    rimmedDisc(PlanetMoon, x, y, 0.095f, r, frame, scratch)
    disc(PlanetCrater, x - 0.025f, y - 0.015f, 0.028f, r)
}

private fun DrawScope.drawShootingStar(frame: AvatarFrame, r: Float) {
    val progress = AvatarMotion.eventProgress(frame.timeMs, 7_800L, 650L, frame.seed + 37) ?: return
    val x = -0.62f + 1.15f * progress
    val y = -0.7f + 0.14f * progress
    val color = frame.rim.copy(alpha = AvatarMotion.swell(progress))
    line(color, x - 0.2f, y - 0.025f, x, y, 0.03f, r)
    disc(color, x, y, 0.035f, r)
}

private val RobotShell = Color(0xFFAAB6CA)
private val RobotShellDark = Color(0xFF7C879E)
private val RobotScreen = Color(0xFF182036)
private val RobotLight = Color(0xFF63F0FF)
private val RobotAntenna = Color(0xFF6CF59A)
private val RobotGhostImage = Color(0xFFB56BFF)

internal fun DrawScope.drawRobot(frame: AvatarFrame, r: Float, scratch: AvatarScratch) {
    val t = frame.timeMs
    val glitchProgress = AvatarMotion.eventProgress(t, 5_800L, 420L, frame.seed + 43)
    val glitch = AvatarMotion.swell(glitchProgress) * AvatarMotion.wave(t, 110L)
    val hover = AvatarMotion.wave(t, 2_200L) * 0.025f
    val blinkOn = AvatarMotion.cycle(t, 1_200L) < 0.5f
    val antennaSway = AvatarMotion.wave(t, 1_600L) * 0.06f + glitch * 0.1f

    line(RobotShellDark, 0f, -0.4f + hover, antennaSway, -0.72f + hover, 0.065f, r)
    if (blinkOn) disc(RobotAntenna.copy(alpha = 0.3f), antennaSway, -0.75f + hover, 0.16f, r)
    rimmedDisc(if (blinkOn) RobotAntenna else RobotShellDark, antennaSway, -0.75f + hover, 0.095f, r, frame, scratch)

    for (side in SIDES) rimmedDisc(RobotShellDark, side * 0.65f, 0.07f + hover, 0.135f, r, frame, scratch)

    // Head in three slices so a glitch can shear them apart.
    for (slice in -1..1) {
        val shear = glitch * 0.07f * if (slice == 0) -1f else 1f
        val top = -0.41f + (slice + 1) * 0.31f + hover
        drawRect(RobotShell, topLeft = at(-0.59f + shear, top, r), size = Size(1.18f * r, 0.32f * r))
        line(frame.rim, -0.59f + shear, top, -0.59f + shear, top + 0.31f, 0.035f, r)
        line(frame.rim, 0.59f + shear, top, 0.59f + shear, top + 0.31f, 0.035f, r)
    }
    line(frame.rim, -0.59f, -0.41f + hover, 0.59f, -0.41f + hover, 0.035f, r)
    line(frame.rim, -0.59f, 0.53f + hover, 0.59f, 0.53f + hover, 0.035f, r)

    drawRect(RobotScreen, topLeft = at(-0.46f, -0.27f + hover, r), size = Size(0.92f * r, 0.5f * r))
    // The scanner bar sweeping back and forth across the visor.
    val sweep = AvatarMotion.wave(t, 2_600L) * 0.4f
    line(RobotLight.copy(alpha = 0.3f), sweep, -0.23f + hover, sweep, 0.19f + hover, 0.07f, r)
    if (glitchProgress != null) {
        drawRect(RobotGhostImage.copy(alpha = 0.45f), topLeft = at(-0.46f + glitch * 0.12f, -0.08f + hover, r), size = Size(0.92f * r, 0.08f * r))
    }

    val openness = AvatarMotion.eyeOpenness(t, frame.seed)
    val eyeY = -0.07f + hover
    for (side in SIDES) {
        val x = side * 0.22f
        when (frame.mood) {
            AvatarMood.IDLE, AvatarMood.NERVOUS -> {
                val height = 0.17f * openness * (1f - frame.hit * 0.8f) + 0.02f
                drawRect(
                    RobotLight,
                    topLeft = at(x - 0.085f + frame.look.x * 0.06f, eyeY - height / 2f + frame.look.y * 0.045f, r),
                    size = Size(0.17f * r, height * r),
                )
            }
            AvatarMood.HAPPY -> {
                line(RobotLight, x - 0.09f, eyeY + 0.03f, x, eyeY - 0.05f, 0.05f, r)
                line(RobotLight, x, eyeY - 0.05f, x + 0.09f, eyeY + 0.03f, 0.05f, r)
            }
            AvatarMood.DIZZY -> {
                line(RobotLight, x - 0.07f, eyeY - 0.07f, x + 0.07f, eyeY + 0.07f, 0.045f, r)
                line(RobotLight, x - 0.07f, eyeY + 0.07f, x + 0.07f, eyeY - 0.07f, 0.045f, r)
            }
        }
    }
    // Equalizer mouth.
    for (i in -3..3) {
        val level = 0.025f + 0.07f * kotlin.math.abs(AvatarMotion.wave(t, 640L, i * 0.13f))
        line(RobotLight, i * 0.075f, 0.36f + hover - level / 2f, i * 0.075f, 0.36f + hover + level / 2f, 0.04f, r)
    }
}

private const val NUCLEON_COUNT = 6
