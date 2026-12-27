package com.example.yemekhane.data

/**
 * Tek bir yemek kalemini temsil eder (orn. "Mercimek Çorbası").
 * Yemeklerin ayrı fiyatı yoktur; menü tek fiyattır ([MealPrices]).
 */
data class Meal(
    val name: String,
    val category: String,
    val calorie: Int,
    /** null: alerjen bilgisi doğrulanmadı; boş küme: doğrulandı, alerjen içermiyor. */
    val allergens: Set<Allergen>? = null
)

/**
 * Bir günün tüm menüsünü temsil eder.
 */
data class DayMenu(
    val dayName: String,
    val meals: List<Meal>
) {
    val totalCalorie: Int
        get() = meals.sumOf { it.calorie }
}

/** Sunucu kuralları bir günde en çok bu kadar yemek kabul eder. */
internal const val MAX_MEALS_PER_DAY = 10

/** [index]'teki yemeği değiştirir, sıradaki boş yerse ekler; geçersiz yer ya da dolu menü için null. */
internal fun List<Meal>.withMeal(index: Int, meal: Meal): List<Meal>? = when (index) {
    in indices -> toMutableList().also { it[index] = meal }
    size -> if (size < MAX_MEALS_PER_DAY) this + meal else null
    else -> null
}
