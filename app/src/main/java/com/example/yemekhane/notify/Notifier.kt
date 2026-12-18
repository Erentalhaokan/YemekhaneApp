package com.example.yemekhane.notify

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.navigation.NavDeepLinkBuilder
import com.example.yemekhane.MainActivity
import com.example.yemekhane.R
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.DayMenu
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.matchedAllergens

/** Üç bildirim türünün kanalları ve gönderimi. Her tür sabit kimlik kullanır, bu yüzden bildirimler birikmez. */
internal object Notifier {
    private const val CHANNEL_MENU = "menu"
    private const val CHANNEL_QUIET = "quiet"
    private const val CHANNEL_FAVORITE = "favorite"
    private const val ID_MENU = 1
    private const val ID_QUIET = 2
    private const val ID_FAVORITE = 3

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(CHANNEL_MENU, context.getString(R.string.channel_menu), NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(CHANNEL_QUIET, context.getString(R.string.channel_quiet), NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(CHANNEL_FAVORITE, context.getString(R.string.channel_favorite), NotificationManager.IMPORTANCE_DEFAULT)
            )
        )
    }

    /** Android 13+ izni ve uygulamanın bildirim ayarı birlikte denetlenir. */
    fun canPost(context: Context): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun postMenu(context: Context, menu: DayMenu) {
        val prefs = UserPreferences(context)
        val conflicts = menu.meals.mapNotNull { meal ->
            val matched = meal.matchedAllergens(prefs.allergens)
            if (matched.isEmpty()) null
            else "${meal.name} (${matched.joinToString { context.getString(it.label) }})"
        }
        val summary = menu.meals.joinToString(" · ") { it.name }
        val totals = String.format(
            Campus.locale, context.getString(R.string.today_total_format).replace("\n", " · "),
            menu.totalCalorie, menu.totalStudentPrice, menu.totalStaffPrice
        )
        val details = buildString {
            append(summary).append('\n').append(totals)
            if (conflicts.isNotEmpty()) {
                append('\n').append(context.getString(R.string.notify_allergen_warning, conflicts.joinToString()))
            }
        }
        post(context, CHANNEL_MENU, ID_MENU, R.id.homeFragment, context.getString(R.string.notify_menu_title), summary, details)
    }

    fun postQuiet(context: Context, slotLabel: String, percent: Int) = post(
        context, CHANNEL_QUIET, ID_QUIET, R.id.homeFragment,
        context.getString(R.string.notify_quiet_title),
        context.getString(R.string.notify_quiet_text, slotLabel, percent)
    )

    fun postFavorite(context: Context, mealName: String, dayLabel: String) = post(
        context, CHANNEL_FAVORITE, ID_FAVORITE, R.id.favoritesFragment,
        context.getString(R.string.notify_favorite_title),
        context.getString(R.string.notify_favorite_text, mealName, dayLabel)
    )

    @SuppressLint("MissingPermission") // canPost() izni zaten denetler
    private fun post(
        context: Context, channel: String, id: Int, destination: Int,
        title: String, text: String, details: String = text
    ) {
        if (!canPost(context)) return
        ensureChannels(context)
        val tap = NavDeepLinkBuilder(context)
            .setComponentName(MainActivity::class.java)
            .setGraph(R.navigation.nav_graph)
            .setDestination(destination)
            .createPendingIntent()
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(R.color.primary))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(details))
            .setContentIntent(tap)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }
}
