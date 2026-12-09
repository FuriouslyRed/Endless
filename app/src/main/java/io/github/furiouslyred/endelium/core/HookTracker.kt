package io.github.furiouslyred.endelium.core

/**
 * Records which hook targets resolved against the installed Endel build.
 *
 * This matters more than usual here: Endel is R8-obfuscated, so a rename in any
 * future version shows up as "unresolved" in the manager log instead of as a
 * silent no-op in the UI.
 */
object HookTracker {

    data class Entry(
        val id: String,
        val target: String,
        val installed: Boolean,
        val detail: String? = null,
    )

    private val entries = mutableListOf<Entry>()

    @Synchronized
    fun record(id: String, target: String, installed: Boolean, detail: String? = null) {
        entries.add(Entry(id, target, installed, detail))
    }

    @Synchronized
    fun snapshot(): List<Entry> = entries.toList()

    @Synchronized
    fun logSummary() {
        val installed = entries.count { it.installed }
        ModuleLog.i("hooks installed $installed/${entries.size}")
        entries.forEach { entry ->
            if (entry.installed) {
                ModuleLog.i("  ok   ${entry.target}")
            } else {
                ModuleLog.w("  MISS ${entry.target} (${entry.detail ?: "unavailable"})")
            }
        }
    }
}
