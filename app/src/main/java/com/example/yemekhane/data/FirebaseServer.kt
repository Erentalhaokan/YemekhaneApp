package com.example.yemekhane.data

import android.content.Context
import com.example.yemekhane.BuildConfig
import com.example.yemekhane.data.ServerException.Reason
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseOptions
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.Transaction as ServerTransaction
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeParseException

/** [CafeteriaServer]'ın Firebase karşılığı: kimlik Firebase Authentication'da, veri ve kurallar Firestore'da. */
internal class FirebaseServer(private val app: FirebaseApp?) : CafeteriaServer {
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance(requireApp())
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance(requireApp())

    private fun requireApp() = app ?: throw ServerException(Reason.NOT_CONFIGURED)

    override val uid: String? get() = if (app == null) null else auth.currentUser?.uid

    override suspend fun signIn(number: String, password: String) {
        call { auth.signInWithEmailAndPassword(number + ACCOUNT_DOMAIN, password).await() }
    }

    override fun signOut() {
        if (app != null) auth.signOut()
    }

    override suspend fun account(): Account? = call {
        val uid = requireUid()
        val record = db.document("accounts/$uid").read()
        val role = Role.of(record.getString("role"))
        val number = record.getString("number")
        if (role == null || number == null) return@call null
        val now = Instant.now()
        if (role == Role.STAFF) return@call Account(uid, number, role, updatedAt = now)

        coroutineScope {
            val balance = async { db.document("balances/$uid").read() }
            val topUp = async { db.document("topUpRequests/$uid").read() }
            val transactions = async {
                db.collection("balances/$uid/transactions").orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(PAGE).get(Source.SERVER).await().documents.mapNotNull { it.toTransaction() }
            }
            Account(uid, number, role, balance.await().getLong("amountKurus"), topUp.await().toTopUp(), transactions.await(), now)
        }
    }

    override suspend fun requestTopUp(number: String, amountKurus: Long) = write { uid ->
        set(
            db.document("topUpRequests/$uid"),
            mapOf("number" to number, "amountKurus" to amountKurus, "status" to TopUpStatus.PENDING.id, "createdAt" to FieldValue.serverTimestamp())
        )
    }

    override suspend fun pendingTopUps(): List<TopUpRequest> = call {
        db.collection("topUpRequests").whereEqualTo("status", TopUpStatus.PENDING.id).limit(PAGE)
            .get(Source.SERVER).await().documents.mapNotNull { it.toTopUpRequest() }.sortedBy { it.createdAt }
    }

