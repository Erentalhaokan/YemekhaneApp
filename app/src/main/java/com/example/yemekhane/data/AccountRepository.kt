package com.example.yemekhane.data

import java.time.LocalDate

/**
 * Beta sürüm için öğrencinin yemekhane bakiyesi ve işlem geçmişi sabit (mock) veridir.
 * İleride bu veri bir öğrenci hesabı / backend servisi ile değiştirilecek.
 */
object AccountRepository {

    // Mevcut bakiye
    var currentBalance: Double = 187.50
        private set

    private val transactions: MutableList<Transaction> = mutableListOf(
        Transaction(LocalDate.of(2026, 11, 14), Transaction.Kind.TOP_UP, 100.0),
        Transaction(LocalDate.of(2026, 11, 14), Transaction.Kind.MEAL, -12.0),
        Transaction(LocalDate.of(2026, 11, 13), Transaction.Kind.MEAL, -15.0),
        Transaction(LocalDate.of(2026, 11, 11), Transaction.Kind.MEAL, -11.0),
        Transaction(LocalDate.of(2026, 11, 10), Transaction.Kind.TOP_UP, 150.0),
        Transaction(LocalDate.of(2026, 11, 10), Transaction.Kind.MEAL, -14.0)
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
