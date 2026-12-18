package com.example.yemekhane.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

internal enum class OccupancyLevel { QUIET, MODERATE, BUSY }

/** Rapordaki eşikler: %50 altı sakin, %80 altı orta, üstü yoğun. */
internal fun levelOf(percent: Int): OccupancyLevel = when {
    percent < 50 -> OccupancyLevel.QUIET
    percent < 80 -> OccupancyLevel.MODERATE
    else -> OccupancyLevel.BUSY
}

/** Yemekhanenin hizmet saatleri: hafta içi 11:00–14:00, 20 dakikalık 9 dilim. */
internal object ServiceHours {
    val OPEN: LocalTime = LocalTime.of(11, 0)
    const val SLOT_MINUTES = 20L
    const val SLOT_COUNT = 9

    /** Gerçek ölçüm yokken kullanılan tahmini doluluk yüzdeleri; öğle arasında (12:00–12:40) zirve. */
    val DEFAULT_PERCENTS = listOf(25, 40, 65, 90, 95, 80, 60, 40, 20)

    val CLOSE: LocalTime = OPEN.plusMinutes(SLOT_MINUTES * SLOT_COUNT)

    val slots: List<Slot> = List(SLOT_COUNT, ::Slot)
}

internal data class Slot(val index: Int) {
    val start: LocalTime get() = ServiceHours.OPEN.plusMinutes(ServiceHours.SLOT_MINUTES * index)
    val end: LocalTime get() = start.plusMinutes(ServiceHours.SLOT_MINUTES)
    val label: String get() = "$start–$end"
}

internal sealed interface ServiceStatus {
    data object BeforeOpen : ServiceStatus
    data class Open(val slot: Slot) : ServiceStatus
    data object AfterClose : ServiceStatus
    data object NoService : ServiceStatus
}

/** Verilen anın kampüs saatine göre hangi dilime düştüğü; dilim başlangıcı o dilime aittir. */
internal fun serviceStatus(now: Instant): ServiceStatus {
    val local = now.atZone(Campus.timeZone)
    if (!Campus.servesOn(local.toLocalDate())) return ServiceStatus.NoService
    val time = local.toLocalTime()
    return when {
        time < ServiceHours.OPEN -> ServiceStatus.BeforeOpen
        time >= ServiceHours.CLOSE -> ServiceStatus.AfterClose
        else -> ServiceStatus.Open(Slot((ChronoUnit.MINUTES.between(ServiceHours.OPEN, time) / ServiceHours.SLOT_MINUTES).toInt()))
    }
}

/** En düşük tahmini dilim; eşitlikte daha erken olanı. */
internal fun quietestSlot(percents: List<Int>): Slot = Slot(percents.indexOf(percents.min()))

/**
 * "Ne zaman gideyim?": henüz bitmemiş dilimler (o anki dahil) arasında en düşük tahmini olanı; eşitlikte erken olanı.
 * Kapanıştan sonra ve hafta sonu null.
 */
internal fun quietestSlotFrom(now: Instant, percents: List<Int>): Slot? {
    val first = when (val status = serviceStatus(now)) {
        ServiceStatus.BeforeOpen -> 0
        is ServiceStatus.Open -> status.slot.index
        else -> return null
    }
    return ServiceHours.slots.drop(first).minByOrNull { percents[it.index] }
}

/** Kayıtlı metni 9 tane 0–100 yüzdeye çevirir; eksik ya da bozuksa varsayılan tahminler. */
internal fun parseSlotPercents(raw: String?): List<Int> {
    val values = raw?.split(',')?.map { it.trim().toIntOrNull() }
    return if (values?.size == ServiceHours.SLOT_COUNT && values.all { it != null && it in 0..100 }) {
        values.filterNotNull()
    } else {
        ServiceHours.DEFAULT_PERCENTS
    }
}

internal fun formatSlotPercents(percents: List<Int>): String = percents.joinToString(",")

internal fun slotStartOn(date: LocalDate, slot: Slot): Instant = date.atTime(slot.start).atZone(Campus.timeZone).toInstant()

/**
 * "Sakinleşince" bildiriminin bir sonraki anı: yüzdesi eşiğin altında olan ve ya günün ilk dilimi
 * ya da önceki dilimi eşiğin üstünde olan dilimin başı. Böylece sakin dilimler art arda gelse de tek bildirim gider.
 * Hiçbir dilim eşiğin altında değilse null.
 */
internal fun nextQuietSlotStart(now: Instant, percents: List<Int>, threshold: Int): Instant? {
    val starts = ServiceHours.slots.filter { slot ->
        percents[slot.index] < threshold && (slot.index == 0 || percents[slot.index - 1] >= threshold)
    }
    if (starts.isEmpty()) return null
    val today = now.atZone(Campus.timeZone).toLocalDate()
    return generateSequence(today) { it.plusDays(1) }
        .take(8)
        .filter(Campus::servesOn)
        .flatMap { date -> starts.asSequence().map { slotStartOn(date, it) } }
        .firstOrNull { it.isAfter(now) }
}
