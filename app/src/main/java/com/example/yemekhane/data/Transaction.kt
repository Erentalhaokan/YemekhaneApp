package com.example.yemekhane.data

/**
 * Bakiye hareketi. amount pozitifse "bakiye yükleme", negatifse "harcama" anlamına gelir.
 */
data class Transaction(
    val date: String,
    val description: String,
    val amount: Double
)
