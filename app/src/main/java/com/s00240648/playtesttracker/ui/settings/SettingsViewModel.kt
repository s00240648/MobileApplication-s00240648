package com.s00240648.playtesttracker.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.s00240648.playtesttracker.data.AppSettings
import com.s00240648.playtesttracker.data.SettingsRepository
import com.s00240648.playtesttracker.data.ThemeMode
import com.s00240648.playtesttracker.work.WorkScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val digestWorkState: String = "",
    val lastDigestCount: Int? = null,
    val currentLux: Float = 0f,
    val currentGForce: Float = 0f
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val appContext: Context
) : ViewModel() {

    private val _digestState = MutableStateFlow("")
    private val _lastCount = MutableStateFlow<Int?>(null)
    private val _lux = MutableStateFlow(0f)
    private val _gForce = MutableStateFlow(0f)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        _digestState,
        _lastCount,
        _lux
    ) { settings, digestState, count, lux ->
        SettingsUiState(
            settings = settings,
            digestWorkState = digestState,
            lastDigestCount = count,
            currentLux = lux,
            currentGForce = _gForce.value
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setThemeMode(mode: ThemeMode) {
        settingsRepository.setThemeMode(mode)
    }

    fun toggleShake(enabled: Boolean) {
        settingsRepository.setShakeEnabled(enabled)
    }

    fun toggleDigest(enabled: Boolean) {
        settingsRepository.setDigestEnabled(enabled)
        if (enabled) {
            WorkScheduler.scheduleDaily(appContext)
        } else {
            WorkScheduler.cancelDaily(appContext)
        }
    }

    fun runDigestNow() {
        val id = WorkScheduler.runNow(appContext)
        _digestState.value = "ENQUEUED"

        viewModelScope.launch {
            WorkManager.getInstance(appContext).getWorkInfoByIdFlow(id).collect { info ->
                if (info != null) {
                    _digestState.value = info.state.name
                    if (info.state == WorkInfo.State.SUCCEEDED) {
                        _lastCount.value = info.outputData.getInt("count", 0)
                    }
                }
            }
        }
    }

    fun updateLux(lux: Float) {
        _lux.value = lux
    }

    fun updateGForce(gForce: Float) {
        _gForce.value = gForce
    }
}
