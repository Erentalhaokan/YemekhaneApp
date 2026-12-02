package com.example.yemekhane.ui.weekly

import android.database.SQLException
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yemekhane.R
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.databinding.FragmentWeeklyMenuBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class WeeklyMenuFragment : Fragment() {

    private var _binding: FragmentWeeklyMenuBinding? = null
    private val binding get() = _binding!!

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

        binding.weeklyRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        val adapter = DayMenuAdapter()
        binding.weeklyRecyclerView.adapter = adapter
        val repository = MenuRepository(requireContext())
        val owner = viewLifecycleOwner
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    adapter.submitList(repository.getWeeklyMenu())
                } catch (_: SQLException) {
                    Snackbar.make(view, R.string.menu_unavailable, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
