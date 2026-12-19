package com.example.yemekhane.ui.common

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.yemekhane.data.AppLanguage
import com.example.yemekhane.data.UserPreferences
import java.util.Locale

/**
 * Uygulama içi dil seçimi. Etkinlikler dili AppCompat'tan alır; widget ve bildirimler etkinlik dışında
 * çalıştığı için [localized] ile seçili dilde bir bağlam kullanır. Seçim ayrıca tercihlere yazılır,
 * çünkü Android 12 ve altında AppCompat'ın kaydı yalnızca bir etkinlik açıldığında okunur.
 */
internal object Languages {

    fun current(context: Context): AppLanguage {
        val requested = AppCompatDelegate.getApplicationLocales()
        // Android 13+ seçimi sistem tutar (sistem ayarlarından da değişebilir); öncesinde kopyaya bakılır.
        return if (!requested.isEmpty || Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            AppLanguage.fromTags(requested.toLanguageTags())
        } else {
            AppLanguage.fromTags(UserPreferences(context).language)
        }
    }

    // Dil bölmesi build.gradle'da kapalı (bundle.language.enableSplit = false); Play Core indirmesi gerekmez.
    @SuppressLint("AppBundleLocaleChanges")
    fun apply(context: Context, language: AppLanguage) {
        UserPreferences(context).language = language.tag
        AppCompatDelegate.setApplicationLocales(
            language.tag?.let(LocaleListCompat::forLanguageTags) ?: LocaleListCompat.getEmptyLocaleList()
        )
    }

    /** Seçili dilde bağlam; "telefonun dili" seçiliyse ya da bağlam zaten o dildeyse aynısı. */
    fun localized(context: Context): Context {
        val tag = current(context).tag ?: return context
        if (context.resources.configuration.locales[0].language == tag) return context
        return context.createConfigurationContext(
            Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
        )
    }
}
