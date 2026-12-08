package com.tolstykh.blindduel.ui.result

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tolstykh.blindduel.connection.ActiveGameConnection
import com.tolstykh.blindduel.connection.GameMessage
import com.tolstykh.blindduel.connection.ReplayRecorder
import com.tolstykh.blindduel.connection.quit
import com.tolstykh.blindduel.connection.sessionEndedEvents
import com.tolstykh.blindduel.data.AppPreferencesRepository
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.DuelOutcome
import com.tolstykh.blindduel.game.GameSession
import com.tolstykh.blindduel.sensor.Haptics
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val gameSession: GameSession,
    private val activeGameConnection: ActiveGameConnection,
    private val replayRecorder: ReplayRecorder,
    private val haptics: Haptics,
    private val appPrefs: AppPreferencesRepository,
) : ViewModel() {

    val outcome: DuelOutcome get() = gameSession.finalOutcome
    val opponentName: String get() = gameSession.opponentName
    val myAvatar: Avatar get() = gameSession.localAvatar
    val opponentAvatar: Avatar get() = gameSession.opponentAvatar
    val hasReplay: Boolean get() = replayRecorder.hasRecording

    var sentRematch by mutableStateOf(false)
        private set
    var rematchReady by mutableStateOf(false)
        private set

    /** Covers both a real transport drop and the opponent explicitly quitting. */
    var sessionEnded by mutableStateOf(false)
        private set

    private val connection get() = activeGameConnection.current
    private var receivedRematch = false

    /** Same write-only-consumed-by-haptics pattern as DuelViewModel.hapticIntensityFraction. */
    private var hapticIntensityFraction = AppPreferencesRepository.DEFAULT_HAPTIC_INTENSITY / 100f

    init {
        connection.incomingMessages
            .onEach { message ->
                if (message is GameMessage.RematchRequest) {
                    receivedRematch = true
                    checkRematchReady()
                }
            }
            .launchIn(viewModelScope)

        connection.sessionEndedEvents()
            .onEach { sessionEnded = true }
            .launchIn(viewModelScope)

        appPrefs.hapticIntensity
            .onEach { hapticIntensityFraction = it / 100f }
            .launchIn(viewModelScope)
    }

    /** Paired with [com.tolstykh.blindduel.ui.components.LossFanfare]'s avatar-explosion beat. */
    fun onLossExploded() = haptics.resultExplosionFeedback(hapticIntensityFraction)

    /** Paired with [com.tolstykh.blindduel.ui.components.VictoryBalloons]'s just-for-fun pop. */
    fun onBalloonPopped() = haptics.balloonPopFeedback(hapticIntensityFraction)

    fun onRematchClicked() {
        if (sentRematch) return
        sentRematch = true
        viewModelScope.launch { connection.sendMessage(GameMessage.RematchRequest) }
        checkRematchReady()
    }

    fun onQuitClicked() {
        viewModelScope.launch { connection.quit() }
    }

    private fun checkRematchReady() {
        if (sentRematch && receivedRematch) {
            rematchReady = true
        }
    }
}
