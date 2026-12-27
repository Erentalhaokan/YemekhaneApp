package com.example.yemekhane.ui.account

import com.example.yemekhane.data.Role
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountSectionsTest {

    @Test
    fun signedOutSeesOnlyTheLoginPromptNotTheBalance() {
        assertEquals(
            AccountSections(loginPrompt = true, wallet = false, management = false, signOut = false),
            accountSections(null)
        )
    }

    @Test
    fun studentSeesBalanceAndTransactionsButNoManagement() {
        assertEquals(
            AccountSections(loginPrompt = false, wallet = true, management = false, signOut = true),
            accountSections(Role.STUDENT)
        )
    }

    @Test
    fun staffSeesManagementButNoStudentBalance() {
        assertEquals(
            AccountSections(loginPrompt = false, wallet = false, management = true, signOut = true),
            accountSections(Role.STAFF)
        )
    }
}
