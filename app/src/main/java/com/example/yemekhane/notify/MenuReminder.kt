package com.example.yemekhane.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.database.SQLException
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.crossedBelow
import com.example.yemekhane.data.nextMenuReminder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * Günlük menü bildirimi: tek bir inexact alarm, yalnızca hafta içi ve ayarlı saatte.
 * Alarm her tetiklenişte kendini bir sonraki güne kurar; sunucu isteği ya da sürekli çalışan servis yoktur.
 */
internal object MenuReminder {
    const val ACTION = "com.example.yemekhane.MENU_REMINDER"

    /** Ayara göre alarmı kurar ya da iptal eder; ayar değişince ve uygulama açılınca çağrılır. */
    fun schedule(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val prefs = UserPreferences(context)
        val intent = pendingIntent(context)
        if (!prefs.menuNotification) {
            alarms.cancel(intent)
            return
        }
        // Hassas (exact) alarm izni gerekmez; sistem birkaç dakika kaydırabilir ve pil harcamaz.
        alarms.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, nextMenuReminder(Instant.now(), prefs.menuMinutes).toEpochMilli(), intent
        )
    }

    suspend fun fire(context: Context) {
        schedule(context) // yarının alarmı önce kurulur, bildirim başarısız olsa bile zincir kopmaz
        if (!UserPreferences(context).menuNotification) return
        try {
            MenuRepository(context).getDayMenu(Campus.today())?.takeIf { it.meals.isNotEmpty() }
                ?.let { Notifier.postMenu(context, it) }
        } catch (_: SQLException) {
            // Menü okunamadıysa sessizce geçilir; bir sonraki gün yeniden denenir.
        }
    }

    /** Sayaç değiştiğinde: yoğunluk eşiğin altına yeni inmişse "sakin" bildirimi gönderir. */
    fun onOccupancyChanged(context: Context, previousPercent: Long, currentPercent: Long) {
        val prefs = UserPreferences(context)
        if (prefs.quietNotification && crossedBelow(previousPercent, currentPercent, prefs.quietThreshold)) {
            Notifier.postQuiet(context, currentPercent)
        }
    }

    private fun pendingIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 0,
        Intent(context, ReminderReceiver::class.java).setAction(ACTION),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        if (intent.action != MenuReminder.ACTION) {
            MenuReminder.schedule(app) // yeniden başlatma ya da güncelleme sonrası alarmı geri kur
            return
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
