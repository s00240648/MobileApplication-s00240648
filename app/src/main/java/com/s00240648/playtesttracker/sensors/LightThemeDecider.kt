package com.s00240648.playtesttracker.sensors

class LightThemeDecider(
    private val darkThreshold: Float = 15f,
    private val lightThreshold: Float = 40f
) {
    fun shouldBeDark(currentLux: Float, currentlyDark: Boolean): Boolean {
        return if (currentlyDark) {
            currentLux < lightThreshold
        } else {
            currentLux < darkThreshold
        }
    }
}
