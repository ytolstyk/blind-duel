package com.tolstykh.blindduel.ui.create

import com.tolstykh.blindduel.connection.ActiveGameConnection
import com.tolstykh.blindduel.connection.ConnectionState
import com.tolstykh.blindduel.connection.GameConnection
import com.tolstykh.blindduel.connection.GameMessage
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.GameSession
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreateViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `host sends its avatar and records the joiner's`() = runTest(dispatcher) {
        val incoming = MutableSharedFlow<GameMessage>(extraBufferCapacity = 4)
        val connection = mockk<GameConnection>()
        every { connection.connectionState } returns MutableStateFlow(ConnectionState.Connected("peer"))
        every { connection.incomingMessages } returns incoming
        coEvery { connection.sendMessage(any()) } returns Unit
        coEvery { connection.startHosting(any()) } returns Unit
        val active = mockk<ActiveGameConnection>()
        every { active.current } returns connection
        val session = GameSession().apply { recordLocalAvatar(Avatar.WISP) }

        CreateViewModel(session, active)
        dispatcher.scheduler.runCurrent()
        incoming.emit(GameMessage.Hello("Joiner", 3, "slime"))
        dispatcher.scheduler.runCurrent()

        coVerify { connection.sendMessage(match { it is GameMessage.Hello && it.avatarId == "wisp" }) }
        assertEquals(Avatar.SLIME, session.opponentAvatar)
    }
}
