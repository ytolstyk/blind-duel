package com.tolstykh.blindduel.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AvatarTest {

    @Test
    fun `ids are unique`() {
        assertEquals(Avatar.entries.size, Avatar.entries.map { it.id }.toSet().size)
    }

    @Test
    fun `ids are persisted and sent over the wire, so they must never change`() {
        assertEquals(
            listOf("atom", "cat", "owl", "jellyfish", "ghost", "planet", "slime", "robot", "pufferfish", "wisp"),
            Avatar.entries.map { it.id },
        )
    }

    @Test
    fun `fromId resolves known ids and rejects everything else`() {
        Avatar.entries.forEach { assertEquals(it, Avatar.fromId(it.id)) }
        assertNull(Avatar.fromId(null))
        assertNull(Avatar.fromId(""))
        assertNull(Avatar.fromId("CAT"))
        assertNull(Avatar.fromId("dragon"))
    }
}
