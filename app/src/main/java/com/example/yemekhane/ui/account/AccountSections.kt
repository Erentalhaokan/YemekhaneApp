package com.example.yemekhane.ui.account

import com.example.yemekhane.data.DemoRole

/**
 * Hesabım'da kimin neyi gördüğü. Menü, yoğunluk, favoriler ve puanlama herkese açıktır; bakiye ve işlemler
 * kişisel olduğu için yalnızca öğrenci girişinden sonra, Menü Yönetimi yalnızca yetkiliye görünür.
 */
internal data class AccountSections(
    val loginPrompt: Boolean,
    val wallet: Boolean,
    val studentNumber: String?,
    val menuManagement: Boolean,
    val signOut: Boolean
)

internal fun accountSections(role: DemoRole?) = AccountSections(
    loginPrompt = role == null,
    wallet = role == DemoRole.STUDENT,
    studentNumber = DemoRole.STUDENT.number.takeIf { role == DemoRole.STUDENT },
    menuManagement = role == DemoRole.STAFF,
    signOut = role != null
)
