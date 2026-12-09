package io.github.furiouslyred.endelium.core

import android.content.SharedPreferences

/**
 * Read-only view of the module preferences as seen from inside Endel's process.
 *
 * When binding fails (very early call, old manager) every accessor falls back to
 * the documented default, so hooks keep working instead of silently disabling.
 */
object Prefs {

    const val NAME = PrefKeys.PREFS_NAME

    @Volatile
    private var remote: SharedPreferences? = null

    fun bind(preferences: SharedPreferences) {
        remote = preferences
    }

    fun unlockPremium(): Boolean =
        remote?.getBoolean(PrefKeys.KEY_UNLOCK_PREMIUM, PrefKeys.DEFAULT_UNLOCK_PREMIUM)
            ?: PrefKeys.DEFAULT_UNLOCK_PREMIUM

    fun hookMask(): Int =
        remote?.getInt(PrefKeys.KEY_HOOK_MASK, PrefKeys.DEFAULT_HOOK_MASK)
            ?: PrefKeys.DEFAULT_HOOK_MASK
}
