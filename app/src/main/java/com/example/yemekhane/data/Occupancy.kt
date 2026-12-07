package com.example.yemekhane.data

import java.time.Instant

internal enum class OccupancyLevel { QUIET, MODERATE, BUSY }

internal data class Occupancy(val entries: Long, val exits: Long, val updatedAt: Instant) {
    val people: Long
        get() = entries - exits

    // Capacity is 100 in the week 2 prototype, so the count also equals the percentage.
    val percentage: Long
        get() = people * 100 / CAPACITY

    val level: OccupancyLevel
        get() = when {
            percentage < 50 -> OccupancyLevel.QUIET
            percentage < 80 -> OccupancyLevel.MODERATE
            else -> OccupancyLevel.BUSY
        }

    /** Verinin 15 dakika sonra eskimiş sayıldığı an. */
    val staleAt: Instant
        get() = updatedAt.plusSeconds(15 * 60L)

    fun isStale(now: Instant): Boolean =
        !isSameCampusDay(now) || now.isBefore(updatedAt) || !now.isBefore(staleAt)

    fun peopleToday(now: Instant): Long = if (isSameCampusDay(now)) people else 0L

    fun record(entry: Boolean, now: Instant): Occupancy {
        val base = if (isSameCampusDay(now)) this else Occupancy(0, 0, now)
        return when {
            entry -> base.copy(entries = base.entries + 1, updatedAt = now)
            base.people > 0 -> base.copy(exits = base.exits + 1, updatedAt = now)
            else -> this
        }
    }

    private fun isSameCampusDay(now: Instant): Boolean =
        now.atZone(Campus.timeZone).toLocalDate() == updatedAt.atZone(Campus.timeZone).toLocalDate()

    companion object {
        const val CAPACITY = 100
    }
}
