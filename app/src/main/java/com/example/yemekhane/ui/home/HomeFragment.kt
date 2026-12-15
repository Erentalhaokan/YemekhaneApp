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
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.DayMenu
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.Occupancy
import com.example.yemekhane.data.OccupancyLevel
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.matchedAllergens
import com.example.yemekhane.databinding.FragmentHomeBinding
import com.example.yemekhane.ui.common.MealRows
import com.example.yemekhane.ui.common.hide
import com.example.yemekhane.ui.common.showLoading
import com.example.yemekhane.ui.common.showMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: MenuRepository
    private lateinit var prefs: UserPreferences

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

        val owner = viewLifecycleOwner
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                var lastMenuDate: LocalDate? = null
                while (true) {
                    val date = Campus.today()
                    if (date != lastMenuDate) {
                        loadMenu(date)
                        lastMenuDate = date
                    }
                    loadOccupancy()
                    delay(30_000)
                }
            }
        }
    }

    private suspend fun loadMenu(date: LocalDate) {
        binding.homeDate.text = date.format(DateTimeFormatter.ofPattern("d MMMM uuuu", Campus.locale))
        try {
            renderMenu(date, repository.getDayMenu(date))
        } catch (_: SQLException) {
            renderMenu(date, null, error = true)
        }
    }

    private fun renderMenu(date: LocalDate, menu: DayMenu?, error: Boolean = false) {
        binding.mealsContainer.removeAllViews()
        binding.allergenWarningCard.isVisible = false
        binding.totalsRow.isVisible = menu != null
        binding.dayTitle.text = date.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, Campus.locale)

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

        MealRows.fill(binding.mealsContainer, menu.meals, prefs) { }
        binding.totalCalorie.text = getString(R.string.calorie_format, menu.totalCalorie)
        binding.totalStudent.text = String.format(Campus.locale, getString(R.string.widget_price_format), menu.totalStudentPrice)
        binding.totalStaff.text = String.format(Campus.locale, getString(R.string.widget_price_format), menu.totalStaffPrice)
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

    private suspend fun loadOccupancy() {
        try {
            renderOccupancy(repository.getOccupancy())
        } catch (_: SQLException) {
            val card = binding.occupancyCard
            card.occupancyStatus.setText(R.string.occupancy_unavailable)
            card.occupancyProgress.visibility = View.INVISIBLE
            card.occupancyPercent.text = ""
            card.occupancyDetails.text = ""
            card.occupancyWarning.isVisible = false
        }
    }

    private fun renderOccupancy(occupancy: Occupancy) {
        val card = binding.occupancyCard
        val (label, colorRes) = when (occupancy.level) {
            OccupancyLevel.QUIET -> R.string.occupancy_quiet to R.color.occupancy_quiet
            OccupancyLevel.MODERATE -> R.string.occupancy_moderate to R.color.occupancy_moderate
            OccupancyLevel.BUSY -> R.string.occupancy_busy to R.color.occupancy_busy
        }
        val color = ContextCompat.getColor(requireContext(), colorRes)
        val time = DateTimeFormatter.ofPattern("HH:mm", Campus.locale).withZone(Campus.timeZone)

        card.occupancyStatus.text = getString(label)
        card.occupancyStatus.setTextColor(color)
        card.occupancyPercent.text = getString(R.string.percent_format, occupancy.percentage)
        card.occupancyProgress.setIndicatorColor(color)
        card.occupancyProgress.visibility = View.VISIBLE
        card.occupancyProgress.setProgressCompat(occupancy.percentage.coerceIn(0, 100).toInt(), true)
        card.occupancyDetails.text = getString(R.string.occupancy_people_format, occupancy.people, Occupancy.CAPACITY) +
            "\n" + getString(R.string.occupancy_updated, time.format(occupancy.updatedAt))
        card.occupancyWarning.isVisible = occupancy.isStale(Instant.now())
        card.root.contentDescription =
            getString(R.string.occupancy_status_format, getString(label), occupancy.percentage)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
