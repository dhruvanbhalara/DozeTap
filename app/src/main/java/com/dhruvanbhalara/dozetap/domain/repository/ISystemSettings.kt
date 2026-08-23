package com.dhruvanbhalara.dozetap.domain.repository

/**
 * Abstraction for reading and writing Android system settings.
 *
 * Decouples [android.provider.Settings.System] static calls to enable testing
 * and allow verification of system state changes.
 */
interface ISystemSettings {
    /**
     * Checks if the app has permission to write system settings.
     *
     * @return `true` if [android.provider.Settings.System.canWrite] grants permission, `false` otherwise.
     */
    fun canWrite(): Boolean

    /**
     * Reads an integer setting from [android.provider.Settings.System].
     *
     * @param key The setting key (e.g., [android.provider.Settings.System.SCREEN_OFF_TIMEOUT]).
     * @return The current value, or `null` if the key does not exist or cannot be read.
     */
    fun getInt(key: String): Int?

    /**
     * Writes an integer setting to [android.provider.Settings.System].
     *
     * @param key The setting key.
     * @param value The value to write.
     * @return `true` if write succeeded, `false` otherwise.
     */
    fun putInt(key: String, value: Int): Boolean
}
