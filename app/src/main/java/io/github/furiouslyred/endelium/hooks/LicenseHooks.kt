package io.github.furiouslyred.endelium.hooks

import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule
import io.github.furiouslyred.endelium.core.HookTracker
import io.github.furiouslyred.endelium.core.ModuleLog
import io.github.furiouslyred.endelium.core.Prefs
import java.lang.reflect.Method

/**
 * The entitlement surface.
 *
 * Endel models entitlement as `LicenseState(type = trial | promo | active | ended)`
 * and derives everything else from it:
 *
 *  - `LicenseStateKt.isSubscribed(state)` gates premium mode/feature access
 *  - `LicenseStateKt.isPaid(state)` gates the "paid" presentation
 *  - `LicenseState.getType()` is read directly by the paywall/account screens
 *
 * All three live in `com.endel.endel.models`, which Endel intentionally keeps
 * unobfuscated (the model classes are bound to kotlinx.serialization descriptors),
 * so these names survive app updates far better than the obfuscated UI classes.
 */
object LicenseHooks {

    private const val LICENSE_STATE = "com.endel.endel.models.LicenseState"
    private const val LICENSE_STATE_KT = "com.endel.endel.models.LicenseStateKt"
    private const val LICENSE_TYPE = "com.endel.endel.models.LicenseType"

    fun install(module: XposedModule, classLoader: ClassLoader) {
        installBooleanGate(module, classLoader, "isSubscribed")
        installBooleanGate(module, classLoader, "isPaid")
        installActiveType(module, classLoader)
    }

    private fun installBooleanGate(module: XposedModule, classLoader: ClassLoader, name: String) {
        val id = "license.$name"
        val target = "$LICENSE_STATE_KT.$name(LicenseState)"
        try {
            val stateClass = classLoader.loadClass(LICENSE_STATE)
            val ktClass = classLoader.loadClass(LICENSE_STATE_KT)
            val method: Method = ktClass.getDeclaredMethod(name, stateClass)
            method.isAccessible = true

            module.hook(method)
                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept { chain ->
                    if (Prefs.unlockPremium()) true else chain.proceed()
                }

            HookTracker.record(id, target, installed = true)
        } catch (t: Throwable) {
            ModuleLog.w("could not hook $target", t)
            HookTracker.record(id, target, installed = false, detail = t.message)
        }
    }

    private fun installActiveType(module: XposedModule, classLoader: ClassLoader) {
        val id = "license.getType"
        val target = "$LICENSE_STATE.getType(): LicenseType"
        try {
            val stateClass = classLoader.loadClass(LICENSE_STATE)
            val typeClass = classLoader.loadClass(LICENSE_TYPE)
            val active = typeClass.getField("active").get(null)
            val method: Method = stateClass.getDeclaredMethod("getType")
            method.isAccessible = true

            module.hook(method)
                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept { chain ->
                    if (Prefs.unlockPremium()) active else chain.proceed()
                }

            HookTracker.record(id, target, installed = true)
        } catch (t: Throwable) {
            ModuleLog.w("could not hook $target", t)
            HookTracker.record(id, target, installed = false, detail = t.message)
        }
    }
}
