package com.example.yemekhane.data

import android.content.Context
import androidx.room.withTransaction
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

internal class MenuRepository(
    private val database: MenuDatabase,
    private val dayLocale: Locale = Campus.locale
) {
    /** Gün adları bağlamın arayüz dilinde gelir (Pazartesi / Monday). */
    constructor(context: Context) : this(MenuDatabase.get(context), context.uiLocale)

    private val dao = database.menuDao()

    suspend fun getWeeklyMenu(today: LocalDate = Campus.today()): List<DayMenu> = database.withTransaction {
        seedIfNeeded()
        val monday = today.with(DayOfWeek.MONDAY)
        (0L..4L).map { offset -> readDay(monday.plusDays(offset)) }
    }

    suspend fun getDayMenu(date: LocalDate): DayMenu? = database.withTransaction {
        seedIfNeeded()
        if (Campus.servesOn(date)) readDay(date) else null
    }

    suspend fun saveMeal(date: LocalDate, index: Int, meal: Meal): Boolean =
        database.withTransaction {
            if (!Campus.servesOn(date)) return@withTransaction false
            seedIfNeeded()
            val meals = readDay(date).meals.toMutableList()
            when (index) {
                meals.size -> meals.add(meal)
                in meals.indices -> meals[index] = meal
                else -> return@withTransaction false
            }
            putMenu(date.toString(), meals)
            true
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
