package org.alpha3.gamecontrols

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The controls' settings, in the store of [GameControlsConfig.preferences]. An app's settings screen can change them. */
object ControlPreferences {
    val UI_HIDDEN_STATE_KEY = stringPreferencesKey("ui_hidden_state")
    val VIBRATION_STATE_KEY = stringPreferencesKey("vibration_state")
    val MATCH_ICON_COLOR_KEY = stringPreferencesKey("match_icon_color")
    val ICON_GLOW_KEY = booleanPreferencesKey("icon_glow")
    val AUTO_MOUSE_MODE_KEY = stringPreferencesKey("autoMouseMode")
    val USE_VIRTUAL_KB = booleanPreferencesKey("virtualKB")
    val BUTTON_GROUP_SWITCH_KEY = booleanPreferencesKey("button_group_switch")
    val SELECTED_ANIMATION_KEY = stringPreferencesKey("selected_animation")
    val SELECTED_MOUSE_KEYS = stringPreferencesKey("selected_mouse")
    val TRANSLATION_ENABLED_KEY = booleanPreferencesKey("translation_enabled")
    val AUTO_RUN = booleanPreferencesKey("auto_run")
    val ENABLE_LEFT_THUMBSTICK = booleanPreferencesKey("enable_left_thumbstick")
    val TUTORIAL_KEY = booleanPreferencesKey("tutorial_enable")
    val MENU_CORNER_KEY = intPreferencesKey("menu_corner")
    val KEYBOARD_BACKLIGHT = floatPreferencesKey("keyboard_backlight")
    val KEYBOARD_THEME = stringPreferencesKey("keyboard_theme")
    val KEYBOARD_WIDTH = floatPreferencesKey("keyboard_width")
    val KEYBOARD_HEIGHT = floatPreferencesKey("keyboard_height")
    val KEYBOARD_X = floatPreferencesKey("keyboard_x")
    val KEYBOARD_Y = floatPreferencesKey("keyboard_y")
    val OFFSET_X_MOUSE = floatPreferencesKey("offset_x_mouse")
    val OFFSET_Y_MOUSE = floatPreferencesKey("offset_y_mouse")
    val SENSITIVITY_MOUSE = floatPreferencesKey("sensitivity_mouse")
    val SENSITIVITY_RT = floatPreferencesKey("sensitivity_right_thumb")
    val BUTTON_SHAPE = stringPreferencesKey("button_shape")
    val VIRTUAL_LEFT_THUMBSTICK = booleanPreferencesKey("enable_virtual_left_thumbstick")
    val VIRTUAL_RIGHT_THUMBSTICK = booleanPreferencesKey("enable_virtual_right_thumbstick")

    private val store: DataStore<Preferences> get() = GameControls.config.preferences

    fun <T> getPreference(key: Preferences.Key<T>, defaultValue: T): Flow<T> {
        return store.data.map { preferences ->
            preferences[key] ?: defaultValue
        }
    }

    fun <T> getNullablePreference(key: Preferences.Key<T>): Flow<T?> {
        return store.data.map { preferences ->
            preferences[key]
        }
    }

    suspend fun <T> setPreference(key: Preferences.Key<T>, value: T) {
        store.edit { preferences ->
            preferences[key] = value
        }
    }

    suspend fun <T> setNullablePreference(key: Preferences.Key<T>, value: T?) {
        store.edit { preferences ->
            if (value != null) {
                preferences[key] = value
            } else {
                preferences.remove(key)
            }
        }
    }
}
