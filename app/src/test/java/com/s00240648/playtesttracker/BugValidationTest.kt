package com.s00240648.playtesttracker

import com.s00240648.playtesttracker.sensors.LightThemeDecider
import com.s00240648.playtesttracker.sensors.ShakeDetector
import com.s00240648.playtesttracker.ui.bugedit.validateBug
import org.junit.Assert.*
import org.junit.Test

class BugValidationTest {

    // test that blank title gives an error
    @Test
    fun blankTitle_returnsError() {
        val errors = validateBug("", "Some steps")
        assertNotNull(errors.titleError)
    }

    // test that valid input gives no errors
    @Test
    fun validInput_noErrors() {
        val errors = validateBug("My Bug", "Step 1: do thing")
        assertNull(errors.titleError)
        assertNull(errors.stepsError)
    }

    // test that a big shake is detected
    @Test
    fun shakeDetector_detectsShake() {
        val detector = ShakeDetector()
        val result = detector.isShake(20f, 20f, 20f, currentTimeMs = 5000)
        assertTrue(result)
    }

    // test that low light means dark mode
    @Test
    fun lightSensor_lowLuxMeansDark() {
        val decider = LightThemeDecider()
        val result = decider.shouldBeDark(5f, false)
        assertTrue(result)
    }
}
