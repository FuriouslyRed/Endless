package io.github.furiouslyred.endelium.ui

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.furiouslyred.endelium.core.PrefKeys

/**
 * Settings live in the module's own preferences. The Xposed framework mirrors
 * this file into Endel's process, so a toggle takes effect on the next hook call.
 */
class SettingsState(private val prefs: SharedPreferences) {

    var unlockPremium by mutableStateOf(
        prefs.getBoolean(PrefKeys.KEY_UNLOCK_PREMIUM, PrefKeys.DEFAULT_UNLOCK_PREMIUM)
    )
        private set

    var hookMask by mutableStateOf(
        prefs.getInt(PrefKeys.KEY_HOOK_MASK, PrefKeys.DEFAULT_HOOK_MASK)
    )
        private set

    var dynamicColor by mutableStateOf(
        prefs.getBoolean(PrefKeys.KEY_DYNAMIC_COLOR, PrefKeys.DEFAULT_DYNAMIC_COLOR)
    )
        private set

    var amoled by mutableStateOf(
        prefs.getBoolean(PrefKeys.KEY_AMOLED, PrefKeys.DEFAULT_AMOLED)
    )
        private set

    var themeMode by mutableStateOf(
        prefs.getString(PrefKeys.KEY_THEME_MODE, PrefKeys.DEFAULT_THEME_MODE) ?: PrefKeys.DEFAULT_THEME_MODE
    )
        private set

    fun updateUnlockPremium(value: Boolean) {
        unlockPremium = value
        prefs.edit().putBoolean(PrefKeys.KEY_UNLOCK_PREMIUM, value).apply()
    }

    fun updateHookMask(value: Int) {
        hookMask = value
        prefs.edit().putInt(PrefKeys.KEY_HOOK_MASK, value).apply()
    }

    fun updateDynamicColor(value: Boolean) {
        dynamicColor = value
        prefs.edit().putBoolean(PrefKeys.KEY_DYNAMIC_COLOR, value).apply()
    }

    fun updateAmoled(value: Boolean) {
        amoled = value
        prefs.edit().putBoolean(PrefKeys.KEY_AMOLED, value).apply()
    }

    fun updateThemeMode(value: String) {
        themeMode = value
        prefs.edit().putString(PrefKeys.KEY_THEME_MODE, value).apply()
    }
}
