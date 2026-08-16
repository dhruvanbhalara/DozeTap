package com.dhruvanbhalara.dozetap.data.repository

import android.content.ContentResolver
import android.content.Context
import android.provider.Settings
import android.util.Log
import com.dhruvanbhalara.dozetap.domain.repository.ISystemSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Production implementation of [ISystemSettings] wrapping Android's
 * [Settings.System] static API calls.
 */
@Singleton
class AndroidSystemSettings @Inject constructor(
    @ApplicationContext private val context: Context
) : ISystemSettings {

    private companion object {
        const val TAG = "AndroidSystemSettings"
    }

    private val contentResolver: ContentResolver
        get() = context.contentResolver

    override fun canWrite(): Boolean = Settings.System.canWrite(context)

    override fun getInt(key: String): Int? {
        return try {
            Settings.System.getInt(contentResolver, key)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to read system setting '$key'", e)
            null
        }
    }

    override fun putInt(key: String, value: Int): Boolean {
        return try {
            Settings.System.putInt(contentResolver, key, value)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to write system setting '$key' = $value", e)
            false
        }
    }
}