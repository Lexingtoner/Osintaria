package com.osintaria.util

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thermal management utilities for hardware-intensive operations.
 */
@Singleton
class ThermalManager @Inject constructor() {
    enum class ThermalStatus {
        NONE, LIGHT, MODERATE, SEVERE, CRITICAL
    }

    @Volatile
    private var status = ThermalStatus.NONE

    fun setStatus(newStatus: ThermalStatus) {
        if (newStatus != status) {
            status = newStatus
            Logger.warning("Thermal Status Changed: $newStatus")
        }
    }

    fun getStatus(): ThermalStatus = status

    fun shouldThrottle(): Boolean = status in listOf(
        ThermalStatus.MODERATE,
        ThermalStatus.SEVERE,
        ThermalStatus.CRITICAL
    )

    /**
     * Returns a frame skip interval based on thermal state.
     * e.g., 3 means process every 3rd frame.
     */
    fun getThrottleInterval(): Int = when (status) {
        ThermalStatus.NONE, ThermalStatus.LIGHT -> 3
        ThermalStatus.MODERATE -> 5
        ThermalStatus.SEVERE -> 10
        ThermalStatus.CRITICAL -> 20
    }
}
