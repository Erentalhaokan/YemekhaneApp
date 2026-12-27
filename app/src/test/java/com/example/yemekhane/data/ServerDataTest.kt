package com.example.yemekhane.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** Sunucuya giden ve sunucudan gelen değerlerin kuralları. */
class ServerDataTest {
    private val soup = Meal("Mercimek Çorbası", "Çorba", 120)
    private val rice = Meal("Pilav", "Yan Yemek", 220)

    @Test
    fun liraAndKurusConvertWithoutLosingCents() {
        assertEquals(4000L, 40.0.toKurus())
        assertEquals(4250L, 42.5.toKurus())
        assertEquals(1010L, 10.10.toKurus())
        assertEquals(2999L, 29.99.toKurus())
        assertEquals(29.99, 2999L.toLira(), 0.0)
    }

    @Test
    fun topUpOptionsAreOneAndTwoHundredLira() {
        assertEquals(listOf(100.0, 200.0), TopUp.OPTIONS_KURUS.map { it.toLira() })
    }

    @Test
    fun unknownRoleOrStatusIsNeverTrusted() {
        assertEquals(Role.STAFF, Role.of("staff"))
        assertNull(Role.of("admin"))
        assertNull(Role.of("STAFF"))
        assertNull(Role.of(null))
        assertNull(TopUpStatus.of("done"))
    }

    @Test
    fun aMealIsReplacedOrAppendedButNeverPlacedOutsideTheMenu() {
        val menu = listOf(soup)
        assertEquals(listOf(rice), menu.withMeal(0, rice))
        assertEquals(listOf(soup, rice), menu.withMeal(1, rice))
        assertNull(menu.withMeal(2, rice))
        assertNull(menu.withMeal(-1, rice))
        assertNull(List(MAX_MEALS_PER_DAY) { soup }.withMeal(MAX_MEALS_PER_DAY, rice))
        assertEquals(listOf(soup), menu)
    }

    @Test
    fun onlyNewFavoritesOnTodayOrLaterAreAnnounced() {
        val today = LocalDate.of(2026, 12, 9)
        val change = MenuChange(today, before = listOf(soup), after = listOf(soup, rice))
        assertEquals(listOf("Pilav"), newFavorites(change, setOf("pilav", "Mercimek Çorbası"), today))
        assertEquals(emptyList<String>(), newFavorites(change, setOf("Ayran"), today))
        assertEquals(emptyList<String>(), newFavorites(change.copy(date = today.minusDays(1)), setOf("pilav"), today))
    }
}
