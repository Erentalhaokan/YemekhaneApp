package com.example.yemekhane.data

import androidx.annotation.StringRes
import com.example.yemekhane.R

/** Türkiye ve AB gıda etiketlemesinde bildirilen 14 alerjen grubu. */
enum class Allergen(val id: String, @StringRes val label: Int) {
    GLUTEN("gluten", R.string.allergen_gluten),
    MILK("sut", R.string.allergen_milk),
    EGG("yumurta", R.string.allergen_egg),
    SOY("soya", R.string.allergen_soy),
    PEANUT("yer_fistigi", R.string.allergen_peanut),
    TREE_NUTS("kabuklu_yemis", R.string.allergen_tree_nuts),
    FISH("balik", R.string.allergen_fish),
    CRUSTACEANS("kabuklu_deniz", R.string.allergen_crustaceans),
    MOLLUSCS("yumusakca", R.string.allergen_molluscs),
    CELERY("kereviz", R.string.allergen_celery),
    MUSTARD("hardal", R.string.allergen_mustard),
    SESAME("susam", R.string.allergen_sesame),
    SULPHITES("sulfit", R.string.allergen_sulphites),
    LUPIN("aci_bakla", R.string.allergen_lupin)
}

/** Veritabanı biçimi: null = bilgi yok, "" = doğrulandı ve alerjen yok, aksi halde virgülle ayrılmış kimlikler. */
internal fun Set<Allergen>?.encodeAllergens(): String? =
    this?.sortedBy { it.ordinal }?.joinToString(",") { it.id }

internal fun String?.decodeAllergens(): Set<Allergen>? {
    if (this == null) return null
    val ids = split(',').filter { it.isNotEmpty() }.toSet()
    return Allergen.entries.filterTo(mutableSetOf()) { it.id in ids }
}
