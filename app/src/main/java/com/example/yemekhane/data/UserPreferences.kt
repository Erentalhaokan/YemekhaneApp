package com.example.yemekhane.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Favoriler, yemek puanları, alerjen seçimi ve bildirim ayarları yalnızca bu cihazda saklanır.
 * Menü ücreti ve yoğunluk tahminleri sunucudaki değerlerin son eşitlenen kopyasıdır.
 */
internal class UserPreferences(context: Context) {
    val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    val favorites: Set<String>
        get() = prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty()

    fun isFavorite(name: String) = favorites.any { it.equals(name.trim(), ignoreCase = true) }

    /** Yemeği favorilere ekler ya da çıkarır; yeni durumu döndürür. */
    fun toggleFavorite(name: String): Boolean {
        val clean = name.trim()
        val current = favorites
        val adding = current.none { it.equals(clean, ignoreCase = true) }
        val updated = if (adding) current + clean else current.filterNot { it.equals(clean, ignoreCase = true) }.toSet()
        prefs.edit().putStringSet(KEY_FAVORITES, updated).apply()
        return adding
    }

    val ratings: Map<String, Int>
        get() = decodeRatings(prefs.getStringSet(KEY_RATINGS, emptySet()).orEmpty())

    /** Yemeğe verilen puan (1–5); puan verilmemişse null. */
    fun rating(name: String): Int? = ratings[ratingKey(name)]

    /** Puanı kaydeder; null puanı kaldırır. */
    fun setRating(name: String, rating: Int?) {
        val updated = ratings.toMutableMap()
        if (rating == null) updated.remove(ratingKey(name)) else updated[ratingKey(name)] = rating.coerceIn(1, 5)
        prefs.edit().putStringSet(KEY_RATINGS, encodeRatings(updated)).apply()
    }

    var allergens: Set<Allergen>
        get() = prefs.getStringSet(KEY_ALLERGENS, emptySet()).orEmpty()
            .mapNotNull { id -> Allergen.entries.firstOrNull { it.id == id } }.toSet()
        set(value) = prefs.edit().putStringSet(KEY_ALLERGENS, value.map { it.id }.toSet()).apply()

    var menuNotification: Boolean
        get() = prefs.getBoolean(KEY_MENU, false)
        set(value) = prefs.edit().putBoolean(KEY_MENU, value).apply()

    var quietNotification: Boolean
        get() = prefs.getBoolean(KEY_QUIET, false)
        set(value) = prefs.edit().putBoolean(KEY_QUIET, value).apply()

    var favoriteNotification: Boolean
        get() = prefs.getBoolean(KEY_FAVORITE_ALERT, false)
        set(value) = prefs.edit().putBoolean(KEY_FAVORITE_ALERT, value).apply()

    /** Günün menüsü bildiriminin saati, gece yarısından itibaren dakika (varsayılan 10:30). */
    var menuMinutes: Int
        get() = prefs.getInt(KEY_MENU_MINUTES, 10 * 60 + 30)
        set(value) = prefs.edit().putInt(KEY_MENU_MINUTES, value.coerceIn(0, 24 * 60 - 1)).apply()

    /** Yoğunluk bu yüzdenin altına düşünce "sakin" bildirimi gider. */
    var quietThreshold: Int
        get() = prefs.getInt(KEY_QUIET_THRESHOLD, 40)
        set(value) = prefs.edit().putInt(KEY_QUIET_THRESHOLD, value.coerceIn(5, 100)).apply()

    /**
     * 11:00–14:00 arasındaki 9 dilimin tahmini doluluk yüzdeleri. Yetkili Menü Yönetimi'nden düzeltir;
     * kayıt yoksa ya da bozuksa varsayılan tahminler kullanılır.
     */
    var slotPercents: List<Int>
        get() = parseSlotPercents(prefs.getString(KEY_SLOT_PERCENTS, null))
        set(value) = prefs.edit().putString(KEY_SLOT_PERCENTS, formatSlotPercents(value)).apply()

    /** Menünün tek fiyatı (öğrenci, personel); kayıt yoksa ya da bozuksa 2026 fiyatları. */
    var mealPrices: MealPrices
        get() = parseMealPrices(prefs.getString(KEY_MEAL_PRICES, null))
        set(value) = prefs.edit().putString(KEY_MEAL_PRICES, formatMealPrices(value)).apply()

    /** Uygulama içinden seçilen dil etiketi ("tr", "en"); telefonun dili için null. */
    var language: String?
        get() = prefs.getString(KEY_LANGUAGE, null)
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    companion object {
        const val FILE = "user_prefs"
        private const val KEY_MEAL_PRICES = "meal_prices"
        const val KEY_FAVORITES = "favorites"
        const val KEY_ALLERGENS = "allergens"
        private const val KEY_RATINGS = "meal_ratings"
        private const val KEY_MENU = "notify_menu"
        private const val KEY_QUIET = "notify_quiet"
        private const val KEY_FAVORITE_ALERT = "notify_favorite"
        private const val KEY_MENU_MINUTES = "menu_minutes"
        private const val KEY_QUIET_THRESHOLD = "quiet_threshold"
        private const val KEY_SLOT_PERCENTS = "slot_percents"
        private const val KEY_LANGUAGE = "app_language"
    }
}
