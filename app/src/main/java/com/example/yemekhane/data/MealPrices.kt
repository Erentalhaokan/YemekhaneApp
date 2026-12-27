package com.example.yemekhane.data

/**
 * Yemekhanede menü tek fiyattır: kart okutulunca bakiyeden bu tutar düşer, yemeklerin ayrı fiyatı yoktur.
 * 2026 için öğrenci ücreti 40 ₺ (Muş Alparslan Üniversitesi); personel ücreti doğrulanmamış bir tahmindir.
 * Yetkili Menü Yönetimi'nden değiştirir; sunucudaki değer her cihaza eşitlenir, bu cihazda son hâli saklanır.
 */
internal data class MealPrices(val student: Double, val staff: Double) {
    companion object {
        val DEFAULT = MealPrices(student = 40.0, staff = 80.0)
    }
}

private val pricePattern = Regex("""\d{1,6}([.,]\d{1,2})?""")

/** "40", "42,50" ya da "45.5"; sıfır, eksi ve bozuk girişler kabul edilmez. */
internal fun parsePrice(raw: String): Double? = raw.trim()
    .takeIf(pricePattern::matches)?.replace(',', '.')?.toDoubleOrNull()?.takeIf { it > 0.0 }

internal fun formatMealPrices(prices: MealPrices): String = "${prices.student}|${prices.staff}"

/** Kayıt bozuk ya da eksikse varsayılan fiyatlar kullanılır. */
internal fun parseMealPrices(raw: String?): MealPrices {
    val parts = raw?.split('|')?.map { it.toDoubleOrNull()?.takeIf { value -> value > 0.0 } }
    val student = parts?.getOrNull(0)
    val staff = parts?.getOrNull(1)
    return if (parts?.size == 2 && student != null && staff != null) MealPrices(student, staff) else MealPrices.DEFAULT
}
