package com.example.yemekhane.data

/**
 * Beta sürüm için öğrencinin yemekhane bakiyesi ve işlem geçmişi sabit (mock) veridir.
 * İleride bu veri bir öğrenci hesabı / backend servisi ile değiştirilecek.
 */
object AccountRepository {

    // Mevcut bakiye
    var currentBalance: Double = 187.50
        private set

    private val transactions: MutableList<Transaction> = mutableListOf(
        Transaction("14 Kas 2026", "Bakiye Yükleme", 100.0),
        Transaction("14 Kas 2026", "Öğlen Yemeği", -12.0),
        Transaction("13 Kas 2026", "Öğlen Yemeği", -15.0),
        Transaction("11 Kas 2026", "Öğlen Yemeği", -11.0),
        Transaction("10 Kas 2026", "Bakiye Yükleme", 150.0),
        Transaction("10 Kas 2026", "Öğlen Yemeği", -14.0)
    )

    fun getTransactions(): List<Transaction> = transactions

    /**
     * Beta sürümde gerçek bir ödeme altyapısı yok; bu fonksiyon sadece
     * arayüzün nasıl davranacağını göstermek için örnek bir ekleme yapar.
     */
    fun addTopUp(amount: Double) {
        currentBalance += amount
        transactions.add(0, Transaction("Bugün", "Bakiye Yükleme", amount))
    }
}
