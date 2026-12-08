package com.tolstykh.blindduel.ui.result

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.DuelOutcome
import com.tolstykh.blindduel.game.GameConstants
import com.tolstykh.blindduel.ui.avatar.AnimatedAvatar
import com.tolstykh.blindduel.ui.avatar.AvatarMood
import com.tolstykh.blindduel.ui.components.LossFanfare
import com.tolstykh.blindduel.ui.components.VictoryBalloons
import com.tolstykh.blindduel.ui.theme.LocalDuelPalette

@Composable
fun ResultScreen(
    onRematch: () -> Unit,
    onQuit: () -> Unit,
    onWatchReplay: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel(),
) {
    LaunchedEffect(viewModel.rematchReady) {
        if (viewModel.rematchReady) onRematch()
    }
    LaunchedEffect(viewModel.sessionEnded) {
        if (viewModel.sessionEnded) onQuit()
    }

    val outcome = viewModel.outcome
    val palette = LocalDuelPalette.current
    val titleColor = when (outcome) {
        DuelOutcome.Win -> palette.self
        DuelOutcome.Loss -> MaterialTheme.colorScheme.error
        DuelOutcome.Draw -> palette.accent
        DuelOutcome.Ongoing -> MaterialTheme.colorScheme.onBackground
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Rises behind the title/buttons below (declared first = bottom of z-order) so a
        // balloon drifting behind a button never steals its tap, but still pops when tapped
        // anywhere else on screen — see VictoryBalloons' own doc.
        if (outcome == DuelOutcome.Win) {
            VictoryBalloons(
                modifier = Modifier.fillMaxSize(),
                onBalloonPopped = viewModel::onBalloonPopped,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                when (outcome) {
                    DuelOutcome.Loss -> LossFanfare(
                        avatar = viewModel.myAvatar,
                        modifier = Modifier.fillMaxSize(),
                        color = titleColor,
                        onExploded = viewModel::onLossExploded,
                    )
                    DuelOutcome.Win -> OutcomeHeadline(viewModel.myAvatar, AvatarMood.HAPPY, "You Win", titleColor)
                    DuelOutcome.Draw -> OutcomeHeadline(viewModel.myAvatar, AvatarMood.IDLE, "Draw", titleColor)
                    DuelOutcome.Ongoing -> {}
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 32.dp),
            ) {
                AnimatedAvatar(
                    avatar = viewModel.opponentAvatar,
                    compact = true,
                    modifier = Modifier.size(GameConstants.AVATAR_RESULT_OPPONENT_SIZE_DP.dp),
                )
                Text(
                    text = "vs ${viewModel.opponentName}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }

            Button(
                onClick = viewModel::onRematchClicked,
                enabled = !viewModel.sentRematch,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (viewModel.sentRematch) "Waiting for opponent…" else "Rematch") }

            if (viewModel.hasReplay) {
                TextButton(
                    onClick = onWatchReplay,
                    modifier = Modifier.padding(top = 12.dp),
                ) { Text("Watch Replay") }
            }

            TextButton(
                onClick = {
                    viewModel.onQuitClicked()
                    onQuit()
                },
                modifier = Modifier.padding(top = 12.dp),
            ) { Text("Quit to Menu") }
        }
    }
}

@Composable
private fun OutcomeHeadline(avatar: Avatar, mood: AvatarMood, title: String, titleColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedAvatar(avatar = avatar, mood = mood, modifier = Modifier.size(GameConstants.RESULT_AVATAR_SIZE_DP.dp * GameConstants.RESULT_AVATAR_BOUNDS_SCALE))
        Text(
            text = title,
            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
            color = titleColor,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}
