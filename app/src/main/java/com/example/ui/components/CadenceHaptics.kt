package com.example.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.annotation.VisibleForTesting

/**
 * Tactile haptic feedback helpers mapped to distinct Android HapticFeedbackConstants
 * for playback transport, track skipping, and mode toggles.
 */
object CadenceHaptics {

    @VisibleForTesting
    internal var testObserver: ((Int) -> Unit)? = null

    fun performPlayPauseToggle(view: View, isCurrentlyPlaying: Boolean) {
        val constant = if (!isCurrentlyPlaying) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.CONTEXT_CLICK
            }
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        dispatch(view, constant)
    }

    fun performTrackSkip(view: View) {
        dispatch(view, HapticFeedbackConstants.VIRTUAL_KEY)
    }

    fun performModeToggle(view: View) {
        dispatch(view, HapticFeedbackConstants.CONTEXT_CLICK)
    }

    private fun dispatch(view: View, constant: Int) {
        testObserver?.invoke(constant)
        view.performHapticFeedback(constant)
    }
}
