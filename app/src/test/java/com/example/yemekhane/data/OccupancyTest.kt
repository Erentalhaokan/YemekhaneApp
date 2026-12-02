package com.example.yemekhane.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class OccupancyTest {
    private val now = Instant.parse("2026-12-02T09:15:00Z")

    @Test
    fun thresholdsMatchTheReport() {
        assertEquals(OccupancyLevel.QUIET, Occupancy(49, 0, now).level)
        assertEquals(OccupancyLevel.MODERATE, Occupancy(59, 9, now).level)
        assertEquals(OccupancyLevel.MODERATE, Occupancy(79, 0, now).level)
        assertEquals(OccupancyLevel.BUSY, Occupancy(90, 10, now).level)
        assertEquals(105L, Occupancy(110, 5, now).percentage)
    }

    @Test
    fun dataBecomeStaleAtFifteenMinutes() {
        val occupancy = Occupancy(80, 14, now)
        assertEquals(66L, occupancy.people)
        assertFalse(occupancy.isStale(now.plusSeconds(899)))
        assertTrue(occupancy.isStale(now.plusSeconds(900)))
        assertTrue(occupancy.isStale(now.minusSeconds(1)))
    }

    @Test
    fun countersCannotGoNegativeAndResetOnANewCampusDay() {
        val empty = Occupancy(10, 10, now)
        assertEquals(empty, empty.record(entry = false, now = now.plusSeconds(5)))
        val later = Instant.parse("2026-12-02T21:01:00Z")
        val updated = Occupancy(80, 14, now).record(entry = true, now = later)
        assertEquals(Occupancy(1, 0, later), updated)
        assertEquals(0L, updated.record(entry = false, now = later).people)
    }

    @Test
    fun yesterdayIsStaleEvenWhenTheLastUpdateWasOneMinuteAgo() {
        val last = Instant.parse("2026-12-02T20:59:00Z")
        val yesterday = Occupancy(80, 14, last)
        assertEquals(0L, yesterday.peopleToday(last.plusSeconds(60)))
        assertTrue(yesterday.isStale(last.plusSeconds(60)))
    }
}
