package com.dhruvanbhalara.dozetap.service

import org.junit.Assert.assertEquals
import org.junit.Test

class DozeTapTileServiceTest {

    @Test
    fun resolveTileDisplayLabel_mapsPresetsDirectly() {
        assertEquals("15s", resolveTileDisplayLabel("15s"))
        assertEquals("30s", resolveTileDisplayLabel("30s"))
        assertEquals("1m", resolveTileDisplayLabel("1m"))
        assertEquals("2m", resolveTileDisplayLabel("2m"))
        assertEquals("5m", resolveTileDisplayLabel("5m"))
        assertEquals("10m", resolveTileDisplayLabel("10m"))
        assertEquals("30m", resolveTileDisplayLabel("30m"))
    }

    @Test
    fun resolveTileDisplayLabel_mapsNeverAndAwakeToInfinity() {
        assertEquals("∞", resolveTileDisplayLabel("Never"))
        assertEquals("∞", resolveTileDisplayLabel("never"))
        assertEquals("∞", resolveTileDisplayLabel("Awake"))
        assertEquals("∞", resolveTileDisplayLabel("awake"))
    }
}
