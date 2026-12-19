package com.example.yemekhane.ui.account

import com.example.yemekhane.data.DemoRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountSectionsTest {

    @Test
    fun signedOutSeesOnlyTheLoginPromptNotTheBalance() {
        val sections = accountSections(null)

        assertTrue(sections.loginPrompt)
        assertFalse(sections.wallet)
        assertFalse(sections.menuManagement)
        assertFalse(sections.signOut)
        assertNull(sections.studentNumber)
    }

    @Test
    fun studentSeesTheirNumberBalanceAndTransactions() {
        val sections = accountSections(DemoRole.STUDENT)

        assertTrue(sections.wallet)
        assertEquals("2026001", sections.studentNumber)
        assertTrue(sections.signOut)
        assertFalse(sections.loginPrompt)
        assertFalse(sections.menuManagement)
    }

    @Test
    fun staffSeesMenuManagementButNoStudentBalance() {
        val sections = accountSections(DemoRole.STAFF)

        assertTrue(sections.menuManagement)
        assertTrue(sections.signOut)
        assertFalse(sections.wallet)
        assertFalse(sections.loginPrompt)
        assertNull(sections.studentNumber)
    }
}
