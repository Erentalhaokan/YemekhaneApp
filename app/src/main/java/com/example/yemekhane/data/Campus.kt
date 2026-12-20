package com.example.yemekhane.data

import android.content.Context
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

internal object Campus {
    val locale: Locale = Locale.forLanguageTag("tr-TR")
    val timeZone: ZoneId = ZoneId.of("Europe/Istanbul")

    fun today(): LocalDate = LocalDate.now(timeZone)

    fun servesOn(date: LocalDate): Boolean = date.dayOfWeek < DayOfWeek.SATURDAY

    /** Yemekhanenin açık olduğu ilk gün: hafta içi aynı gün, hafta sonu sonraki pazartesi. */
    fun nextServiceDay(date: LocalDate): LocalDate =
        generateSequence(date) { it.plusDays(1) }.first(::servesOn)

    /** Haftalık menünün pazartesisi: hafta sonu, Bugün ekranı gibi sıradaki haftaya geçer. */
    fun menuWeekStart(date: LocalDate): LocalDate = nextServiceDay(date).with(DayOfWeek.MONDAY)

    /**
     * Tarih, sayı ve büyük harf biçimi için arayüz dili: İngilizce arayüzde İngilizce, diğer her durumda
     * Türkçe (uygulamanın yalnızca bu iki dilde metni var). Saat dilimi her zaman İstanbul kalır.
     */
    fun uiLocaleFor(locale: Locale): Locale = if (locale.language == "en") Locale.ENGLISH else this.locale
}

/** Bu bağlamın arayüz diline göre biçim yerel ayarı; bkz. [Campus.uiLocaleFor]. */
internal val Context.uiLocale: Locale
    get() = Campus.uiLocaleFor(resources.configuration.locales[0])
