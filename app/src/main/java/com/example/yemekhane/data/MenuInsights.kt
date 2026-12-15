package com.example.yemekhane.data

import java.time.Instant

/** Yemeğin, kullanıcının seçtiği alerjenlerle kesişimi; bilgi yoksa boş küme. */
internal fun Meal.matchedAllergens(selected: Set<Allergen>): Set<Allergen> =
    allergens?.intersect(selected).orEmpty()

/** Seçili bir alerjen varken yemeğin alerjen bilgisi girilmemişse uyarı veremeyiz. */
internal fun Meal.allergenInfoMissing(selected: Set<Allergen>): Boolean = selected.isNotEmpty() && allergens == null

/** Favori yemeğin bu hafta hangi günlerde menüde olduğu (yalnızca menüde olanlar). */
internal fun favoriteDays(week: List<DayMenu>, favorites: Set<String>): Map<String, List<String>> =
    favorites.associateWith { fav ->
        week.filter { day -> day.meals.any { it.name.equals(fav, ignoreCase = true) } }.map { it.dayName }
    }.filterValues { it.isNotEmpty() }

/** Yoğunluk eşiğin üstündeyken (ya da eşitken) altına inerse true; böylece bildirim tekrarlanmaz. */
internal fun crossedBelow(previousPercent: Long, currentPercent: Long, threshold: Int): Boolean =
    previousPercent >= threshold && currentPercent < threshold

/** Günün menüsü bildiriminin bir sonraki zamanı: hizmet verilen (hafta içi) gün ve ayarlı saat. */
internal fun nextMenuReminder(now: Instant, minuteOfDay: Int): Instant =
    generateSequence(now.atZone(Campus.timeZone).toLocalDate()) { it.plusDays(1) }
        .filter(Campus::servesOn)
        .map { it.atTime(minuteOfDay / 60, minuteOfDay % 60).atZone(Campus.timeZone).toInstant() }
        .first { it.isAfter(now) }
