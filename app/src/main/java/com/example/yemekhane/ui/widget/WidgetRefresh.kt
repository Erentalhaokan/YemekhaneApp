package com.example.yemekhane.ui.widget

import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.ServiceHours
import com.example.yemekhane.data.slotStartOn
import com.example.yemekhane.data.Slot
import java.time.Instant

/**
 * Widget'ın kendiliğinden yenileneceği an: hizmet günü bir sonraki dilim sınırı (11:00, 11:20 … 14:00),
 * yoksa kampüs saatiyle gece yarısı (yeni günün menüsü).
 */
internal fun nextWidgetRefresh(now: Instant): Instant {
    val today = now.atZone(Campus.timeZone).toLocalDate()
    val midnight = today.plusDays(1).atStartOfDay(Campus.timeZone).toInstant()
    if (!Campus.servesOn(today)) return midnight
    return (0..ServiceHours.SLOT_COUNT).asSequence()
        .map { slotStartOn(today, Slot(it)) } // Slot(9) başlangıcı kapanış anıdır (14:00)
        .firstOrNull { it.isAfter(now) } ?: midnight
}
