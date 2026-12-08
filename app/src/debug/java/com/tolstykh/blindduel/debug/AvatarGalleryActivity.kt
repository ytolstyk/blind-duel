package com.tolstykh.blindduel.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.data.ColorTheme
import com.tolstykh.blindduel.ui.avatar.AnimatedAvatar
import com.tolstykh.blindduel.ui.avatar.AvatarMood
import com.tolstykh.blindduel.ui.theme.BlindDuelTheme

/**
 * Debug-only: all avatars at once, each inside a circle marking the bounds it must stay within.
 * Intent extras: `mood` (IDLE/NERVOUS/HAPPY/DIZZY), `theme` (a ColorTheme name), `dark` (boolean),
 * `compact` (boolean), `size` (int dp).
 */
class AvatarGalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mood = AvatarMood.entries.firstOrNull { it.name == intent.getStringExtra("mood") } ?: AvatarMood.IDLE
        val theme = ColorTheme.entries.firstOrNull { it.name == intent.getStringExtra("theme") } ?: ColorTheme.NEBULA
        val dark = intent.getBooleanExtra("dark", true)
        val compact = intent.getBooleanExtra("compact", false)
        val sizeDp = intent.getIntExtra("size", 150).coerceIn(1, 150)
        setContent {
            BlindDuelTheme(darkTheme = dark, colorTheme = theme) {
                Column(
                    modifier = Modifier.fillMaxSize().systemBarsPadding().padding(8.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Avatar.entries.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            pair.forEach { avatar ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AnimatedAvatar(
                                        avatar = avatar,
                                        mood = mood,
                                        compact = compact,
                                        modifier = Modifier
                                            .size(sizeDp.dp * 0.9f)
                                            .border(1.dp, Color.Gray.copy(alpha = 0.35f), CircleShape),
                                    )
                                    Text(avatar.displayName, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
