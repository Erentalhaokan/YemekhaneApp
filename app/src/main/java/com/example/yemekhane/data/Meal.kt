package com.example.yemekhane.data

/**
 * Tek bir yemek kalemini temsil eder (orn. "Mercimek Çorbası").
 * studentPrice / staffPrice: çoğu üniversite yemekhanesinde olduğu gibi
 * öğrenci ve personel için farklı ücretlendirme.
 */
data class Meal(
    val name: String,
    val category: String,
    val calorie: Int,
    val studentPrice: Double,
    val staffPrice: Double,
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

    val totalStudentPrice: Double
        get() = meals.sumOf { it.studentPrice }

    val totalStaffPrice: Double
        get() = meals.sumOf { it.staffPrice }
}
