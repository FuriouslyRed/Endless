package io.github.furiouslyred.endelium

import android.content.SharedPreferences
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import io.github.furiouslyred.endelium.core.HookTracker
import io.github.furiouslyred.endelium.core.ModuleLog
import io.github.furiouslyred.endelium.core.Prefs
import io.github.furiouslyred.endelium.hooks.LicenseHooks

/**
 * libxposed entry point. One instance is created per target process, which is
 * why the hooks are installed from [onPackageReady] rather than from a static
 * initializer.
 */
class EndeliumModule : XposedModule() {

    override fun onModuleLoaded(param: XposedModuleInterface.ModuleLoadedParam) {
        ModuleLog.bindTo { priority, tag, message -> log(priority, tag, message) }
        ModuleLog.i("Endelium ${BuildConfig.VERSION_NAME} loaded")
    }

    override fun onPackageReady(param: XposedModuleInterface.PackageReadyParam) {
        if (param.packageName != TARGET_PACKAGE) return
        ModuleLog.i("package ready: ${param.packageName}")

        bindPreferences()

        LicenseHooks.install(this, param.classLoader)
        HookTracker.logSummary()
    }

    private fun bindPreferences() {
        try {
            val remote: SharedPreferences = getRemotePreferences(Prefs.NAME)
            Prefs.bind(remote)
            ModuleLog.i("remote preferences bound")
        } catch (t: Throwable) {
            ModuleLog.w("remote preferences unavailable, using defaults", t)
        }
    }

    private companion object {
        const val TARGET_PACKAGE = "com.endel.endel"
    }
}
