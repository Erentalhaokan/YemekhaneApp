package com.example.yemekhane.ui.common

import android.content.Context
import android.content.res.Configuration
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.yemekhane.R
import com.example.yemekhane.data.Campus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class TurkishTextTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private lateinit var deviceLocale: Locale

    @Before
    fun pretendTheDeviceLanguageIsEnglish() {
        deviceLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
    }

    @After
    fun restoreDeviceLanguage() = Locale.setDefault(deviceLocale)

    @Test
    fun overlineHeadersUseTurkishCapitalsWhateverTheDeviceLanguage() {
        lateinit var header: TextView
        instrumentation.runOnMainSync {
            val root = LayoutInflater.from(englishContext()).inflate(R.layout.fragment_settings, null)
            header = root.textViews().first { it.text.toString() == "Bildirimler" }
        }

        assertEquals("BİLDİRİMLER", shown(header))

        instrumentation.runOnMainSync { header.text = "2 favori · 2 tanesi bu hafta menüde" }
        assertEquals("2 FAVORİ · 2 TANESİ BU HAFTA MENÜDE", shown(header))
    }

    @Test
    fun pricesKeepTheAmountAndTheLiraSignOnOneLine() {
        assertEquals(
            "Öğrenci 3,00\u00A0₺ · Personel 6,00\u00A0₺",
            String.format(Campus.locale, context.getString(R.string.meal_price_format), 3.0, 6.0)
        )
        assertEquals("21,00\u00A0₺", String.format(Campus.locale, context.getString(R.string.widget_price_format), 21.0))
        assertFalse(context.getString(R.string.today_total_format).contains(" ₺"))
    }

    private fun englishContext(): Context {
        val english = Configuration(context.resources.configuration).apply { setLocale(Locale.US) }
        return ContextThemeWrapper(context.createConfigurationContext(english), R.style.Theme_Yemekhane)
    }

    private fun shown(view: TextView): String =
        (view.transformationMethod?.getTransformation(view.text, view) ?: view.text).toString()

    private fun View.textViews(): List<TextView> = when (this) {
        is TextView -> listOf(this)
        is ViewGroup -> (0 until childCount).flatMap { getChildAt(it).textViews() }
        else -> emptyList()
    }
}
