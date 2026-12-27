package com.example.yemekhane.ui.account

import com.example.yemekhane.data.Role

/**
 * Hesabım'da kimin neyi gördüğü. Menü, yoğunluk, favoriler ve puanlama herkese açıktır; bakiye ve işlemler
 * kişisel olduğu için yalnızca öğrenci girişinden sonra, yönetim ekranları yalnızca yetkiliye görünür.
 * Bu yalnızca ekran düzenidir: yetkiyi her işlemde sunucu denetler (firebase/firestore.rules).
 */
internal data class AccountSections(
    val loginPrompt: Boolean,
    val wallet: Boolean,
    val management: Boolean,
    val signOut: Boolean
)

internal fun accountSections(role: Role?) = AccountSections(
    loginPrompt = role == null,
    wallet = role == Role.STUDENT,
    management = role == Role.STAFF,
    signOut = role != null
)
