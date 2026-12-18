package com.example.yemekhane.data

/** Yemek puanları (1–5) yemek adına göre tutulur; ad Türkçe kuralıyla küçültülüp kırpılarak eşleştirilir. */
internal fun ratingKey(name: String): String = name.trim().lowercase(Campus.locale)

/** Saklama biçimi "puan|ad" (ör. "4|tavuk sote"); ad '|' içerse bile ilk ayraçtan bölünür. */
internal fun encodeRatings(ratings: Map<String, Int>): Set<String> =
    ratings.map { (key, rating) -> "$rating|$key" }.toSet()

/** Bozuk kayıtlar (1–5 dışı puan, boş ad, ayraç yok) sessizce atlanır. */
internal fun decodeRatings(stored: Set<String>): Map<String, Int> = stored.mapNotNull { entry ->
    val rating = entry.substringBefore('|', "").toIntOrNull()?.takeIf { it in 1..5 }
    val key = entry.substringAfter('|', "")
    if (rating == null || key.isEmpty()) null else key to rating
}.toMap()

internal data class RatedMeal(val name: String, val rating: Int, val days: List<String>)

/** Bu hafta menüde olup 4 ve üstü puan verilen en fazla 3 yemek: yüksek puan önce, eşitlikte haftada önce çıkan. */
internal fun bestRatedThisWeek(week: List<DayMenu>, ratings: Map<String, Int>): List<RatedMeal> {
    val days = linkedMapOf<String, Pair<String, MutableList<String>>>()
    week.forEach { day ->
        day.meals.forEach { meal ->
            val entry = days.getOrPut(ratingKey(meal.name)) { meal.name to mutableListOf() }
            if (day.dayName !in entry.second) entry.second += day.dayName
        }
    }
    return days.mapNotNull { (key, entry) ->
        ratings[key]?.takeIf { it >= 4 }?.let { RatedMeal(entry.first, it, entry.second) }
    }.sortedByDescending { it.rating }.take(3)
}
