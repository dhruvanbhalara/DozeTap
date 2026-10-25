package com.dhruvanbhalara.dozetap.widget

import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DozeTapGlanceWidgetTest {

    @Test
    fun widget_hasResponsiveSizeMode() {
        val widget = DozeTapGlanceWidget()
        assertNotNull(widget.sizeMode)
        assertTrue(widget.sizeMode is SizeMode.Responsive)
    }

    @Test
    fun widget_stateDefinitionIsPreferences() {
        val widget = DozeTapGlanceWidget()
        assertNotNull(widget.stateDefinition)
        assertEquals(PreferencesGlanceStateDefinition, widget.stateDefinition)
    }

    @Test
    fun widget_actionCallbacks_areInstantiable() {
        val cycleCallback = CycleTimeoutActionCallback()
        val setPresetCallback = SetPresetActionCallback()
        val toggleKeepAwakeCallback = ToggleKeepAwakeActionCallback()

        assertNotNull(cycleCallback)
        assertNotNull(setPresetCallback)
        assertNotNull(toggleKeepAwakeCallback)
    }

    @Test
    fun widget_keysAndParameters_areProperlyDefined() {
        assertEquals("current_ms", CurrentMsKey.name)
        assertEquals("current_label", CurrentLabelKey.name)
        assertEquals("target_ms", TargetMsKeyParam.name)
    }

    @Test
    fun widget_timeoutPresets_matchOptions() {
        val presets = TimeoutOption.DEFAULT_PRESETS
        assertTrue(presets.isNotEmpty())
        assertEquals(8, presets.size)
        assertEquals(15_000, presets[0].milliseconds)
        assertEquals(30_000, presets[1].milliseconds)
        assertEquals(60_000, presets[2].milliseconds)
        assertEquals(120_000, presets[3].milliseconds)
        assertEquals(300_000, presets[4].milliseconds)
        assertEquals(600_000, presets[5].milliseconds)
        assertEquals(1_800_000, presets[6].milliseconds)
        assertEquals(Int.MAX_VALUE, presets[7].milliseconds)
    }
}
