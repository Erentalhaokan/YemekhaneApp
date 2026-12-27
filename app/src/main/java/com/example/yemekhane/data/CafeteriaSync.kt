package com.example.yemekhane.data

import android.content.Context
import android.os.SystemClock
import com.example.yemekhane.notify.MenuReminder
import com.example.yemekhane.notify.Notifier
import com.example.yemekhane.ui.widget.TodayWidgetProvider
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Menü, ücret ve yoğunluk tahminlerinin sunucu ile Room arasındaki köprüsü. Ekranlar ve widget yalnızca Room'u
 * ve tercihleri okur; sunucuya ulaşılamazsa son eşitlenen değerlerle çevrimdışı çalışmaya devam ederler.
 */
internal class CafeteriaSync(
    private val context: Context,
    private val server: CafeteriaServer,
    private val menus: MenuRepository,
    private val prefs: UserPreferences,
    /** Widget'ı ve alarmları yeni değerlerle tazeler. */
    private val onChanged: () -> Unit
) {
    constructor(context: Context) : this(
        context, FirebaseServer.of(context), MenuRepository(context), UserPreferences(context),
        {
            TodayWidgetProvider.requestUpdate(context)
            MenuReminder.schedule(context)
        }
    )

    /** Sunucudaki güncel değerleri alır. Bir şey değiştiyse true; sunucuya ulaşılamazsa [ServerException]. */
    suspend fun pull(today: LocalDate = Campus.today()): Boolean {
        val from = Campus.menuWeekStart(today)
        val (published, prices, percents) = coroutineScope {
            val published = async { server.menus(from) }
            val prices = async { server.prices() }
            val percents = async { server.slotPercents() }
            Triple(published.await(), prices.await() ?: MealPrices.DEFAULT, percents.await() ?: ServiceHours.DEFAULT_PERCENTS)
        }
        val menuChanges = menus.replaceMenus(from, published)
        val settingsChanged = prices != prefs.mealPrices || percents != prefs.slotPercents
        if (menuChanges.isEmpty() && !settingsChanged) return false
        prefs.mealPrices = prices
        prefs.slotPercents = percents
        menuChanges.forEach { notifyFavorites(it, today) }
        changed()
        return true
    }

    /** Menüyü sunucuda yayımlar; sunucu kabul ederse yerelde de saklar. Geçersiz yer ya da dolu menü için false. */
    suspend fun saveMeal(date: LocalDate, seen: List<Meal>, index: Int, meal: Meal): Boolean {
        val updated = seen.withMeal(index, meal) ?: return false
        if (!Campus.servesOn(date)) return false
        server.publishMenu(date, seen, updated)
        menus.saveMenu(date, updated)
        notifyFavorites(MenuChange(date, seen, updated), Campus.today())
        changed()
        return true
    }

    suspend fun savePrices(prices: MealPrices) {
        server.publishPrices(prices)
        prefs.mealPrices = prices
        changed()
    }

    suspend fun saveSlotPercents(percents: List<Int>) {
        server.publishSlotPercents(percents)
        prefs.slotPercents = percents
        changed()
    }

    private fun changed() {
        mutableVersion.update { it + 1 }
        onChanged()
    }

    /** Menüye yeni giren favori yemek bugün ya da ileri bir güne aitse bildirim gönderir. */
    private fun notifyFavorites(change: MenuChange, today: LocalDate) {
        if (!prefs.favoriteNotification) return
        newFavorites(change, prefs.favorites, today).forEach { name ->
            Notifier.postFavorite(context, name, change.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", context.uiLocale)))
        }
    }

    companion object {
        private const val BACKGROUND_INTERVAL_MILLIS = 15 * 60_000L
        private const val FOREGROUND_INTERVAL_MILLIS = 30_000L
        private const val BACKGROUND_TIMEOUT_MILLIS = 5_000L

        private val mutableVersion = MutableStateFlow(0)

        /** Menü ya da ayarlar her değiştiğinde artar; açık ekranlar bunu izleyip Room'u yeniden okur. */
        val version: StateFlow<Int> = mutableVersion.asStateFlow()

        private val mutex = Mutex()
        private var lastSuccess: Long? = null

        /** Uygulama öne gelince: sonuç ekrandaki akışı bekletmez, hata sessizce geçilir. */
        suspend fun onForeground(context: Context) = refresh(context, FOREGROUND_INTERVAL_MILLIS)

        /**
         * Widget ve menü bildirimi için: en çok 15 dakikada bir ve en çok 5 saniye. Yayın alıcısının süresi kısıtlıdır,
         * bu yüzden önce Room'daki menü gösterilir; sunucudan yenisi gelirse widget ayrıca yenilenir.
         */
        suspend fun inBackground(context: Context) {
            withTimeoutOrNull(BACKGROUND_TIMEOUT_MILLIS) { refresh(context, BACKGROUND_INTERVAL_MILLIS) }
        }

        private suspend fun refresh(context: Context, interval: Long) = mutex.withLock {
            val now = SystemClock.elapsedRealtime()
            if (lastSuccess?.let { now - it < interval } == true) return@withLock
            try {
                CafeteriaSync(context.applicationContext).pull()
                lastSuccess = now
            } catch (_: ServerException) {
                // Çevrimdışı ya da yapılandırılmamış: Room'daki son bilinen menüyle devam edilir.
            } catch (_: android.database.SQLException) {
                // Menü okunamadıysa ekranlar bunu kendileri gösterir.
            }
        }
    }
}

/** [change] ile menüye yeni giren favori yemekler; geçmiş günler sayılmaz. */
internal fun newFavorites(change: MenuChange, favorites: Set<String>, today: LocalDate): List<String> {
    if (change.date.isBefore(today)) return emptyList()
    fun List<Meal>.has(name: String) = any { it.name.trim().equals(name.trim(), ignoreCase = true) }
    return change.after.map { it.name }.filter { name ->
        !change.before.has(name) && favorites.any { it.equals(name.trim(), ignoreCase = true) }
    }
}
