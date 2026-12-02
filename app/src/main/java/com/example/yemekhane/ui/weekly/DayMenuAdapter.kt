package com.example.yemekhane.ui.weekly

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.DayMenu
import com.example.yemekhane.databinding.ItemDayMenuBinding

class DayMenuAdapter : ListAdapter<DayMenu, DayMenuAdapter.DayMenuViewHolder>(dayDiff) {

    inner class DayMenuViewHolder(val binding: ItemDayMenuBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayMenuViewHolder {
        val binding = ItemDayMenuBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DayMenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DayMenuViewHolder, position: Int) {
        val day = getItem(position)
        holder.binding.dayName.text = day.dayName
        holder.binding.mealList.text = day.meals.joinToString(separator = "\n") { meal ->
            String.format(
                Campus.locale,
                "• %s (%d kcal)\n  Öğrenci: %.2f ₺ / Personel: %.2f ₺",
                meal.name, meal.calorie, meal.studentPrice, meal.staffPrice
            )
        }
        holder.binding.totalCalorie.text = String.format(
            Campus.locale,
            "Toplam: %d kcal  •  Öğrenci: %.2f ₺  •  Personel: %.2f ₺",
            day.totalCalorie, day.totalStudentPrice, day.totalStaffPrice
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
