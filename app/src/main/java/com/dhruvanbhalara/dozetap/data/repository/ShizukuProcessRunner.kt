package com.dhruvanbhalara.dozetap.data.repository

import android.util.Log
import rikka.shizuku.Shizuku
import java.util.concurrent.TimeUnit

/**
 * Shared helper for executing shell commands with shell privileges via
 * [Shizuku.newProcess], used by both [ShizukuRepositoryImpl] and
 * [ShizukuSettingsWriter].
 */
internal object ShizukuProcessRunner {

    private const val TAG = "ShizukuProcessRunner"
    private const val DEFAULT_TIMEOUT_MS = 5000L

    /**
     * Executes a command via Shizuku's private `newProcess` API with a timeout.
     *
     * Uses reflection because `Shizuku.newProcess` has private visibility in the
     * `dev.rikka.shizuku:api` artifact.
     *
     * @param command Command and its arguments to execute.
     * @param timeoutMs Maximum time to wait for process termination (defaults to 5000ms).
     * @return The process exit code, or `null` if invocation failed or timed out.
     */
    fun exec(vararg command: String, timeoutMs: Long = DEFAULT_TIMEOUT_MS): Int? {
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val process = method.invoke(null, command, null, null) as java.lang.Process
            val completed = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
            if (completed) {
                process.exitValue()
            } else {
                Log.w(TAG, "Shizuku command timed out after ${timeoutMs}ms: ${command.contentToString()}")
                process.destroy()
                null
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Shizuku process execution failed for command: ${command.contentToString()}", e)
            null
        }
    }
}
