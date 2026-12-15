package com.example.yemekhane.data

import android.content.Context
import androidx.room.withTransaction
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.format.TextStyle

internal class MenuRepository(private val database: MenuDatabase) {
    constructor(context: Context) : this(MenuDatabase.get(context))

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

    suspend fun getOccupancy(): Occupancy = database.withTransaction {
        seedIfNeeded()
        readOccupancy()
    }

    suspend fun recordOccupancy(entry: Boolean): Occupancy? = database.withTransaction {
        seedIfNeeded()
        val current = readOccupancy()
        val updated = current.record(entry, Instant.now())
        if (updated == current) return@withTransaction null

        dao.putOccupancy(OccupancyRow(
            entries = updated.entries,
            exits = updated.exits,
            updatedAtMillis = updated.updatedAt.toEpochMilli()
        ))
        updated
    }

    private suspend fun readDay(date: LocalDate): DayMenu {
        val meals = dao.getMeals(date.toString()).ifEmpty {
            dao.getMeals("weekday:${date.dayOfWeek.value}")
        }
        return DayMenu(date.dayOfWeek.getDisplayName(TextStyle.FULL, Campus.locale), meals.map { it.toMeal() })
    }

    private suspend fun readOccupancy(): Occupancy {
        val row = dao.getOccupancy()
        return Occupancy(row.entries, row.exits, Instant.ofEpochMilli(row.updatedAtMillis))
    }

    private suspend fun seedIfNeeded() {
        if (dao.hasSeedMenu()) return

        sampleWeek.forEachIndexed { index, day -> putMenu("weekday:${index + 1}", day.meals) }
        dao.putOccupancy(OccupancyRow(entries = 80, exits = 14, updatedAtMillis = Instant.now().toEpochMilli()))
    }

    private suspend fun putMenu(key: String, meals: List<Meal>) {
        dao.putMeals(meals.mapIndexed { index, meal ->
            MenuMeal(
                key, index, meal.name, meal.category, meal.calorie, meal.studentPrice, meal.staffPrice,
                meal.allergens.encodeAllergens()
            )
        })
    }

    private val sampleWeek: List<DayMenu> = listOf(
        DayMenu(
            "Pazartesi",
            listOf(
                Meal("Mercimek Çorbası", "Çorba", 120, 3.0, 6.0),
                Meal("Tavuk Sote", "Ana Yemek", 310, 12.0, 22.0),
                Meal("Bulgur Pilavı", "Yan Yemek", 220, 4.0, 7.0),
                Meal("Ayran", "İçecek", 90, 2.0, 4.0)
            )
        ),
        DayMenu(
            "Salı",
            listOf(
                Meal("Ezogelin Çorbası", "Çorba", 110, 3.0, 6.0),
                Meal("Kuru Fasulye", "Ana Yemek", 280, 11.0, 20.0),
                Meal("Pirinç Pilavı", "Yan Yemek", 230, 4.0, 7.0),
                Meal("Cacık", "Yan Yemek", 80, 2.5, 5.0)
            )
        ),
        DayMenu(
            "Çarşamba",
            listOf(
                Meal("Yayla Çorbası", "Çorba", 130, 3.0, 6.0),
                Meal("Izgara Köfte", "Ana Yemek", 350, 15.0, 26.0),
                Meal("Makarna", "Yan Yemek", 240, 4.0, 7.0),
                Meal("Mevsim Salata", "Yan Yemek", 60, 2.0, 4.0)
            )
        ),
        DayMenu(
            "Perşembe",
            listOf(
                Meal("Domates Çorbası", "Çorba", 100, 3.0, 6.0),
                Meal("Fırın Tavuk But", "Ana Yemek", 330, 13.0, 23.0),
                Meal("Sebzeli Bulgur", "Yan Yemek", 210, 4.0, 7.0),
                Meal("Meyve", "Tatlı", 70, 3.0, 5.0)
            )
        ),
        DayMenu(
            "Cuma",
            listOf(
                Meal("Tarhana Çorbası", "Çorba", 115, 3.0, 6.0),
                Meal("Etli Nohut", "Ana Yemek", 300, 12.0, 21.0),
                Meal("Erişte", "Yan Yemek", 225, 4.0, 7.0),
                Meal("Sütlaç", "Tatlı", 180, 4.0, 7.0)
            )
        )
    )

}
