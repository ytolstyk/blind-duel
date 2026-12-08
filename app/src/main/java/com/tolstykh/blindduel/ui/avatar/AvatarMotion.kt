package com.tolstykh.blindduel.ui.avatar

import kotlin.math.PI
import kotlin.math.sin

/**
 * Pure timing math for avatar animation — every value is a function of (time, seed), so there are
 * no per-avatar timers or mutable state to manage, and it's all JVM-testable. Time stays a [Long]
 * until it has been reduced to an in-period remainder: converting a large clock value to Float
 * first would quantize the animation into visible stutter.
 */
object AvatarMotion {
    private const val TAU = (2 * PI).toFloat()

    /** Position (0 until 1) within a repeating [periodMs] cycle. */
    fun cycle(timeMs: Long, periodMs: Long): Float = timeMs.mod(periodMs).toFloat() / periodMs

    /** A -1..1 sine wave of the given period; [phase] is a fraction of a cycle. */
    fun wave(timeMs: Long, periodMs: Long, phase: Float = 0f): Float = sin((cycle(timeMs, periodMs) + phase) * TAU)

    /**
     * "Once in a while": exactly one event per [periodMs] window, starting at a pseudo-random but
     * reproducible offset inside it, so events feel irregular without any scheduling. Returns the
     * event's progress (0 until 1) while one is running, otherwise null.
     */
    fun eventProgress(timeMs: Long, periodMs: Long, durationMs: Long, seed: Int): Float? {
        require(durationMs in 1..periodMs) { "durationMs must be within 1..periodMs" }
        val window = timeMs.floorDiv(periodMs)
        val startOffset = scramble(window, seed).mod(periodMs - durationMs + 1)
        val sinceStart = timeMs.mod(periodMs) - startOffset
        return if (sinceStart in 0 until durationMs) sinceStart.toFloat() / durationMs else null
    }

    /** Rises 0 to 1 and falls back to 0 over an event's progress; 0 when no event is running. */
    fun swell(progress: Float?): Float = if (progress == null) 0f else sin(progress * PI.toFloat())

    /** Like [swell], but ramps quickly, holds at 1, then releases. */
    fun hold(progress: Float?, rampFraction: Float = 0.2f): Float = when {
        progress == null -> 0f
        progress < rampFraction -> progress / rampFraction
        progress > 1f - rampFraction -> (1f - progress) / rampFraction
        else -> 1f
    }

    /** A fast side-to-side tremble (-1..1) during an occasional event, 0 otherwise. */
    fun shiver(timeMs: Long, periodMs: Long, durationMs: Long, seed: Int): Float {
        val strength = swell(eventProgress(timeMs, periodMs, durationMs, seed))
        return if (strength == 0f) 0f else strength * wave(timeMs, SHIVER_CYCLE_MS)
    }

    /** Eye openness: 1 is fully open, dipping to 0 during an occasional blink. */
    fun eyeOpenness(timeMs: Long, seed: Int, periodMs: Long = 3_200L, durationMs: Long = 170L): Float =
        1f - swell(eventProgress(timeMs, periodMs, durationMs, seed + BLINK_SEED_SALT))

    // SplitMix64's finalizer: cheap, well-distributed, and stable across runs.
    private fun scramble(window: Long, seed: Int): Long {
        var z = window * -7046029254386353131L + seed * -4658895280553007687L + 0x632BE59BD9B4E019L
        z = (z xor (z ushr 30)) * -4658895280553007687L
        z = (z xor (z ushr 27)) * -7723592293110705685L
        return z xor (z ushr 31)
    }

    private const val SHIVER_CYCLE_MS = 90L
    private const val BLINK_SEED_SALT = 7919
}
