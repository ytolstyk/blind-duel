package com.tolstykh.blindduel.ui.avatar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.tolstykh.blindduel.data.Avatar
import kotlin.math.abs

private const val NERVOUS_SCALE = 0.95f
private const val NERVOUS_SHAKE = 0.045f
private const val HAPPY_SCALE = 0.92f
private const val HAPPY_BOUNCE = 0.07f
private const val HAPPY_BOUNCE_PERIOD_MS = 760L
private const val HIT_FLASH_RADIUS = 0.68f
private const val HIT_FLASH_ALPHA = 0.65f

/** Draws [avatar] centered on [center] so that every part of it stays within [radius]. Shared by
 * the [AnimatedAvatar] composable and by canvases that place several tokens themselves (replay). */
fun DrawScope.drawAvatar(avatar: Avatar, frame: AvatarFrame, center: Offset, radius: Float, scratch: AvatarScratch) {
    // Mood motion, applied to every avatar alike. Each shrinks the art by as much as it moves it,
    // so the bounds guarantee still holds.
    val scale = when (frame.mood) {
        AvatarMood.NERVOUS -> NERVOUS_SCALE
        AvatarMood.HAPPY -> HAPPY_SCALE
        else -> 1f
    }
    val shiftX = if (frame.mood == AvatarMood.NERVOUS) {
        AvatarMotion.shiver(frame.timeMs, periodMs = 1_100L, durationMs = 600L, seed = frame.seed) * NERVOUS_SHAKE
    } else {
        0f
    }
    val shiftY = if (frame.mood == AvatarMood.HAPPY) {
        -abs(AvatarMotion.wave(frame.timeMs, HAPPY_BOUNCE_PERIOD_MS)) * HAPPY_BOUNCE
    } else {
        0f
    }
    val r = radius * scale
    withTransform({ translate(center.x + shiftX * radius, center.y + shiftY * radius) }) {
        when (avatar) {
            Avatar.ATOM -> drawAtom(frame, r, scratch)
            Avatar.CAT -> drawCat(frame, r, scratch)
            Avatar.OWL -> drawOwl(frame, r, scratch)
            Avatar.JELLYFISH -> drawJellyfish(frame, r, scratch)
            Avatar.GHOST -> drawGhost(frame, r, scratch)
            Avatar.PLANET -> drawPlanet(frame, r, scratch)
            Avatar.SLIME -> drawSlime(frame, r, scratch)
            Avatar.ROBOT -> drawRobot(frame, r, scratch)
            Avatar.PUFFERFISH -> drawPufferfish(frame, r, scratch)
            Avatar.WISP -> drawWisp(frame, r, scratch)
        }
        if (frame.hit > 0f) {
            drawCircle(Color.White.copy(alpha = frame.hit * HIT_FLASH_ALPHA), radius = HIT_FLASH_RADIUS * r, center = Offset.Zero)
        }
    }
}
