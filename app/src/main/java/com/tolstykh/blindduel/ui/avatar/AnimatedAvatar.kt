package com.tolstykh.blindduel.ui.avatar

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.GameConstants
import com.tolstykh.blindduel.ui.theme.LocalDuelPalette
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Milliseconds of animation time since this call site entered composition. Read it ONLY in a draw
 * or layer block: it changes every frame, and reading it during composition would recompose at the
 * display's refresh rate. Stays at 0 when the system's "remove animations" setting is on.
 */
@Composable
fun rememberAvatarClock(): State<Long> {
    val clock = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        val startMs = withInfiniteAnimationFrameMillis { it }
        while (true) withInfiniteAnimationFrameMillis { clock.longValue = it - startMs }
    }
    return clock
}

/** A random identity for one on-screen avatar, so two of the same kind never move in lockstep. */
@Composable
fun rememberAvatarSeed(): Int = remember { Random.nextInt(SEED_RANGE) }

/** The rim color painters outline bodies with — the theme's text color, so it always contrasts. */
@Composable
fun avatarRimColor(): Color = LocalDuelPalette.current.onBackground.copy(alpha = RIM_ALPHA)

/** Spreads seeds along the timeline, so equal avatars also differ in their continuous motion. */
fun avatarTimeMs(clockMs: Long, seed: Int): Long = clockMs + seed * SEED_TIME_SPREAD_MS

/**
 * A live avatar filling [modifier]'s bounds (give it a square). All the changing inputs are
 * lambdas read in the draw/layer phase, so animating costs no recomposition.
 *
 * @param look where the eyes point, each axis in -1..1
 * @param hit 1 at the moment of being hit, decaying to 0: flinch, flash and squint
 * @param recoil 1 at the moment of firing, decaying to 0: a brief squash
 * @param alpha whole-avatar opacity, applied to the composited layer so overlapping parts don't show through
 * @param scale whole-avatar scale
 */
@Composable
fun AnimatedAvatar(
    avatar: Avatar,
    modifier: Modifier = Modifier,
    mood: AvatarMood = AvatarMood.IDLE,
    compact: Boolean = false,
    look: () -> Offset = { Offset.Zero },
    hit: () -> Float = { 0f },
    recoil: () -> Float = { 0f },
    alpha: () -> Float = { 1f },
    scale: () -> Float = { 1f },
) {
    val clock = rememberAvatarClock()
    val seed = rememberAvatarSeed()
    val scratch = remember { AvatarScratch() }
    val rim = avatarRimColor()
    Canvas(
        modifier = modifier
            .semantics { contentDescription = "${avatar.displayName} avatar" }
            .graphicsLayer {
                val squash = recoil() * GameConstants.AVATAR_RECOIL_SQUASH
                val flinch = hit()
                this.alpha = alpha()
                scaleX = scale()
                scaleY = scale() * (1f - squash)
                translationX = sin(flinch * GameConstants.AVATAR_FLINCH_CYCLES * 2f * PI.toFloat()) *
                    flinch * GameConstants.AVATAR_FLINCH_SHAKE_DP * density
            },
    ) {
        val frame = AvatarFrame(
            timeMs = avatarTimeMs(clock.value, seed),
            seed = seed,
            look = look(),
            mood = mood,
            compact = compact,
            hit = hit(),
            rim = rim,
        )
        drawAvatar(avatar, frame, Offset(size.width / 2f, size.height / 2f), size.minDimension / 2f, scratch)
    }
}

private const val SEED_RANGE = 100_000
private const val SEED_TIME_SPREAD_MS = 37L
private const val RIM_ALPHA = 0.7f
