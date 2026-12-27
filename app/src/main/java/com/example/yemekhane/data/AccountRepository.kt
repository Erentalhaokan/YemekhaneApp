package com.example.yemekhane.data

import android.content.Context
import androidx.room.withTransaction
import com.example.yemekhane.data.ServerException.Reason
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.LocalDate

/**
 * Oturum ve bakiye. Doğru değer her zaman sunucudadır; şifreli Room'daki kopya internet yokken son bilinen
 * bakiyeyi göstermek içindir ve sunucuya hiçbir zaman geri yazılmaz.
 */
internal class AccountRepository(private val server: CafeteriaServer, private val database: MenuDatabase) {
    constructor(context: Context) : this(FirebaseServer.of(context), MenuDatabase.get(context))

    private val dao = database.accountDao()

    /** Son bilinen hesap; giriş yapılmamışsa null. */
    suspend fun cached(): Account? = database.withTransaction { dao.getAccount()?.toAccount(dao.getTransactions()) }

    /** Parolayı ve rolü sunucu doğrular; yanlış giriş türünde oturum açık bırakılmaz. */
    suspend fun signIn(role: Role, number: String, password: String): Account {
        server.signIn(number, password)
        val account = try {
            server.account()
        } catch (error: ServerException) {
            signOut()
            throw error
        }
        if (account?.role != role) {
            signOut()
            throw ServerException(Reason.WRONG_ROLE)
        }
        store(account)
        return account
    }

    suspend fun signOut() = mutex.withLock {
        server.signOut()
        store(null)
    }

    /** Hesabı sunucudan yeniler. Oturum ya da rol artık yoksa yerel kopyayı siler ve null döndürür. */
    suspend fun refresh(): Account? {
        val uid = server.uid
        val account = if (uid == null) null else server.account()
        if (account == null) {
            signOut()
            return null
        }
        mutex.withLock {
            // Yanıt beklenirken çıkış yapıldıysa önceki hesabın bilgisi geri yazılmaz.
            if (server.uid == uid) store(account)
        }
        return cached()
    }

    suspend fun requestTopUp(amountKurus: Long): Account? {
        val account = cached() ?: return null
        try {
            server.requestTopUp(account.number, amountKurus)
        } catch (error: ServerException) {
            // Reddin olağan nedeni başka bir cihazdan açılmış bekleyen taleptir; ekran güncel durumu göstersin.
            if (error.reason == Reason.DENIED) refresh()
            throw error
        }
        return refresh()
    }

    private suspend fun store(account: Account?) = database.withTransaction {
        dao.deleteAccount()
        dao.deleteTransactions()
        if (account == null) return@withTransaction
        dao.putAccount(
            AccountRow(
                account.uid, account.number, account.role.id, account.balanceKurus,
                account.topUp?.amountKurus, account.topUp?.status?.id, account.updatedAt.toEpochMilli()
            )
        )
        dao.putTransactions(account.transactions.mapIndexed { index, it ->
            AccountTransactionRow(it.id, index, it.date.toString(), it.kind.name, it.amountKurus)
        })
    }

    private fun AccountRow.toAccount(rows: List<AccountTransactionRow>): Account? {
        val status = TopUpStatus.of(topUpStatus)
        return Account(
            uid, number, Role.of(role) ?: return null, balanceKurus,
            if (topUpKurus != null && status != null) TopUp(topUpKurus, status) else null,
            rows.mapNotNull { row ->
                val kind = Transaction.Kind.entries.firstOrNull { it.name == row.kind } ?: return@mapNotNull null
                Transaction(row.id, LocalDate.parse(row.date), kind, row.amountKurus)
            },
            Instant.ofEpochMilli(updatedAtMillis)
        )
    }

    private companion object {
        /** Her ekran kendi deposunu kurar; çıkış ile yenileme yine de aynı anda yazmamalı. */
        val mutex = Mutex()
    }
}
