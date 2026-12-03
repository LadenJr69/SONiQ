package com.example.service

import com.example.model.SleepTimerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SleepTimerController(
    private val scope: CoroutineScope,
    private val onTimerFinished: () -> Unit
) {
    private val _state = MutableStateFlow(SleepTimerState())
    val state: StateFlow<SleepTimerState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var endElapsedRealtimeMs: Long = 0L

    fun startTimer(durationMinutes: Int, stopAfterCurrentTrack: Boolean = false) {
        val totalMs = (durationMinutes.coerceIn(1, 360)) * 60_000L
        timerJob?.cancel()
        endElapsedRealtimeMs = android.os.SystemClock.elapsedRealtime() + totalMs
        _state.value = SleepTimerState(
            isActive = true,
            remainingMs = totalMs,
            totalMs = totalMs,
            stopAfterCurrentTrack = stopAfterCurrentTrack
        )
        timerJob = scope.launch {
            while (true) {
                val remaining = (endElapsedRealtimeMs - android.os.SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                if (remaining <= 0L) {
                    _state.value = SleepTimerState(
                        isActive = false,
                        remainingMs = 0L,
                        totalMs = 0L,
                        stopAfterCurrentTrack = stopAfterCurrentTrack
                    )
                    onTimerFinished()
                    break
                }
                _state.value = _state.value.copy(
                    isActive = true,
                    remainingMs = remaining
                )
                delay(500L)
            }
        }
    }

    fun setStopAfterCurrentTrack(enabled: Boolean) {
        _state.value = _state.value.copy(stopAfterCurrentTrack = enabled)
    }

    fun resetTimer() {
        val total = _state.value.totalMs
        if (total > 0L) {
            val mins = (total / 60_000L).toInt().coerceAtLeast(1)
            startTimer(mins, _state.value.stopAfterCurrentTrack)
        }
    }

    fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        _state.value = SleepTimerState()
    }
}
