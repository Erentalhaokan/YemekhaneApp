package com.example.yemekhane.ui.home

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.yemekhane.data.MealPrices
import com.example.yemekhane.data.MenuDatabase
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.ServiceHours
import com.example.yemekhane.inLanguage
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class MenuShareTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun shareTextListsTheMenuTotalsAndTheQuietestSlot() {
        val database = Room.inMemoryDatabaseBuilder(context, MenuDatabase::class.java).build()
        try {
            val monday = LocalDate.of(2026, 12, 7)
            val menu = requireNotNull(runBlocking { MenuRepository(database).getDayMenu(monday) })

            assertEquals(
                """
                Yemekhane · Pazartesi, 7 Aralık
                • Mercimek Çorbası · 120 kcal
                • Tavuk Sote · 310 kcal
                • Bulgur Pilavı · 220 kcal
                • Ayran · 90 kcal
                Toplam 740 kcal · Öğrenci 40,00 ₺ · Personel 80,00 ₺
                En sakin saat: 13:40–14:00 (tahmini %20)
                """.trimIndent().replace(" ₺", "\u00A0₺"),
                MenuShare.text(context.inLanguage("tr"), monday, menu, ServiceHours.DEFAULT_PERCENTS, MealPrices.DEFAULT)
            )
        } finally {
            database.close()
        }
    }
}
