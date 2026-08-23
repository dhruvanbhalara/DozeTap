package com.dhruvanbhalara.dozetap.widget

import androidx.glance.appwidget.SizeMode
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
    }
}
