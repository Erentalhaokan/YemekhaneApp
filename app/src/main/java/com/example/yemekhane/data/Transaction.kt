package com.example.yemekhane.data

import java.time.LocalDate

/** Bakiye hareketi: yükleme (pozitif tutar) ya da öğle yemeği (negatif). Metin ve tarih ekranda arayüz dilinde yazılır. */
internal data class Transaction(
    val id: String,
    val date: LocalDate,
    val kind: Kind,
    val amountKurus: Long
) {
    enum class Kind { TOP_UP, MEAL }
}
