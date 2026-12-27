package com.example.yemekhane

import android.content.SharedPreferences
import android.content.res.Configuration
import android.database.SQLException
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.yemekhane.data.CafeteriaSync
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.favoriteDays
import com.example.yemekhane.databinding.ActivityMainBinding
import com.example.yemekhane.notify.MenuReminder
import com.example.yemekhane.notify.Notifier
import com.example.yemekhane.ui.widget.TodayWidgetProvider
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var lastInsets: WindowInsetsCompat? = null

    // SharedPreferences dinleyiciyi zayıf tuttuğu için alan olarak saklanır.
    private val favoritesListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == UserPreferences.KEY_FAVORITES) refreshFavoritesBadge()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (savedInstanceState == null) {
            // Güncelleme ya da zorla durdurma widget görüntüsünü silebilir; uygulama açılınca tazelenir.
            TodayWidgetProvider.requestUpdate(this)
            Notifier.ensureChannels(this)
            MenuReminder.schedule(this)
        }

        val night = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, binding.root).apply {
            isAppearanceLightStatusBars = !night
            isAppearanceLightNavigationBars = !night
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            lastInsets = insets
            applyInsets()
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(binding.root)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { CafeteriaSync.version.collect { refreshFavoritesBadge() } }
        }

        val host = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = host.navController
        binding.bottomNavigation.setupWithNavController(navController)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNavigation.isVisible = destination.id !in hiddenNavDestinations
            applyInsets()
        }
    }

    override fun onStart() {
        super.onStart()
        UserPreferences(this).prefs.registerOnSharedPreferenceChangeListener(favoritesListener)
        refreshFavoritesBadge()
        lifecycleScope.launch { CafeteriaSync.onForeground(this@MainActivity) }
    }

    override fun onStop() {
        UserPreferences(this).prefs.unregisterOnSharedPreferenceChangeListener(favoritesListener)
        super.onStop()
    }

    /**
     * Alt çubuk görünürken sistem gezinme alanı çubuğun içine alınır (zemin farkı oluşmaz);
     * gizliyken içerik alanı alta kadar uzar. Klavye açıkken içerik klavyenin üstünde kalır.
     */
    private fun applyInsets() {
        val insets = lastInsets ?: return
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
        val keyboardOpen = ime.bottom > bars.bottom
        val navVisible = binding.bottomNavigation.isVisible
        binding.root.updatePadding(
            bars.left, bars.top, bars.right,
            if (keyboardOpen) ime.bottom else if (navVisible) 0 else bars.bottom
        )
        binding.bottomNavigation.updatePadding(bottom = if (keyboardOpen) 0 else bars.bottom)
    }

    /** Favoriler sekmesinde, bu haftanın menüsünde bulunan favori yemek sayısını rozet olarak gösterir. */
    private fun refreshFavoritesBadge() {
        lifecycleScope.launch {
            try {
                val count = favoriteDays(MenuRepository(this@MainActivity).getWeeklyMenu(), UserPreferences(this@MainActivity).favorites).size
                if (count > 0) {
                    binding.bottomNavigation.getOrCreateBadge(R.id.favoritesFragment).apply {
                        number = count
                        backgroundColor = ContextCompat.getColor(this@MainActivity, R.color.primary)
                        badgeTextColor = ContextCompat.getColor(this@MainActivity, R.color.on_primary)
                    }
                } else {
                    binding.bottomNavigation.removeBadge(R.id.favoritesFragment)
                }
            } catch (_: SQLException) {
                // Rozet isteğe bağlı; menü okunamazsa gösterilmez.
            }
        }
    }

    private companion object {
        val hiddenNavDestinations = setOf(
            R.id.studentLoginFragment, R.id.menuManagementFragment, R.id.topUpRequestsFragment, R.id.settingsFragment
        )
    }
}
