package com.example.yemekhane.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class LanguageTest {
    @Test
    fun formattingFollowsTheAppLanguageAndFallsBackToTurkish() {
        assertEquals(Locale.ENGLISH, Campus.uiLocaleFor(Locale.US))
        assertEquals(Locale.ENGLISH, Campus.uiLocaleFor(Locale.UK))
        assertEquals(Campus.locale, Campus.uiLocaleFor(Locale.forLanguageTag("tr")))
        // Uygulamada yalnız Türkçe ve İngilizce metin var; başka dillerde arayüz Türkçe görünür.
        assertEquals(Campus.locale, Campus.uiLocaleFor(Locale.GERMANY))
    }

    @Test
    fun languageChoiceIsReadFromLocaleTags() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTags(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTags(""))
        assertEquals(AppLanguage.TURKISH, AppLanguage.fromTags("tr"))
        assertEquals(AppLanguage.TURKISH, AppLanguage.fromTags("tr-TR"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTags("en-US,tr"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTags("de"))
        assertEquals("en", AppLanguage.ENGLISH.tag)
    }
}
