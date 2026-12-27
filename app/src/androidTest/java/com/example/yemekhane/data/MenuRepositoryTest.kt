package com.example.yemekhane.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class MenuRepositoryTest {
    @Test
    fun offlineSeedAndDateEditUseTheSameRoomData() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "test-menu-${System.nanoTime()}.db"
        suspend fun withDatabase(block: suspend (MenuRepository) -> Unit) {
            val database = Room.databaseBuilder(context, MenuDatabase::class.java, name).build()
            try {
                block(MenuRepository(database))
            } finally {
                database.close()
            }
        }
        val wednesday = LocalDate.of(2026, 11, 25)
        val date = LocalDate.of(2026, 12, 2)
        val changed = Meal("Prova Menüsü", "Ana Yemek", 123)
        try {
            withDatabase { repository ->
                val sample = requireNotNull(repository.getDayMenu(wednesday))
                assertEquals(780, sample.totalCalorie)
                assertNull(repository.getDayMenu(wednesday.plusDays(3)))
                assertTrue(repository.saveMenu(date, listOf(changed)))
            }
            withDatabase { repository ->
                assertEquals(changed, repository.getDayMenu(date)?.meals?.first())
                assertEquals(changed, repository.getWeeklyMenu(date)[2].meals.first())
                assertEquals(repository.getDayMenu(wednesday), repository.getDayMenu(date.plusWeeks(1)))
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test
    fun onTheWeekendTheWeeklyMenuIsNextWeek() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext, MenuDatabase::class.java
        ).build()
        try {
            val repository = MenuRepository(database)
            val saturday = LocalDate.of(2026, 12, 26)
            val nextMonday = LocalDate.of(2026, 12, 28)
            val changed = Meal("Hafta Sonu Provası", "Çorba", 150)
            assertTrue(repository.saveMenu(nextMonday, listOf(changed)))
            assertEquals(changed, repository.getWeeklyMenu(saturday).first().meals.first())
        } finally {
            database.close()
        }
    }

    @Test
    fun weekendAndEmptyMenusAreNotSaved() = withMemoryDatabase { repository ->
        assertFalse(repository.saveMenu(LocalDate.of(2026, 12, 26), listOf(Meal("A", "Ana", 1))))
        assertFalse(repository.saveMenu(LocalDate.of(2026, 12, 28), emptyList()))
    }

    @Test
    fun aShorterMenuReplacesTheOldOneCompletely() = withMemoryDatabase { repository ->
        val date = LocalDate.of(2026, 12, 28)
        repository.saveMenu(date, listOf(Meal("A", "Ana", 1), Meal("B", "Ana", 1), Meal("C", "Ana", 1)))
        repository.saveMenu(date, listOf(Meal("D", "Ana", 1)))
        assertEquals(listOf("D"), repository.getDayMenu(date)?.meals?.map { it.name })
    }

    @Test
    fun theServerDecidesWhichDatedMenusExist() = withMemoryDatabase { repository ->
        val monday = LocalDate.of(2026, 12, 28)
        val local = Meal("Sunucuda olmayan", "Ana", 1)
        val published = Meal("Sunucudan", "Ana", 2, setOf(Allergen.FISH))
        repository.saveMenu(monday, listOf(local))
        repository.saveMenu(monday.minusWeeks(1), listOf(local))

        val changes = repository.replaceMenus(monday, mapOf(monday.plusDays(1) to listOf(published)))

        assertEquals(setOf(monday, monday.plusDays(1)), changes.map { it.date }.toSet())
        assertEquals("Mercimek Çorbası", repository.getDayMenu(monday)?.meals?.first()?.name)
        assertEquals(listOf(published), repository.getDayMenu(monday.plusDays(1))?.meals)
        assertEquals("geçmiş gün değişmez", listOf(local), repository.getDayMenu(monday.minusWeeks(1))?.meals)
        assertTrue("aynı veri değişiklik sayılmaz", repository.replaceMenus(monday, mapOf(monday.plusDays(1) to listOf(published))).isEmpty())
    }

    private fun withMemoryDatabase(block: suspend (MenuRepository) -> Unit) = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext, MenuDatabase::class.java
        ).build()
        try {
            block(MenuRepository(database))
        } finally {
            database.close()
        }
    }
}
