package com.example.yemekhane.data

import java.time.Instant
import kotlin.math.roundToLong

/** Hesabın rolü. Rolü sunucudaki hesap kaydı belirler; uygulama yalnızca hangi ekranın görüneceğini seçer. */
internal enum class Role(val id: String) {
    STUDENT("student"),
    STAFF("staff");

    companion object {
        fun of(id: String?): Role? = entries.firstOrNull { it.id == id }
    }
}

/**
 * Giriş yapan hesabın sunucudan alınan son hâli. Bu cihazdaki kopya yalnızca gösterim içindir:
 * cihazda değiştirilse bile sunucudaki rol ve bakiye değişmez.
 */
internal data class Account(
    val uid: String,
    val number: String,
    val role: Role,
    /** Yetkilide ya da bakiye kaydı henüz açılmamış öğrencide null. */
    val balanceKurus: Long? = null,
    val topUp: TopUp? = null,
    val transactions: List<Transaction> = emptyList(),
    val updatedAt: Instant
)

internal enum class TopUpStatus(val id: String) {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected");

    companion object {
        fun of(id: String?): TopUpStatus? = entries.firstOrNull { it.id == id }
    }
}

/** Öğrencinin son yükleme talebi. */
internal data class TopUp(val amountKurus: Long, val status: TopUpStatus) {
    companion object {
        /** "Bakiye Yükle" ekranındaki tutarlar; sunucu kuralları da yalnızca bunları kabul eder. */
        val OPTIONS_KURUS = listOf(10_000L, 20_000L)
    }
}

/** Yetkilinin karar vereceği bekleyen talep. */
internal data class TopUpRequest(val uid: String, val number: String, val amountKurus: Long, val createdAt: Instant)

/** Para sunucuda ve hesaplarda tam sayı kuruştur; ondalık yuvarlama hatası birikmez. */
internal fun Double.toKurus(): Long = (this * 100).roundToLong()

internal fun Long.toLira(): Double = this / 100.0
