package com.dhruvanbhalara.dozetap.fakes

import com.dhruvanbhalara.dozetap.domain.repository.ISystemSettings
import com.dhruvanbhalara.dozetap.domain.repository.ISystemSettingsWriter

/**
 * Fake implementation of [ISystemSettings] for unit testing.
 */
class FakeSystemSettings(
    var canWriteSettings: Boolean = true,
    initialValues: Map<String, Int> = emptyMap()
) : ISystemSettings {
    private val settingsMap = initialValues.toMutableMap()

    override fun canWrite(): Boolean = canWriteSettings

    override fun getInt(key: String): Int? = settingsMap[key]

    override fun putInt(key: String, value: Int): Boolean {
        if (!canWriteSettings) return false
        settingsMap[key] = value
        return true
    }
}

class FakeSystemSettingsWriter(
    var isWriterAvailable: Boolean = false,
    var shouldSucceed: Boolean = true
) : ISystemSettingsWriter {
    val writtenSettings = mutableMapOf<String, Int>()

    override fun isAvailable(): Boolean = isWriterAvailable

    override suspend fun putInt(key: String, value: Int): Boolean {
        if (!isWriterAvailable) return false
        if (!shouldSucceed) return false
        writtenSettings[key] = value
        return true
    }
}
