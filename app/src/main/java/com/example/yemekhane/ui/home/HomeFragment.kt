package com.example.yemekhane.ui.home

import android.database.SQLException
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.yemekhane.R
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.DayMenu
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.Occupancy
import com.example.yemekhane.data.OccupancyLevel
import com.example.yemekhane.databinding.FragmentHomeBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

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

        val repository = MenuRepository(requireContext())
        val owner = viewLifecycleOwner
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                var lastMenuDate: LocalDate? = null
                while (true) {
                    val date = Campus.today()
                    if (date != lastMenuDate) {
                        try {
                            renderMenu(repository.getDayMenu(date))
                            lastMenuDate = date
                        } catch (_: SQLException) {
                            renderMenu(null, error = true)
                        }
                    }

                    try {
                        renderOccupancy(repository.getOccupancy())
                    } catch (_: SQLException) {
                        binding.occupancyCard.occupancyStatus.setText(R.string.occupancy_unavailable)
                        binding.occupancyCard.occupancyProgress.isVisible = false
                        binding.occupancyCard.occupancyDetails.text = ""
                        binding.occupancyCard.occupancyWarning.isVisible = false
                    }
                    delay(30_000)
                }
            }
        }
    }

    private fun renderMenu(todayMenu: DayMenu?, error: Boolean = false) {
        binding.mealsContainer.removeAllViews()
        binding.totalPrice.isVisible = todayMenu != null
        if (todayMenu == null) {
            binding.dayTitle.setText(if (error) R.string.menu_unavailable else R.string.no_menu_today)
            return
        }

        binding.dayTitle.text = todayMenu.dayName

        todayMenu.meals.forEach { meal ->
            val row = TextView(requireContext()).apply {
                text = String.format(
                    Campus.locale, getString(R.string.today_meal_format),
                    meal.name, meal.category, meal.calorie, meal.studentPrice, meal.staffPrice
                )
                textSize = 16f
                val padding = (8 * resources.displayMetrics.density).toInt()
                setPadding(0, padding, 0, padding)
            }
            binding.mealsContainer.addView(row)
        }

        binding.totalPrice.text = String.format(
            Campus.locale, getString(R.string.today_total_format),
            todayMenu.totalCalorie, todayMenu.totalStudentPrice, todayMenu.totalStaffPrice
        )
    }

    private fun renderOccupancy(occupancy: Occupancy) {
        val card = binding.occupancyCard
        val level = when (occupancy.level) {
            OccupancyLevel.QUIET -> R.string.occupancy_quiet
            OccupancyLevel.MODERATE -> R.string.occupancy_moderate
            OccupancyLevel.BUSY -> R.string.occupancy_busy
        }
        val time = DateTimeFormatter.ofPattern("HH:mm", Campus.locale).withZone(Campus.timeZone)
        card.occupancyStatus.text =
            getString(R.string.occupancy_status_format, getString(level), occupancy.percentage)
        card.occupancyProgress.progress = occupancy.percentage.coerceAtMost(100).toInt()
        card.occupancyProgress.isVisible = true
        card.occupancyDetails.text = getString(
            R.string.occupancy_details_format, occupancy.people, Occupancy.CAPACITY,
            time.format(occupancy.updatedAt)
        )
        card.occupancyWarning.isVisible = occupancy.isStale(Instant.now())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
