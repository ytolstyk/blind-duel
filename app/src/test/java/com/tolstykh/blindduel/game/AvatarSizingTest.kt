package com.tolstykh.blindduel.game

import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarSizingTest {

    /** Cosmetic art must never sit under the incoming sniper aim dot. (Camera shake can overlap
     * them for an instant, since the dot sits outside the shaking layer and draws on top — the
     * original plain-circle character did too.) */
    @Test
    fun `the duel avatar, even mid-flinch, stays inside the sniper dot's orbit`() {
        val avatarReach = GameConstants.AVATAR_DUEL_BOUNDS_RADIUS_DP + GameConstants.AVATAR_FLINCH_SHAKE_DP
        val dotInnerEdge = GameConstants.SNIPER_AIM_DOT_ORBIT_RADIUS_DP - GameConstants.SNIPER_AIM_DOT_RADIUS_DP
        assertTrue("$avatarReach must be < $dotInnerEdge", avatarReach < dotInnerEdge)
    }
}
