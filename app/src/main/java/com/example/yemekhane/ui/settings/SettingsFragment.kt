package com.example.yemekhane.ui.settings

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.yemekhane.R
import com.example.yemekhane.data.Allergen
import com.example.yemekhane.data.AppLanguage
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.databinding.FragmentSettingsBinding
import com.example.yemekhane.notify.MenuReminder
import com.example.yemekhane.notify.Notifier
import com.example.yemekhane.ui.common.Languages
import com.example.yemekhane.ui.widget.TodayWidgetProvider
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipDrawable
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private var binding: FragmentSettingsBinding? = null
    private lateinit var prefs: UserPreferences

    /** İzin isteğini bekleyen anahtar; izin gelince açılır, reddedilirse kapalı kalır. */
    private var pendingSwitch: MaterialSwitch? = null
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val toggle = pendingSwitch ?: return@registerForActivityResult
            pendingSwitch = null
            if (granted) {
                toggle.isChecked = true
            } else {
                toggle.isChecked = false
                showPermissionDenied()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val form = FragmentSettingsBinding.bind(view).also { binding = it }
        prefs = UserPreferences(requireContext())
        Notifier.ensureChannels(requireContext())

        form.settingsBack.setOnClickListener { findNavController().popBackStack() }

        bindLanguage(form)

        bindSwitch(form.switchMenu, prefs.menuNotification) {
            prefs.menuNotification = it
            MenuReminder.schedule(requireContext())
        }
        bindSwitch(form.switchQuiet, prefs.quietNotification) {
            prefs.quietNotification = it
            MenuReminder.schedule(requireContext())
        }
        bindSwitch(form.switchFavorite, prefs.favoriteNotification) { prefs.favoriteNotification = it }

        showMenuTime(form)
        form.menuTimeButton.setOnClickListener { pickTime(form) }

        form.thresholdSlider.value = prefs.quietThreshold.toFloat().coerceIn(10f, 70f)
        showThreshold(form, prefs.quietThreshold)
        form.thresholdSlider.addOnChangeListener { _, value, fromUser ->
            if (!fromUser) return@addOnChangeListener
            prefs.quietThreshold = value.toInt()
            showThreshold(form, value.toInt())
            MenuReminder.schedule(requireContext())
        }

        buildAllergenChips(form)
        val version = requireContext().packageManager.getPackageInfo(requireContext().packageName, 0).versionName
        form.aboutText.text = getString(R.string.settings_about_text, version)
    }

    /** Seçim kaydedilir; etkinlik yeni dille yeniden oluşturulur, widget da hemen güncellenir. */
    private fun bindLanguage(form: FragmentSettingsBinding) {
        val buttons = mapOf(
            AppLanguage.SYSTEM to R.id.language_system,
            AppLanguage.TURKISH to R.id.language_tr,
            AppLanguage.ENGLISH to R.id.language_en
        )
        form.languageGroup.check(buttons.getValue(Languages.current(requireContext())))
        form.languageGroup.addOnButtonCheckedListener { _, id, checked ->
            if (!checked) return@addOnButtonCheckedListener
            val language = buttons.entries.first { it.value == id }.key
            if (language == Languages.current(requireContext())) return@addOnButtonCheckedListener
            val app = requireContext().applicationContext
            Languages.apply(app, language)
            TodayWidgetProvider.requestUpdate(app)
        }
    }

    /** Anahtar açılırken gerekirse Android 13+ bildirim izni istenir; izin yoksa anahtar açılmaz. */
    private fun bindSwitch(toggle: MaterialSwitch, initial: Boolean, onChanged: (Boolean) -> Unit) {
        toggle.isChecked = initial && Notifier.canPost(requireContext())
        if (initial && !toggle.isChecked) onChanged(false) // izin sonradan geri alınmışsa ayarı da kapat
        toggle.setOnCheckedChangeListener { _, checked ->
            if (checked && !Notifier.canPost(requireContext())) {
                toggle.isChecked = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pendingSwitch = toggle
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    showPermissionDenied()
                }
                return@setOnCheckedChangeListener
            }
            onChanged(checked)
        }
    }

    private fun showPermissionDenied() {
        val root = binding?.root ?: return
        Snackbar.make(root, R.string.notify_permission_denied, Snackbar.LENGTH_LONG)
            .setAction(R.string.notify_open_settings) { openNotificationSettings() }
            .show()
    }

    @SuppressLint("InlinedApi") // EXTRA_APP_PACKAGE yalnızca API 26+ eyleminde kullanılır
    private fun openNotificationSettings() {
        val packageName = requireContext().packageName
        val action = notificationSettingsAction(Build.VERSION.SDK_INT)
        val intent = if (action == Settings.ACTION_APP_NOTIFICATION_SETTINGS) {
            Intent(action).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        } else {
            Intent(action, Uri.fromParts("package", packageName, null))
        }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // Ayarlar ekranı olmayan cihazda uygulama çökmesin; uyarı zaten gösterildi.
        }
    }

    private fun showMenuTime(form: FragmentSettingsBinding) {
        val minutes = prefs.menuMinutes
        form.menuTimeButton.text = getString(R.string.notify_time_label, "%02d:%02d".format(minutes / 60, minutes % 60))
    }

    private fun pickTime(form: FragmentSettingsBinding) {
        val minutes = prefs.menuMinutes
        MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(minutes / 60)
            .setMinute(minutes % 60)
            .setTitleText(R.string.notify_time_pick)
            .build()
            .also { picker ->
                picker.addOnPositiveButtonClickListener {
                    prefs.menuMinutes = picker.hour * 60 + picker.minute
                    showMenuTime(form)
                    MenuReminder.schedule(requireContext())
                }
            }.show(childFragmentManager, "menu_time")
    }

    private fun showThreshold(form: FragmentSettingsBinding, value: Int) {
        form.thresholdLabel.text = getString(R.string.notify_threshold, value)
    }

    private fun buildAllergenChips(form: FragmentSettingsBinding) {
        val context = requireContext()
        val selected = prefs.allergens
        Allergen.entries.forEach { allergen ->
            form.allergenChips.addView(Chip(context).apply {
                setChipDrawable(ChipDrawable.createFromAttributes(context, null, 0, com.google.android.material.R.style.Widget_Material3_Chip_Filter))
                text = getString(allergen.label)
                isCheckable = true
                isChecked = allergen in selected
                setOnCheckedChangeListener { _, checked ->
                    prefs.allergens = if (checked) prefs.allergens + allergen else prefs.allergens - allergen
                }
            })
        }
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }
}

/** Uygulamanın bildirim ayarları ekranı API 26'da geldi; minSdk 24'te uygulama bilgileri ekranı açılır. */
@SuppressLint("InlinedApi")
internal fun notificationSettingsAction(sdkInt: Int): String =
    if (sdkInt >= Build.VERSION_CODES.O) Settings.ACTION_APP_NOTIFICATION_SETTINGS
    else Settings.ACTION_APPLICATION_DETAILS_SETTINGS
