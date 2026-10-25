package com.dhruvanbhalara.dozetap.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Unit tests verifying semantic color mapping and Material 3 integration.
 */
class DozeTapSemanticColorsTest {

    @Test
    fun semanticColors_defaultInstances_areDefined() {
        assertNotNull(LightSemanticColors.success)
        assertNotNull(LightSemanticColors.warning)
        assertNotNull(LightSemanticColors.info)
        assertNotNull(LightSemanticColors.activeKeepScreenOn)

        assertNotNull(DarkSemanticColors.success)
        assertNotNull(DarkSemanticColors.warning)
        assertNotNull(DarkSemanticColors.info)
        assertNotNull(DarkSemanticColors.activeKeepScreenOn)

        assertNotNull(AmoledSemanticColors.success)
        assertNotNull(AmoledSemanticColors.warning)
        assertNotNull(AmoledSemanticColors.info)
        assertNotNull(AmoledSemanticColors.activeKeepScreenOn)
    }

    @Test
    fun colorScheme_toDozeTapSemanticColors_mapsTertiaryToActiveKeepScreenOn_forLight() {
        val customTertiary = Color(0xFF123456)
        val customOnTertiary = Color(0xFF654321)
        val customTertiaryContainer = Color(0xFFABCDEF)

        val colorScheme = lightColorScheme(
            tertiary = customTertiary,
            onTertiary = customOnTertiary,
            tertiaryContainer = customTertiaryContainer
        )

        val mapped = colorScheme.toDozeTapSemanticColors(isDark = false)
        assertEquals(customTertiary, mapped.activeKeepScreenOn)
        assertEquals(customOnTertiary, mapped.onActiveKeepScreenOn)
        assertEquals(customTertiaryContainer, mapped.activeKeepScreenOnContainer)
        assertEquals(LightSuccess, mapped.success)
        assertEquals(LightWarning, mapped.warning)
    }

    @Test
    fun colorScheme_toDozeTapSemanticColors_mapsTertiaryToActiveKeepScreenOn_forDark() {
        val customTertiary = Color(0xFF112233)
        val customOnTertiary = Color(0xFF445566)
        val customTertiaryContainer = Color(0xFF778899)

        val colorScheme = darkColorScheme(
            tertiary = customTertiary,
            onTertiary = customOnTertiary,
            tertiaryContainer = customTertiaryContainer
        )

        val mapped = colorScheme.toDozeTapSemanticColors(isDark = true)
        assertEquals(customTertiary, mapped.activeKeepScreenOn)
        assertEquals(customOnTertiary, mapped.onActiveKeepScreenOn)
        assertEquals(customTertiaryContainer, mapped.activeKeepScreenOnContainer)
        assertEquals(DarkSuccess, mapped.success)
        assertEquals(DarkWarning, mapped.warning)
    }
}
