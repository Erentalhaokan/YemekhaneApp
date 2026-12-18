package com.example.yemekhane.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MealRatingsTest {
    private fun meal(name: String) = Meal(name, "Ana", 100, 1.0, 2.0)

    @Test
    fun ratingsRoundTripAndMatchNamesIgnoringCaseAndSpaces() {
        val stored = encodeRatings(mapOf(ratingKey(" Tavuk Sote ") to 5, ratingKey("İÇLİ KÖFTE") to 3))
        val ratings = decodeRatings(stored)
        assertEquals(5, ratings[ratingKey("tavuk sote")])
        // Türkçe kuralıyla küçültülür: "İ" → "i", "I" → "ı".
        assertEquals(3, ratings[ratingKey("içli köfte")])
        assertEquals(2, ratings.size)
    }

    @Test
    fun brokenStoredEntriesAreIgnored() {
        val ratings = decodeRatings(setOf("4|pilav", "9|ayran", "x|çorba", "3|", "nobar", "2|a|b"))
        assertEquals(mapOf("pilav" to 4, "a|b" to 2), ratings)
    }

    @Test
    fun bestRatedThisWeekListsOnlyHighRatingsOnTheMenuWithTheirDays() {
        val week = listOf(
            DayMenu("Pazartesi", listOf(meal("Tavuk Sote"), meal("Pilav"))),
            DayMenu("Salı", listOf(meal("Mantı"), meal("pilav"))),
            DayMenu("Çarşamba", listOf(meal("Kuru Fasulye"), meal("Ayran")))
        )
        val ratings = mapOf("tavuk sote" to 4, "pilav" to 5, "mantı" to 5, "kuru fasulye" to 3, "baklava" to 5, "ayran" to 4)

        val best = bestRatedThisWeek(week, ratings)

        assertEquals(
            listOf(
                RatedMeal("Pilav", 5, listOf("Pazartesi", "Salı")),
                RatedMeal("Mantı", 5, listOf("Salı")),
                RatedMeal("Tavuk Sote", 4, listOf("Pazartesi"))
            ),
            best
        )
    }

    @Test
    fun noHighRatingsMeansNoSummary() {
        val week = listOf(DayMenu("Pazartesi", listOf(meal("Pilav"))))
        assertTrue(bestRatedThisWeek(week, mapOf("pilav" to 3)).isEmpty())
        assertTrue(bestRatedThisWeek(week, emptyMap()).isEmpty())
    }
}
