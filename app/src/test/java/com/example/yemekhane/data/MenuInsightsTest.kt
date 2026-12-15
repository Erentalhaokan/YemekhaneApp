package com.example.yemekhane.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class MenuInsightsTest {
    private fun meal(name: String, allergens: Set<Allergen>? = null) = Meal(name, "Ana", 100, 1.0, 2.0, allergens)

    @Test
    fun allergenEncodingKeepsUnknownDistinctFromNone() {
        assertNull(null.encodeAllergens())
        assertEquals("", emptySet<Allergen>().encodeAllergens())
        assertEquals("gluten,sut", setOf(Allergen.MILK, Allergen.GLUTEN).encodeAllergens())
        assertNull(null.decodeAllergens())
        assertEquals(emptySet<Allergen>(), "".decodeAllergens())
        assertEquals(setOf(Allergen.GLUTEN, Allergen.MILK), "gluten,sut".decodeAllergens())
        assertEquals(setOf(Allergen.EGG), "yumurta,bilinmeyen".decodeAllergens())
    }

    @Test
    fun matchesOnlySelectedAllergensAndFlagsMissingInfo() {
        val soup = meal("Çorba", setOf(Allergen.GLUTEN, Allergen.MILK))
        assertEquals(setOf(Allergen.MILK), soup.matchedAllergens(setOf(Allergen.MILK, Allergen.EGG)))
        assertTrue(meal("Pilav").matchedAllergens(setOf(Allergen.MILK)).isEmpty())
        assertTrue(meal("Pilav").allergenInfoMissing(setOf(Allergen.MILK)))
        assertFalse(meal("Pilav").allergenInfoMissing(emptySet()))
        assertFalse(meal("Pilav", emptySet()).allergenInfoMissing(setOf(Allergen.MILK)))
    }

    @Test
    fun favoriteDaysListsOnlyDaysOnTheMenuIgnoringCase() {
        val week = listOf(
            DayMenu("Pazartesi", listOf(meal("Mercimek Çorbası"), meal("Pilav"))),
            DayMenu("Salı", listOf(meal("pilav")))
        )
        val result = favoriteDays(week, setOf("Pilav", "Baklava"))
        assertEquals(mapOf("Pilav" to listOf("Pazartesi", "Salı")), result)
    }

    @Test
    fun quietNotificationFiresOnlyWhenCrossingBelowThreshold() {
        assertTrue(crossedBelow(60, 39, 40))
        assertTrue(crossedBelow(40, 39, 40))
        assertFalse(crossedBelow(39, 20, 40))
        assertFalse(crossedBelow(60, 40, 40))
    }

    @Test
    fun menuReminderSkipsWeekendsAndPastTimes() {
        // 2026-12-07 Pazartesi; 10:30 İstanbul = 07:30Z
        val beforeTime = Instant.parse("2026-12-07T06:00:00Z")
        assertEquals(Instant.parse("2026-12-07T07:30:00Z"), nextMenuReminder(beforeTime, 630))
        val afterTime = Instant.parse("2026-12-07T08:00:00Z")
        assertEquals(Instant.parse("2026-12-08T07:30:00Z"), nextMenuReminder(afterTime, 630))
        val fridayEvening = Instant.parse("2026-12-11T10:00:00Z")
        assertEquals(Instant.parse("2026-12-14T07:30:00Z"), nextMenuReminder(fridayEvening, 630))
    }
}
