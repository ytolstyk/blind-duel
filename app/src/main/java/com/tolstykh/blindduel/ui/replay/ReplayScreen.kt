package com.tolstykh.blindduel.ui.replay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.GameConstants
import com.tolstykh.blindduel.ui.avatar.AvatarFrame
import com.tolstykh.blindduel.ui.avatar.AvatarMood
import com.tolstykh.blindduel.ui.avatar.AvatarScratch
import com.tolstykh.blindduel.ui.avatar.avatarRimColor
import com.tolstykh.blindduel.ui.avatar.avatarTimeMs
import com.tolstykh.blindduel.ui.avatar.drawAvatar
import com.tolstykh.blindduel.ui.avatar.rememberAvatarClock
import com.tolstykh.blindduel.ui.avatar.rememberAvatarSeed
import com.tolstykh.blindduel.ui.avatar.rememberOpponentRingEffect
import com.tolstykh.blindduel.ui.components.LabeledHealthDots
import com.tolstykh.blindduel.ui.theme.DuelIncomingDanger
import com.tolstykh.blindduel.ui.theme.LocalDuelPalette

/**
 * Zoomed-out top-down replay of a finished duel (see [ReplayViewModel]): both players' avatars
 * moving through real 2D space, each with a wedge pointing the way they faced, plus hit flashes and a live health readout synced to playback position.
 * Play/Pause + restart only, real-time speed — no scrubber (matches are short, and a scrubber
 * is unnecessary UI surface for v1).
 */
@Composable
fun ReplayScreen(onExit: () -> Unit, viewModel: ReplayViewModel = hiltViewModel()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = "Replay", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onExit) { Text("Close") }
        }

        Text(
            text = "Approximate paths from each phone's motion sensors — not GPS-accurate.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (viewModel.wasTruncated) {
            Text(
                text = "Replay ends early — this match ran long.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        ReplayCanvas(viewModel = viewModel, modifier = Modifier.weight(1f).fillMaxWidth())

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = viewModel::togglePlayPause) {
                Text(if (viewModel.isPlaying) "Pause" else "Play")
            }
            OutlinedButton(onClick = viewModel::restart) { Text("Restart") }
        }
    }
}

// playbackPositionMs ticks at up to ~8Hz — isolated into its own composable for exactly the
// same recomposition-isolation reason as DuelReloadRing in DuelScreen.kt, including the small
// duration-label Text and health dots that also depend on it, so none of that churn forces
// ReplayScreen's own body (with its rarely-changing Play/Pause button) to recompose.
@Composable
private fun ReplayCanvas(viewModel: ReplayViewModel, modifier: Modifier = Modifier) {
    val tMs = viewModel.playbackPositionMs
    val localPos = viewModel.localPositionAt(tMs)
    val opponentPos = viewModel.opponentPositionAt(tMs)
    val localHeading = viewModel.localHeadingAt(tMs)
    val opponentHeading = viewModel.opponentHeadingAt(tMs)
    val myHealth = viewModel.myHealthAt(tMs)
    val opponentHealth = viewModel.opponentHealthAt(tMs)
    val myFlashAlpha = flashAlpha(tMs, viewModel.myHitFlashAtMs)
    val opponentFlashAlpha = flashAlpha(tMs, viewModel.opponentHitFlashAtMs)
    val scale = viewModel.scalePxPerMeter

    val selfColor = LocalDuelPalette.current.self
    val rimColor = avatarRimColor()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onBackground)
    val textMeasurer = rememberTextMeasurer()
    val youLabel = remember(textMeasurer, labelStyle) { textMeasurer.measure("YOU", labelStyle) }
    val opponentRingEffect = rememberOpponentRingEffect()
    // Avatars idle on the real frame clock (read only while drawing), so they keep breathing while
    // playback is paused; what happens to them — position, heading, hits — follows playback time.
    val avatarClock = rememberAvatarClock()
    val localToken = rememberReplayToken(viewModel.localAvatar)
    val opponentToken = rememberReplayToken(viewModel.opponentAvatar)
    val wedge = remember { Path() }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                // Its own layer: the avatar clock redraws this every frame, even while paused.
                .graphicsLayer()
                .onSizeChanged { size -> viewModel.setCanvasSize(size.width.toFloat(), size.height.toFloat()) },
        ) {
            if (scale <= 0f) return@Canvas
            val center = Offset(size.width / 2f, size.height / 2f)
            val localCenter = viewModel.worldToScreenOffsetPx(localPos, center)
            drawPlayerToken(
                token = localToken,
                clockMs = avatarClock.value,
                rimColor = rimColor,
                centerPx = localCenter,
                headingDegrees = localHeading,
                sideColor = selfColor,
                ringEffect = null,
                flashAlpha = myFlashAlpha,
                wedge = wedge,
            )
            drawPlayerToken(
                token = opponentToken,
                clockMs = avatarClock.value,
                rimColor = rimColor,
                centerPx = viewModel.worldToScreenOffsetPx(opponentPos, center),
                headingDegrees = opponentHeading,
                sideColor = DuelIncomingDanger,
                ringEffect = opponentRingEffect,
                flashAlpha = opponentFlashAlpha,
                wedge = wedge,
            )
            // Drawn after both tokens so overlapping players can't hide which one is you.
            val ringRadius = (GameConstants.REPLAY_AVATAR_RADIUS_DP + GameConstants.REPLAY_RING_GAP_DP).dp.toPx()
            drawText(youLabel, topLeft = Offset(localCenter.x - youLabel.size.width / 2f, localCenter.y + ringRadius))
        }

        LabeledHealthDots(
            label = viewModel.localPlayerName.uppercase(),
            remainingHealth = myHealth,
            dotColor = selfColor,
            maxHealth = viewModel.matchMaxHealth,
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
        )
        LabeledHealthDots(
            label = viewModel.opponentName.uppercase(),
            remainingHealth = opponentHealth,
            dotColor = DuelIncomingDanger,
            horizontalAlignment = Alignment.End,
            maxHealth = viewModel.matchMaxHealth,
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
        )

        Text(
            text = "${formatMs(tMs)} / ${formatMs(viewModel.totalDurationMs)}",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
        )
    }
}

