package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.EqPreset
import com.example.model.EqualizerState
import com.example.ui.theme.CadenceMonoStyle
import com.example.utils.FormatUtils
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EqualizerScreen(
    state: EqualizerState,
    onBack: () -> Unit,
    onSetEnabled: (Boolean) -> Unit,
    onSetTenBandMode: (Boolean) -> Unit,
    onSetBandLevel: (Int, Int) -> Unit,
    onApplyPreset: (EqPreset) -> Unit,
    onSaveCustomPreset: (String) -> Unit,
    onDeleteCustomPreset: (String) -> Unit,
    onSetBassBoost: (Int) -> Unit,
    onSetReverbPreset: (Int) -> Unit,
    onReset: () -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    var showSaveDialog by remember { mutableStateOf(false) }
    val reverbLabels = remember {
        listOf("None", "Small Room", "Medium Room", "Large Room", "Medium Hall", "Large Hall", "Plate")
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 20.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("eq_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = cs.primary)
                Spacer(Modifier.width(8.dp))
                Text("Audio Equalizer", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onReset, modifier = Modifier.testTag("eq_reset_button")) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset equalizer")
                }
                Switch(
                    checked = state.isEnabled,
                    onCheckedChange = onSetEnabled,
                    enabled = state.isHardwareSupported,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("eq_master_switch")
                )
            }
        }

        // Hardware Status Banner
        item {
            val statusText = when {
                state.activeAudioSessionId <= 0 -> "Start playing a track to attach Android AudioEffect to ExoPlayer's live audio session."
                !state.isHardwareSupported -> "This device / audio output does not expose a hardware Equalizer AudioEffect."
                else -> "Hardware AudioEffect active (Session #${state.activeAudioSessionId} • ${state.hardwareBandCount} native DSP bands)"
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (state.isHardwareSupported && state.activeAudioSessionId > 0) {
                    cs.primaryContainer.copy(alpha = 0.35f)
                } else {
                    cs.surfaceVariant.copy(alpha = 0.7f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(statusText, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                }
            }
        }

        // 5-Band vs 10-Band Mode Selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                    SegmentedButton(
                        selected = !state.isTenBandMode,
                        onClick = { onSetTenBandMode(false) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("eq_mode_5band")
                    ) { Text("5-Band") }
                    SegmentedButton(
                        selected = state.isTenBandMode,
                        onClick = { onSetTenBandMode(true) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("eq_mode_10band")
                    ) { Text("10-Band") }
                }
                Spacer(Modifier.width(10.dp))
                OutlinedButton(
                    onClick = { showSaveDialog = true },
                    enabled = state.isHardwareSupported,
                    modifier = Modifier.testTag("eq_save_preset_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save")
                }
            }
        }

        // Band Sliders Deck
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cs.surfaceContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, cs.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                if (state.bands.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Play any track to initialize equalizer frequency bands",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.bands, key = { it.index }) { band ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(if (state.isTenBandMode) 56.dp else 64.dp)
                            ) {
                                Text(
                                    text = FormatUtils.formatDecibelsFromMb(band.levelMb),
                                    style = CadenceMonoStyle,
                                    color = if (state.isEnabled) cs.primary else cs.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                VerticalSlider(
                                    value = band.levelMb.toFloat(),
                                    valueRange = state.minLevelMb.toFloat()..state.maxLevelMb.toFloat(),
                                    enabled = state.isHardwareSupported && state.isEnabled,
                                    onValueChange = { onSetBandLevel(band.index, it.roundToInt()) },
                                    modifier = Modifier
                                        .height(170.dp)
                                        .testTag("eq_band_slider_${band.index}")
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = FormatUtils.formatFrequencyHz(band.centerFreqHz),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Presets Section
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text("Built-in Presets", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.builtInPresets.forEach { preset ->
                        FilterChip(
                            selected = state.currentPresetName == preset.name,
                            onClick = { onApplyPreset(preset) },
                            enabled = state.isHardwareSupported,
                            label = { Text(preset.name) }
                        )
                    }
                }

                if (state.customPresets.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text("Custom Presets", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.customPresets.forEach { preset ->
                            InputChip(
                                selected = state.currentPresetName == preset.name,
                                onClick = { onApplyPreset(preset) },
                                enabled = state.isHardwareSupported,
                                label = { Text(preset.name) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Delete ${preset.name}",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onDeleteCustomPreset(preset.name) }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bass Boost & Reverb Section (only active when hardware supported)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cs.surfaceContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, cs.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bass Enhancement", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (state.isBassBoostSupported) "${state.bassBoostStrength / 10}%" else "Unsupported",
                            style = CadenceMonoStyle,
                            color = if (state.isBassBoostSupported) cs.primary else cs.onSurfaceVariant
                        )
                    }
                    if (state.isBassBoostSupported) {
                        Slider(
                            value = state.bassBoostStrength.toFloat(),
                            onValueChange = { onSetBassBoost(it.roundToInt()) },
                            valueRange = 0f..1000f,
                            enabled = state.isEnabled,
                            modifier = Modifier.testTag("eq_bass_boost_slider")
                        )
                    } else {
                        Text(
                            text = "BassBoost AudioEffect is not available on this audio session.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Acoustic Reverb", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    if (state.isReverbSupported) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            reverbLabels.forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = state.reverbPreset == idx,
                                    onClick = { onSetReverbPreset(idx) },
                                    enabled = state.isEnabled,
                                    label = { Text(label) }
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "PresetReverb AudioEffect is not supported on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var presetName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Custom EQ Preset") },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    label = { Text("Preset name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCustomPreset(presetName)
                        showSaveDialog = false
                    },
                    enabled = presetName.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun VerticalSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        enabled = enabled,
        modifier = modifier
            .graphicsLayer {
                rotationZ = 270f
                transformOrigin = TransformOrigin(0f, 0f)
            }
            .layout { measurable, constraints ->
                val placeable = measurable.measure(
                    Constraints(
                        minWidth = constraints.minHeight,
                        maxWidth = constraints.maxHeight,
                        minHeight = constraints.minWidth,
                        maxHeight = constraints.maxHeight
                    )
                )
                layout(placeable.height, placeable.width) {
                    placeable.place(-placeable.width, 0)
                }
            }
    )
}
