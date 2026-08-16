package com.dhruvanbhalara.dozetap.data.repository

import android.content.ContentResolver
import android.content.Context
import android.provider.Settings
import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import com.dhruvanbhalara.dozetap.fakes.FakePreferencesRepository
import com.dhruvanbhalara.dozetap.fakes.FakeSystemSettings
import com.dhruvanbhalara.dozetap.fakes.FakeSystemSettingsWriter
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TimeoutRepositoryImplTest {

    private lateinit var fakePreferencesRepo: FakePreferencesRepository
    private lateinit var fakeSystemSettings: FakeSystemSettings
    private lateinit var fakeSystemSettingsWriter: FakeSystemSettingsWriter
    private lateinit var mockContext: Context
    private lateinit var mockContentResolver: ContentResolver
    private lateinit var repository: TimeoutRepositoryImpl

    @Before
    fun setup() {
        fakePreferencesRepo = FakePreferencesRepository()
        fakeSystemSettings = FakeSystemSettings()
        fakeSystemSettingsWriter = FakeSystemSettingsWriter()
        mockContext = mockk()
        mockContentResolver = mockk(relaxed = true)

        every { mockContext.contentResolver } returns mockContentResolver

        repository = TimeoutRepositoryImpl(
            context = mockContext,
            preferencesRepository = fakePreferencesRepo,
            systemSettings = fakeSystemSettings,
            systemSettingsWriter = fakeSystemSettingsWriter
        )
    }

    @Test
    fun `canWriteSettings returns value from systemSettings`() {
        fakeSystemSettings.canWriteSettings = true
        assertTrue(repository.canWriteSettings())

        fakeSystemSettings.canWriteSettings = false
        assertFalse(repository.canWriteSettings())
    }

    @Test
    fun `getCurrentTimeout returns expected TimeoutOption from system settings`() {
        // Given value in system settings
        fakeSystemSettings.canWriteSettings = true
        fakeSystemSettings.putInt(Settings.System.SCREEN_OFF_TIMEOUT, 60000) // 1 Min

        // When
        val currentTimeout = repository.getCurrentTimeout()

        // Then
        assertEquals(TimeoutOption.ONE_MIN, currentTimeout)
    }

    @Test
    fun `getCurrentTimeout returns THIRTY_SEC as default when no value is stored`() {
        // When settings is empty
        val currentTimeout = repository.getCurrentTimeout()

        // Then THIRTY_SEC is default
        assertEquals(TimeoutOption.THIRTY_SEC, currentTimeout)
    }

    @Test
    fun `getPreviousTimeout returns null initially`() = runTest {
        assertNull(repository.getPreviousTimeout())
    }

    @Test
    fun `setTimeout updates preferences and system settings when canWriteSettings is true`() = runTest {
        // Given initial state
        fakeSystemSettings.canWriteSettings = true
        fakeSystemSettings.putInt(Settings.System.SCREEN_OFF_TIMEOUT, 15000) // initially 15 sec

        // When
        val result = repository.setTimeout(TimeoutOption.ONE_MIN)

        // Then
        assertTrue(result)
        assertEquals(60000, fakeSystemSettings.getInt(Settings.System.SCREEN_OFF_TIMEOUT))
        // Verify previous timeout was stored in preferences (was 15 sec)
        assertEquals(TimeoutOption.FIFTEEN_SEC, repository.getPreviousTimeout())
    }

    @Test
    fun `setTimeout falls back to systemSettingsWriter when canWriteSettings is false but writer is available`() = runTest {
        // Given initial state
        fakeSystemSettings.canWriteSettings = false
        fakeSystemSettingsWriter.isWriterAvailable = true
        fakeSystemSettingsWriter.shouldSucceed = true

        // Initial system settings state for getCurrentTimeout() check
        fakeSystemSettings.canWriteSettings = true
        fakeSystemSettings.putInt(Settings.System.SCREEN_OFF_TIMEOUT, 30000)
        fakeSystemSettings.canWriteSettings = false

        // When
        val result = repository.setTimeout(TimeoutOption.TWO_MIN)

        // Then
        assertTrue(result)
        assertEquals(120000, fakeSystemSettingsWriter.writtenSettings[Settings.System.SCREEN_OFF_TIMEOUT])
        assertEquals(TimeoutOption.THIRTY_SEC, repository.getPreviousTimeout())
    }

    @Test
    fun `setTimeout fails when both canWriteSettings and writer are unavailable and does not update previous timeout`() = runTest {
        fakeSystemSettings.canWriteSettings = false
        fakeSystemSettingsWriter.isWriterAvailable = false

        val result = repository.setTimeout(TimeoutOption.TEN_MIN)

        assertFalse(result)
        assertNull(repository.getPreviousTimeout())
    }

    @Test
    fun `setTimeout does not overwrite existing previous timeout when write fails`() = runTest {
        // Setup initial timeout and set a new one successfully to establish previous timeout
        fakeSystemSettings.canWriteSettings = true
        fakeSystemSettings.putInt(Settings.System.SCREEN_OFF_TIMEOUT, 15000)
        assertTrue(repository.setTimeout(TimeoutOption.THIRTY_SEC))
        assertEquals(TimeoutOption.FIFTEEN_SEC, repository.getPreviousTimeout())

        // Now disable write access and attempt another timeout change
        fakeSystemSettings.canWriteSettings = false
        fakeSystemSettingsWriter.isWriterAvailable = false

        val result = repository.setTimeout(TimeoutOption.TEN_MIN)

        // Then write fails and previous timeout remains 15s (not overwritten with 30s)
        assertFalse(result)
        assertEquals(TimeoutOption.FIFTEEN_SEC, repository.getPreviousTimeout())
    }

    @Test
    fun `restorePreviousTimeout returns false when no previous timeout exists`() = runTest {
        assertFalse(repository.restorePreviousTimeout())
    }

    @Test
    fun `restorePreviousTimeout sets and returns true when previous timeout exists`() = runTest {
        // Setup initial timeout and set new one
        fakeSystemSettings.canWriteSettings = true
        fakeSystemSettings.putInt(Settings.System.SCREEN_OFF_TIMEOUT, 30000)
        repository.setTimeout(TimeoutOption.TEN_MIN) // Will store 30s as previous

        // When restoring
        val result = repository.restorePreviousTimeout()

        // Then it succeeds and restores 30s
        assertTrue(result)
        assertEquals(30000, fakeSystemSettings.getInt(Settings.System.SCREEN_OFF_TIMEOUT))
    }
}
