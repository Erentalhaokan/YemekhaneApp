package com.example.yemekhane.data

import com.example.yemekhane.data.ServerException.Reason
import java.time.LocalDate

/** Bellekte çalışan sunucu; [failure] doluysa her istek o nedenle başarısız olur. */
internal class FakeServer : CafeteriaServer {
    var failure: Reason? = null
    var password = "dogru-parola"
    var record: Account? = null
    var menus = mapOf<LocalDate, List<Meal>>()
    var prices: MealPrices? = null
    var percents: List<Int>? = null
    val requested = mutableListOf<Long>()
    override var uid: String? = null

    private fun check() = failure?.let { throw ServerException(it) } ?: Unit

    override suspend fun signIn(number: String, password: String) {
        check()
        if (password != this.password) throw ServerException(Reason.WRONG_CREDENTIALS)
        uid = record?.uid ?: "rolsuz"
    }

    override fun signOut() {
        uid = null
    }

    /** Hesap yanıtı yoldayken çalışır (ör. kullanıcı o sırada çıkış yapar). */
    var whileLoadingAccount: suspend () -> Unit = {}

    override suspend fun account(): Account? {
        check()
        val answer = record
        whileLoadingAccount()
        return answer
    }

    override suspend fun requestTopUp(number: String, amountKurus: Long) {
        check()
        requested += amountKurus
        record = record?.copy(topUp = TopUp(amountKurus, TopUpStatus.PENDING))
    }

    override suspend fun pendingTopUps(): List<TopUpRequest> = emptyList()
    override suspend fun decideTopUp(request: TopUpRequest, approve: Boolean) = check()
    override suspend fun menus(from: LocalDate) = check().let { menus.filterKeys { it >= from } }
    override suspend fun prices() = check().let { prices }
    override suspend fun slotPercents() = check().let { percents }

    override suspend fun publishMenu(date: LocalDate, seen: List<Meal>, updated: List<Meal>) {
        check()
        if (menus[date].let { it != null && it != seen }) throw ServerException(Reason.CHANGED)
        menus = menus + (date to updated)
    }

    override suspend fun publishPrices(prices: MealPrices) {
        check()
        this.prices = prices
    }

    override suspend fun publishSlotPercents(percents: List<Int>) {
        check()
        this.percents = percents
    }
}
