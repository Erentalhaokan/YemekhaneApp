package com.example.yemekhane.data

import java.time.LocalDate

/**
 * Güvenilen sunucu. Rolü, bakiyeyi ve menüyü yazma iznini sunucu denetler (bkz. firebase/firestore.rules);
 * buradaki işlemler yalnızca istektir ve sunucu reddederse [ServerException] fırlatır.
 */
internal interface CafeteriaServer {
    /** Giriş yapılmışsa hesabın kimliği. */
    val uid: String?

    suspend fun signIn(number: String, password: String)
    fun signOut()

    /** Giriş yapan hesabın rolü, bakiyesi ve hareketleri; hesaba rol verilmemişse null. */
    suspend fun account(): Account?

    suspend fun requestTopUp(number: String, amountKurus: Long)
    suspend fun pendingTopUps(): List<TopUpRequest>
    suspend fun decideTopUp(request: TopUpRequest, approve: Boolean)

    /** [from] ve sonrasındaki günlerin yetkili tarafından yayımlanmış menüleri. */
    suspend fun menus(from: LocalDate): Map<LocalDate, List<Meal>>
    suspend fun prices(): MealPrices?
    suspend fun slotPercents(): List<Int>?

    /** [seen] yetkilinin düzenlemeye başladığı menüdür; sunucudaki menü bu arada değiştiyse yazılmaz. */
    suspend fun publishMenu(date: LocalDate, seen: List<Meal>, updated: List<Meal>)
    suspend fun publishPrices(prices: MealPrices)
    suspend fun publishSlotPercents(percents: List<Int>)
}

internal class ServerException(val reason: Reason, cause: Throwable? = null) : Exception(reason.name, cause) {
    enum class Reason {
        /** Uygulama bir Firebase projesine bağlanmadan derlenmiş. */
        NOT_CONFIGURED,
        OFFLINE,
        WRONG_CREDENTIALS,
        TOO_MANY_ATTEMPTS,
        /** Doğru parola ama yanlış giriş türü ya da rolü olmayan hesap. */
        WRONG_ROLE,
        /** Sunucu kuralları işlemi reddetti. */
        DENIED,
        /** Kayıt başka biri tarafından değiştirildi. */
        CHANGED,
        FAILED
    }
}
