package com.example.yemekhane.ui.account

import android.app.DatePickerDialog
import android.database.SQLException
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.yemekhane.R
import androidx.core.view.isVisible
import com.example.yemekhane.data.AccountRepository
import com.example.yemekhane.data.Allergen
import com.example.yemekhane.data.CafeteriaSync
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.Meal
import com.example.yemekhane.data.MealPrices
import com.example.yemekhane.data.MAX_MEALS_PER_DAY
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.Role
import com.example.yemekhane.data.ServerException
import com.example.yemekhane.data.ServiceHours
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.parsePrice
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipDrawable
import com.example.yemekhane.databinding.FragmentMenuManagementBinding
import com.example.yemekhane.databinding.ItemSlotEstimateBinding
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.yemekhane.data.uiLocale

/**
 * Yetkilinin menü, ücret ve yoğunluk tahmini düzenlediği ekran. Kayıtlar önce sunucuda kabul edilir, sonra yerele yazılır;
 * yetkisi olmayan bir hesap bu ekranı açsa bile sunucu kuralları yazmasına izin vermez.
 */
class MenuManagementFragment : Fragment(R.layout.fragment_menu_management) {
    private var binding: FragmentMenuManagementBinding? = null
    private lateinit var repository: MenuRepository
    private lateinit var sync: CafeteriaSync
    // Hafta sonu menü olmadığından ekran sıradaki iş günüyle açılır; aksi halde bütün alanlar kilitli gelirdi.
    private var selectedDate = Campus.nextServiceDay(Campus.today())
    private var meals = emptyList<Meal>()
    private var selectedMealIndex = 0
    private var datePicker: DatePickerDialog? = null
    private var slotRows = emptyList<ItemSlotEstimateBinding>()

    private val dateFormat get() = DateTimeFormatter.ofPattern("d MMMM uuuu", requireContext().uiLocale)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        leaveIfNotStaff()
        val form = FragmentMenuManagementBinding.bind(view).also { binding = it }
        repository = MenuRepository(requireContext())
        sync = CafeteriaSync(requireContext())
        selectedDate = savedInstanceState?.getString("date")?.let(LocalDate::parse) ?: Campus.nextServiceDay(Campus.today())
        form.backButton.setOnClickListener { findNavController().popBackStack() }
        form.selectDate.setOnClickListener { pickDate(form) }
        form.mealSelection.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (position == selectedMealIndex) return
                selectedMealIndex = position
                showMeal(form, meals.getOrNull(position))
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
        buildAllergenChips(form)
        form.allergenVerified.setOnCheckedChangeListener { _, checked -> setChipsEnabled(form, checked) }
        form.saveButton.setOnClickListener { save(form) }
        form.savePrices.setOnClickListener { savePrices(form) }
        if (savedInstanceState == null) showPrices(form, UserPreferences(requireContext()).mealPrices)
        buildSlotFields(form)
        form.saveSlots.setOnClickListener { saveSlots(form) }
        form.resetSlots.setOnClickListener {
            storeSlots(form, ServiceHours.DEFAULT_PERCENTS, R.string.slot_estimates_reset_done)
        }

