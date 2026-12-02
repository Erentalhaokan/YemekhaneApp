package com.example.yemekhane.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

internal object Campus {
    val locale: Locale = Locale.forLanguageTag("tr-TR")
    val timeZone: ZoneId = ZoneId.of("Europe/Istanbul")

    fun today(): LocalDate = LocalDate.now(timeZone)

    fun servesOn(date: LocalDate): Boolean = date.dayOfWeek < DayOfWeek.SATURDAY
}
