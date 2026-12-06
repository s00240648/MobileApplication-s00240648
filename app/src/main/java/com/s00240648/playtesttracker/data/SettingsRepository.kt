package com.s00240648.playtesttracker.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val shakeEnabled: Boolean = true,
    val digestEnabled: Boolean = false
)

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("playtest_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        return AppSettings(
            themeMode = ThemeMode.valueOf(
                prefs.getString("theme_mode", ThemeMode.System.name) ?: ThemeMode.System.name
            ),
            shakeEnabled = prefs.getBoolean("shake_enabled", true),
            digestEnabled = prefs.getBoolean("digest_enabled", false)
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setShakeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("shake_enabled", enabled).apply()
        _settings.value = _settings.value.copy(shakeEnabled = enabled)
    }

    fun setDigestEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("digest_enabled", enabled).apply()
        _settings.value = _settings.value.copy(digestEnabled = enabled)
    }
}
