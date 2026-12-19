package com.example.yemekhane.data

/** Uygulamanın arayüz dili: telefonun dili, Türkçe ya da İngilizce. */
internal enum class AppLanguage(val tag: String?) {
    SYSTEM(null), TURKISH("tr"), ENGLISH("en");

    companion object {
        /** "en-US,tr" gibi bir dil listesinin ilkini okur; desteklenmeyen dil "telefonun dili" sayılır. */
        fun fromTags(tags: String?): AppLanguage {
            val first = tags?.split(',')?.firstOrNull()?.trim()?.substringBefore('-').orEmpty()
            return entries.firstOrNull { it.tag != null && it.tag == first } ?: SYSTEM
        }
    }
}
