package com.tolstykh.blindduel.ui.mainmenu

import com.tolstykh.blindduel.connection.ActiveGameConnection
import com.tolstykh.blindduel.data.AppPreferencesRepository
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.GameSession
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainMenuViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val storedAvatar = MutableSharedFlow<Avatar?>(extraBufferCapacity = 4)
    private val session = GameSession()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(): MainMenuViewModel {
        val prefs = mockk<AppPreferencesRepository>()
        every { prefs.playerName } returns emptyFlow()
        every { prefs.avatar } returns storedAvatar
        every { prefs.particleTheme } returns emptyFlow()
        // A write that never completes: nothing may depend on it finishing.
        coEvery { prefs.setAvatar(any()) } coAnswers { awaitCancellation() }
        val active = mockk<ActiveGameConnection>(relaxed = true)
        return MainMenuViewModel(session, active, prefs).also { dispatcher.scheduler.runCurrent() }
    }

    private fun emitStored(avatar: Avatar?) {
        storedAvatar.tryEmit(avatar)
        dispatcher.scheduler.runCurrent()
    }

    @Test
    fun `selection is loading until the stored value arrives`() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals(AvatarSelection.Loading, viewModel.avatarSelection)
        emitStored(null)
        assertEquals(AvatarSelection.Unchosen, viewModel.avatarSelection)
    }

    @Test
    fun `a pick applies immediately, before it has been persisted`() = runTest(dispatcher) {
        val viewModel = viewModel()
        emitStored(null)

        viewModel.onAvatarPicked(Avatar.OWL)
        viewModel.prepareToHost()

        assertEquals(AvatarSelection.Chosen(Avatar.OWL), viewModel.avatarSelection)
        assertEquals(Avatar.OWL, session.localAvatar)
    }

    @Test
    fun `a stored avatar is recorded and the previous opponent cleared on join`() = runTest(dispatcher) {
        val viewModel = viewModel()
        emitStored(Avatar.ATOM)
        session.recordOpponentAvatar(Avatar.ROBOT)

        viewModel.prepareToJoin()

        assertEquals(Avatar.ATOM, session.localAvatar)
        assertEquals(Avatar.FALLBACK, session.opponentAvatar)
    }
}
