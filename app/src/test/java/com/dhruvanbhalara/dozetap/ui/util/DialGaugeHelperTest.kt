package com.dhruvanbhalara.dozetap.ui.util

import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DialGaugeHelperTest {

    @Test
    fun calculateProgress_mapsDefaultPresetsLinearlyAcrossSteps() {
        val presets = TimeoutOption.DEFAULT_PRESETS // 8 items: 15s, 30s, 1m, 2m, 5m, 10m, 30m, NEVER
        assertEquals(0.0f, DialGaugeHelper.calculateProgress(presets[0].milliseconds), 0.001f)
        assertEquals(1.0f / 7.0f, DialGaugeHelper.calculateProgress(presets[1].milliseconds), 0.001f)
        assertEquals(2.0f / 7.0f, DialGaugeHelper.calculateProgress(presets[2].milliseconds), 0.001f)
        assertEquals(1.0f, DialGaugeHelper.calculateProgress(presets.last().milliseconds), 0.001f)
    }

    @Test
    fun calculateProgress_handlesKeepAwakeAndNeverAsOne() {
        assertEquals(1.0f, DialGaugeHelper.calculateProgress(Int.MAX_VALUE), 0.001f)
        assertEquals(1.0f, DialGaugeHelper.calculateProgress(TimeoutOption.NEVER.milliseconds), 0.001f)
    }

    @Test
    fun calculateSweepAngle_scalesWithProgress() {
        val totalSweep = 240f
        assertEquals(0f, DialGaugeHelper.calculateSweepAngle(0.0f, totalSweep), 0.001f)
        assertEquals(120f, DialGaugeHelper.calculateSweepAngle(0.5f, totalSweep), 0.001f)
        assertEquals(240f, DialGaugeHelper.calculateSweepAngle(1.0f, totalSweep), 0.001f)
    }

    @Test
    fun calculateTickAngle_returnsCorrectAngleForStep() {
        val startAngle = 150f
        val totalSweep = 240f
        // 8 steps -> indices 0..7
        val tick0 = DialGaugeHelper.calculateTickAngle(0, 8, startAngle, totalSweep)
        val tick7 = DialGaugeHelper.calculateTickAngle(7, 8, startAngle, totalSweep)
        assertEquals(150f, tick0, 0.001f)
        assertEquals(390f, tick7, 0.001f)
    }

    @Test
    fun calculateTickCoordinates_returnsUnitVector() {
        val center = 100f
        val radius = 80f
        val (x, y) = DialGaugeHelper.calculateTickPosition(center, center, radius, 180f)
        assertEquals(20f, x, 0.01f) // cos(180) = -1 -> 100 - 80 = 20
        assertEquals(100f, y, 0.01f) // sin(180) = 0 -> 100 + 0 = 100
    }
}
