package com.example.yemekhane.data

import java.time.LocalDate

/** Bakiye hareketi: yükleme (pozitif tutar) ya da öğle yemeği (negatif). Metin ve tarih ekranda arayüz dilinde yazılır. */
data class Transaction(
    val date: LocalDate,
    val kind: Kind,
    val amount: Double
) {
    enum class Kind { TOP_UP, MEAL }
}
