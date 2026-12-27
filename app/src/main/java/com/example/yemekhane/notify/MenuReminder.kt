package com.example.yemekhane.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.database.SQLException
import com.example.yemekhane.data.CafeteriaSync
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.ServiceStatus
import com.example.yemekhane.data.nextMenuReminder
import com.example.yemekhane.data.nextQuietSlotStart
import com.example.yemekhane.data.serviceStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * İki inexact alarm: günün menüsü (hafta içi, ayarlı saatte) ve "yemekhane sakinleşince"
 * (tahmini doluluğu eşiğin altına inen ilk 20 dakikalık dilimin başında).
 * Alarmlar her tetiklenişte kendini yeniden kurar; sürekli çalışan servis yoktur.
 */
internal object MenuReminder {
    const val ACTION = "com.example.yemekhane.MENU_REMINDER"
    const val QUIET_ACTION = "com.example.yemekhane.QUIET_REMINDER"
    private const val QUIET_WINDOW_MILLIS = 10 * 60 * 1000L

    /** Ayarlara göre alarmları kurar ya da iptal eder; ayar ya da tahmin değişince ve uygulama açılınca çağrılır. */
    fun schedule(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val prefs = UserPreferences(context)
        val now = Instant.now()
        val menuAt = if (prefs.menuNotification) nextMenuReminder(now, prefs.menuMinutes) else null
        val quietAt = if (prefs.quietNotification) {
            nextQuietSlotStart(now, prefs.slotPercents, prefs.quietThreshold)
        } else {
            null
        }
        // Hassas (exact) alarm izni gerekmez. Menü alarmı sistemin uygun gördüğü kadar kayabilir;
        // dilim alarmı ise 20 dakikalık dilimin içinde kalsın diye en fazla 10 dakikalık pencereyle kurulur.
        val menu = pendingIntent(context, 0, ACTION)
        if (menuAt == null) alarms.cancel(menu) else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, menuAt.toEpochMilli(), menu)
        val quiet = pendingIntent(context, 1, QUIET_ACTION)
        if (quietAt == null) alarms.cancel(quiet) else alarms.setWindow(AlarmManager.RTC_WAKEUP, quietAt.toEpochMilli(), QUIET_WINDOW_MILLIS, quiet)
    }

    suspend fun fire(context: Context) {
        schedule(context) // yarının alarmı önce kurulur, bildirim başarısız olsa bile zincir kopmaz
        if (!UserPreferences(context).menuNotification) return
        CafeteriaSync.inBackground(context) // bildirim, ulaşılabiliyorsa sunucudaki güncel menüyü yazsın
        try {
            MenuRepository(context).getDayMenu(Campus.today())?.takeIf { it.meals.isNotEmpty() }
                ?.let { Notifier.postMenu(context, it) }
        } catch (_: SQLException) {
            // Menü okunamadıysa sessizce geçilir; bir sonraki gün yeniden denenir.
        }
    }

    /** Sakin dilimin başı: alarm geciktiyse (ör. cihaz uykudaydı) yalnızca o anki dilim hâlâ eşiğin altındaysa bildirir. */
    fun fireQuiet(context: Context) {
        schedule(context)
        val prefs = UserPreferences(context)
        if (!prefs.quietNotification) return
        val slot = (serviceStatus(Instant.now()) as? ServiceStatus.Open)?.slot ?: return
        val percent = prefs.slotPercents[slot.index]
        if (percent < prefs.quietThreshold) Notifier.postQuiet(context, slot.label, percent)
    }

    private fun pendingIntent(context: Context, requestCode: Int, action: String): PendingIntent = PendingIntent.getBroadcast(
        context, requestCode,
        Intent(context, ReminderReceiver::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        when (intent.action) {
            MenuReminder.ACTION -> Unit
            MenuReminder.QUIET_ACTION -> return MenuReminder.fireQuiet(app)
            else -> return MenuReminder.schedule(app) // yeniden başlatma ya da güncelleme sonrası alarmları geri kur
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                MenuReminder.fire(app)
            } finally {
                pending.finish()
            }
        }
    }
}
