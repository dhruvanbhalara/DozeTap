package com.dhruvanbhalara.dozetap.domain.repository

/**
 * Abstraction for elevated system settings writes via Shizuku shell commands.
 *
 * Provides fallback mechanism when [ISystemSettings.putInt] fails due to lack of
 * WRITE_SETTINGS permission, by executing `settings put system <key> <value>` via
 * Shizuku's elevated shell access.
 */
interface ISystemSettingsWriter {
    /**
     * Checks if Shizuku is available and authorized for elevated operations.
     *
     * @return `true` if Shizuku binder is alive and permission granted, `false` otherwise.
     */
    fun isAvailable(): Boolean

    /**
     * Writes an integer setting via Shizuku shell command: `settings put system <key> <value>`.
     *
     * @param key The setting key (e.g., `screen_off_timeout`).
     * @param value The value to write.
     * @return `true` if shell command executed successfully (exit code 0), `false` otherwise.
     */
    suspend fun putInt(key: String, value: Int): Boolean
}
