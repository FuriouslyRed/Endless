package io.github.furiouslyred.endelium.core

/**
 * Preference keys shared between the settings UI (module process) and the hooks
 * (Endel process). Values are mirrored into the target process through
 * [io.github.libxposed.api.XposedInterface.getRemotePreferences].
 */
object PrefKeys {
    const val PREFS_NAME = "endelium_prefs"

    const val KEY_UNLOCK_PREMIUM = "unlock_premium"
    const val KEY_HOOK_MASK = "hook_mask"
    const val KEY_DYNAMIC_COLOR = "dynamic_color"
    const val KEY_AMOLED = "amoled"
    const val KEY_THEME_MODE = "theme_mode"

    /** Premium unlock defaults to on: a freshly installed module should just work. */
    const val DEFAULT_UNLOCK_PREMIUM = true
    const val DEFAULT_DYNAMIC_COLOR = true
    const val DEFAULT_AMOLED = false
    const val DEFAULT_THEME_MODE = "system"

    const val THEME_SYSTEM = "system"
    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"

    // Hook mask bits. Kept fine-grained so a crash can be bisected to one hook
    // without rebuilding: Endel's PairIP layer aborts the process on startup.
    const val HOOK_SUBSCRIBED = 1
    const val HOOK_PAID = 2
    const val HOOK_TYPE = 4
    const val HOOK_ALL = HOOK_SUBSCRIBED or HOOK_PAID or HOOK_TYPE

    const val DEFAULT_HOOK_MASK = HOOK_ALL
}
