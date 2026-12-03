package com.example.equalizer

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import com.example.model.EqBandState
import com.example.model.EqPreset
import com.example.model.EqualizerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

class AudioEffectsManager {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var presetReverb: PresetReverb? = null
    private var currentSessionId: Int = 0

    private val tenBandFrequenciesHz = listOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)

    private var desiredEnabled: Boolean = false
    private var desiredTenBandMode: Boolean = false
    private var desiredBandLevelsMb: List<Int> = emptyList()
    private var desiredBassStrength: Int = 0
    private var desiredReverbPreset: Int = 0
    private var desiredPresetName: String = "Flat"
    private var customPresets: List<EqPreset> = emptyList()

    private val _state = MutableStateFlow(EqualizerState())
    val state: StateFlow<EqualizerState> = _state.asStateFlow()

    @Synchronized
    fun attachToAudioSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == currentSessionId) return
        releaseEffects()
        currentSessionId = audioSessionId

        var eqSupported = false
        var bassSupported = false
        var reverbSupported = false
        var hwBandCount = 5
        var minMb = -1500
        var maxMb = 1500
        val builtInPresets = mutableListOf<EqPreset>()

        try {
            val eq = Equalizer(0, audioSessionId)
            equalizer = eq
            eqSupported = true
            hwBandCount = eq.numberOfBands.toInt().coerceAtLeast(1)
            val range = eq.bandLevelRange
            minMb = range[0].toInt()
            maxMb = range[1].toInt()

            builtInPresets += EqPreset(
                name = "Flat",
                bandLevelsMb = List(hwBandCount) { 0 }
            )
            for (i in 0 until eq.numberOfPresets.toInt()) {
                val presetName = eq.getPresetName(i.toShort()).toString()
                eq.usePreset(i.toShort())
                val levels = (0 until hwBandCount).map { band -> eq.getBandLevel(band.toShort()).toInt() }
                builtInPresets += EqPreset(name = presetName, bandLevelsMb = levels)
            }
        } catch (_: Throwable) {
            eqSupported = false
        }

        try {
            val bass = BassBoost(0, audioSessionId)
            bassSupported = bass.strengthSupported
            bassBoost = bass
        } catch (_: Throwable) {
            bassSupported = false
        }

        try {
            val reverb = PresetReverb(0, audioSessionId)
            reverbSupported = true
            presetReverb = reverb
        } catch (_: Throwable) {
            reverbSupported = false
        }

        _state.update {
            it.copy(
                isHardwareSupported = eqSupported,
                isBassBoostSupported = bassSupported,
                isReverbSupported = reverbSupported,
                hardwareBandCount = hwBandCount,
                minLevelMb = minMb,
                maxLevelMb = maxMb,
                builtInPresets = builtInPresets,
                activeAudioSessionId = audioSessionId
            )
        }
        applyAllParametersToHardware()
    }

    @Synchronized
    fun applySavedPreferences(
        enabled: Boolean,
        tenBandMode: Boolean,
        presetName: String,
        bandLevelsMb: List<Int>,
        bassBoostStrength: Int,
        reverbPreset: Int,
        customPresetsList: List<EqPreset>
    ) {
        desiredEnabled = enabled
        desiredTenBandMode = tenBandMode
        desiredPresetName = presetName
        desiredBandLevelsMb = bandLevelsMb
        desiredBassStrength = bassBoostStrength.coerceIn(0, 1000)
        desiredReverbPreset = reverbPreset.coerceIn(0, 6)
        customPresets = customPresetsList
        applyAllParametersToHardware()
    }

    @Synchronized
    fun updateCustomPresets(presets: List<EqPreset>) {
        customPresets = presets
        _state.update { it.copy(customPresets = presets) }
    }

    @Synchronized
    fun setEnabled(enabled: Boolean) {
        desiredEnabled = enabled
        applyAllParametersToHardware()
    }

    @Synchronized
    fun setTenBandMode(tenBand: Boolean) {
        val currentBands = _state.value.bands
        desiredTenBandMode = tenBand
        val targetCount = if (tenBand) 10 else (_state.value.hardwareBandCount.coerceAtLeast(5))
        desiredBandLevelsMb = if (currentBands.size == targetCount) {
            currentBands.map { it.levelMb }
        } else if (tenBand && currentBands.isNotEmpty()) {
            resampleLevels(currentBands.map { it.levelMb }, 10)
        } else if (!tenBand && currentBands.isNotEmpty()) {
            resampleLevels(currentBands.map { it.levelMb }, targetCount)
        } else {
            List(targetCount) { 0 }
        }
        applyAllParametersToHardware()
    }

    @Synchronized
    fun setBandLevel(bandIndex: Int, levelMb: Int) {
        val current = _state.value
        val clamped = levelMb.coerceIn(current.minLevelMb, current.maxLevelMb)
        val count = if (desiredTenBandMode) 10 else current.hardwareBandCount.coerceAtLeast(1)
        val mutable = if (desiredBandLevelsMb.size == count) {
            desiredBandLevelsMb.toMutableList()
        } else {
            MutableList(count) { idx -> current.bands.getOrNull(idx)?.levelMb ?: 0 }
        }
        if (bandIndex in mutable.indices) {
            mutable[bandIndex] = clamped
            desiredBandLevelsMb = mutable
            desiredPresetName = "Custom"
            applyAllParametersToHardware()
        }
    }

    @Synchronized
    fun applyPreset(preset: EqPreset) {
        val count = if (desiredTenBandMode) 10 else _state.value.hardwareBandCount.coerceAtLeast(1)
        desiredPresetName = preset.name
        desiredBandLevelsMb = resampleLevels(preset.bandLevelsMb, count)
        if (preset.isCustom) {
            desiredBassStrength = preset.bassBoostStrength.coerceIn(0, 1000)
            desiredReverbPreset = preset.reverbPreset.coerceIn(0, 6)
        }
        applyAllParametersToHardware()
    }

    @Synchronized
    fun setBassBoost(strength: Int) {
        desiredBassStrength = strength.coerceIn(0, 1000)
        applyAllParametersToHardware()
    }

    @Synchronized
    fun setReverbPreset(preset: Int) {
        desiredReverbPreset = preset.coerceIn(0, 6)
        applyAllParametersToHardware()
    }

    @Synchronized
    fun resetToDefault() {
        desiredPresetName = "Flat"
        val count = if (desiredTenBandMode) 10 else _state.value.hardwareBandCount.coerceAtLeast(1)
        desiredBandLevelsMb = List(count) { 0 }
        desiredBassStrength = 0
        desiredReverbPreset = 0
        applyAllParametersToHardware()
    }

    private fun applyAllParametersToHardware() {
        val eq = equalizer
        val hwCount = _state.value.hardwareBandCount.coerceAtLeast(1)
        val minMb = _state.value.minLevelMb
        val maxMb = _state.value.maxLevelMb
        val displayCount = if (desiredTenBandMode) 10 else hwCount

        val normalizedDisplayLevels = if (desiredBandLevelsMb.size == displayCount) {
            desiredBandLevelsMb.map { it.coerceIn(minMb, maxMb) }
        } else if (desiredBandLevelsMb.isNotEmpty()) {
            resampleLevels(desiredBandLevelsMb, displayCount).map { it.coerceIn(minMb, maxMb) }
        } else {
            List(displayCount) { 0 }
        }
        desiredBandLevelsMb = normalizedDisplayLevels

        val hwLevels = if (desiredTenBandMode) {
            resampleLevels(normalizedDisplayLevels, hwCount)
        } else {
            normalizedDisplayLevels.take(hwCount)
        }

        if (eq != null) {
            runCatching {
                eq.enabled = desiredEnabled
                for (i in 0 until hwCount) {
                    val level = hwLevels.getOrElse(i) { 0 }.coerceIn(minMb, maxMb).toShort()
                    eq.setBandLevel(i.toShort(), level)
                }
            }
        }

        bassBoost?.let { bass ->
            runCatching {
                bass.enabled = desiredEnabled && desiredBassStrength > 0
                if (bass.strengthSupported) {
                    bass.setStrength(desiredBassStrength.toShort())
                }
            }
        }

        presetReverb?.let { reverb ->
            runCatching {
                reverb.enabled = desiredEnabled && desiredReverbPreset > 0
                reverb.preset = desiredReverbPreset.toShort()
            }
        }

        val bands = if (desiredTenBandMode) {
            tenBandFrequenciesHz.mapIndexed { idx, freq ->
                EqBandState(
                    index = idx,
                    centerFreqHz = freq,
                    levelMb = normalizedDisplayLevels.getOrElse(idx) { 0 }
                )
            }
        } else {
            (0 until hwCount).map { idx ->
                val centerHz = runCatching { (eq?.getCenterFreq(idx.toShort()) ?: 0) / 1000 }
                    .getOrDefault(defaultFiveBandFreq(idx))
                    .let { if (it <= 0) defaultFiveBandFreq(idx) else it }
                EqBandState(
                    index = idx,
                    centerFreqHz = centerHz,
                    levelMb = normalizedDisplayLevels.getOrElse(idx) { 0 }
                )
            }
        }

        _state.update {
            it.copy(
                isEnabled = desiredEnabled,
                isTenBandMode = desiredTenBandMode,
                bands = bands,
                bassBoostStrength = desiredBassStrength,
                reverbPreset = desiredReverbPreset,
                currentPresetName = desiredPresetName,
                customPresets = customPresets
            )
        }
    }

    private fun resampleLevels(source: List<Int>, targetSize: Int): List<Int> {
        if (source.isEmpty()) return List(targetSize) { 0 }
        if (source.size == targetSize) return source
        if (targetSize == 1) return listOf(source.average().roundToInt())

        return List(targetSize) { i ->
            val pos = i.toDouble() * (source.size - 1) / (targetSize - 1)
            val low = pos.toInt().coerceIn(0, source.lastIndex)
            val high = (low + 1).coerceIn(0, source.lastIndex)
            val fraction = pos - low
            (source[low] + (source[high] - source[low]) * fraction).roundToInt()
        }
    }

    private fun defaultFiveBandFreq(index: Int): Int {
        return when (index) {
            0 -> 60
            1 -> 230
            2 -> 910
            3 -> 3600
            else -> 14000
        }
    }

    @Synchronized
    fun releaseEffects() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { presetReverb?.release() }
        equalizer = null
        bassBoost = null
        presetReverb = null
        currentSessionId = 0
    }
}
