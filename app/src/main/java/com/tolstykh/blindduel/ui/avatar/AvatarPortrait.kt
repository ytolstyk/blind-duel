package com.tolstykh.blindduel.ui.avatar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tolstykh.blindduel.data.Avatar

private val RING_WIDTH = 3.dp
private val RING_PADDING = 8.dp
private val DASH_ON = 9.dp
private val DASH_OFF = 6.dp

/** The ring pattern that marks the opponent — a shape cue, so it still reads when both players
 * picked the same avatar and the scheme's two side colors are close. */
@Composable
fun rememberOpponentRingEffect(): PathEffect {
    val density = LocalDensity.current
    return remember(density) {
        with(density) { PathEffect.dashPathEffect(floatArrayOf(DASH_ON.toPx(), DASH_OFF.toPx())) }
    }
}

/** An avatar inside a side ring (solid for you, dashed for the opponent) with a name beneath. */
@Composable
fun AvatarPortrait(
    avatar: Avatar,
    ringColor: Color,
    isOpponent: Boolean,
    avatarSize: Dp,
    label: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val dashes = rememberOpponentRingEffect()
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(avatarSize + RING_PADDING * 2)) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    color = ringColor,
                    radius = size.minDimension / 2f - RING_WIDTH.toPx(),
                    style = Stroke(width = RING_WIDTH.toPx(), pathEffect = if (isOpponent) dashes else null),
                )
            }
            AnimatedAvatar(avatar = avatar, compact = compact, modifier = Modifier.size(avatarSize))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}
