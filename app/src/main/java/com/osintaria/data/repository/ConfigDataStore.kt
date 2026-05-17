package com.osintaria.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.osintaria.ui.system.LlmVerbosity
import com.osintaria.ui.system.SystemConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "system_config")

@Singleton
class ConfigDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    private val anonymousScanKey = booleanPreferencesKey("anonymous_scan")
    private val localLlmProcessingKey = booleanPreferencesKey("local_llm_processing")
    private val arHighPrecisionKey = booleanPreferencesKey("ar_high_precision")
    private val llmMemoryLimitKey = floatPreferencesKey("llm_memory_limit")
    private val scanningSpeedMultiplierKey = floatPreferencesKey("scanning_speed_multiplier")
    private val matchThresholdKey = floatPreferencesKey("match_threshold")
    private val llmVerbosityKey = stringPreferencesKey("llm_verbosity")
    private val incognitoModeKey = booleanPreferencesKey("incognito_mode")

    val config: Flow<SystemConfig> = dataStore.data.map { preferences ->
        SystemConfig(
            anonymousScan = preferences[anonymousScanKey] ?: true,
            localLlmProcessing = preferences[localLlmProcessingKey] ?: true,
            arHighPrecision = preferences[arHighPrecisionKey] ?: false,
            llmMemoryLimitGb = preferences[llmMemoryLimitKey] ?: 4.0f,
            scanningSpeedMultiplier = preferences[scanningSpeedMultiplierKey] ?: 1.0f,
            matchThreshold = preferences[matchThresholdKey] ?: 0.72f,
            llmVerbosity = try {
                LlmVerbosity.valueOf(preferences[llmVerbosityKey] ?: "STANDARD")
            } catch (e: Exception) {
                LlmVerbosity.STANDARD
            },
            incognitoMode = preferences[incognitoModeKey] ?: false
        )
    }

    suspend fun update(config: SystemConfig) {
        dataStore.edit { preferences ->
            preferences[anonymousScanKey] = config.anonymousScan
            preferences[localLlmProcessingKey] = config.localLlmProcessing
            preferences[arHighPrecisionKey] = config.arHighPrecision
            preferences[llmMemoryLimitKey] = config.llmMemoryLimitGb
            preferences[scanningSpeedMultiplierKey] = config.scanningSpeedMultiplier
            preferences[matchThresholdKey] = config.matchThreshold
            preferences[llmVerbosityKey] = config.llmVerbosity.name
            preferences[incognitoModeKey] = config.incognitoMode
        }
    }

    suspend fun clearVisualCache() {
        // Implementation for clearing visual cache
        // This would typically delete cached images but keep embeddings
    }
}

