package com.tolstykh.blindduel.ui.avatar

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tolstykh.blindduel.data.Avatar
import com.tolstykh.blindduel.game.GameConstants

/** Bottom sheet showing every avatar alive and animating; tapping one picks it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarPickerSheet(selected: Avatar?, onPicked: (Avatar) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Text(
            text = "Choose your avatar",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = (GameConstants.AVATAR_PICKER_SIZE_DP + 16).dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Avatar.entries, key = { it.id }) { avatar ->
                AvatarCell(avatar = avatar, isSelected = avatar == selected, onClick = { onPicked(avatar) })
            }
        }
    }
}

@Composable
private fun AvatarCell(avatar: Avatar, isSelected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(shape)
            .border(2.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, shape)
            .selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton)
            .padding(8.dp),
    ) {
        AnimatedAvatar(avatar = avatar, modifier = Modifier.size(GameConstants.AVATAR_PICKER_SIZE_DP.dp))
        Text(avatar.displayName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
        Text(
            avatar.tagline,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            minLines = 2,
        )
    }
}
