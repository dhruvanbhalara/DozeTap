package com.dhruvanbhalara.dozetap.data.repository

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import android.provider.Settings
import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.domain.repository.IPreferencesRepository
import com.dhruvanbhalara.dozetap.domain.repository.ISystemSettings
import com.dhruvanbhalara.dozetap.domain.repository.ISystemSettingsWriter
import com.dhruvanbhalara.dozetap.domain.repository.ITimeoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [ITimeoutRepository] for managing Android system screen off timeout settings.
 *
 * Handles system [Settings.System.SCREEN_OFF_TIMEOUT] queries and updates off the UI thread,
 * observing changes via [android.database.ContentObserver].
 *
 * @property context The application context used for content resolver operations.
 * @property preferencesRepository Repository used to persist previous timeout state across Process Death.
 * @property systemSettings Abstraction for reading/writing system settings.
 * @property systemSettingsWriter Abstraction for elevated system settings writes via Shizuku shell commands.
 */
@Singleton
class TimeoutRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: IPreferencesRepository,
    private val systemSettings: ISystemSettings,
    private val systemSettingsWriter: ISystemSettingsWriter
) : ITimeoutRepository {

    override fun canWriteSettings(): Boolean {
        return systemSettings.canWrite()
    }

    override fun getCurrentTimeout(): TimeoutOption {
        val ms = systemSettings.getInt(Settings.System.SCREEN_OFF_TIMEOUT) ?: return TimeoutOption.THIRTY_SEC
        return TimeoutOption.fromMilliseconds(ms)
    }

    override fun observeCurrentTimeout(): Flow<TimeoutOption> = callbackFlow {
        val handlerThread = HandlerThread("TimeoutContentObserver").apply { start() }
        val handler = Handler(handlerThread.looper)
        val observer = object : android.database.ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                trySend(getCurrentTimeout())
            }
        }

        context.contentResolver.registerContentObserver(
            Settings.System.getUriFor(Settings.System.SCREEN_OFF_TIMEOUT),
            false,
            observer
        )

        trySend(getCurrentTimeout())

        awaitClose {
            context.contentResolver.unregisterContentObserver(observer)
            handlerThread.quitSafely()
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun setTimeout(option: TimeoutOption): Boolean = withContext(Dispatchers.IO) {
        val current = getCurrentTimeout()

        var writeSuccess = false
        if (systemSettings.canWrite()) {
            writeSuccess = systemSettings.putInt(Settings.System.SCREEN_OFF_TIMEOUT, option.milliseconds)
        }

        if (!writeSuccess && systemSettingsWriter.isAvailable()) {
            writeSuccess = systemSettingsWriter.putInt(Settings.System.SCREEN_OFF_TIMEOUT, option.milliseconds)
        }

        if (writeSuccess && current.milliseconds != option.milliseconds) {
            preferencesRepository.setPreviousTimeout(current)
        }

        if (writeSuccess) {
            try {
                com.dhruvanbhalara.dozetap.widget.refreshDozeTapWidgets(context)
            } catch (_: Exception) {}
        }

        writeSuccess
    }

    override suspend fun getPreviousTimeout(): TimeoutOption? {
        return preferencesRepository.getPreviousTimeout().firstOrNull()
    }

    override suspend fun restorePreviousTimeout(): Boolean {
        val prev = getPreviousTimeout() ?: return false
        return setTimeout(prev)
    }
}
