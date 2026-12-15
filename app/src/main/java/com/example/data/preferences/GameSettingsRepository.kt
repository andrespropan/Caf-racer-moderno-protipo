package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "grau_pro_settings")

enum class GraphicsQuality(val label: String, val mirrorFrameInterval: Int, val mirrorSizePx: Int) {
    LOW("Baja (FPS Máx.)", 0, 0),
    MEDIUM("Media (Equilibrada)", 2, 192),
    HIGH("Alta (Espejos en Vivo)", 1, 256);

    companion object {
        fun fromRaw(raw: String?): GraphicsQuality =
            entries.firstOrNull { it.name == raw } ?: HIGH
    }
}

enum class ControlSteeringMode(val label: String) {
    BUTTONS("Botones Táctiles"),
    TILT("Giroscopio / Inclinación");

    companion object {
        fun fromRaw(raw: String?): ControlSteeringMode =
            entries.firstOrNull { it.name == raw } ?: BUTTONS
    }
}

data class GameSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val autoShiftEnabled: Boolean = false,
    val wheelieAssistEnabled: Boolean = false,
    val throttleSensitivity: Float = 1.0f,
    val brakeSensitivity: Float = 1.0f,
    val steerSensitivity: Float = 1.0f,
    val steeringMode: ControlSteeringMode = ControlSteeringMode.BUTTONS,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH
)

class GameSettingsRepository(private val context: Context) {

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val AUTO_SHIFT = booleanPreferencesKey("auto_shift")
        val WHEELIE_ASSIST = booleanPreferencesKey("wheelie_assist")
        val THROTTLE_SENS = floatPreferencesKey("throttle_sensitivity")
        val BRAKE_SENS = floatPreferencesKey("brake_sensitivity")
        val STEER_SENS = floatPreferencesKey("steer_sensitivity")
        val STEERING_MODE = stringPreferencesKey("steering_mode")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
    }

    val settingsFlow: Flow<GameSettings> = context.settingsDataStore.data.map { prefs ->
        GameSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            autoShiftEnabled = prefs[Keys.AUTO_SHIFT] ?: false,
            wheelieAssistEnabled = prefs[Keys.WHEELIE_ASSIST] ?: false,
            throttleSensitivity = (prefs[Keys.THROTTLE_SENS] ?: 1.0f).coerceIn(0.5f, 1.8f),
            brakeSensitivity = (prefs[Keys.BRAKE_SENS] ?: 1.0f).coerceIn(0.5f, 1.8f),
            steerSensitivity = (prefs[Keys.STEER_SENS] ?: 1.0f).coerceIn(0.5f, 1.8f),
            steeringMode = ControlSteeringMode.fromRaw(prefs[Keys.STEERING_MODE]),
            graphicsQuality = GraphicsQuality.fromRaw(prefs[Keys.GRAPHICS_QUALITY])
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setAutoShiftEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTO_SHIFT] = enabled }
    }

    suspend fun setWheelieAssistEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.WHEELIE_ASSIST] = enabled }
    }

    suspend fun setThrottleSensitivity(value: Float) {
        context.settingsDataStore.edit { it[Keys.THROTTLE_SENS] = value.coerceIn(0.5f, 1.8f) }
    }

    suspend fun setBrakeSensitivity(value: Float) {
        context.settingsDataStore.edit { it[Keys.BRAKE_SENS] = value.coerceIn(0.5f, 1.8f) }
    }

    suspend fun setSteerSensitivity(value: Float) {
        context.settingsDataStore.edit { it[Keys.STEER_SENS] = value.coerceIn(0.5f, 1.8f) }
    }

    suspend fun setSteeringMode(mode: ControlSteeringMode) {
        context.settingsDataStore.edit { it[Keys.STEERING_MODE] = mode.name }
    }

    suspend fun setGraphicsQuality(quality: GraphicsQuality) {
        context.settingsDataStore.edit { it[Keys.GRAPHICS_QUALITY] = quality.name }
    }
}
