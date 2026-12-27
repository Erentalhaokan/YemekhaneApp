package com.example.yemekhane.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.yemekhane.data.ServerException.Reason
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.time.LocalDate

/**
 * Uygulamanın sunucu kodu, bilgisayardaki Firebase emülatöründe gerçek güvenlik kurallarıyla sınanır.
 * Ön koşul: firebase klasöründe `npm run emulators` ve ardından `npm run emulators:hesaplar`; yoksa testler atlanır.
 */
@RunWith(AndroidJUnit4::class)
class FirebaseServerTest {
    private val server = FirebaseServer.onEmulator(InstrumentationRegistry.getInstrumentation().targetContext, HOST, "test")
    private val monday = LocalDate.of(2026, 12, 28)

    @Before
    fun requireEmulator() {
        val running = try {
            Socket().use { it.connect(InetSocketAddress(HOST, 8080), 1_000) }
            true
        } catch (_: IOException) {
            false
        }
        assumeTrue("Firebase emülatörü çalışmıyor", running)
        server.signOut()
    }

    @After
    fun signOut() = server.signOut()

    private fun signIn(number: String) = runBlocking { server.signIn(number, PASSWORD) }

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
    fun passwordAndRoleComeFromTheServer() {
        assertServerError(Reason.WRONG_CREDENTIALS) { server.signIn(STUDENT, "yanlis-parola") }
        assertServerError(Reason.WRONG_CREDENTIALS) { server.signIn("9999999", PASSWORD) }
        assertNull(server.uid)

        signIn(STUDENT)
        val student = requireNotNull(runBlocking { server.account() })
        assertEquals(Role.STUDENT, student.role)
        assertEquals(STUDENT, student.number)
        assertTrue(student.transactions.any { it.kind == Transaction.Kind.MEAL && it.amountKurus == -4_000L })

        signIn(STAFF)
        val staff = requireNotNull(runBlocking { server.account() })
        assertEquals(Role.STAFF, staff.role)
        assertNull(staff.balanceKurus)
    }

    @Test
    fun aStudentCannotPublishOrApproveEvenByCallingTheServerDirectly() {
        signIn(STUDENT)
        val meal = listOf(Meal("Sahte", "Ana Yemek", 1))
        // Güncel menü gönderilir ki istek çakışma kontrolünde durmasın, sunucu kuralına ulaşsın.
        val seen = runBlocking { server.menus(monday) }[monday].orEmpty()
        assertServerError(Reason.DENIED) { server.publishMenu(monday, seen, meal) }
        assertServerError(Reason.DENIED) { server.publishPrices(MealPrices(1.0, 1.0)) }
        assertServerError(Reason.DENIED) { server.publishSlotPercents(List(9) { 0 }) }
        assertServerError(Reason.DENIED) { server.pendingTopUps() }
        assertEquals(seen, runBlocking { server.menus(monday) }[monday].orEmpty())
    }

    @Test
    fun theBalanceRisesOnlyAfterStaffApproval() = runBlocking {
        settlePending()
        signIn(STUDENT)
        val before = requireNotNull(server.account()?.balanceKurus)

        server.requestTopUp(STUDENT, 10_000)
        assertEquals(before, server.account()?.balanceKurus)
        assertServerError(Reason.DENIED) { server.requestTopUp(STUDENT, 20_000) }

        signIn(STAFF)
        val request = server.pendingTopUps().single { it.number == STUDENT }
        server.decideTopUp(request, approve = true)
        assertServerError(Reason.CHANGED) { server.decideTopUp(request, approve = true) }

        signIn(STUDENT)
        val after = requireNotNull(server.account())
        assertEquals(before + 10_000, after.balanceKurus)
        assertEquals(TopUp(10_000, TopUpStatus.APPROVED), after.topUp)
        assertEquals(10_000L, after.transactions.first().amountKurus)
    }

    @Test
    fun aRejectedRequestLeavesTheBalance() = runBlocking {
        settlePending()
        signIn(STUDENT)
        val before = server.account()?.balanceKurus
        server.requestTopUp(STUDENT, 20_000)
        settlePending()
        signIn(STUDENT)
        val after = server.account()
        assertEquals(before, after?.balanceKurus)
        assertEquals(TopUpStatus.REJECTED, after?.topUp?.status)
    }

    @Test
    fun aPublishedMenuIsReadableWithoutSigningIn() = runBlocking {
        signIn(STAFF)
        val seen = server.menus(monday)[monday].orEmpty()
        val menu = listOf(
            Meal("Izgara Somon ${System.nanoTime()}", "Ana Yemek", 400, setOf(Allergen.FISH, Allergen.GLUTEN)),
            Meal("Su", "İçecek", 0, emptySet()), Meal("Çorba", "Çorba", 90, null)
        )
        server.publishMenu(monday, seen, menu)
        assertServerError(Reason.CHANGED) { server.publishMenu(monday, listOf(Meal("eski", "Çorba", 1)), menu) }
        server.publishPrices(MealPrices(42.5, 85.0))
        server.publishSlotPercents(ServiceHours.DEFAULT_PERCENTS)
        server.signOut()

        assertEquals(menu, server.menus(monday)[monday])
        assertEquals(MealPrices(42.5, 85.0), server.prices())
        assertEquals(ServiceHours.DEFAULT_PERCENTS, server.slotPercents())
        assertServerError(Reason.DENIED) { server.publishMenu(monday, menu, menu) }
    }

    private suspend fun settlePending() {
        signIn(STAFF)
        server.pendingTopUps().forEach { server.decideTopUp(it, approve = false) }
    }

    private companion object {
        const val HOST = "10.0.2.2"
        const val STUDENT = "2026001"
        const val STAFF = "1001"
        /** emulator-hesaplari.mjs yalnızca emülatörde bu parolayla hesap açar. */
        const val PASSWORD = "yalniz-emulator"
    }
}
