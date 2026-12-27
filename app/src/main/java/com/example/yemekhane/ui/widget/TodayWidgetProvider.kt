package com.example.yemekhane.ui.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.database.SQLException
import android.view.View
import android.widget.RemoteViews
import androidx.navigation.NavDeepLinkBuilder
import com.example.yemekhane.MainActivity
import com.example.yemekhane.R
import com.example.yemekhane.data.CafeteriaSync
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.DayMenu
import com.example.yemekhane.data.MealPrices
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.OccupancyLevel
import com.example.yemekhane.data.ServiceStatus
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.levelOf
import com.example.yemekhane.data.quietestSlot
import com.example.yemekhane.data.serviceStatus
import com.example.yemekhane.data.uiLocale
import com.example.yemekhane.ui.common.Languages
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

/**
 * Ana ekran widget'ı: bugünün menüsünü Room'dan, o anki 20 dakikalık dilimin tahmini yoğunluğunu ayarlardan okur.
 * Hafta sonu uygulamanın Bugün ekranı gibi sıradaki iş gününün menüsünü gösterir.
 */
class TodayWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = MenuRepository(appContext)
                manager.updateAppWidget(ids, buildViews(appContext, repository))
                scheduleRefresh(appContext, nextWidgetRefresh(Instant.now()))
                // Widget Room'u hemen gösterdi; sunucuda yeni menü varsa eşitleme widget'ı yeniden çizdirir.
                CafeteriaSync.inBackground(appContext)
            } finally {
                pending.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REFRESH) requestUpdate(context) else super.onReceive(context, intent)
    }

    override fun onDisabled(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(refreshIntent(context))
    }

    /**
     * 30 dk'lık sistem yenilemesini beklemeden her dilim sınırında (11:00 … 14:00) ve gece yarısı yeniler.
     * RTC (uyandırmayan) alarm: cihaz uykudaysa ekran açılınca yenilenir, pil harcamaz. Pencere küçük tutulur,
     * çünkü düz `set` alarmı bir saate kadar kaydırabilir; Android 12+ pencereyi en az 10 dakikaya uzatır.
     */
    private fun scheduleRefresh(context: Context, at: Instant) {
        context.getSystemService(AlarmManager::class.java)
            ?.setWindow(AlarmManager.RTC, at.toEpochMilli(), REFRESH_WINDOW_MILLIS, refreshIntent(context))
    }

    private fun refreshIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 0,
        Intent(context, TodayWidgetProvider::class.java).setAction(ACTION_REFRESH),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    internal suspend fun buildViews(
        base: Context,
        repository: MenuRepository = MenuRepository(base),
        today: LocalDate = Campus.today(),
        now: Instant = Instant.now(),
        percents: List<Int> = UserPreferences(base).slotPercents,
        prices: MealPrices = UserPreferences(base).mealPrices
    ): RemoteViews {
        // Widget başlatıcının dilinde çizilir; metinler burada uygulamanın seçili dilinde yazılır.
        val context = Languages.localized(base)
        val views = RemoteViews(context.packageName, R.layout.widget_today)
        val menuDate = Campus.nextServiceDay(today)
        val dayName = menuDate.dayOfWeek.getDisplayName(TextStyle.FULL, context.uiLocale)

        views.setOnClickPendingIntent(android.R.id.background, openToday(context))
        views.setTextViewText(R.id.widget_day, dayName)
        views.setTextViewText(
            R.id.widget_badge,
            context.getString(if (menuDate == today) R.string.widget_badge else R.string.widget_badge_next)
        )
        views.setTextViewText(R.id.widget_calorie_label, context.getString(R.string.widget_calorie_label))
        views.setTextViewText(R.id.widget_student_label, context.getString(R.string.widget_student_label))
        views.setTextViewText(R.id.widget_staff_label, context.getString(R.string.widget_staff_label))
        views.setTextViewText(R.id.widget_date, menuDate.format(DateTimeFormatter.ofPattern("d MMMM", context.uiLocale)))
        // Büyük yazı tipinde (≥1.5×) ücretler ve yoğunluk da 4×2 alana sığsın diye başlık gizlenir
        // ve yemek listesi tek satıra iner; gün adı ekran okuyucu özetinde kalır.
        val largeFont = context.resources.configuration.fontScale >= 1.5f
        views.setViewVisibility(R.id.widget_header, if (largeFont) View.GONE else View.VISIBLE)
        views.setInt(R.id.widget_meals, "setMaxLines", if (largeFont) 1 else 2)

        val menuSummary = try {
            renderMenu(context, views, repository.getDayMenu(menuDate), prices)
        } catch (_: SQLException) {
            renderMenuMessage(context, views, R.string.menu_unavailable)
        }
        val occupancySummary = when (val status = serviceStatus(now)) {
            is ServiceStatus.Open -> renderOccupancy(context, views, status, percents[status.slot.index])
            ServiceStatus.BeforeOpen ->
                renderOccupancyMessage(context, views, context.getString(R.string.occupancy_before_open), percents)
            ServiceStatus.AfterClose ->
                renderOccupancyMessage(context, views, context.getString(R.string.occupancy_after_close), percents)
            ServiceStatus.NoService -> renderOccupancyMessage(
                context, views, context.getString(R.string.occupancy_opens_on, dayName), percents
            )
        }

        views.setContentDescription(
            android.R.id.background,
            listOf(context.getString(R.string.widget_label), dayName, menuSummary, occupancySummary).joinToString(". ")
        )
        return views
    }

    private fun renderMenu(context: Context, views: RemoteViews, menu: DayMenu?, prices: MealPrices): String {
        if (menu == null || menu.meals.isEmpty()) return renderMenuMessage(context, views, R.string.widget_no_service)

        val meals = menu.meals.joinToString(" · ") { it.name }
        views.setTextViewText(R.id.widget_meals, meals)
        views.setViewVisibility(R.id.widget_stats, View.VISIBLE)
        views.setTextViewText(R.id.widget_calorie, menu.totalCalorie.toString())
        views.setTextViewText(R.id.widget_student_price, price(context, prices.student))
        views.setTextViewText(R.id.widget_staff_price, price(context, prices.staff))

        val totals = String.format(
            context.uiLocale, context.getString(R.string.widget_totals_summary),
            menu.totalCalorie, prices.student, prices.staff
        )
        return "$meals. $totals"
    }

    private fun renderMenuMessage(context: Context, views: RemoteViews, message: Int): String {
        views.setTextViewText(R.id.widget_meals, context.getString(message))
        views.setViewVisibility(R.id.widget_stats, View.GONE)
        return context.getString(message)
    }

    private fun renderOccupancy(context: Context, views: RemoteViews, status: ServiceStatus.Open, percent: Int): String {
        val (label, shown) = when (levelOf(percent)) {
            OccupancyLevel.QUIET -> R.string.occupancy_quiet to LEVEL_ROWS[0]
            OccupancyLevel.MODERATE -> R.string.occupancy_moderate to LEVEL_ROWS[1]
            OccupancyLevel.BUSY -> R.string.occupancy_busy to LEVEL_ROWS[2]
        }
        val text = context.getString(R.string.occupancy_status_format, context.getString(label), percent)

        // Renk her düzeyin XML satırında; burada yalnızca doğru satır gösterilir.
        views.setViewVisibility(R.id.widget_occupancy, View.GONE)
        LEVEL_ROWS.forEach { views.setViewVisibility(it.row, if (it === shown) View.VISIBLE else View.GONE) }
        views.setTextViewText(shown.text, text)
        views.setProgressBar(shown.bar, 100, percent, false)
        views.setTextViewText(R.id.widget_occupancy_time, status.slot.label)
        return context.getString(R.string.widget_occupancy_summary, text, status.slot.label)
    }

    /** Servis kapalıyken: ne zaman açıldığı ve tahminlere göre en sakin dilim, böylece yoğunluk bilgisi kaybolmaz. */
    private fun renderOccupancyMessage(context: Context, views: RemoteViews, message: String, percents: List<Int>): String {
        val quietest = context.getString(R.string.widget_quietest_format, quietestSlot(percents).label)
        views.setTextViewText(R.id.widget_occupancy, message)
        views.setViewVisibility(R.id.widget_occupancy, View.VISIBLE)
        LEVEL_ROWS.forEach { views.setViewVisibility(it.row, View.GONE) }
        views.setTextViewText(R.id.widget_occupancy_time, quietest)
        return "$message. $quietest"
    }

    private fun price(context: Context, value: Double) =
        String.format(context.uiLocale, context.getString(R.string.widget_price_format), value)

    private fun openToday(context: Context) = NavDeepLinkBuilder(context)
        .setComponentName(MainActivity::class.java)
        .setGraph(R.navigation.nav_graph)
        .setDestination(R.id.homeFragment)
        .createPendingIntent()

    private class LevelRow(val row: Int, val text: Int, val bar: Int)

    companion object {
        private const val ACTION_REFRESH = "com.example.yemekhane.widget.REFRESH"
        private const val REFRESH_WINDOW_MILLIS = 60_000L

        private val LEVEL_ROWS = listOf(
            LevelRow(R.id.widget_occupancy_quiet, R.id.widget_occupancy_quiet_text, R.id.widget_occupancy_quiet_bar),
            LevelRow(R.id.widget_occupancy_moderate, R.id.widget_occupancy_moderate_text, R.id.widget_occupancy_moderate_bar),
            LevelRow(R.id.widget_occupancy_busy, R.id.widget_occupancy_busy_text, R.id.widget_occupancy_busy_bar)
        )

        /** Menü veya yoğunluk tahminleri uygulama içinde değişince widget'ı hemen yeniler. */
        fun requestUpdate(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, TodayWidgetProvider::class.java))
            if (ids.isEmpty()) return
            context.sendBroadcast(
                Intent(context, TodayWidgetProvider::class.java)
                    .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            )
        }
    }
}
