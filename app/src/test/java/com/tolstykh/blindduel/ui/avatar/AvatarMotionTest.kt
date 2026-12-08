package com.tolstykh.blindduel.ui.avatar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarMotionTest {

    private val period = 6_000L
    private val duration = 900L

    /** Start time of each run of non-null event progress within [from, until), sampled per ms. */
    private fun eventStarts(from: Long, until: Long, seed: Int): List<Long> {
        val starts = mutableListOf<Long>()
        var running = false
        for (t in from until until) {
            val active = AvatarMotion.eventProgress(t, period, duration, seed) != null
            if (active && !running) starts += t
            running = active
        }
        return starts
    }

    @Test
    fun `exactly one event happens in every period window`() {
        for (window in 0L until 20L) {
            val activeMs = (window * period until (window + 1) * period)
                .count { AvatarMotion.eventProgress(it, period, duration, seed = 4) != null }
            assertEquals(duration.toInt(), activeMs)
        }
    }

    @Test
    fun `event offsets vary between windows and between seeds`() {
        val offsets = eventStarts(0L, period * 10, seed = 1).map { it % period }
        assertTrue("events should feel irregular: $offsets", offsets.toSet().size > 5)
        assertNotEquals(eventStarts(0L, period * 10, seed = 1), eventStarts(0L, period * 10, seed = 2))
    }

    @Test
    fun `progress stays within 0 until 1 and rises during an event`() {
        val start = eventStarts(0L, period, seed = 9).first()
        val samples = (start until start + duration).map { AvatarMotion.eventProgress(it, period, duration, 9)!! }
        assertEquals(0f, samples.first(), 0f)
        assertTrue(samples.last() < 1f)
        assertEquals(samples.sorted(), samples)
    }

    @Test
    fun `large clock values keep millisecond resolution`() {
        // About 35 days in ms: converting this to Float before the modulo would quantize to
        // steps of hundreds of ms.
        val base = 3_000_000_000L
        assertNotEquals(AvatarMotion.cycle(base, 1_000L), AvatarMotion.cycle(base + 1L, 1_000L))
        val window = base / period * period
        val activeMs = (window until window + period).count { AvatarMotion.eventProgress(it, period, duration, 3) != null }
        assertEquals(duration.toInt(), activeMs)
    }

    @Test
    fun `negative times are handled like any other`() {
        assertTrue(AvatarMotion.cycle(-1L, 1_000L) in 0f..1f)
        val activeMs = (-period until 0L).count { AvatarMotion.eventProgress(it, period, duration, 3) != null }
        assertEquals(duration.toInt(), activeMs)
    }

    @Test
    fun `swell and hold are zero without an event and bounded during one`() {
        assertEquals(0f, AvatarMotion.swell(null), 0f)
        assertEquals(0f, AvatarMotion.hold(null), 0f)
        assertEquals(1f, AvatarMotion.swell(0.5f), 0.001f)
        assertEquals(1f, AvatarMotion.hold(0.5f), 0f)
        assertEquals(0.5f, AvatarMotion.hold(0.1f), 0.001f)
    }

    @Test
    fun `shiver is still between events`() {
        val start = eventStarts(0L, period, seed = 6).first()
        if (start > 0) assertEquals(0f, AvatarMotion.shiver(start - 1, period, duration, 6), 0f)
        assertTrue((start until start + duration).any { AvatarMotion.shiver(it, period, duration, 6) != 0f })
    }

    @Test
    fun `eyes are open outside a blink`() {
        val openness = (0L until 3_200L).map { AvatarMotion.eyeOpenness(it, seed = 8) }
        assertTrue(openness.count { it == 1f } > 2_900)
        assertTrue(openness.min() < 0.05f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `an event longer than its period is rejected`() {
        assertNull(AvatarMotion.eventProgress(0L, 100L, 200L, 1))
    }
}
