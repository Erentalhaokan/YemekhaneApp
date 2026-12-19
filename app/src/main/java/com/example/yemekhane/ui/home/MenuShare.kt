package com.example.yemekhane.ui.home

import android.content.Context
import android.content.Intent
import com.example.yemekhane.R
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.DayMenu
import com.example.yemekhane.data.MealPrices
import com.example.yemekhane.data.quietestSlot
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.yemekhane.data.uiLocale

/** Günün menüsünü WhatsApp, Telegram gibi uygulamalara düz metin olarak gönderir; internet izni gerekmez. */
internal object MenuShare {

    fun text(context: Context, date: LocalDate, menu: DayMenu, percents: List<Int>, prices: MealPrices): String {
        val day = date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", context.uiLocale))
        val price = context.getString(R.string.widget_price_format)
        val quietest = quietestSlot(percents)
        return buildList {
            add(context.getString(R.string.share_title_format, day))
            menu.meals.forEach { add(context.getString(R.string.share_meal_format, it.name, it.calorie)) }
            add(
                context.getString(
                    R.string.share_totals_format, menu.totalCalorie,
                    String.format(context.uiLocale, price, prices.student),
                    String.format(context.uiLocale, price, prices.staff)
                )
            )
            add(context.getString(R.string.share_quietest_format, quietest.label, percents[quietest.index]))
        }.joinToString("\n")
    }

    fun share(context: Context, date: LocalDate, menu: DayMenu, percents: List<Int>, prices: MealPrices) {
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, text(context, date, menu, percents, prices))
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_chooser)))
    }
}
