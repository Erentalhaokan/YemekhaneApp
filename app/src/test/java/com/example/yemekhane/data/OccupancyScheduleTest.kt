package com.example.yemekhane.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

/** Saatler İstanbul'a göre; Instant'lar UTC (İstanbul = UTC+3). 2026-12-07 Pazartesi. */
class OccupancyScheduleTest {
    private fun at(utc: String) = Instant.parse(utc)

    @Test
    fun nineTwentyMinuteSlotsFromElevenToTwo() {
        val slots = ServiceHours.slots
        assertEquals(9, slots.size)
        assertEquals("11:00–11:20", slots.first().label)
        assertEquals("12:00–12:20", slots[3].label)
        assertEquals("13:40–14:00", slots.last().label)
        assertEquals(listOf(25, 40, 65, 90, 95, 80, 60, 40, 20), ServiceHours.DEFAULT_PERCENTS)
    }

    @Test
    fun levelThresholdsMatchTheReport() {
        assertEquals(OccupancyLevel.QUIET, levelOf(49))
        assertEquals(OccupancyLevel.MODERATE, levelOf(50))
        assertEquals(OccupancyLevel.MODERATE, levelOf(79))
        assertEquals(OccupancyLevel.BUSY, levelOf(80))
    }

    @Test
    fun statusFollowsIstanbulTimeAndSlotBoundaries() {
        assertEquals(ServiceStatus.BeforeOpen, serviceStatus(at("2026-12-07T07:59:59Z"))) // 10:59:59
        assertEquals(ServiceStatus.Open(Slot(0)), serviceStatus(at("2026-12-07T08:00:00Z"))) // 11:00
        assertEquals(ServiceStatus.Open(Slot(2)), serviceStatus(at("2026-12-07T08:59:59Z"))) // 11:59:59
        assertEquals(ServiceStatus.Open(Slot(3)), serviceStatus(at("2026-12-07T09:00:00Z"))) // 12:00
        assertEquals(ServiceStatus.Open(Slot(8)), serviceStatus(at("2026-12-07T10:59:00Z"))) // 13:59
        assertEquals(ServiceStatus.AfterClose, serviceStatus(at("2026-12-07T11:00:00Z"))) // 14:00
    }

    @Test
    fun weekendHasNoService() {
        assertEquals(ServiceStatus.NoService, serviceStatus(at("2026-12-12T09:00:00Z"))) // Cumartesi 12:00
        assertEquals(ServiceStatus.NoService, serviceStatus(at("2026-12-13T09:00:00Z"))) // Pazar
    }

    @Test
    fun quietestSlotPicksTheFirstLowest() {
        assertEquals(Slot(8), quietestSlot(ServiceHours.DEFAULT_PERCENTS))
        assertEquals(Slot(1), quietestSlot(listOf(50, 10, 30, 10, 60, 70, 80, 90, 95)))
    }

    @Test
    fun brokenOrMissingEstimatesFallBackToDefaults() {
        val defaults = ServiceHours.DEFAULT_PERCENTS
        assertEquals(defaults, parseSlotPercents(null))
        assertEquals(defaults, parseSlotPercents(""))
        assertEquals(defaults, parseSlotPercents("10,20,30"))
        assertEquals(defaults, parseSlotPercents("10,20,30,40,50,60,70,80,abc"))
        assertEquals(defaults, parseSlotPercents("10,20,30,40,50,60,70,80,101"))
        assertEquals(listOf(0, 10, 20, 30, 40, 50, 60, 70, 100), parseSlotPercents("0,10,20,30,40,50,60,70,100"))
        assertEquals("0,10,20,30,40,50,60,70,100", formatSlotPercents(listOf(0, 10, 20, 30, 40, 50, 60, 70, 100)))
    }

    @Test
    fun quietNotificationStartsWhereTheCrowdDropsBelowTheThreshold() {
        val defaults = ServiceHours.DEFAULT_PERCENTS // 25,40,65,90,95,80,60,40,20
        // Eşik 50: 11:00 (ilk dilim, 25) ve 13:20 (40, öncesi 60) sakinleşme anlarıdır.
        assertEquals(at("2026-12-07T08:00:00Z"), nextQuietSlotStart(at("2026-12-07T06:00:00Z"), defaults, 50))
        assertEquals(at("2026-12-07T10:20:00Z"), nextQuietSlotStart(at("2026-12-07T08:00:00Z"), defaults, 50))
        // 13:20'den sonra bugün yok, yarın 11:00.
        assertEquals(at("2026-12-08T08:00:00Z"), nextQuietSlotStart(at("2026-12-07T10:20:00Z"), defaults, 50))
        // Cuma akşamı → Pazartesi 11:00.
        assertEquals(at("2026-12-14T08:00:00Z"), nextQuietSlotStart(at("2026-12-11T12:00:00Z"), defaults, 50))
    }

    @Test
    fun quietNotificationOnceWhenAllSlotsAreQuietAndNeverWhenAllAreBusy() {
        val allQuiet = List(9) { 10 }
        assertEquals(at("2026-12-08T08:00:00Z"), nextQuietSlotStart(at("2026-12-07T08:00:00Z"), allQuiet, 40))
        assertNull(nextQuietSlotStart(at("2026-12-07T06:00:00Z"), List(9) { 90 }, 40))
    }
}
