package com.example.yemekhane.data

import android.content.Context
import androidx.room.withTransaction
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Eşitlemeyle değişen bir gün. */
internal data class MenuChange(val date: LocalDate, val before: List<Meal>, val after: List<Meal>)

internal class MenuRepository(
    private val database: MenuDatabase,
    private val dayLocale: Locale = Campus.locale
) {
    /** Gün adları bağlamın arayüz dilinde gelir (Pazartesi / Monday). */
    constructor(context: Context) : this(MenuDatabase.get(context), context.uiLocale)

    private val dao = database.menuDao()

    suspend fun getWeeklyMenu(today: LocalDate = Campus.today()): List<DayMenu> = database.withTransaction {
        seedIfNeeded()
        val monday = Campus.menuWeekStart(today)
        (0L..4L).map { offset -> readDay(monday.plusDays(offset)) }
    }

    suspend fun getDayMenu(date: LocalDate): DayMenu? = database.withTransaction {
        seedIfNeeded()
        if (Campus.servesOn(date)) readDay(date) else null
    }

    /** Sunucunun kabul ettiği günlük menüyü saklar; hafta sonu ya da boş menü kaydedilmez. */
    suspend fun saveMenu(date: LocalDate, meals: List<Meal>): Boolean = database.withTransaction {
        if (!Campus.servesOn(date) || meals.isEmpty()) return@withTransaction false
        seedIfNeeded()
        putMenu(date.toString(), meals)
        true
    }

    /**
     * [from] ve sonrası için sunucudaki menüleri geçerli kılar: farklı olanlar yazılır, sunucuda olmayan yerel
     * değişiklikler silinir ve o gün örnek haftaya döner. Değişen günlerin eski ve yeni yemeklerini döndürür.
     */
    suspend fun replaceMenus(from: LocalDate, published: Map<LocalDate, List<Meal>>): List<MenuChange> =
        database.withTransaction {
            seedIfNeeded()
            val stored = dao.getDatedMeals(from.toString()).groupBy({ it.menuKey }, { it.toMeal() })
            val wanted = published.filterKeys { it >= from && Campus.servesOn(it) }.mapKeys { it.key.toString() }
            (stored.keys + wanted.keys).filter { stored[it] != wanted[it] }.map { key ->
                val date = LocalDate.parse(key)
                val before = readDay(date).meals
                dao.deleteMenu(key)
                wanted[key]?.let { putMenu(key, it) }
                MenuChange(date, before, readDay(date).meals)
            }.filter { it.before != it.after }
        }

    private suspend fun readDay(date: LocalDate): DayMenu {
        val meals = dao.getMeals(date.toString()).ifEmpty {
            dao.getMeals("weekday:${date.dayOfWeek.value}")
        }
        return DayMenu(date.dayOfWeek.getDisplayName(TextStyle.FULL, dayLocale), meals.map { it.toMeal() })
    }

    private suspend fun seedIfNeeded() {
        if (dao.hasSeedMenu()) return

        sampleWeek.forEachIndexed { index, day -> putMenu("weekday:${index + 1}", day.meals) }
    }

    private suspend fun putMenu(key: String, meals: List<Meal>) {
        dao.deleteMenu(key)
        dao.putMeals(meals.mapIndexed { index, meal ->
            MenuMeal(
                // Eski sürümlerden kalan yemek başı fiyat sütunları artık kullanılmaz (menü tek fiyat).
                key, index, meal.name, meal.category, meal.calorie, 0.0, 0.0,
                meal.allergens.encodeAllergens()
            )
        })
    }

    private val sampleWeek: List<DayMenu> = listOf(
        DayMenu(
            "Pazartesi",
            listOf(
                Meal("Mercimek Çorbası", "Çorba", 120),
                Meal("Tavuk Sote", "Ana Yemek", 310),
                Meal("Bulgur Pilavı", "Yan Yemek", 220),
                Meal("Ayran", "İçecek", 90)
            )
        ),
        DayMenu(
            "Salı",
            listOf(
                Meal("Ezogelin Çorbası", "Çorba", 110),
                Meal("Kuru Fasulye", "Ana Yemek", 280),
                Meal("Pirinç Pilavı", "Yan Yemek", 230),
                Meal("Cacık", "Yan Yemek", 80)
            )
        ),
        DayMenu(
            "Çarşamba",
            listOf(
                Meal("Yayla Çorbası", "Çorba", 130),
                Meal("Izgara Köfte", "Ana Yemek", 350),
                Meal("Makarna", "Yan Yemek", 240),
                Meal("Mevsim Salata", "Yan Yemek", 60)
            )
        ),
        DayMenu(
            "Perşembe",
            listOf(
                Meal("Domates Çorbası", "Çorba", 100),
                Meal("Fırın Tavuk But", "Ana Yemek", 330),
                Meal("Sebzeli Bulgur", "Yan Yemek", 210),
                Meal("Meyve", "Tatlı", 70)
            )
        ),
        DayMenu(
            "Cuma",
            listOf(
                Meal("Tarhana Çorbası", "Çorba", 115),
                Meal("Etli Nohut", "Ana Yemek", 300),
                Meal("Erişte", "Yan Yemek", 225),
                Meal("Sütlaç", "Tatlı", 180)
            )
        )
    )

}
