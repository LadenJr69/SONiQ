package com.example

import android.app.Application
import com.example.data.SettingsDataStore
import com.example.database.CadenceDatabase
import com.example.equalizer.AudioEffectsManager
import com.example.model.SleepTimerState
import com.example.player.PlayerController
import com.example.repository.MusicRepository
import com.example.scanner.MediaStoreScanner
import com.example.service.SleepTimerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class CadenceApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var database: CadenceDatabase
        private set
    lateinit var settingsDataStore: SettingsDataStore
        private set
    lateinit var scanner: MediaStoreScanner
        private set
    lateinit var audioEffectsManager: AudioEffectsManager
        private set
    lateinit var repository: MusicRepository
        private set
    lateinit var playerController: PlayerController
        private set

    var sleepTimerController: SleepTimerController? = null
        private set

    private val _sleepTimerState = MutableStateFlow(SleepTimerState())
    val sleepTimerState: StateFlow<SleepTimerState> = _sleepTimerState.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        database = CadenceDatabase.getInstance(this)
        settingsDataStore = SettingsDataStore(this)
        scanner = MediaStoreScanner(this)
        audioEffectsManager = AudioEffectsManager()
        repository = MusicRepository(
            context = this,
            database = database,
            scanner = scanner,
            settings = settingsDataStore
        )
        playerController = PlayerController(this, settingsDataStore)

        // Sync saved EQ settings into AudioEffectsManager whenever preferences or custom presets update
        appScope.launch {
            runCatching {
                combine(
                    repository.preferences,
                    repository.customEqPresets
                ) { prefs, customPresets ->
                    prefs to customPresets
                }.collectLatest { (prefs, customPresets) ->
                    audioEffectsManager.applySavedPreferences(
                        enabled = prefs.eqEnabled,
                        tenBandMode = prefs.eqTenBandMode,
                        presetName = prefs.eqPresetName,
                        bandLevelsMb = prefs.eqBandLevelsMb,
                        bassBoostStrength = prefs.eqBassBoostStrength,
                        reverbPreset = prefs.eqReverbPreset,
                        customPresetsList = customPresets
                    )
                }
            }
        }
    }

    fun bindSleepTimerController(controller: SleepTimerController) {
        sleepTimerController = controller
        appScope.launch {
            controller.state.collectLatest { state ->
                _sleepTimerState.value = state
            }
        }
    }
}