    override suspend fun decideTopUp(request: TopUpRequest, approve: Boolean) = write { uid ->
        val requestDoc = db.document("topUpRequests/${request.uid}")
        val current = get(requestDoc).toTopUpRequest()
        // Ekrandaki talep artık bekleyen talep değilse karar verilmez (ör. başka yetkili karar verdi).
        if (current != request) throw ServerException(Reason.CHANGED)
        val decision = mapOf("decidedBy" to uid, "decidedAt" to FieldValue.serverTimestamp())
        if (!approve) {
            update(requestDoc, decision + ("status" to TopUpStatus.REJECTED.id))
            return@write
        }
        // Talep, bakiye ve hareket tek işlemde yazılır; kurallar tutarların birbirini tutmasını şart koşar.
        // Bakiye okunmadan artırılır: yetkili öğrencinin bakiyesini göremez.
        val balance = db.document("balances/${request.uid}")
        val entry = balance.collection("transactions").document()
        update(requestDoc, decision + mapOf("status" to TopUpStatus.APPROVED.id, "transactionId" to entry.id))
        update(
            balance,
            mapOf(
                "amountKurus" to FieldValue.increment(request.amountKurus),
                "lastTransactionId" to entry.id, "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        set(
            entry,
            mapOf(
                "kind" to Transaction.Kind.TOP_UP.name, "amountKurus" to request.amountKurus,
                "approvedBy" to uid, "createdAt" to FieldValue.serverTimestamp()
            )
        )
    }

    override suspend fun menus(from: LocalDate): Map<LocalDate, List<Meal>> = call {
        db.collection("menus").whereGreaterThanOrEqualTo(FieldPath.documentId(), from.toString())
            .orderBy(FieldPath.documentId()).limit(MENU_DAYS).get(Source.SERVER).await().documents
            .mapNotNull { document -> document.menuDate()?.let { date -> document.toMeals()?.let { date to it } } }.toMap()
    }

    override suspend fun prices(): MealPrices? = call {
        val record = db.document(PRICES).read()
        val student = record.getLong("studentKurus")?.takeIf { it > 0 }
        val staff = record.getLong("staffKurus")?.takeIf { it > 0 }
        if (student == null || staff == null) null else MealPrices(student.toLira(), staff.toLira())
    }

    override suspend fun slotPercents(): List<Int>? = call {
        (db.document(OCCUPANCY).read().get("percents") as? List<*>)?.mapNotNull { (it as? Long)?.toInt() }
            ?.takeIf { it.size == ServiceHours.slots.size && it.all { percent -> percent in 0..100 } }
    }

    override suspend fun publishMenu(date: LocalDate, seen: List<Meal>, updated: List<Meal>) = write {
        val document = db.document("menus/$date")
        val current = get(document).toMeals()
        if (current != null && current != seen) throw ServerException(Reason.CHANGED)
        set(document, mapOf("meals" to updated.map { it.toServer() }, "updatedAt" to FieldValue.serverTimestamp()))
    }

    override suspend fun publishPrices(prices: MealPrices) = write {
        set(
            db.document(PRICES),
            mapOf("studentKurus" to prices.student.toKurus(), "staffKurus" to prices.staff.toKurus(), "updatedAt" to FieldValue.serverTimestamp())
        )
    }

    override suspend fun publishSlotPercents(percents: List<Int>) = write {
        set(db.document(OCCUPANCY), mapOf("percents" to percents, "updatedAt" to FieldValue.serverTimestamp()))
    }

    private fun requireUid() = uid ?: throw ServerException(Reason.DENIED)

    private suspend fun DocumentReference.read(): DocumentSnapshot = get(Source.SERVER).await()

    /**
     * Yazmalar işlem (transaction) içinde yapılır: internet yoksa kuyruğa girip sonradan gönderilmez, hemen hata verir.
     * Böylece ekranda "kaydedildi" yazıyorsa sunucu gerçekten kabul etmiştir.
     */
    private suspend fun write(block: ServerTransaction.(uid: String) -> Unit) {
        call {
            val uid = requireUid()
            db.runTransaction { it.block(uid) }.await()
        }
    }

    private suspend fun <T> call(block: suspend () -> T): T = try {
        withTimeout(TIMEOUT_MILLIS) { block() }
    } catch (error: TimeoutCancellationException) {
        throw ServerException(Reason.OFFLINE, error)
    } catch (error: FirebaseException) {
        throw ServerException(reasonOf(error), error)
    }

    private fun reasonOf(error: FirebaseException): Reason = when (error) {
        is FirebaseNetworkException -> Reason.OFFLINE
        is FirebaseTooManyRequestsException -> Reason.TOO_MANY_ATTEMPTS
        is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> Reason.WRONG_CREDENTIALS
        is FirebaseFirestoreException -> when (error.code) {
            FirebaseFirestoreException.Code.UNAVAILABLE, FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> Reason.OFFLINE
            FirebaseFirestoreException.Code.PERMISSION_DENIED, FirebaseFirestoreException.Code.UNAUTHENTICATED -> Reason.DENIED
            FirebaseFirestoreException.Code.ABORTED -> Reason.CHANGED
            else -> (error.cause as? ServerException)?.reason ?: Reason.FAILED
        }
        else -> Reason.FAILED
    }

    companion object {
        /** Giriş numarayla yapılır; Firebase e-posta beklediği için numara gerçek olmayan bir adrese çevrilir. */
        const val ACCOUNT_DOMAIN = "@yemekhane.example"
        private const val PRICES = "settings/prices"
        private const val OCCUPANCY = "settings/occupancy"
        private const val PAGE = 50L
        private const val MENU_DAYS = 60L
        private const val TIMEOUT_MILLIS = 15_000L

        /** Uygulamanın sunucusu: `google-services.json` ile derlenmişse o proje, yoksa yapılandırılmamış. */
        fun of(context: Context): FirebaseServer {
            val host = BuildConfig.FIREBASE_EMULATOR_HOST
            if (host.isNotEmpty()) return onEmulator(context, host, "emulator")
            val app = FirebaseApp.getApps(context).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            app?.let(::keepNothingOnDisk)
            return FirebaseServer(app)
        }

        /** Geliştirme ve testler için bilgisayardaki Firebase emülatörü (firebase klasöründe `npm run emulators`). */
        fun onEmulator(context: Context, host: String, name: String): FirebaseServer = synchronized(this) {
            FirebaseApp.getApps(context).firstOrNull { it.name == name }?.let { return FirebaseServer(it) }
            val options = FirebaseOptions.Builder().setProjectId("demo-yemekhane").setApplicationId("1:1:android:1").setApiKey("demo").build()
            val app = FirebaseApp.initializeApp(context, options, name)
            FirebaseAuth.getInstance(app).useEmulator(host, 9099)
            FirebaseFirestore.getInstance(app).useEmulator(host, 8080)
            keepNothingOnDisk(app)
            FirebaseServer(app)
        }

        /** Firestore'un kendi disk önbelleği şifresizdir; kapatılır. Çevrimdışı kopya yalnızca şifreli Room'dadır. */
        private fun keepNothingOnDisk(app: FirebaseApp) {
            val firestore = FirebaseFirestore.getInstance(app)
            if (firestore.firestoreSettings.cacheSettings is MemoryCacheSettings) return
            firestore.firestoreSettings = FirebaseFirestoreSettings.Builder(firestore.firestoreSettings)
                .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build()).build()
        }
    }
}

