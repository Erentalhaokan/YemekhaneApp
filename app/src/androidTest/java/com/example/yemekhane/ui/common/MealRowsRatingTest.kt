package com.example.yemekhane.ui.common

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.view.ContextThemeWrapper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.yemekhane.R
import com.example.yemekhane.data.Meal
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.inLanguage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealRowsRatingTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val target = instrumentation.targetContext
    private val preferencesFile = "test_rating_prefs_" + System.nanoTime()
    private val isolated = object : ContextWrapper(target) {
        override fun getApplicationContext(): Context = this
        override fun getSharedPreferences(name: String, mode: Int): SharedPreferences =
            super.getSharedPreferences(preferencesFile, mode)
    }
    private val prefs = UserPreferences(isolated)
    private val meal = Meal("Tavuk Sote", "Ana Yemek", 310, 12.0, 22.0)

    @After
    fun cleanUp() {
        target.deleteSharedPreferences(preferencesFile)
    }

    @Test
    fun unratedMealOffersToRateIt() {
        val button = ratingButton()
        assertEquals("Puan ver", button.text.toString())
        assertEquals("Tavuk Sote için puan ver", button.contentDescription.toString())
    }

    @Test
    fun ratedMealShowsItsStarsAndTheMatchIgnoresCase() {
        prefs.setRating("tavuk sote", 4)
        val button = ratingButton()
        assertEquals("★ 4/5", button.text.toString())
        assertEquals("Tavuk Sote için puanın 5 üzerinden 4. Değiştirmek için dokun.", button.contentDescription.toString())
    }

    private fun ratingButton(): Button {
        lateinit var button: Button
        instrumentation.runOnMainSync {
            val container = LinearLayout(ContextThemeWrapper(target.inLanguage("tr"), R.style.Theme_Yemekhane))
            MealRows.fill(container, listOf(meal), prefs) { }
            button = container.findViewById(R.id.meal_rating)
        }
        return button
    }
}
