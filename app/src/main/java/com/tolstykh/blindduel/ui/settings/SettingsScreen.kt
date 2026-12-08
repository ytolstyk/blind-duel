package com.tolstykh.blindduel.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import com.tolstykh.blindduel.data.ColorTheme
import com.tolstykh.blindduel.ui.theme.duelBackdrop
import com.tolstykh.blindduel.ui.theme.palette
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tolstykh.blindduel.data.ParticleTheme
import com.tolstykh.blindduel.data.TrailTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBackPressed: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackPressed) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Settings", style = MaterialTheme.typography.headlineMedium)
        }

        SettingsSectionHeader("Appearance")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Dark mode", style = MaterialTheme.typography.bodyLarge)
            Switch(checked = viewModel.isDarkMode, onCheckedChange = viewModel::onDarkModeChanged)
        }

        Text("Color scheme", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 8.dp))
        ColorSchemePicker(
            selected = viewModel.colorTheme,
            dark = viewModel.isDarkMode,
            onSelected = viewModel::onColorThemeSelected,
        )

        SettingsSectionHeader("Audio")
        LabeledPercentSlider(
            label = "Sound volume",
            percent = viewModel.soundVolume,
            onPercentChanged = viewModel::onSoundVolumeChanged,
        )

        SettingsSectionHeader("Haptics")
        LabeledPercentSlider(
            label = "Haptic intensity",
            percent = viewModel.hapticIntensity,
            onPercentChanged = viewModel::onHapticIntensityChanged,
        )

        SettingsSectionHeader("Screen shake")
        LabeledPercentSlider(
            label = "Shake intensity",
            percent = viewModel.shakeIntensity,
            onPercentChanged = viewModel::onShakeIntensityChanged,
            // Allows a punchier-than-default option, not just a dampener.
            maxPercent = 200,
        )

        SettingsSectionHeader("Trail theme")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TrailTheme.entries.forEach { theme ->
                FilterChip(
                    selected = viewModel.trailTheme == theme,
                    onClick = { viewModel.onTrailThemeSelected(theme) },
                    label = { Text(theme.displayName) },
                )
            }
        }

        SettingsSectionHeader("Particle theme")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ParticleTheme.entries.forEach { theme ->
                FilterChip(
                    selected = viewModel.particleTheme == theme,
                    onClick = { viewModel.onParticleThemeSelected(theme) },
                    label = { Text(theme.displayName) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSchemePicker(selected: ColorTheme, dark: Boolean, onSelected: (ColorTheme) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.selectableGroup(),
    ) {
        ColorTheme.entries.forEach { theme ->
            ColorSchemeSwatch(theme = theme, dark = dark, isSelected = theme == selected, onClick = { onSelected(theme) })
        }
    }
}

/** A round preview of one scheme: its backdrop, with a dot each for its accent and "you" colors. */
@Composable
private fun ColorSchemeSwatch(theme: ColorTheme, dark: Boolean, isSelected: Boolean, onClick: () -> Unit) {
    val preview = theme.palette(dark)
    val ringColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton),
    ) {
        Canvas(
            Modifier
                .size(56.dp)
                .clip(CircleShape)
                .duelBackdrop(preview)
                .border(if (isSelected) 3.dp else 1.dp, ringColor, CircleShape),
        ) {
            drawCircle(preview.accent, radius = size.width * 0.17f, center = Offset(size.width * 0.35f, size.height * 0.42f))
            drawCircle(preview.self, radius = size.width * 0.13f, center = Offset(size.width * 0.66f, size.height * 0.62f))
        }
        Text(theme.displayName, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp),
    )
    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
}

@Composable
private fun LabeledPercentSlider(
    label: String,
    percent: Int,
    onPercentChanged: (Int) -> Unit,
    maxPercent: Int = 100,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text("$percent%", style = MaterialTheme.typography.bodyLarge)
    }
    Slider(
        value = percent.toFloat(),
        onValueChange = { onPercentChanged(it.toInt()) },
        valueRange = 0f..maxPercent.toFloat(),
    )
}
