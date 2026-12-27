package com.example.yemekhane.ui.widget

import android.content.Context
import android.content.res.Configuration
import android.view.View
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.yemekhane.R
import com.example.yemekhane.data.Meal
import com.example.yemekhane.data.MealPrices
import com.example.yemekhane.data.MenuDatabase
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.withMeal
import com.example.yemekhane.data.ServiceHours
import com.example.yemekhane.inLanguage
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class TodayWidgetProviderTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    // Emülatörün dili İngilizce olabilir; widget testleri Türkçe arayüzü sınar (İngilizce için ayrı test var).
    private val context = instrumentation.targetContext.inLanguage("tr")
    private val monday = LocalDate.of(2026, 12, 7)
    private val noon = Instant.parse("2026-12-07T09:00:00Z") // İstanbul 12:00

    private lateinit var database: MenuDatabase
    private lateinit var repository: MenuRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(context, MenuDatabase::class.java).build()
        repository = MenuRepository(database)
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun showsTodaysMenuTotalsAndTheCurrentSlotEstimate() {
        val widget = render()

        assertEquals("Pazartesi", widget.text(R.id.widget_day))
        assertEquals("7 Aralık", widget.text(R.id.widget_date))
        assertEquals("Mercimek Çorbası · Tavuk Sote · Bulgur Pilavı · Ayran", widget.text(R.id.widget_meals))
        assertEquals(View.VISIBLE, widget.findViewById<View>(R.id.widget_stats).visibility)
        assertEquals("740", widget.text(R.id.widget_calorie))
        // Menü tek fiyattır: 2026 öğrenci 40 ₺, personel (tahmini) 80 ₺.
        assertEquals("40,00\u00A0₺", widget.text(R.id.widget_student_price))
        assertEquals("80,00\u00A0₺", widget.text(R.id.widget_staff_price))
        // 12:00 → 12:00–12:20 dilimi, varsayılan tahmin %90.
        widget.assertShowsOnly(busy)
        assertEquals("Yoğun · %90", widget.text(busy.text))
        assertEquals("12:00–12:20", widget.text(R.id.widget_occupancy_time))
        assertTrue(widget.contentDescription.contains("Yoğun · %90, 12:00–12:20 arası tahmini"))
        assertTrue(widget.contentDescription.contains("Toplam 740 kcal, öğrenci 40,00 lira, personel 80,00 lira"))
    }

    @Test
    fun weekendShowsTheNextWeekdaysMenuAndWhenItOpens() {
        // Cumartesi 5 Aralık → pazartesi 7 Aralık'ın menüsü, ücretleri ve tahmini en sakin dilimi.
        val widget = render(today = LocalDate.of(2026, 12, 5), now = Instant.parse("2026-12-05T09:00:00Z"))

        assertEquals("SIRADAKİ", widget.text(R.id.widget_badge))
        assertEquals("Pazartesi", widget.text(R.id.widget_day))
        assertEquals("7 Aralık", widget.text(R.id.widget_date))
        assertEquals("Mercimek Çorbası · Tavuk Sote · Bulgur Pilavı · Ayran", widget.text(R.id.widget_meals))
        assertEquals(View.VISIBLE, widget.findViewById<View>(R.id.widget_stats).visibility)
        assertEquals("40,00\u00A0₺", widget.text(R.id.widget_student_price))
        widget.assertShowsPlain("Pazartesi 11:00'de açılıyor")
    }

    @Test
    fun savedMealChangesNamesAndCaloriesButNotTheMenuPrice() {
        runBlocking {
            val menu = requireNotNull(repository.getDayMenu(monday)).meals
            repository.saveMenu(monday, requireNotNull(menu.withMeal(1, Meal("Izgara Somon", "Ana Yemek", 400))))
        }
        val widget = render()

        assertEquals("Mercimek Çorbası · Izgara Somon · Bulgur Pilavı · Ayran", widget.text(R.id.widget_meals))
        assertEquals("830", widget.text(R.id.widget_calorie))
        assertEquals("40,00\u00A0₺", widget.text(R.id.widget_student_price))
        assertEquals("80,00\u00A0₺", widget.text(R.id.widget_staff_price))
    }

    @Test
    fun staffEditedMenuPriceIsShown() {
        val widget = render(prices = MealPrices(student = 45.0, staff = 90.5))

        assertEquals("45,00\u00A0₺", widget.text(R.id.widget_student_price))
        assertEquals("90,50\u00A0₺", widget.text(R.id.widget_staff_price))
    }

    @Test
    fun occupancyLevelSetsLabelColorAndBar() {
        render(percents = List(9) { 10 }).let { widget ->
            widget.assertShowsOnly(quiet)
            assertEquals("Sakin · %10", widget.text(quiet.text))
            assertEquals(color(R.color.widget_quiet), widget.findViewById<TextView>(quiet.text).currentTextColor)
            assertEquals(10, widget.findViewById<ProgressBar>(quiet.bar).progress)
        }

        render(percents = List(9) { 65 }).let { widget ->
            widget.assertShowsOnly(moderate)
            assertEquals("Orta yoğunluk · %65", widget.text(moderate.text))
            assertEquals(color(R.color.widget_moderate), widget.findViewById<TextView>(moderate.text).currentTextColor)
        }

        render(percents = List(9) { 80 }).let { widget ->
            widget.assertShowsOnly(busy)
            assertEquals("Yoğun · %80", widget.text(busy.text))
            assertEquals(color(R.color.widget_busy), widget.findViewById<TextView>(busy.text).currentTextColor)
            assertEquals(80, widget.findViewById<ProgressBar>(busy.bar).progress)
        }
    }

    @Test
    fun darkModeUsesTheNightPaletteOnEveryAndroidVersion() {
        val night = context.createConfigurationContext(
            Configuration(context.resources.configuration).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
            }
        )
        // Uygulama açık temada güncellerken başlatıcı karanlık temada çizer: renk çizim anında çözülmeli.
        val widget = render(percents = List(9) { 80 }, applyContext = night)

        val nightBusy = ContextCompat.getColor(night, R.color.widget_busy)
        assertTrue(nightBusy != color(R.color.widget_busy))
        assertEquals(nightBusy, widget.findViewById<TextView>(busy.text).currentTextColor)
    }

    @Test
    fun theShownSlotFollowsTheIstanbulClock() {
        val widget = render(now = Instant.parse("2026-12-07T10:45:00Z")) // 13:45

        widget.assertShowsOnly(quiet)
        assertEquals("Sakin · %20", widget.text(quiet.text))
        assertEquals("13:40–14:00", widget.text(R.id.widget_occupancy_time))
        assertEquals(20, widget.findViewById<ProgressBar>(quiet.bar).progress)
    }

    @Test
    fun outsideServiceHoursShowsWhenItOpensOrThatItClosed() {
        render(now = Instant.parse("2026-12-07T07:30:00Z")).let { widget -> // 10:30
            assertEquals("BUGÜN", widget.text(R.id.widget_badge))
            widget.assertShowsPlain(context.getString(R.string.occupancy_before_open))
        }
        render(now = Instant.parse("2026-12-07T11:00:00Z")).assertShowsPlain(context.getString(R.string.occupancy_after_close)) // 14:00
        // En sakin dilim kaydedilen tahminlerden gelir.
        render(now = Instant.parse("2026-12-07T07:30:00Z"), percents = listOf(50, 10, 60, 70, 80, 90, 95, 99, 99))
            .assertShowsPlain(context.getString(R.string.occupancy_before_open), quietest = "En sakin 11:20–11:40")
    }

    @Test
    fun largeFontDropsTheHeaderAndKeepsMealsToOneLineSoEverythingFits() {
        render().let { widget ->
            assertEquals(View.VISIBLE, widget.findViewById<View>(R.id.widget_header).visibility)
            assertEquals(2, widget.findViewById<TextView>(R.id.widget_meals).maxLines)
        }

        val largeFont = context.createConfigurationContext(
            Configuration(context.resources.configuration).apply { fontScale = 2f }
        )
        render(context = largeFont).let { widget ->
            assertEquals(View.GONE, widget.findViewById<View>(R.id.widget_header).visibility)
            assertEquals(1, widget.findViewById<TextView>(R.id.widget_meals).maxLines)
            assertEquals(View.VISIBLE, widget.findViewById<View>(R.id.widget_stats).visibility)
            assertTrue(widget.contentDescription.contains("Pazartesi"))
        }
    }

    @Test
    fun englishInterfaceTranslatesEveryWidgetText() {
        val widget = render(context = instrumentation.targetContext.inLanguage("en"))

        assertEquals("Monday", widget.text(R.id.widget_day))
        assertEquals("7 December", widget.text(R.id.widget_date))
        assertEquals("TODAY", widget.text(R.id.widget_badge))
        assertEquals("Student", widget.text(R.id.widget_student_label))
        assertEquals("40.00\u00A0₺", widget.text(R.id.widget_student_price))
        assertEquals("Busy · 90%", widget.text(busy.text))
        assertTrue(widget.contentDescription.contains("Busy · 90%, 12:00–12:20 estimated"))
    }

    @Test
    fun tappingTheWidgetOpensTheApp() {
        assertTrue(render().hasOnClickListeners())
    }

    private fun render(
        today: LocalDate = monday,
        now: Instant = noon,
        percents: List<Int> = ServiceHours.DEFAULT_PERCENTS,
        prices: MealPrices = MealPrices.DEFAULT,
        context: Context = this.context,
        applyContext: Context = context
    ): View {
        val views = runBlocking { TodayWidgetProvider().buildViews(context, repository, today, now, percents, prices) }
        lateinit var root: View
        instrumentation.runOnMainSync { root = views.apply(applyContext, FrameLayout(applyContext)) }
        return root
    }

    private fun View.text(id: Int) = findViewById<TextView>(id).text.toString()

    private class Level(val row: Int, val text: Int, val bar: Int)

    private val quiet = Level(R.id.widget_occupancy_quiet, R.id.widget_occupancy_quiet_text, R.id.widget_occupancy_quiet_bar)
    private val moderate = Level(R.id.widget_occupancy_moderate, R.id.widget_occupancy_moderate_text, R.id.widget_occupancy_moderate_bar)
    private val busy = Level(R.id.widget_occupancy_busy, R.id.widget_occupancy_busy_text, R.id.widget_occupancy_busy_bar)

    private fun View.assertShowsOnly(level: Level) {
        assertEquals(View.GONE, findViewById<View>(R.id.widget_occupancy).visibility)
        listOf(quiet, moderate, busy).forEach {
            assertEquals(if (it === level) View.VISIBLE else View.GONE, findViewById<View>(it.row).visibility)
        }
    }

    /** Servis kapalıyken: düz mesaj, renkli satır yok, sağda tahmini en sakin dilim (varsayılan tahminlerde 13:40–14:00). */
    private fun View.assertShowsPlain(message: String, quietest: String = "En sakin 13:40–14:00") {
        assertEquals(View.VISIBLE, findViewById<View>(R.id.widget_occupancy).visibility)
        assertEquals(message, text(R.id.widget_occupancy))
        listOf(quiet, moderate, busy).forEach { assertEquals(View.GONE, findViewById<View>(it.row).visibility) }
        assertEquals(quietest, text(R.id.widget_occupancy_time))
        assertTrue(contentDescription.contains(message))
        assertTrue(contentDescription.contains(quietest))
    }

    private fun color(id: Int) = ContextCompat.getColor(context, id)
}
