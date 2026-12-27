package com.example.yemekhane.ui.home

import android.database.SQLException
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.yemekhane.R
import com.example.yemekhane.data.Allergen
import com.example.yemekhane.data.CafeteriaSync
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.DayMenu
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.OccupancyLevel
import com.example.yemekhane.data.ServiceHours
import com.example.yemekhane.data.ServiceStatus
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.levelOf
import com.example.yemekhane.data.matchedAllergens
import com.example.yemekhane.data.quietestSlot
import com.example.yemekhane.data.quietestSlotFrom
import com.example.yemekhane.data.serviceStatus
import com.example.yemekhane.data.uiLocale
import com.example.yemekhane.databinding.FragmentHomeBinding
import com.example.yemekhane.ui.common.MealRows
import com.example.yemekhane.ui.common.hide
import com.example.yemekhane.ui.common.showLoading
import com.example.yemekhane.ui.common.showMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: MenuRepository
    private lateinit var prefs: UserPreferences
    private var shownMenu: Pair<LocalDate, DayMenu>? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = MenuRepository(requireContext())
        prefs = UserPreferences(requireContext())
        binding.openSettings.setOnClickListener { findNavController().navigate(R.id.settingsFragment) }
        binding.shareMenu.setOnClickListener {
            shownMenu?.let { (date, menu) -> MenuShare.share(requireContext(), date, menu, prefs.slotPercents, prefs.mealPrices) }
        }

        val owner = viewLifecycleOwner
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Sunucudan yeni menü ya da ayar gelince (version) bekleme baştan başlar ve ekran hemen yenilenir.
                CafeteriaSync.version.collectLatest {
                    var lastMenuDate: LocalDate? = null
                    while (true) {
                        val date = Campus.today()
                        if (date != lastMenuDate) {
                            loadMenu(date)
                            lastMenuDate = date
                        }
                        renderOccupancy(Instant.now())
                        delay(30_000)
                    }
                }
            }
        }
    }

    /** Hafta sonu ekran boş kalmasın diye sıradaki iş gününün (pazartesi) menüsü gösterilir. */
    private suspend fun loadMenu(today: LocalDate) {
        val locale = requireContext().uiLocale
        binding.homeDate.text = today.format(DateTimeFormatter.ofPattern("d MMMM uuuu", locale))
        binding.dayTitle.text = today.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
        val menuDate = Campus.nextServiceDay(today)
        binding.menuTitle.text = if (menuDate == today) {
            getString(R.string.menu_today_title)
        } else {
            getString(R.string.menu_next_title, menuDate.format(DateTimeFormatter.ofPattern(getString(R.string.menu_next_date_pattern), locale)))
        }
        try {
            renderMenu(menuDate, repository.getDayMenu(menuDate))
        } catch (_: SQLException) {
            renderMenu(menuDate, null, error = true)
        }
    }

    private fun renderMenu(date: LocalDate, menu: DayMenu?, error: Boolean = false) {
        binding.mealsContainer.removeAllViews()
        binding.allergenWarningCard.isVisible = false
        binding.totalsRow.isVisible = menu != null
        shownMenu = menu?.takeIf { it.meals.isNotEmpty() }?.let { date to it }
        binding.shareMenu.isVisible = shownMenu != null

        if (menu == null) {
            binding.homeState.showMessage(
                if (error) R.drawable.ic_cloud_off else R.drawable.ic_restaurant,
                if (error) R.string.state_error_title else R.string.menu_today_title,
                if (error) R.string.menu_unavailable else R.string.no_menu_today,
                if (error) R.string.state_retry else null
            ) { viewLifecycleOwner.lifecycleScope.launch { loadMenu(Campus.today()) } }
            return
        }
        binding.homeState.hide()

        MealRows.fill(binding.mealsContainer, menu.meals, prefs) { renderOccupancy(Instant.now()) }
        binding.totalCalorie.text = getString(R.string.calorie_format, menu.totalCalorie)
        val prices = prefs.mealPrices
        binding.totalStudent.text = String.format(requireContext().uiLocale, getString(R.string.widget_price_format), prices.student)
        binding.totalStaff.text = String.format(requireContext().uiLocale, getString(R.string.widget_price_format), prices.staff)
        showAllergenWarning(menu, prefs.allergens)
    }

    /** Seçili alerjenleri içeren yemekler ekranın üstünde ayrıca uyarılır. */
    private fun showAllergenWarning(menu: DayMenu, selected: Set<Allergen>) {
        val conflicts = menu.meals.mapNotNull { meal ->
            val matched = meal.matchedAllergens(selected)
            if (matched.isEmpty()) null else "${meal.name} (${matched.joinToString { getString(it.label) }})"
        }
        binding.allergenWarningCard.isVisible = conflicts.isNotEmpty()
        if (conflicts.isNotEmpty()) {
            binding.allergenWarningText.text = getString(R.string.home_allergen_warning, conflicts.joinToString())
        }
    }

    /**
     * Yoğunluk kartı: o anki 20 dakikalık dilimin tahmini yüzdesi, günün en sakin dilimi ve 9 çubuklu grafik.
     * Değerler ölçüm değil tahmindir; yetkili Menü Yönetimi'nden düzeltir.
     */
    private fun renderOccupancy(now: Instant) {
        val card = binding.occupancyCard
        val percents = prefs.slotPercents
        val status = serviceStatus(now)
        // Servis sürerken öneri kalan dilimlerden yapılır; bittiyse ya da hafta sonuysa günün genel tablosu.
        val remaining = quietestSlotFrom(now, percents)
        val quietest = remaining ?: quietestSlot(percents)
        val quietestText = getString(R.string.occupancy_quietest_format, quietest.label, percents[quietest.index])
        // "Ne zaman gideyim?": favori yemek bugün menüdeyse en sakin kalan dilim önerilir.
        val tip = remaining?.let { slot ->
            shownMenu?.second?.meals?.firstOrNull { prefs.isFavorite(it.name) }
                ?.let { getString(R.string.occupancy_favorite_tip, it.name, slot.label) }
        }
        card.occupancyTip.isVisible = tip != null
        card.occupancyTip.text = tip
        val chartSummary = ServiceHours.slots.joinToString { getString(R.string.occupancy_slot_value_format, it.label, percents[it.index]) }

        val headline: String
        val details: String
        val color: Int
        if (status is ServiceStatus.Open) {
            val percent = percents[status.slot.index]
            val (label, colorRes) = when (levelOf(percent)) {
                OccupancyLevel.QUIET -> R.string.occupancy_quiet to R.color.occupancy_quiet
                OccupancyLevel.MODERATE -> R.string.occupancy_moderate to R.color.occupancy_moderate
                OccupancyLevel.BUSY -> R.string.occupancy_busy to R.color.occupancy_busy
            }
            color = ContextCompat.getColor(requireContext(), colorRes)
            headline = getString(label)
            details = getString(R.string.occupancy_slot_format, status.slot.label) + "\n" + quietestText
            card.occupancyPercent.text = getString(R.string.percent_format, percent)
            card.occupancyProgress.setProgressCompat(percent, true)
            card.root.contentDescription = listOfNotNull(
                getString(R.string.occupancy_status_format, headline, percent), details, tip, chartSummary
            ).joinToString(". ") { it.trimEnd('.') }
        } else {
            color = ContextCompat.getColor(requireContext(), R.color.text_primary)
            headline = getString(
                when (status) {
                    ServiceStatus.BeforeOpen -> R.string.occupancy_before_open
                    ServiceStatus.AfterClose -> R.string.occupancy_after_close
                    else -> R.string.occupancy_no_service
                }
            ).let { text ->
                // Hafta sonu: "Pazartesi 11:00'de açılıyor"
                if (status != ServiceStatus.NoService) text else getString(
                    R.string.occupancy_opens_on,
                    Campus.nextServiceDay(Campus.today()).dayOfWeek.getDisplayName(TextStyle.FULL, requireContext().uiLocale)
                )
            }
            details = quietestText
            card.occupancyPercent.text = getString(R.string.occupancy_no_percent)
            card.occupancyProgress.setProgressCompat(0, false)
            card.root.contentDescription = listOfNotNull(headline, details, tip, chartSummary).joinToString(". ") { it.trimEnd('.') }
        }
        card.occupancyStatus.text = headline
        card.occupancyStatus.setTextColor(color)
        card.occupancyProgress.setIndicatorColor(color)
        card.occupancyProgress.visibility = View.VISIBLE
        card.occupancyDetails.text = details
        card.occupancyChart.show(percents, (status as? ServiceStatus.Open)?.slot?.index)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
