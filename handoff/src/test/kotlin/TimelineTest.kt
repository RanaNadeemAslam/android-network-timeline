package dev.nadeemaslam.handoff

import org.junit.Assert.*
import org.junit.Test

class TimelineTest {
    private val t = Timeline(100)
    private val wifi = Link("Wi-Fi", true)
    private val cell = Link("Cellular", true)

    @Test fun oldLossCannotEraseTheNewNetwork() {
        t.available(1, 100)
        t.update(1, wifi, 105)
        t.available(2, 125)
        assertNull(t.lost(1, 135))
        assertNull(t.update(1, wifi, 140))
        assertEquals(Entry(60, "#2 Cellular · validated after 35 ms"), t.update(2, cell, 160))
    }

    @Test fun countsGapThroughSelectionAndValidation() {
        t.available(1, 100)
        t.update(1, wifi, 120)
        t.lost(1, 130)
        t.available(2, 160)
        t.update(2, cell.copy(validated = false), 170)
        assertTrue(t.update(2, cell, 200)!!.message.endsWith("70 ms"))
    }

    @Test fun deduplicatesAndHandlesRevalidation() {
        t.available(1, 100)
        assertNull(t.available(1, 110))
        t.update(1, wifi, 120)
        assertNull(t.update(1, wifi, 140))
        t.update(1, wifi.copy(validated = false), 150)
        assertTrue(t.update(1, wifi, 153)!!.message.endsWith("3 ms"))
    }
}
