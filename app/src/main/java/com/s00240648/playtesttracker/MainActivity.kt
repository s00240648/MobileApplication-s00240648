package com.s00240648.playtesttracker

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.s00240648.playtesttracker.data.ThemeMode
import com.s00240648.playtesttracker.sensors.LightThemeDecider
import com.s00240648.playtesttracker.ui.navigation.PlaytestNavHost
import com.s00240648.playtesttracker.ui.theme.PlayTestTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as PlaytestApplication

        setContent {
            val settings by app.container.settingsRepository.settings.collectAsState()
            val themeMode = settings.themeMode

            val darkTheme = rememberDarkTheme(themeMode)

            PlayTestTrackerTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                PlaytestNavHost(navController = navController)
            }
        }
    }

    @Composable
    private fun rememberDarkTheme(themeMode: ThemeMode): Boolean {
        val lightDecider = remember { LightThemeDecider() }
        var autoDark by remember { mutableStateOf(false) }

        if (themeMode == ThemeMode.Auto) {
            val sensorManager = remember {
                getSystemService(SENSOR_SERVICE) as SensorManager
            }
            val lightSensor = remember {
                sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
            }

            DisposableEffect(lightSensor) {
                if (lightSensor == null) {
                    onDispose { }
                } else {
                    val listener = object : SensorEventListener {
                        override fun onSensorChanged(event: SensorEvent) {
                            val lux = event.values[0]
                            autoDark = lightDecider.shouldBeDark(lux, autoDark)
                        }
                        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                    }
                    sensorManager.registerListener(
                        listener, lightSensor, SensorManager.SENSOR_DELAY_UI
                    )
                    onDispose { sensorManager.unregisterListener(listener) }
                }
            }
        }

        return when (themeMode) {
            ThemeMode.System -> isSystemInDarkTheme()
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
            ThemeMode.Auto -> autoDark
        }
    }
}
