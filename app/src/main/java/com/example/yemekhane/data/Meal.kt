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
