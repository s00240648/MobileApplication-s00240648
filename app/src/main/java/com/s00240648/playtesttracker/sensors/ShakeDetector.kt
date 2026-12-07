package com.s00240648.playtesttracker.sensors

import kotlin.math.sqrt

class ShakeDetector(
    private val threshold: Float = 2.5f,
    private val debounceMs: Long = 1000L
) {
    private var lastShakeTime: Long = 0

    fun isShake(x: Float, y: Float, z: Float, currentTimeMs: Long = System.currentTimeMillis()): Boolean {
        val gForce = calculateGForce(x, y, z)
        if (gForce > threshold && (currentTimeMs - lastShakeTime) > debounceMs) {
            lastShakeTime = currentTimeMs
            return true
        }
        return false
    }

    companion object {
        fun calculateGForce(x: Float, y: Float, z: Float): Float {
            return sqrt(x * x + y * y + z * z) / 9.81f
        }
    }
}
