package com.dhruvanbhalara.dozetap.data.repository

import android.util.Log
import com.dhruvanbhalara.dozetap.domain.repository.ISystemSettingsWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Production implementation of [ISystemSettingsWriter] that executes
 * elevated shell commands via Shizuku's public API.
 *
 * Uses [Shizuku.newProcess] to run `settings put system <key> <value>`
 * with shell/root privileges when WRITE_SETTINGS permission is not granted.
 */
@Singleton
class ShizukuSettingsWriter @Inject constructor() : ISystemSettingsWriter {

    private companion object {
        const val TAG = "ShizukuSettingsWriter"
    }

    override fun isAvailable(): Boolean {
        return try {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED
        } catch (e: Throwable) {
            Log.w(TAG, "Shizuku availability check failed", e)
            false
        }
    }

    override suspend fun putInt(key: String, value: Int): Boolean = withContext(Dispatchers.IO) {
        if (!isAvailable()) return@withContext false

        val command = arrayOf("settings", "put", "system", key, value.toString())

        val exitCode = ShizukuProcessRunner.exec(*command)
        if (exitCode != 0) {
            Log.w(TAG, "Shizuku 'settings put' did not succeed for key '$key' (exit=$exitCode)")
        }
        exitCode == 0
    }
}
