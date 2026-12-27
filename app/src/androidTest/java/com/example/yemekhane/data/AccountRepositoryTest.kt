package com.example.yemekhane.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.yemekhane.data.ServerException.Reason
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate

/** Oturum ve bakiye her zaman sunucunun söylediğidir; cihazdaki kopya yalnızca çevrimdışı gösterim içindir. */
@RunWith(AndroidJUnit4::class)
class AccountRepositoryTest {
    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext, MenuDatabase::class.java
    ).build()
    private val server = FakeServer()
    private val accounts = AccountRepository(server, database)
    private val student = Account(
        "u1", "2026001", Role.STUDENT, 12_000, TopUp(10_000, TopUpStatus.APPROVED),
        listOf(
            Transaction("b", LocalDate.of(2026, 12, 18), Transaction.Kind.MEAL, -4_000),
            Transaction("a", LocalDate.of(2026, 12, 15), Transaction.Kind.TOP_UP, 10_000)
        ),
        Instant.ofEpochMilli(1_800_000_000_000)
    )

    @After
    fun close() = database.close()

    private fun assertServerError(reason: Reason, block: suspend () -> Unit) {
        try {
            runBlocking { block() }
        } catch (error: ServerException) {
            assertEquals(reason, error.reason)
            return
        }
        fail("$reason bekleniyordu")
    }

    @Test
    fun aSuccessfulSignInKeepsAnOfflineCopy() = runBlocking {
        server.record = student
        assertEquals(student, accounts.signIn(Role.STUDENT, "2026001", server.password))
        server.failure = Reason.OFFLINE
        assertEquals(student, accounts.cached())
    }

    @Test
    fun aWrongPasswordStoresNothing() {
        server.record = student
        assertServerError(Reason.WRONG_CREDENTIALS) { accounts.signIn(Role.STUDENT, "2026001", "1234") }
        assertNull(runBlocking { accounts.cached() })
    }

    @Test
    fun aStudentCannotEnterThroughTheStaffLogin() {
        server.record = student
        assertServerError(Reason.WRONG_ROLE) { accounts.signIn(Role.STAFF, "2026001", server.password) }
        assertNull(server.uid)
        assertNull(runBlocking { accounts.cached() })
    }

    @Test
    fun anAccountWithoutARoleOnTheServerIsRefused() {
        assertServerError(Reason.WRONG_ROLE) { accounts.signIn(Role.STUDENT, "9", server.password) }
        assertNull(server.uid)
    }

    @Test
    fun changingTheLocalCopyDoesNotChangeTheRealBalance() = runBlocking {
        server.record = student
        accounts.signIn(Role.STUDENT, "2026001", server.password)
        // Root erişimli bir cihazda yerel kaydın değiştirilmesi.
        database.openHelper.writableDatabase.execSQL("UPDATE account SET balanceKurus = 99999900, role = 'staff'")

        assertEquals(student, accounts.refresh())
        assertEquals(12_000L, accounts.cached()?.balanceKurus)
        assertEquals(Role.STUDENT, accounts.cached()?.role)
    }

    @Test
    fun offlineRefreshKeepsTheLastKnownBalance() {
        server.record = student
        runBlocking { accounts.signIn(Role.STUDENT, "2026001", server.password) }
        server.failure = Reason.OFFLINE
        assertServerError(Reason.OFFLINE) { accounts.refresh() }
        assertEquals(student, runBlocking { accounts.cached() })
    }

    @Test
    fun aRevokedAccountIsSignedOutOnRefresh() = runBlocking {
        server.record = student
        accounts.signIn(Role.STUDENT, "2026001", server.password)
        server.record = null
        assertNull(accounts.refresh())
        assertNull(accounts.cached())
        assertNull(server.uid)
    }

    @Test
    fun signOutErasesTheOfflineCopy() = runBlocking {
        server.record = student
        accounts.signIn(Role.STUDENT, "2026001", server.password)
        accounts.signOut()
        assertNull(accounts.cached())
        assertEquals(0, database.accountDao().getTransactions().size)
    }

    @Test
    fun aLateAnswerDoesNotBringBackASignedOutAccount() = runBlocking {
        server.record = student
        accounts.signIn(Role.STUDENT, "2026001", server.password)
        server.whileLoadingAccount = { accounts.signOut() }
        assertNull(accounts.refresh())
        assertNull(accounts.cached())
    }

    @Test
    fun aTopUpIsOnlyARequestAndDoesNotRaiseTheBalance() = runBlocking {
        server.record = student
        accounts.signIn(Role.STUDENT, "2026001", server.password)
        val account = accounts.requestTopUp(20_000)
        assertEquals(listOf(20_000L), server.requested)
        assertEquals(12_000L, account?.balanceKurus)
        assertEquals(TopUp(20_000, TopUpStatus.PENDING), account?.topUp)
    }
}
