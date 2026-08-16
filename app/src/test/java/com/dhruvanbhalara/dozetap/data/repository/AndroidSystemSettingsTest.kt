package com.dhruvanbhalara.dozetap.data.repository

import android.content.ContentResolver
import android.content.Context
import android.provider.Settings
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AndroidSystemSettingsTest {

    private lateinit var mockContext: Context
    private lateinit var mockContentResolver: ContentResolver
    private lateinit var androidSystemSettings: AndroidSystemSettings

    @Before
    fun setup() {
        mockContext = mockk()
        mockContentResolver = mockk()
        every { mockContext.contentResolver } returns mockContentResolver

        androidSystemSettings = AndroidSystemSettings(mockContext)

        // Mock Settings.System static methods
        mockkStatic(Settings.System::class)
    }

    @After
    fun teardown() {
        unmockkStatic(Settings.System::class)
    }

    @Test
    fun `canWrite returns true when Settings System canWrite returns true`() {
        every { Settings.System.canWrite(mockContext) } returns true
        assertTrue(androidSystemSettings.canWrite())
    }

    @Test
    fun `canWrite returns false when Settings System canWrite returns false`() {
        every { Settings.System.canWrite(mockContext) } returns false
        assertFalse(androidSystemSettings.canWrite())
    }

    @Test
    fun `getInt returns value when Settings System getInt succeeds`() {
        every { Settings.System.getInt(mockContentResolver, "some_key") } returns 42
        assertEquals(42, androidSystemSettings.getInt("some_key"))
    }

    @Test
    fun `getInt returns null when Settings System getInt throws SettingNotFoundException`() {
        every { Settings.System.getInt(mockContentResolver, "some_key") } throws Settings.SettingNotFoundException("not found")
        assertNull(androidSystemSettings.getInt("some_key"))
    }

    @Test
    fun `getInt returns null when Settings System getInt throws general Exception`() {
        every { Settings.System.getInt(mockContentResolver, "some_key") } throws SecurityException("not allowed")
        assertNull(androidSystemSettings.getInt("some_key"))
    }

    @Test
    fun `putInt returns true when Settings System putInt succeeds`() {
        every { Settings.System.putInt(mockContentResolver, "some_key", 42) } returns true
        assertTrue(androidSystemSettings.putInt("some_key", 42))
        verify { Settings.System.putInt(mockContentResolver, "some_key", 42) }
    }

    @Test
    fun `putInt returns false when Settings System putInt throws Exception`() {
        every { Settings.System.putInt(mockContentResolver, "some_key", 42) } throws SecurityException("not allowed")
        assertFalse(androidSystemSettings.putInt("some_key", 42))
    }
}
