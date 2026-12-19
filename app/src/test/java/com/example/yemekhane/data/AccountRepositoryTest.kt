package com.example.yemekhane.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountRepositoryTest {

    @Test
    fun topUpOptionsAreOneAndTwoHundredLira() {
        assertEquals(listOf(100.0, 200.0), AccountRepository.TOP_UP_OPTIONS)
    }

    @Test
    fun sampleHistoryChargesTheStudentMenuPricePerMeal() {
        val history = AccountRepository.getTransactions()
        val meals = history.filter { it.kind == Transaction.Kind.MEAL }
        val topUps = history.filter { it.kind == Transaction.Kind.TOP_UP }
        assertTrue(meals.isNotEmpty() && meals.all { it.amount == -MealPrices.DEFAULT.student })
        assertTrue(topUps.isNotEmpty() && topUps.all { it.amount in AccountRepository.TOP_UP_OPTIONS })
    }

    @Test
    fun topUpRaisesTheBalanceAndIsListedFirst() {
        val before = AccountRepository.currentBalance
        AccountRepository.addTopUp(200.0)
        assertEquals(before + 200.0, AccountRepository.currentBalance, 0.001)
        val latest = AccountRepository.getTransactions().first()
        assertEquals(Transaction.Kind.TOP_UP, latest.kind)
        assertEquals(200.0, latest.amount, 0.0)
    }
}
