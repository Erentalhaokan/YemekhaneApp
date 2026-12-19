package com.example.yemekhane.ui.common

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.yemekhane.R
import com.example.yemekhane.data.uiLocale
import com.example.yemekhane.inLanguage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

/** Türkçe ve İngilizce arayüzde metinler, büyük harf kuralı ve sayı biçimi. */
@RunWith(AndroidJUnit4::class)
class LanguageTextTest {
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
    fun turkishHeadersUseTurkishCapitalsWhateverTheDeviceLanguage() {
        val header = settingsHeader("tr", "Bildirimler")
        assertEquals("BİLDİRİMLER", shown(header))

        instrumentation.runOnMainSync { header.text = "2 favori · 2 tanesi bu hafta menüde" }
        assertEquals("2 FAVORİ · 2 TANESİ BU HAFTA MENÜDE", shown(header))
    }

    @Test
    fun englishInterfaceUsesEnglishTextAndEnglishCapitals() {
        val header = settingsHeader("en", "Notifications")
        assertEquals("NOTIFICATIONS", shown(header))
        assertFalse(shown(settingsHeader("en", "Allergen preferences")).contains('İ'))
    }

    @Test
    fun turkishPricesKeepTheAmountAndTheLiraSignOnOneLine() {
        val turkish = context.inLanguage("tr")
        assertEquals(
            "Toplam · 740 kcal\nÖğrenci: 40,00\u00A0₺ / Personel: 80,00\u00A0₺",
            String.format(turkish.uiLocale, turkish.getString(R.string.today_total_format), 740, 40.0, 80.0)
        )
        assertEquals("120,00\u00A0₺", String.format(turkish.uiLocale, turkish.getString(R.string.widget_price_format), 120.0))
        assertFalse(turkish.getString(R.string.today_total_format).contains(" ₺"))
    }

    @Test
    fun englishPricesUseADecimalPointAndPercentAfterTheNumber() {
        val english = context.inLanguage("en")
        assertEquals(
            "Total · 740 kcal\nStudent: 40.00\u00A0₺ / Staff: 80.00\u00A0₺",
            String.format(english.uiLocale, english.getString(R.string.today_total_format), 740, 40.0, 80.0)
        )
        assertEquals("90%", english.getString(R.string.percent_format, 90))
        assertEquals("%90", context.inLanguage("tr").getString(R.string.percent_format, 90))
    }

    @Test
    fun everyLanguageOptionIsShownInItsOwnLanguage() {
        listOf("tr", "en").forEach { tag ->
            val texts = settingsTexts(tag)
            assertTrue(tag, "Türkçe" in texts)
            assertTrue(tag, "English" in texts)
        }
    }

    private fun settingsTexts(tag: String): List<String> {
        lateinit var texts: List<String>
        instrumentation.runOnMainSync {
            texts = inflateSettings(tag).textViews().map { it.text.toString() }
        }
        return texts
    }

    private fun settingsHeader(tag: String, text: String): TextView {
        lateinit var header: TextView
        instrumentation.runOnMainSync {
            header = inflateSettings(tag).textViews().first { it.text.toString() == text }
        }
        return header
    }

    private fun inflateSettings(tag: String): View =
        LayoutInflater.from(themed(tag)).inflate(R.layout.fragment_settings, null)

    private fun themed(tag: String): Context = ContextThemeWrapper(context.inLanguage(tag), R.style.Theme_Yemekhane)

    private fun shown(view: TextView): String =
        (view.transformationMethod?.getTransformation(view.text, view) ?: view.text).toString()

    private fun View.textViews(): List<TextView> = when (this) {
        is TextView -> listOf(this)
        is ViewGroup -> (0 until childCount).flatMap { getChildAt(it).textViews() }
        else -> emptyList()
    }
}