/** One player's on-canvas avatar identity, with its own draw scratch. */
private class ReplayToken(val avatar: Avatar, val seed: Int) {
    val scratch = AvatarScratch()
}

@Composable
private fun rememberReplayToken(avatar: Avatar): ReplayToken {
    val seed = rememberAvatarSeed()
    return remember(avatar, seed) { ReplayToken(avatar, seed) }
}

/** A player on the replay map: a wedge outside the avatar pointing along [headingDegrees], a ring in
 * the side's color ([ringEffect] dashes the opponent's) and the upright avatar, which flashes while
 * [flashAlpha] > 0 (a hit just landed on this side — see [flashAlpha]'s own doc for why this is a
 * pure derived value rather than a reused live-duel Animatable). */
private fun DrawScope.drawPlayerToken(
    token: ReplayToken,
    clockMs: Long,
    rimColor: Color,
    centerPx: Offset,
    headingDegrees: Float,
    sideColor: Color,
    ringEffect: PathEffect?,
    flashAlpha: Float,
    wedge: Path,
) {
    val avatarRadius = GameConstants.REPLAY_AVATAR_RADIUS_DP.dp.toPx()
    val ringRadius = avatarRadius + GameConstants.REPLAY_RING_GAP_DP.dp.toPx()
    val wedgeLength = GameConstants.REPLAY_HEADING_WEDGE_LENGTH_DP.dp.toPx()
    rotate(degrees = headingDegrees, pivot = centerPx) {
        val base = centerPx.y - ringRadius - 2.dp.toPx()
        wedge.reset()
        wedge.moveTo(centerPx.x, base - wedgeLength)
        wedge.lineTo(centerPx.x - wedgeLength * 0.7f, base)
        wedge.lineTo(centerPx.x + wedgeLength * 0.7f, base)
        wedge.close()
        drawPath(wedge, sideColor)
    }
    drawCircle(
        color = sideColor,
        radius = ringRadius,
        center = centerPx,
        style = Stroke(width = 2.dp.toPx(), pathEffect = ringEffect),
    )
    val frame = AvatarFrame(
        timeMs = avatarTimeMs(clockMs, token.seed),
        seed = token.seed,
        look = Offset.Zero,
        mood = AvatarMood.IDLE,
        compact = true,
        hit = flashAlpha,
        rim = rimColor,
    )
    drawAvatar(token.avatar, frame, centerPx, avatarRadius, token.scratch)
}

/** Replay's hit-flash progress must be a pure function of the virtual playback clock
 * ([tMs]/[flashAtMs]), not a reused live-duel `Animatable`/`tween` — the live idiom is driven by
 * Compose's real frame clock, so pausing replay wouldn't pause an in-flight `tween()`-driven
 * flash, since nothing would tie its progress to [ReplayViewModel.playbackPositionMs]. Returns 0
 * (no flash) before [flashAtMs] or once [GameConstants.DAMAGE_FLASH_DURATION_MS] has elapsed. */
private fun flashAlpha(tMs: Long, flashAtMs: Long?): Float {
    if (flashAtMs == null || tMs < flashAtMs) return 0f
    val elapsedMs = tMs - flashAtMs
    if (elapsedMs > GameConstants.DAMAGE_FLASH_DURATION_MS) return 0f
    return 1f - (elapsedMs.toFloat() / GameConstants.DAMAGE_FLASH_DURATION_MS)
}

private fun formatMs(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
