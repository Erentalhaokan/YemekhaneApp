package com.example.yemekhane.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MealPricesTest {

    @Test
    fun defaultsAreTheCampusMenuPricesFor2026() {
        assertEquals(MealPrices(student = 40.0, staff = 80.0), MealPrices.DEFAULT)
    }

    @Test
    fun pricesAcceptACommaOrAPoint() {
        assertEquals(40.0, parsePrice("40")!!, 0.0)
        assertEquals(42.5, parsePrice("42,50")!!, 0.0)
        assertEquals(45.5, parsePrice(" 45.5 ")!!, 0.0)
    }

    @Test
    fun zeroNegativeOrMalformedPricesAreRejected() {
        listOf("", "abc", "0", "0,00", "-5", "40,555", "1234567").forEach { assertNull(it, parsePrice(it)) }
    }

    @Test
    fun storedPricesRoundTripAndFallBackToDefaults() {
        val prices = MealPrices(45.0, 90.5)
        assertEquals(prices, parseMealPrices(formatMealPrices(prices)))
        assertEquals(MealPrices.DEFAULT, parseMealPrices(null))
        assertEquals(MealPrices.DEFAULT, parseMealPrices("x|80"))
        assertEquals(MealPrices.DEFAULT, parseMealPrices("40"))
        assertEquals(MealPrices.DEFAULT, parseMealPrices("0|80"))
    }
}
