package com.example.yemekhane.ui.widget

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

/** Widget her dilim sınırında (11:00 … 14:00) ve gece yarısı yenilenir. */
class WidgetRefreshTest {
    private val midnight = Instant.parse("2026-12-07T21:00:00Z") // İstanbul 8 Aralık 00:00

    @Test
    fun morningWaitsForOpening() {
        assertEquals(Instant.parse("2026-12-07T08:00:00Z"), nextWidgetRefresh(Instant.parse("2026-12-07T06:00:00Z")))
    }

    @Test
    fun duringServiceRefreshesAtTheNextSlotBoundary() {
        assertEquals(Instant.parse("2026-12-07T09:20:00Z"), nextWidgetRefresh(Instant.parse("2026-12-07T09:05:00Z")))
        // Tam sınırda bir sonrakine geçer.
        assertEquals(Instant.parse("2026-12-07T09:20:00Z"), nextWidgetRefresh(Instant.parse("2026-12-07T09:00:00Z")))
        // Son dilimde kapanış anı (14:00).
        assertEquals(Instant.parse("2026-12-07T11:00:00Z"), nextWidgetRefresh(Instant.parse("2026-12-07T10:50:00Z")))
    }

    @Test
    fun afterClosingRefreshesAtMidnight() {
        assertEquals(midnight, nextWidgetRefresh(Instant.parse("2026-12-07T11:00:00Z")))
    }

    @Test
    fun weekendRefreshesAtMidnight() {
        assertEquals(Instant.parse("2026-12-12T21:00:00Z"), nextWidgetRefresh(Instant.parse("2026-12-12T09:00:00Z")))
    }
}
