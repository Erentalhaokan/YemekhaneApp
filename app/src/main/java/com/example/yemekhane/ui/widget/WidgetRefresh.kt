package com.example.yemekhane.ui.widget

import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.Occupancy
import java.time.Instant

/**
 * Widget'ın kendiliğinden yenileneceği an: yoğunluk verisinin eskidiği an ya da
 * kampüs saatiyle gece yarısı (yeni günün menüsü), hangisi önce gelirse.
 */
internal fun nextWidgetRefresh(now: Instant, occupancy: Occupancy?): Instant {
    val midnight = now.atZone(Campus.timeZone).toLocalDate().plusDays(1).atStartOfDay(Campus.timeZone).toInstant()
    return occupancy?.staleAt?.takeIf { it.isAfter(now) && it.isBefore(midnight) } ?: midnight
}
