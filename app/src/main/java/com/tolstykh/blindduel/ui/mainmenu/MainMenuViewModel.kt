package com.tolstykh.blindduel.ui.mainmenu

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tolstykh.blindduel.connection.ActiveGameConnection
import com.tolstykh.blindduel.data.AppPreferencesRepository
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.GameConstants
import com.tolstykh.blindduel.game.GameSession
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/** [Loading] is distinct from [Unchosen] so a returning player isn't shown the picker in the
 * moment before their stored avatar has been read. */
sealed interface AvatarSelection {
    data object Loading : AvatarSelection
    data object Unchosen : AvatarSelection
    data class Chosen(val avatar: Avatar) : AvatarSelection
}

@HiltViewModel
class MainMenuViewModel @Inject constructor(
    private val gameSession: GameSession,
    private val activeGameConnection: ActiveGameConnection,
    private val appPrefs: AppPreferencesRepository,
) : ViewModel() {
    var playerName by mutableStateOf("")
        private set

    var avatarSelection by mutableStateOf<AvatarSelection>(AvatarSelection.Loading)
        private set

    var particleTheme by mutableStateOf(AppPreferencesRepository.DEFAULT_PARTICLE_THEME)
        private set

    private var saveNameJob: Job? = null

    init {
        appPrefs.playerName
            .onEach { playerName = it }
            .launchIn(viewModelScope)
        appPrefs.particleTheme
            .onEach { particleTheme = it }
            .launchIn(viewModelScope)
        appPrefs.avatar
            .onEach { stored ->
                if (stored != null) {
                    avatarSelection = AvatarSelection.Chosen(stored)
                } else if (avatarSelection == AvatarSelection.Loading) {
                    // Only ever from Loading: a stale "nothing stored" must not undo a fresh pick.
                    avatarSelection = AvatarSelection.Unchosen
                }
            }
            .launchIn(viewModelScope)
    }

    fun onPlayerNameChanged(name: String) {
        playerName = name
        // Debounced: a raw DataStore edit{} on every keystroke would be a full-file
        // read/serialize/write per character for a value only the final result of matters.
        saveNameJob?.cancel()
        saveNameJob = viewModelScope.launch {
            delay(NAME_SAVE_DEBOUNCE_MS)
            appPrefs.setPlayerName(name)
        }
    }

    /** Takes effect immediately, before the write completes: the player may proceed straight to
     * Create/Join, which must already send this avatar. */
    fun onAvatarPicked(avatar: Avatar) {
        avatarSelection = AvatarSelection.Chosen(avatar)
        gameSession.recordLocalAvatar(avatar)
        viewModelScope.launch { appPrefs.setAvatar(avatar) }
    }

    private fun commitPlayerProfile() {
        gameSession.recordLocalPlayerName(playerName)
        (avatarSelection as? AvatarSelection.Chosen)?.let { gameSession.recordLocalAvatar(it.avatar) }
        gameSession.recordOpponentAvatar(null) // clear the previous match's opponent
    }

    fun prepareToHost() {
        commitPlayerProfile()
        gameSession.exitPracticeMode()
        activeGameConnection.selectNearby()
    }

    fun prepareToJoin() {
        commitPlayerProfile()
        gameSession.exitPracticeMode()
        // The joiner's real match length arrives later via the host's Hello — reset to the
        // constant default here so a value left over from a previous match (as either host or
        // joiner) can never be shown/used before that Hello lands, mirroring exitPracticeMode()
        // just above for the same "clear stale state from a prior session" reason.
        gameSession.recordMatchMaxHealth(GameConstants.MAX_PLAYER_HEALTH)
        activeGameConnection.selectNearby()
    }

    private companion object {
        const val NAME_SAVE_DEBOUNCE_MS = 500L
    }
}
