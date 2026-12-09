package io.github.furiouslyred.endelium.core

import android.util.Log

/**
 * Logging that reaches both logcat and the Xposed manager's module log.
 * The manager log is the only practical way to see hook output, because the
 * hooks run inside Endel's process.
 */
object ModuleLog {
    const val TAG = "Endelium"

    private var sink: ((Int, String, String) -> Unit)? = null

    fun bindTo(delegate: (Int, String, String) -> Unit) {
        sink = delegate
    }

    fun i(message: String) {
        Log.i(TAG, message)
        sink?.invoke(Log.INFO, TAG, message)
    }

    fun w(message: String, throwable: Throwable? = null) {
        Log.w(TAG, message, throwable)
        sink?.invoke(Log.WARN, TAG, if (throwable == null) message else "$message: ${throwable.javaClass.name}: ${throwable.message}")
    }

    fun e(message: String, throwable: Throwable? = null) {
        Log.e(TAG, message, throwable)
        sink?.invoke(Log.ERROR, TAG, if (throwable == null) message else "$message: ${throwable.javaClass.name}: ${throwable.message}")
    }
}
