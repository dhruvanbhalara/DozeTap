package com.dhruvanbhalara.dozetap.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ColorThemeTest {

    @Test
    fun lightThemeColors_areDefinedWithHighContrast() {
        assertEquals(Color(0xFF059669), PrimarySeed)
        assertEquals(Color(0xFF059669), LightPrimary)
        assertEquals(Color(0xFFFFFFFF), LightOnPrimary)
        assertEquals(Color(0xFFF8FAFC), LightBackground)
        assertEquals(Color(0xFFFFFFFF), LightSurface)
        assertEquals(Color(0xFFD1FAE5), LightPrimaryContainer)
        assertEquals(Color(0xFF064E3B), LightOnPrimaryContainer)
    }

    @Test
    fun darkThemeColors_areDefinedWithEmeraldAuroraRamp() {
        assertEquals(Color(0xFF34D399), DarkPrimary)
        assertEquals(Color(0xFF022C22), DarkOnPrimary)
        assertEquals(Color(0xFF0B1512), DarkBackground)
        assertEquals(Color(0xFF142420), DarkSurface)
        assertEquals(Color(0xFF064E3B), DarkPrimaryContainer)
        assertEquals(Color(0xFFD1FAE5), DarkOnPrimaryContainer)
    }

    @Test
    fun amoledThemeColors_usePitchBlackBackground() {
        assertEquals(Color(0xFF000000), AmoledBackground)
        assertEquals(Color(0xFF0E1714), AmoledSurface)
        assertEquals(Color(0xFF34D399), DarkPrimary)
        assertEquals(Color(0xFF0E1714), AmoledSurfaceContainer)
    }

    @Test
    fun semanticColors_mapCorrectlyAcrossThemes() {
        val lightSemantic = LightSemanticColors
        val darkSemantic = DarkSemanticColors
        val amoledSemantic = AmoledSemanticColors

        assertNotNull(lightSemantic.activeKeepScreenOn)
        assertNotNull(darkSemantic.activeKeepScreenOn)
        assertNotNull(amoledSemantic.activeKeepScreenOn)
        assertEquals(Color(0xFF0284C7), lightSemantic.activeKeepScreenOn)
        assertEquals(Color(0xFF38BDF8), darkSemantic.activeKeepScreenOn)
        assertEquals(Color(0xFF38BDF8), amoledSemantic.activeKeepScreenOn)
    }
}
