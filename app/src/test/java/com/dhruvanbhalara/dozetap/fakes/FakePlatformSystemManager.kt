package com.dhruvanbhalara.dozetap.fakes

import android.content.Intent
import com.dhruvanbhalara.dozetap.util.PlatformSystemManager

/**
 * Fake implementation of [PlatformSystemManager] for unit testing.
 */
class FakePlatformSystemManager : PlatformSystemManager {
    var isAddTileCalled = false
    var isAddWidgetCalled = false
    var refreshWidgetsCount = 0

    override fun requestAddTileNative(): Boolean {
        isAddTileCalled = true
        return true
    }

    override fun requestAddWidget(): Boolean {
        isAddWidgetCalled = true
        return true
    }

    override fun getWriteSettingsPermissionIntent(): Intent {
        return Intent()
    }

    override fun requestTileStateUpdate() {
        // no-op for tests
    }

    override suspend fun refreshWidgets() {
        refreshWidgetsCount++
    }
}
