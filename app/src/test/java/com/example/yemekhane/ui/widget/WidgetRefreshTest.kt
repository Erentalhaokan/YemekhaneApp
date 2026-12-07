package com.example.yemekhane.ui.widget

import com.example.yemekhane.data.Occupancy
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class WidgetRefreshTest {
    private val noon = Instant.parse("2026-12-07T09:00:00Z") // İstanbul 12:00
    private val midnight = Instant.parse("2026-12-07T21:00:00Z") // İstanbul 8 Aralık 00:00

    @Test
    fun freshOccupancyRefreshesTheMomentItTurnsStale() {
        val updatedAt = noon.minusSeconds(5 * 60L)
        assertEquals(updatedAt.plusSeconds(15 * 60L), nextWidgetRefresh(noon, Occupancy(1, 0, updatedAt)))
    }

    @Test
    fun alreadyStaleOccupancyWaitsForTheNextCampusDay() {
        assertEquals(midnight, nextWidgetRefresh(noon, Occupancy(1, 0, noon.minusSeconds(60 * 60L))))
    }

    @Test
    fun staleMomentAfterMidnightStillRefreshesAtMidnight() {
        val lateEvening = Instant.parse("2026-12-07T20:55:00Z") // 23:55
        assertEquals(midnight, nextWidgetRefresh(lateEvening, Occupancy(1, 0, lateEvening.minusSeconds(5 * 60L))))
    }

    @Test
    fun withoutOccupancyItRefreshesAtMidnight() {
        assertEquals(midnight, nextWidgetRefresh(noon, null))
    }
}
