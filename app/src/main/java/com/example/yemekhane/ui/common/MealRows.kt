package com.example.yemekhane.ui.common

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.example.yemekhane.R
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.Meal
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.matchedAllergens
import com.example.yemekhane.databinding.ItemMealBinding
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipDrawable

/** Bugün ve haftalık ekranların ortak yemek satırı: fiyat, kalori, favori kalbi ve alerjen bilgisi. */
internal object MealRows {

    fun fill(container: LinearLayout, meals: List<Meal>, prefs: UserPreferences, onFavoriteChanged: () -> Unit) {
        container.removeAllViews()
        val inflater = LayoutInflater.from(container.context)
        meals.forEach { meal ->
            val row = ItemMealBinding.inflate(inflater, container, false)
            bind(row, meal, prefs, onFavoriteChanged)
            container.addView(row.root)
        }
    }

    private fun bind(row: ItemMealBinding, meal: Meal, prefs: UserPreferences, onFavoriteChanged: () -> Unit) {
        val context = row.root.context
        row.mealCategory.text = meal.category
        row.mealName.text = meal.name
        row.mealPrices.text = String.format(
            Campus.locale, context.getString(R.string.meal_price_format), meal.studentPrice, meal.staffPrice
        )
        row.mealCalorie.text = context.getString(R.string.calorie_format, meal.calorie)

        showFavorite(row, meal.name, prefs.isFavorite(meal.name))
        row.mealFavorite.setOnClickListener {
            showFavorite(row, meal.name, prefs.toggleFavorite(meal.name))
            row.mealFavorite.animate().scaleX(1.25f).scaleY(1.25f).setDuration(90).withEndAction {
                row.mealFavorite.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            }.start()
            onFavoriteChanged()
        }
        showAllergens(row, meal, prefs.allergens)
    }

    private fun showFavorite(row: ItemMealBinding, name: String, favorite: Boolean) {
        val context = row.root.context
        row.mealFavorite.setImageResource(if (favorite) R.drawable.ic_heart else R.drawable.ic_heart_outline)
        ImageViewCompat.setImageTintList(
            row.mealFavorite,
            ColorStateList.valueOf(ContextCompat.getColor(context, if (favorite) R.color.primary else R.color.text_secondary))
        )
        row.mealFavorite.contentDescription =
            context.getString(if (favorite) R.string.favorite_remove else R.string.favorite_add, name)
    }

    /**
     * Alerjen bilgisi yalnızca personelin girdiği doğrulanmış veridir. Bilgi yoksa tahmin yürütülmez:
     * "Alerjen bilgisi mevcut değil" gösterilir ve kullanıcı seçtiği alerjenlerin kontrol edilemediğini görür.
     */
    private fun showAllergens(row: ItemMealBinding, meal: Meal, selected: Set<com.example.yemekhane.data.Allergen>) {
        val context = row.root.context
        row.mealAllergens.removeAllViews()
        val known = meal.allergens
        if (known.isNullOrEmpty()) {
            row.mealAllergens.visibility = android.view.View.GONE
            row.mealAllergenNote.visibility = android.view.View.VISIBLE
            row.mealAllergenNote.setText(
                when {
                    known == null && selected.isNotEmpty() -> R.string.allergen_unknown_selected
                    known == null -> R.string.allergen_unknown
                    else -> R.string.allergen_none
                }
            )
            return
        }
        val matched = meal.matchedAllergens(selected)
        row.mealAllergenNote.visibility = android.view.View.GONE
        row.mealAllergens.visibility = android.view.View.VISIBLE
        known.forEach { allergen ->
            val label = context.getString(allergen.label)
            val warn = allergen in matched
            row.mealAllergens.addView(chip(context, if (warn) context.getString(R.string.allergen_contains, label) else label, warn))
        }
    }

    private fun chip(context: Context, label: String, warn: Boolean): Chip = Chip(context).apply {
        setChipDrawable(ChipDrawable.createFromAttributes(context, null, 0, R.style.Widget_Yemekhane_Chip_Allergen))
        text = label
        isClickable = false
        isCheckable = false
        chipBackgroundColor = ColorStateList.valueOf(
            ContextCompat.getColor(context, if (warn) R.color.warning_container else R.color.surface_variant)
        )
        setTextColor(ContextCompat.getColor(context, if (warn) R.color.on_warning_container else R.color.text_primary))
        if (warn) {
            chipIcon = ContextCompat.getDrawable(context, R.drawable.ic_warning)
            chipIconTint = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.on_warning_container))
            isChipIconVisible = true
        }
    }
}
