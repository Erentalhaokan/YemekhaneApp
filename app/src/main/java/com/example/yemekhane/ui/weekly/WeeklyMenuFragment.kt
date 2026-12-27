package com.example.yemekhane.ui.weekly

import android.database.SQLException
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yemekhane.R
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.DayMenu
import com.example.yemekhane.data.CafeteriaSync
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.bestRatedThisWeek
import com.example.yemekhane.data.favoriteDays
import com.example.yemekhane.databinding.FragmentWeeklyMenuBinding
import com.example.yemekhane.ui.common.hide
import com.example.yemekhane.ui.common.showLoading
import com.example.yemekhane.ui.common.showMessage
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import com.example.yemekhane.data.uiLocale

class WeeklyMenuFragment : Fragment() {

    private var _binding: FragmentWeeklyMenuBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: DayMenuAdapter
    private lateinit var prefs: UserPreferences
    private var week: List<DayMenu> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWeeklyMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = UserPreferences(requireContext())
        adapter = DayMenuAdapter(prefs) {
            showSummaries()
            adapter.notifyItemRangeChanged(0, adapter.itemCount)
        }
        binding.weeklyRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.weeklyRecyclerView.adapter = adapter

        val monday = Campus.menuWeekStart(Campus.today())
        adapter.weekStart = monday
        val range = DateTimeFormatter.ofPattern("d MMMM", requireContext().uiLocale)
        binding.weeklyRange.text = "${monday.format(range)} – ${monday.plusDays(4).format(range)}"

        val owner = viewLifecycleOwner
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) { CafeteriaSync.version.collect { load() } }
        }
    }

    private suspend fun load() {
        binding.weeklyState.showLoading()
        try {
            week = MenuRepository(requireContext()).getWeeklyMenu()
            binding.weeklyState.hide()
            adapter.submitList(week)
            binding.weeklyRecyclerView.scheduleLayoutAnimation()
            showSummaries()
        } catch (_: SQLException) {
            binding.weeklyRecyclerView.isVisible = false
            binding.weeklyState.showMessage(
                R.drawable.ic_cloud_off, R.string.state_error_title, R.string.menu_unavailable, R.string.state_retry
            ) { viewLifecycleOwner.lifecycleScope.launch { binding.weeklyRecyclerView.isVisible = true; load() } }
        }
    }

    private fun showSummaries() {
        showFavoritesBadge()
        showBestRated()
    }

    /** Bu hafta menüde olan ve 4+ puan verilen yemekler; yoksa satır gizlenir. */
    private fun showBestRated() {
        val best = bestRatedThisWeek(week, prefs.ratings)
        binding.weeklyBestRated.isVisible = best.isNotEmpty()
        binding.weeklyBestRated.text = getString(
            R.string.weekly_best_rated,
            best.joinToString { getString(R.string.weekly_best_rated_item, it.name, it.rating, it.days.joinToString()) }
        )
    }

    private fun showFavoritesBadge() {
        val count = favoriteDays(week, prefs.favorites).size
        binding.weeklyFavoritesBadge.isVisible = prefs.favorites.isNotEmpty()
        binding.weeklyFavoritesBadge.text =
            if (count > 0) getString(R.string.weekly_favorites_badge, count) else getString(R.string.weekly_favorites_none)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