        loadMenu(form, savedInstanceState?.getInt("mealIndex") ?: 0, savedInstanceState?.getStringArrayList("draft"))
        showSlots(savedInstanceState?.getIntegerArrayList("slots") ?: UserPreferences(requireContext()).slotPercents)
    }

    private fun leaveIfNotStaff() {
        viewLifecycleOwner.lifecycleScope.launch {
            val role = try {
                AccountRepository(requireContext()).cached()?.role
            } catch (_: SQLException) {
                null
            }
            if (role != Role.STAFF) findNavController().popBackStack()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("date", selectedDate.toString())
        outState.putInt("mealIndex", selectedMealIndex)
        binding?.let { form ->
            outState.putStringArrayList("draft", ArrayList(fields(form).map { it.text.toString() } + allergenDraft(form)))
            slotRows.map { it.slotInput.text.toString().toIntOrNull() }
                .takeIf { values -> values.all { it != null } }
                ?.let { outState.putIntegerArrayList("slots", ArrayList(it.filterNotNull())) }
        }
    }

    override fun onDestroyView() {
        datePicker?.dismiss()
        datePicker = null
        binding = null
        slotRows = emptyList()
        super.onDestroyView()
    }

    private fun pickDate(form: FragmentMenuManagementBinding) {
        datePicker = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                selectedDate = LocalDate.of(year, month + 1, day)
                loadMenu(form)
            },
            selectedDate.year, selectedDate.monthValue - 1, selectedDate.dayOfMonth
        ).also { dialog ->
            dialog.setOnDismissListener { datePicker = null }
            dialog.show()
        }
    }

    private fun loadMenu(form: FragmentMenuManagementBinding, index: Int = 0, draft: List<String>? = null) {
        form.selectDate.text = getString(R.string.selected_date, selectedDate.format(dateFormat))
        setEditorEnabled(form, false)
        form.selectDate.isEnabled = false
        form.menuMessage.setText(R.string.menu_loading)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val dayMenu = repository.getDayMenu(selectedDate)
                bindMeals(form, dayMenu?.meals.orEmpty(), index)
                if (dayMenu == null) {
                    form.menuMessage.setText(R.string.weekday_required)
                } else {
                    draft?.let { values ->
                        fields(form).zip(values).forEach { (input, value) -> input.setText(value) }
                        values.getOrNull(3)?.let { showAllergens(form, it.takeIf { raw -> raw != "-" }?.split(",")?.filter { id -> id.isNotEmpty() }?.mapNotNull { id -> Allergen.entries.firstOrNull { a -> a.id == id } }?.toSet()) }
                    }
                    form.menuMessage.text = ""
                    setEditorEnabled(form, true)
                }
            } catch (_: SQLException) {
                form.menuMessage.setText(R.string.menu_unavailable)
            } finally {
                form.selectDate.isEnabled = true
            }
        }
    }

    private fun bindMeals(form: FragmentMenuManagementBinding, updatedMeals: List<Meal>, index: Int) {
        meals = updatedMeals
        selectedMealIndex = index.coerceIn(0, meals.size)
        val adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_item,
            meals.map { it.name } + getString(R.string.new_meal)
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        form.mealSelection.adapter = adapter
        form.mealSelection.setSelection(selectedMealIndex)
        showMeal(form, meals.getOrNull(selectedMealIndex))
    }

    private fun showMeal(form: FragmentMenuManagementBinding, meal: Meal?) {
        form.mealName.setText(meal?.name.orEmpty())
        form.mealCategory.setText(meal?.category.orEmpty())
        form.mealCalorie.setText(meal?.calorie?.toString().orEmpty())
        showAllergens(form, meal?.allergens)
    }

    private fun buildAllergenChips(form: FragmentMenuManagementBinding) {
        val context = requireContext()
        Allergen.entries.forEach { allergen ->
            form.allergenEditChips.addView(Chip(context).apply {
                setChipDrawable(ChipDrawable.createFromAttributes(context, null, 0, com.google.android.material.R.style.Widget_Material3_Chip_Filter))
                text = getString(allergen.label)
                tag = allergen
                isCheckable = true
            })
        }
    }

    private fun chips(form: FragmentMenuManagementBinding) =
        (0 until form.allergenEditChips.childCount).map { form.allergenEditChips.getChildAt(it) as Chip }

    private fun setChipsEnabled(form: FragmentMenuManagementBinding, enabled: Boolean) =
        chips(form).forEach { it.isEnabled = enabled }

    /** null = bilgi yok (anahtar kapalı); aksi halde personelin doğruladığı küme. */
    private fun showAllergens(form: FragmentMenuManagementBinding, allergens: Set<Allergen>?) {
        form.allergenVerified.isChecked = allergens != null
        chips(form).forEach { it.isChecked = allergens?.contains(it.tag as Allergen) == true }
        setChipsEnabled(form, allergens != null)
    }

    private fun selectedAllergens(form: FragmentMenuManagementBinding): Set<Allergen>? =
        if (!form.allergenVerified.isChecked) null else chips(form).filter { it.isChecked }.map { it.tag as Allergen }.toSet()

    private fun allergenDraft(form: FragmentMenuManagementBinding): String =
        selectedAllergens(form)?.joinToString(",") { it.id } ?: "-"

    private fun priceText(price: Double): String = BigDecimal.valueOf(price).stripTrailingZeros().toPlainString()

    private fun fields(form: FragmentMenuManagementBinding) =
        listOf(form.mealName, form.mealCategory, form.mealCalorie)

    private fun setEditorEnabled(form: FragmentMenuManagementBinding, enabled: Boolean) {
        fields(form).forEach { it.isEnabled = enabled }
        form.mealSelection.isEnabled = enabled
        form.saveButton.isEnabled = enabled
        form.allergenVerified.isEnabled = enabled
        setChipsEnabled(form, enabled && form.allergenVerified.isChecked)
    }

    private fun save(form: FragmentMenuManagementBinding) {
        val name = form.mealName.text.toString().trim()
        val category = form.mealCategory.text.toString().trim()
        val calorie = form.mealCalorie.text.toString().trim().toIntOrNull()
        if (name.isEmpty() || category.isEmpty() || calorie == null || calorie !in 0..9999) {
            form.menuMessage.setText(R.string.meal_invalid)
            return
        }

        if (selectedMealIndex >= MAX_MEALS_PER_DAY) {
            form.menuMessage.text = getString(R.string.menu_full, MAX_MEALS_PER_DAY)
            return
        }

        val index = selectedMealIndex
        val date = selectedDate
        val meal = Meal(name, category, calorie, selectedAllergens(form))
        setEditorEnabled(form, false)
        form.selectDate.isEnabled = false
        form.menuMessage.setText(R.string.saving)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (sync.saveMeal(date, meals, index, meal)) {
                    bindMeals(form, repository.getDayMenu(date)?.meals.orEmpty(), index)
                    showResult(form.menuMessage, R.string.menu_saved)
                } else {
                    showResult(form.menuMessage, R.string.menu_save_failed)
                }
            } catch (error: ServerException) {
                showResult(form.menuMessage, error.userMessage)
                if (error.reason == ServerException.Reason.CHANGED) showPublishedMenu(form, date, index)
            } catch (_: SQLException) {
                showResult(form.menuMessage, R.string.menu_save_failed)
            } finally {
                setEditorEnabled(form, true)
                form.selectDate.isEnabled = true
            }
        }
    }

    /** Menüyü bu arada başka bir yetkili değiştirdiyse onun kaydının üstüne yazılmaz; güncel hâli yüklenir. */
    private suspend fun showPublishedMenu(form: FragmentMenuManagementBinding, date: LocalDate, index: Int) {
        try {
            sync.pull()
            bindMeals(form, repository.getDayMenu(date)?.meals.orEmpty(), index)
        } catch (error: ServerException) {
            form.menuMessage.setText(error.userMessage)
        }
    }

    private fun showPrices(form: FragmentMenuManagementBinding, prices: MealPrices) {
        form.studentPrice.setText(priceText(prices.student))
        form.staffPrice.setText(priceText(prices.staff))
    }

    /** Menü tek fiyattır; sunucu kabul edince widget yeni fiyatla yenilenir. */
    private fun savePrices(form: FragmentMenuManagementBinding) {
        val student = parsePrice(form.studentPrice.text.toString())
        val staff = parsePrice(form.staffPrice.text.toString())
        if (student == null || staff == null) {
            form.priceMessage.setText(R.string.menu_price_invalid)
            return
        }
        publish(form.priceMessage, listOf(form.savePrices), R.string.menu_price_saved) { sync.savePrices(MealPrices(student, staff)) }
    }

    /** Mesajlar kaydet düğmesinin altındadır; ekranın dışında kalmasın diye sayfa mesaja kaydırılır. */
    private fun showResult(message: TextView, @StringRes text: Int) {
        message.setText(text)
        message.post { message.requestRectangleOnScreen(Rect(0, 0, message.width, message.height)) }
    }

    /** Sunucuya kaydeder ve sonucu [message]'a yazar; cevap gelene kadar düğmeler kapalıdır. */
    private fun publish(message: TextView, buttons: List<View>, @StringRes done: Int, save: suspend () -> Unit) {
        buttons.forEach { it.isEnabled = false }
        message.setText(R.string.saving)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = try {
                save()
                done
            } catch (error: ServerException) {
                error.userMessage
            }
            showResult(message, result)
            buttons.forEach { it.isEnabled = true }
        }
    }

    /** Her dilim için etiketli bir yüzde alanı; etiket ekran okuyucuya alanın adını söyler. */
    private fun buildSlotFields(form: FragmentMenuManagementBinding) {
        form.slotFields.removeAllViews()
        slotRows = ServiceHours.slots.map { slot ->
            ItemSlotEstimateBinding.inflate(layoutInflater, form.slotFields, true).apply {
                slotLabel.text = slot.label
                slotInput.id = View.generateViewId()
                slotLabel.labelFor = slotInput.id
                slotInput.contentDescription = getString(R.string.slot_percent_field_desc, slot.label)
            }
        }
    }

    private fun showSlots(percents: List<Int>) {
        slotRows.zip(percents).forEach { (row, percent) ->
            row.slotInput.setText(String.format(requireContext().uiLocale, "%d", percent))
            row.slotLayout.error = null
        }
    }

    private fun saveSlots(form: FragmentMenuManagementBinding) {
        val values = slotRows.map { row -> row.slotInput.text.toString().trim().toIntOrNull()?.takeIf { it in 0..100 } }
        slotRows.zip(values).forEach { (row, value) ->
            row.slotLayout.error = if (value == null) getString(R.string.slot_estimates_invalid_field) else null
        }
        if (values.any { it == null }) {
            form.slotMessage.setText(R.string.slot_estimates_invalid)
            return
        }
        storeSlots(form, values.filterNotNull(), R.string.slot_estimates_saved)
    }

    /** Sunucu kabul edince widget ve "sakinleşince" alarmı yeni değerlerle kurulur. */
    private fun storeSlots(form: FragmentMenuManagementBinding, percents: List<Int>, @StringRes done: Int) {
        publish(form.slotMessage, listOf(form.saveSlots, form.resetSlots), done) {
            sync.saveSlotPercents(percents)
            showSlots(percents)
        }
    }
}
