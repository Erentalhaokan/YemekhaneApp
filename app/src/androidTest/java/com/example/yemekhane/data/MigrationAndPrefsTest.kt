package com.example.yemekhane.data

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class MigrationAndPrefsTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @get:Rule
    val helper = MigrationTestHelper(instrumentation, MenuDatabase::class.java)

    @Test
    fun migrationKeepsExistingMealsAndAddsUnknownAllergens() {
        val name = "migration-${System.nanoTime()}.db"
        helper.createDatabase(name, 1).apply {
            execSQL("INSERT INTO meals (menuKey, position, name, category, calorie, studentPrice, staffPrice) VALUES ('weekday:1', 0, 'Mercimek', 'Çorba', 150, 3.0, 5.0)")
            close()
        }
        val db = helper.runMigrationsAndValidate(name, 2, true, MIGRATION_1_2)
        db.query("SELECT name, allergens FROM meals").use {
            assertTrue(it.moveToFirst())
            assertEquals("Mercimek", it.getString(0))
            assertTrue(it.isNull(1))
        }
        db.close()
    }

    @Test
    fun migrationToVersionThreeDropsTheEntryExitCounterAndKeepsMeals() {
        val name = "migration3-${System.nanoTime()}.db"
        helper.createDatabase(name, 2).apply {
            execSQL("INSERT INTO meals (menuKey, position, name, category, calorie, studentPrice, staffPrice, allergens) VALUES ('2026-12-07', 0, 'Pilav', 'Ana', 300, 4.0, 7.0, 'gluten')")
            execSQL("INSERT INTO occupancy (id, entries, exits, updatedAtMillis) VALUES (1, 80, 14, 0)")
            close()
        }
        val db = helper.runMigrationsAndValidate(name, 3, true, MIGRATION_2_3)
        db.query("SELECT name, allergens FROM meals").use {
            assertTrue(it.moveToFirst())
            assertEquals("Pilav", it.getString(0))
            assertEquals("gluten", it.getString(1))
        }
        db.query("SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'occupancy'").use {
            assertFalse(it.moveToFirst())
        }
        db.close()
    }

    @Test
    fun migrationToVersionFourAddsAnEmptyAccountCopyAndKeepsMeals() {
        val name = "migration4-${System.nanoTime()}.db"
        helper.createDatabase(name, 3).apply {
            execSQL("INSERT INTO meals (menuKey, position, name, category, calorie, studentPrice, staffPrice, allergens) VALUES ('2026-12-07', 0, 'Pilav', 'Ana', 300, 0, 0, NULL)")
            close()
        }
        val db = helper.runMigrationsAndValidate(name, 4, true, MIGRATION_3_4)
        db.query("SELECT name FROM meals").use {
            assertTrue(it.moveToFirst())
            assertEquals("Pilav", it.getString(0))
        }
        db.query("SELECT * FROM account").use { assertFalse(it.moveToFirst()) }
        db.close()
    }

    @Test
    fun verifiedAllergensSurviveASaveAndStayUnknownWhenNotEntered() = runBlocking {
        val database = Room.databaseBuilder(context, MenuDatabase::class.java, "allergen-${System.nanoTime()}.db").build()
        try {
            val repository = MenuRepository(database)
            val date = LocalDate.of(2026, 12, 2)
            val saved = listOf(
                Meal("A", "Ana", 1, setOf(Allergen.MILK, Allergen.EGG)), Meal("B", "Ana", 1, emptySet()), Meal("C", "Ana", 1, null)
            )
            assertTrue(repository.saveMenu(date, saved))
            val meals = requireNotNull(repository.getDayMenu(date)).meals
            assertEquals(setOf(Allergen.MILK, Allergen.EGG), meals[0].allergens)
            assertEquals(emptySet<Allergen>(), meals[1].allergens)
            assertNull(meals[2].allergens)
        } finally {
            database.close()
        }
    }

    @Test
    fun favoritesAndSettingsPersistAcrossInstances() {
        val preferencesFile = "test_user_prefs_" + System.nanoTime()
        val isolatedContext = object : ContextWrapper(context) {
            override fun getApplicationContext(): Context = this

            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences {
                check(name == UserPreferences.FILE)
                return super.getSharedPreferences(preferencesFile, mode)
            }
        }
        try {
            val first = UserPreferences(isolatedContext)
            assertTrue(first.toggleFavorite("Pilav"))
            assertTrue(first.toggleFavorite("Ayran"))
            assertFalse(first.toggleFavorite("pilav"))
            first.allergens = setOf(Allergen.GLUTEN, Allergen.PEANUT)
            first.menuNotification = true
            first.menuMinutes = 8 * 60 + 15
            first.quietThreshold = 30
            assertEquals(ServiceHours.DEFAULT_PERCENTS, first.slotPercents)
            first.slotPercents = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90)
            first.setRating("Tavuk Sote", 4)
            first.setRating("Pilav", 5)
            first.setRating("pilav", null)

            val second = UserPreferences(isolatedContext)
            assertEquals(setOf("Ayran"), second.favorites)
            assertTrue(second.isFavorite("AYRAN"))
            assertEquals(setOf(Allergen.GLUTEN, Allergen.PEANUT), second.allergens)
            assertTrue(second.menuNotification)
            assertFalse(second.quietNotification)
            assertEquals(495, second.menuMinutes)
            assertEquals(30, second.quietThreshold)
            assertEquals(listOf(10, 20, 30, 40, 50, 60, 70, 80, 90), second.slotPercents)
            assertEquals(4, second.rating("TAVUK SOTE"))
            assertNull(second.rating("Pilav"))
        } finally {
            context.deleteSharedPreferences(preferencesFile)
        }
    }
}
