package com.tolstykh.blindduel.connection

import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.GameSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HelloMessageTest {

    @Test
    fun `hello round-trips its avatar id`() {
        val hello = GameMessage.Hello("Ann", 5, "cat")
        assertEquals(hello, hello.toBytes().toGameMessage())
    }

    @Test
    fun `hello from an older build decodes with no avatar`() {
        val decoded = """{"type":"hello","name":"Old","maxHealth":3}""".encodeToByteArray().toGameMessage()
        assertNull((decoded as GameMessage.Hello).avatarId)
    }

    @Test
    fun `hello with an unknown avatar and unknown fields still decodes`() {
        val decoded = """{"type":"hello","name":"New","avatarId":"dragon","hat":"fez"}"""
            .encodeToByteArray().toGameMessage()
        assertEquals("dragon", (decoded as GameMessage.Hello).avatarId)
    }

    @Test
    fun `localHello carries name, match length and avatar`() {
        val session = GameSession().apply {
            recordLocalPlayerName("Ann")
            recordMatchMaxHealth(5)
            recordLocalAvatar(Avatar.ROBOT)
        }
        assertEquals(GameMessage.Hello("Ann", 5, "robot"), session.localHello())
    }

    @Test
    fun `an unknown or missing opponent avatar falls back`() {
        val session = GameSession()
        session.recordOpponentAvatar(Avatar.OWL)
        assertEquals(Avatar.OWL, session.opponentAvatar)
        session.recordOpponentAvatar(Avatar.fromId("dragon"))
        assertEquals(Avatar.FALLBACK, session.opponentAvatar)
    }
}
