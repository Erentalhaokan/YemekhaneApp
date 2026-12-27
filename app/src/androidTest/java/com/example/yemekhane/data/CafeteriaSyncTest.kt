package com.example.yemekhane.data

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.yemekhane.data.ServerException.Reason
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Room'a yalnızca sunucunun kabul ettiği ya da yayımladığı veri girer; sunucu yokken eldeki veri korunur. */
@RunWith(AndroidJUnit4::class)
class CafeteriaSyncTest {
    private val target = InstrumentationRegistry.getInstrumentation().targetContext
    private val prefsFile = "test_sync_prefs_${System.nanoTime()}"
    private val context = object : ContextWrapper(target) {
        override fun getApplicationContext(): Context = this
        override fun getSharedPreferences(name: String, mode: Int): SharedPreferences = super.getSharedPreferences(prefsFile, mode)
    }
    private val database = Room.inMemoryDatabaseBuilder(target, MenuDatabase::class.java).build()
    private val server = FakeServer()
    private val menus = MenuRepository(database)
    private val prefs = UserPreferences(context)
    private var refreshed = 0
    private val sync = CafeteriaSync(context, server, menus, prefs) { refreshed++ }
    private val monday = LocalDate.of(2026, 12, 28)
    private val fish = Meal("Izgara Somon", "Ana Yemek", 400)

    @After
    fun cleanUp() {
        database.close()
        target.deleteSharedPreferences(prefsFile)
    }

    private fun menu(date: LocalDate) = runBlocking { requireNotNull(menus.getDayMenu(date)).meals }

    private fun assertServerError(reason: Reason, block: suspend () -> Unit) {
        try {
            runBlocking { block() }
        } catch (error: ServerException) {
            assertEquals(reason, error.reason)
            return
        }
        fail("$reason bekleniyordu")
    }

    @Test
    fun publishedMenuPricesAndEstimatesReachTheDeviceAndRefreshTheWidget() = runBlocking {
        val percents = List(9) { it * 10 }
        server.menus = mapOf(monday to listOf(fish))
        server.prices = MealPrices(45.0, 90.0)
        server.percents = percents

        assertTrue(sync.pull(monday))

        assertEquals(listOf(fish), menu(monday))
        assertEquals(MealPrices(45.0, 90.0), prefs.mealPrices)
        assertEquals(percents, prefs.slotPercents)
        assertEquals(1, refreshed)
        assertFalse("değişiklik yoksa widget boşuna yenilenmez", sync.pull(monday))
        assertEquals(1, refreshed)
    }

    @Test
    fun offlineTheLastSyncedValuesStay() {
        server.menus = mapOf(monday to listOf(fish))
        runBlocking { sync.pull(monday) }
        server.failure = Reason.OFFLINE
        assertServerError(Reason.OFFLINE) { sync.pull(monday) }
        assertEquals(listOf(fish), menu(monday))
    }

    @Test
    fun aRefusedSaveChangesNothingOnTheDevice() {
        val before = menu(monday)
        val prices = prefs.mealPrices
        val percents = prefs.slotPercents
        server.failure = Reason.DENIED

        assertServerError(Reason.DENIED) { sync.saveMeal(monday, before, 1, fish) }
        assertServerError(Reason.DENIED) { sync.savePrices(MealPrices(1.0, 1.0)) }
        assertServerError(Reason.DENIED) { sync.saveSlotPercents(List(9) { 0 }) }

        assertEquals(before, menu(monday))
        assertEquals(prices, prefs.mealPrices)
        assertEquals(percents, prefs.slotPercents)
        assertEquals(0, refreshed)
    }

    @Test
    fun anAcceptedSaveIsPublishedAndStored() = runBlocking {
        val before = menu(monday)
        assertTrue(sync.saveMeal(monday, before, 1, fish))
        assertEquals(before.withMeal(1, fish), server.menus[monday])
        assertEquals(before.withMeal(1, fish), menu(monday))
        assertEquals(1, refreshed)
    }

    @Test
    fun anotherStaffMembersNewerMenuIsNotOverwritten() {
        val before = menu(monday)
        server.menus = mapOf(monday to listOf(fish))
        assertServerError(Reason.CHANGED) { sync.saveMeal(monday, before, 0, Meal("Eski ekran", "Çorba", 1)) }
        assertEquals(listOf(fish), server.menus[monday])
    }

    @Test
    fun invalidSavesAreNotSent() = runBlocking {
        assertFalse(sync.saveMeal(monday.minusDays(1), listOf(fish), 0, fish))
        assertFalse(sync.saveMeal(monday, listOf(fish), 5, fish))
        assertTrue(server.menus.isEmpty())
    }
}
