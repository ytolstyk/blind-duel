package com.tolstykh.blindduel.ui.mainmenu

import android.content.Intent
import android.net.Uri
import android.provider.Settings as SystemSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tolstykh.blindduel.game.GameConstants
import com.tolstykh.blindduel.permission.GamePermissions
import com.tolstykh.blindduel.ui.avatar.AnimatedAvatar
import com.tolstykh.blindduel.ui.avatar.AvatarPickerSheet
import com.tolstykh.blindduel.ui.components.ParticleField
import com.tolstykh.blindduel.ui.theme.LocalDuelPalette
import com.tolstykh.blindduel.ui.theme.paletteColor

private enum class PendingAction { Create, Join }

@Composable
fun MainMenuScreen(
    onNavigateToCreate: () -> Unit,
    onNavigateToJoin: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: MainMenuViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<PendingAction?>(null) }
    var showAvatarPicker by rememberSaveable { mutableStateOf(false) }
    // The Create/Join tap that is waiting on a first avatar pick. Separate from pendingAction,
    // which belongs to the in-flight permission request.
    var actionAwaitingAvatar by rememberSaveable { mutableStateOf<PendingAction?>(null) }
    val selection = viewModel.avatarSelection
    val chosenAvatar = (selection as? AvatarSelection.Chosen)?.avatar

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val action = pendingAction
        pendingAction = null
        if (action == null) return@rememberLauncherForActivityResult
        val hardRequired = GamePermissions.hardRequired(includeCamera = action == PendingAction.Join)
        val granted = hardRequired.all { results[it] == true }
        if (granted) {
            when (action) {
                PendingAction.Create -> {
                    viewModel.prepareToHost()
                    onNavigateToCreate()
                }
                PendingAction.Join -> {
                    viewModel.prepareToJoin()
                    onNavigateToJoin()
                }
            }
        } else {
            permissionDenied = true
        }
    }

    fun requestAndProceed(action: PendingAction) {
        permissionDenied = false
        pendingAction = action
        val includeCamera = action == PendingAction.Join
        permissionLauncher.launch(GamePermissions.required(includeCamera).toTypedArray())
    }

    fun onDuelButton(action: PendingAction) {
        if (chosenAvatar == null) {
            actionAwaitingAvatar = action
            showAvatarPicker = true
        } else {
            requestAndProceed(action)
        }
    }

    ParticleField(
        // Its own layer, so the drifting backdrop doesn't re-record the menu every frame.
        modifier = Modifier.fillMaxSize().graphicsLayer(),
        particleColor = viewModel.particleTheme.paletteColor(LocalDuelPalette.current),
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        val viewportHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                // Centered while it fits, scrollable once it doesn't (small screens, keyboard up).
                .heightIn(min = viewportHeight)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(text = "BlindDuel", style = MaterialTheme.typography.headlineMedium)

            AvatarHero(
                selection = selection,
                onClick = { showAvatarPicker = true },
                modifier = Modifier.padding(top = 16.dp),
            )

            OutlinedTextField(
                value = viewModel.playerName,
                onValueChange = viewModel::onPlayerNameChanged,
                label = { Text("Your name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 24.dp),
            )

            Button(
                onClick = { onDuelButton(PendingAction.Create) },
                enabled = selection != AvatarSelection.Loading,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Create Duel") }

            Button(
                onClick = { onDuelButton(PendingAction.Join) },
                enabled = selection != AvatarSelection.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            ) { Text("Join Duel") }

            if (permissionDenied) {
                Text(
                    text = "BlindDuel needs Bluetooth/Nearby permissions (and camera, to join) to connect.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp),
                )
                TextButton(onClick = { context.openAppSettings() }) { Text("Open Settings") }
            }
        }

        // After the scrolling column so it stays on top of it, and tappable.
        IconButton(
            onClick = onNavigateToSettings,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
        ) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings")
        }
    }

    if (showAvatarPicker) {
        AvatarPickerSheet(
            selected = chosenAvatar,
            onPicked = { avatar ->
                viewModel.onAvatarPicked(avatar)
                showAvatarPicker = false
                actionAwaitingAvatar?.let { requestAndProceed(it) }
                actionAwaitingAvatar = null
            },
            onDismiss = {
                showAvatarPicker = false
                actionAwaitingAvatar = null
            },
        )
    }
}

/** The player's avatar, large and alive; tapping it opens the picker. */
@Composable
private fun AvatarHero(selection: AvatarSelection, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val avatar = (selection as? AvatarSelection.Chosen)?.avatar
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(
            enabled = selection != AvatarSelection.Loading,
            onClickLabel = "Choose avatar",
            onClick = onClick,
        ),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(GameConstants.AVATAR_MENU_SIZE_DP.dp)) {
            if (avatar != null) {
                AnimatedAvatar(avatar = avatar, modifier = Modifier.fillMaxSize())
            } else if (selection == AvatarSelection.Unchosen) {
                Text("?", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        Text(
            text = if (avatar != null) "${avatar.displayName} · tap to change" else "Tap to choose your avatar",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

private fun android.content.Context.openAppSettings() {
    startActivity(
        Intent(SystemSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)),
    )
}
