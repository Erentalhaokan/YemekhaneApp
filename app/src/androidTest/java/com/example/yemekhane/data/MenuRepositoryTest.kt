package com.example.yemekhane.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
                assertTrue(repository.saveMeal(date, 0, changed))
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
            assertTrue(repository.saveMeal(nextMonday, 0, changed))
            assertEquals(changed, repository.getWeeklyMenu(saturday).first().meals.first())
        } finally {
            database.close()
        }
    }
}
