package com.dhruvanbhalara.dozetap

import android.app.Application
import com.dhruvanbhalara.dozetap.domain.repository.ITimeoutRepository
import com.dhruvanbhalara.dozetap.util.LocalCrashLogger
import com.dhruvanbhalara.dozetap.widget.refreshDozeTapWidgets
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main Application class for DozeTap.
 * Configured with [HiltAndroidApp] for automated dependency injection.
 * Observes system screen off timeout changes across the entire process lifetime
 * to guarantee real-time data consistency between App UI, Quick Settings Tile, and Glance Widgets.
 */
@HiltAndroidApp
class DozeTapApp : Application() {

    @Inject
    lateinit var timeoutRepository: ITimeoutRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        LocalCrashLogger.install(this)

        appScope.launch {
            timeoutRepository.observeCurrentTimeout().collect {
                try {
                    refreshDozeTapWidgets(this@DozeTapApp)
                } catch (_: Exception) {}
            }
        }
    }
}