private fun DocumentSnapshot.instant(field: String): Instant? = getTimestamp(field)?.let { Instant.ofEpochSecond(it.seconds, it.nanoseconds.toLong()) }

private fun DocumentSnapshot.toTransaction(): Transaction? {
    val kind = Transaction.Kind.entries.firstOrNull { it.name == getString("kind") } ?: return null
    val amount = getLong("amountKurus") ?: return null
    val date = instant("createdAt")?.atZone(Campus.timeZone)?.toLocalDate() ?: return null
    return Transaction(id, date, kind, amount)
}

private fun DocumentSnapshot.toTopUp(): TopUp? {
    val status = TopUpStatus.of(getString("status")) ?: return null
    return TopUp(getLong("amountKurus") ?: return null, status)
}

private fun DocumentSnapshot.toTopUpRequest(): TopUpRequest? {
    if (TopUpStatus.of(getString("status")) != TopUpStatus.PENDING) return null
    return TopUpRequest(id, getString("number") ?: return null, getLong("amountKurus") ?: return null, instant("createdAt") ?: return null)
}

private fun DocumentSnapshot.menuDate(): LocalDate? = try {
    LocalDate.parse(id)
} catch (_: DateTimeParseException) {
    null
}

private fun DocumentSnapshot.toMeals(): List<Meal>? = (get("meals") as? List<*>)?.mapNotNull { entry ->
    val meal = entry as? Map<*, *> ?: return@mapNotNull null
    Meal(
        name = meal["name"] as? String ?: return@mapNotNull null,
        category = meal["category"] as? String ?: return@mapNotNull null,
        calorie = (meal["calorie"] as? Long)?.toInt() ?: return@mapNotNull null,
        allergens = (meal["allergens"] as? String).decodeAllergens()
    )
}?.takeIf { it.isNotEmpty() }

private fun Meal.toServer() = mapOf(
    "name" to name, "category" to category, "calorie" to calorie, "allergens" to allergens.encodeAllergens()
)
