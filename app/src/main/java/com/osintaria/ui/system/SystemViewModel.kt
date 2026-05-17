package com.osintaria.ui.system

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osintaria.data.repository.ConfigDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LlmVerbosity { MINIMAL, STANDARD, VERBOSE }

data class SystemConfig(
    val anonymousScan: Boolean = true,
    val localLlmProcessing: Boolean = true,
    val arHighPrecision: Boolean = false,
    val llmMemoryLimitGb: Float = 4.0f,
    val scanningSpeedMultiplier: Float = 1.0f,
    val matchThreshold: Float = 0.72f,
    val llmVerbosity: LlmVerbosity = LlmVerbosity.STANDARD,
    val incognitoMode: Boolean = false
)

data class SystemUiState(
    val config: SystemConfig = SystemConfig(),
    val isSaving: Boolean = false
)

@HiltViewModel
class SystemViewModel @Inject constructor(
    private val configDataStore: ConfigDataStore
) : ViewModel() {

    val state: StateFlow<SystemUiState> = configDataStore.config
        .map { SystemUiState(config = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SystemUiState()
        )

    private fun updateConfig(update: SystemConfig.() -> SystemConfig) {
        viewModelScope.launch {
            val currentConfig = state.value.config
            val newConfig = currentConfig.update()
            configDataStore.update(newConfig)
        }
    }

    fun toggleAnonymousScan() {
        updateConfig { copy(anonymousScan = !anonymousScan) }
    }

    fun toggleIncognitoMode() {
        updateConfig { copy(incognitoMode = !incognitoMode) }
    }

    fun toggleLocalLlmProcessing() {
        updateConfig { copy(localLlmProcessing = !localLlmProcessing) }
    }

    fun setMatchThreshold(threshold: Float) {
        updateConfig { copy(matchThreshold = threshold.coerceIn(0.5f, 0.95f)) }
    }

    fun setLlmVerbosity(verbosity: LlmVerbosity) {
        updateConfig { copy(llmVerbosity = verbosity) }
    }
}
