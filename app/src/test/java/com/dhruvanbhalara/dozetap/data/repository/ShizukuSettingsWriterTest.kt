package com.dhruvanbhalara.dozetap.data.repository

import android.content.pm.PackageManager
import io.mockk.every
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import rikka.shizuku.Shizuku

class ShizukuSettingsWriterTest {

    private lateinit var writer: ShizukuSettingsWriter

    @Before
    fun setup() {
        writer = ShizukuSettingsWriter()
        mockkStatic(Shizuku::class)
        mockkObject(ShizukuProcessRunner)
    }

    @After
    fun teardown() {
        unmockkAll()
    }

    @Test
    fun `isAvailable returns true when pingBinder is true and permission granted`() {
        every { Shizuku.pingBinder() } returns true
        every { Shizuku.checkSelfPermission() } returns PackageManager.PERMISSION_GRANTED

        assertTrue(writer.isAvailable())
    }

    @Test
    fun `isAvailable returns false when pingBinder is false`() {
        every { Shizuku.pingBinder() } returns false

        assertFalse(writer.isAvailable())
    }

    @Test
    fun `isAvailable returns false when permission is denied`() {
        every { Shizuku.pingBinder() } returns true
        every { Shizuku.checkSelfPermission() } returns PackageManager.PERMISSION_DENIED

        assertFalse(writer.isAvailable())
    }

    @Test
    fun `isAvailable returns false when Shizuku throws Exception`() {
        every { Shizuku.pingBinder() } throws IllegalStateException("Binder dead")

        assertFalse(writer.isAvailable())
    }

    @Test
    fun `putInt returns false when isAvailable is false`() = runTest {
        every { Shizuku.pingBinder() } returns false

        val result = writer.putInt("screen_off_timeout", 60000)

        assertFalse(result)
        verify(exactly = 0) { ShizukuProcessRunner.exec(*anyVararg()) }
    }

    @Test
    fun `putInt returns true when ShizukuProcessRunner exec succeeds with exit code 0`() = runTest {
        every { Shizuku.pingBinder() } returns true
        every { Shizuku.checkSelfPermission() } returns PackageManager.PERMISSION_GRANTED
        every { ShizukuProcessRunner.exec(*anyVararg()) } returns 0

        val result = writer.putInt("screen_off_timeout", 60000)

        assertTrue(result)
        verify { ShizukuProcessRunner.exec("settings", "put", "system", "screen_off_timeout", "60000") }
    }

    @Test
    fun `putInt returns false when ShizukuProcessRunner exec returns non-zero exit code`() = runTest {
        every { Shizuku.pingBinder() } returns true
        every { Shizuku.checkSelfPermission() } returns PackageManager.PERMISSION_GRANTED
        every { ShizukuProcessRunner.exec(*anyVararg()) } returns 1

        val result = writer.putInt("screen_off_timeout", 60000)

        assertFalse(result)
    }

    @Test
    fun `putInt returns false when ShizukuProcessRunner exec returns null`() = runTest {
        every { Shizuku.pingBinder() } returns true
        every { Shizuku.checkSelfPermission() } returns PackageManager.PERMISSION_GRANTED
        every { ShizukuProcessRunner.exec(*anyVararg()) } returns null

        val result = writer.putInt("screen_off_timeout", 60000)

        assertFalse(result)
    }
}
