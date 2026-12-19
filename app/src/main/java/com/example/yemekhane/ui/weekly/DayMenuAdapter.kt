package com.example.yemekhane.ui.weekly

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yemekhane.R
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.DayMenu
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.databinding.ItemDayMenuBinding
import com.example.yemekhane.ui.common.MealRows
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.yemekhane.data.uiLocale

internal class DayMenuAdapter(
    private val prefs: UserPreferences,
    private val onMealChanged: () -> Unit
) : ListAdapter<DayMenu, DayMenuAdapter.DayMenuViewHolder>(dayDiff) {

    /** Haftanın pazartesisi; kartların tarihi ve "bugün" vurgusu buradan hesaplanır. */
    var weekStart: LocalDate = Campus.today()

    inner class DayMenuViewHolder(val binding: ItemDayMenuBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayMenuViewHolder =
        DayMenuViewHolder(ItemDayMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: DayMenuViewHolder, position: Int) {
        val day = getItem(position)
        val binding = holder.binding
        val context = binding.root.context
        val date = weekStart.plusDays(position.toLong())
        val isToday = date == Campus.today()

        binding.dayName.text = day.dayName
        binding.dayDate.text = date.format(DateTimeFormatter.ofPattern("d MMMM", context.uiLocale))
        binding.dayTodayChip.isVisible = isToday
        binding.dayCard.strokeColor = ContextCompat.getColor(context, if (isToday) R.color.primary else R.color.outline)
        binding.dayCard.strokeWidth = (if (isToday) 2 else 1) * context.resources.displayMetrics.density.toInt()

        MealRows.fill(binding.dayMeals, day.meals, prefs, onMealChanged)
        binding.totalCalorie.text = String.format(
            context.uiLocale, context.getString(R.string.today_total_format).replace("\n", " · "),
            day.totalCalorie, prefs.mealPrices.student, prefs.mealPrices.staff
        )
    }

    private companion object {
        val dayDiff = object : DiffUtil.ItemCallback<DayMenu>() {
            override fun areItemsTheSame(oldItem: DayMenu, newItem: DayMenu): Boolean =
                oldItem.dayName == newItem.dayName

            override fun areContentsTheSame(oldItem: DayMenu, newItem: DayMenu): Boolean = oldItem == newItem
        }
    }
}
