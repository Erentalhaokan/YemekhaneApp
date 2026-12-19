package com.example.yemekhane

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** Emülatörün dili ne olursa olsun testin belirli bir arayüz diliyle çalışması için. */
fun Context.inLanguage(tag: String): Context = createConfigurationContext(
    Configuration(resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
)
