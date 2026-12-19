package com.example.yemekhane.data

import java.time.LocalDate

/**
 * Beta sürüm için öğrencinin yemekhane bakiyesi ve işlem geçmişi sabit (mock) veridir.
 * İleride bu veri bir öğrenci hesabı / backend servisi ile değiştirilecek.
 */
object AccountRepository {

    /** Öğrencilerin genelde yüklediği tutarlar; "Bakiye Yükle" bunları sunar. */
    val TOP_UP_OPTIONS = listOf(100.0, 200.0)

    private val meal = -MealPrices.DEFAULT.student

    // Her okutmada menü ücreti (40 ₺) düşer. Örnek geçmiş: 20 ₺ kalan bakiyeye 100 ve 200 ₺ yükleme, 5 öğün.
    var currentBalance: Double = 120.0
        private set

    private val transactions: MutableList<Transaction> = mutableListOf(
        Transaction(LocalDate.of(2026, 12, 18), Transaction.Kind.MEAL, meal),
        Transaction(LocalDate.of(2026, 12, 17), Transaction.Kind.MEAL, meal),
        Transaction(LocalDate.of(2026, 12, 16), Transaction.Kind.MEAL, meal),
        Transaction(LocalDate.of(2026, 12, 15), Transaction.Kind.TOP_UP, 200.0),
        Transaction(LocalDate.of(2026, 12, 14), Transaction.Kind.MEAL, meal),
        Transaction(LocalDate.of(2026, 12, 11), Transaction.Kind.MEAL, meal),
        Transaction(LocalDate.of(2026, 12, 10), Transaction.Kind.TOP_UP, 100.0)
    )

    fun getTransactions(): List<Transaction> = transactions

    /**
     * Beta sürümde gerçek bir ödeme altyapısı yok; bu fonksiyon sadece
     * arayüzün nasıl davranacağını göstermek için örnek bir ekleme yapar.
     */
    fun addTopUp(amount: Double) {
        currentBalance += amount
        transactions.add(0, Transaction(Campus.today(), Transaction.Kind.TOP_UP, amount))
    }
}
