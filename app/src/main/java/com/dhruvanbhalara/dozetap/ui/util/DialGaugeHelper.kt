package com.dhruvanbhalara.dozetap.ui.util

import com.dhruvanbhalara.dozetap.domain.model.TimeoutOption
import kotlin.math.cos
import kotlin.math.sin

/**
 * Utility helper for calculating circular dial gauge progress, sweep angles, and tick marker coordinates.
 */
object DialGaugeHelper {

    private val PRESETS = TimeoutOption.DEFAULT_PRESETS

    /**
     * Calculates normalized progress (0.0f to 1.0f) for a given screen timeout in milliseconds.
     * Maps the 8 standard presets uniformly across the dial range.
     */
    fun calculateProgress(milliseconds: Int): Float {
        if (milliseconds == Int.MAX_VALUE || milliseconds <= 0) {
            return if (milliseconds == Int.MAX_VALUE) 1.0f else 0.0f
        }

        val exactIndex = PRESETS.indexOfFirst { it.milliseconds == milliseconds }
        if (exactIndex != -1) {
            return exactIndex.toFloat() / (PRESETS.size - 1).toFloat()
        }

        // Interpolate for custom milliseconds
        for (i in 0 until PRESETS.size - 1) {
            val lower = PRESETS[i].milliseconds
            val upper = PRESETS[i + 1].milliseconds
            if (upper == Int.MAX_VALUE) {
                return 1.0f
            }
            if (milliseconds in lower..upper) {
                val fraction = (milliseconds - lower).toFloat() / (upper - lower).toFloat()
                return (i + fraction) / (PRESETS.size - 1).toFloat()
            }
        }

        return if (milliseconds > PRESETS[PRESETS.size - 2].milliseconds) 1.0f else 0.0f
    }

    /**
     * Calculates the arc sweep angle corresponding to progress.
     */
    fun calculateSweepAngle(progress: Float, totalSweep: Float = 240f): Float {
        return (progress.coerceIn(0f, 1f)) * totalSweep
    }

    /**
     * Calculates the angle in degrees for a specific step index on the arc.
     */
    fun calculateTickAngle(index: Int, totalSteps: Int = 8, startAngle: Float = 150f, totalSweep: Float = 240f): Float {
        if (totalSteps <= 1) return startAngle
        val fraction = index.toFloat() / (totalSteps - 1).toFloat()
        return startAngle + (fraction * totalSweep)
    }

    /**
     * Calculates (x, y) coordinates for a tick marker at a given center, radius, and angle.
     */
    fun calculateTickPosition(centerX: Float, centerY: Float, radius: Float, angleDegrees: Float): Pair<Float, Float> {
        val angleRadians = Math.toRadians(angleDegrees.toDouble())
        val x = centerX + (radius * cos(angleRadians)).toFloat()
        val y = centerY + (radius * sin(angleRadians)).toFloat()
        return Pair(x, y)
    }
}
