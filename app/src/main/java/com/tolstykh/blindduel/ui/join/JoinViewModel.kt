package com.tolstykh.blindduel.ui.join

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tolstykh.blindduel.connection.ActiveGameConnection
import com.tolstykh.blindduel.connection.ConnectionState
import com.tolstykh.blindduel.connection.GameMessage
import com.tolstykh.blindduel.connection.SessionCode
import com.tolstykh.blindduel.connection.localHello
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.GameSession
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class JoinViewModel @Inject constructor(
    private val gameSession: GameSession,
    private val activeGameConnection: ActiveGameConnection,
) : ViewModel() {

    var hasStartedJoining by mutableStateOf(false)
        private set

    var isConnected by mutableStateOf(false)
        private set

    private val connection get() = activeGameConnection.current

    init {
        connection.connectionState
            .onEach { state ->
                if (state is ConnectionState.Connected) {
                    connection.sendMessage(gameSession.localHello())
                }
            }
            .launchIn(viewModelScope)

        connection.incomingMessages
            .onEach { message ->
                if (message is GameMessage.Hello) {
                    gameSession.recordOpponentName(message.name)
                    gameSession.recordOpponentAvatar(Avatar.fromId(message.avatarId))
                    // Adopt the host's chosen match length — the joiner never picks one of its
                    // own (see MainMenuScreen's host-only picker). The raw peer-supplied value
                    // is passed straight through: recordMatchMaxHealth itself clamps to the
                    // valid MatchLength range (defense-in-depth, same trust-boundary treatment
                    // as every other peer-supplied number in this codebase — HealthUpdate.
                    // remainingHealth, FireEvent.travelDurationMs — an unclamped value here
                    // would otherwise flow into DotsRow's repeat(totalCount) or HealthMath.
                    // applyDamage's coerceIn and crash on a modified/buggy host's out-of-range
                    // value).
                    gameSession.recordMatchMaxHealth(message.maxHealth)
                    isConnected = true
                }
            }
            .launchIn(viewModelScope)
    }

    fun onQrScanned(payload: String) {
        if (hasStartedJoining) return
        val (code, hostName) = SessionCode.decodeQrPayload(payload) ?: return
        hasStartedJoining = true
        gameSession.recordOpponentName(hostName) // provisional; reconfirmed by the host's own Hello
        viewModelScope.launch { connection.startJoining(code, gameSession.localPlayerName) }
    }
}
