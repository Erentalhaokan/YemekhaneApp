package com.example.yemekhane.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Entity(tableName = "meals", primaryKeys = ["menuKey", "position"])
internal data class MenuMeal(
    val menuKey: String,
    val position: Int,
    val name: String,
    val category: String,
    val calorie: Int,
    val studentPrice: Double,
    val staffPrice: Double,
    val allergens: String? = null
) {
    fun toMeal() = Meal(name, category, calorie, allergens.decodeAllergens())
}

@Dao
internal interface MenuDao {
    @Query("SELECT EXISTS(SELECT 1 FROM meals WHERE menuKey = 'weekday:1')")
    suspend fun hasSeedMenu(): Boolean

    @Query("SELECT * FROM meals WHERE menuKey = :menuKey ORDER BY position")
    suspend fun getMeals(menuKey: String): List<MenuMeal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putMeals(meals: List<MenuMeal>)

    @Query("DELETE FROM meals WHERE menuKey = :menuKey")
    suspend fun deleteMenu(menuKey: String)

    /** Tarihe özel menüler; ISO tarihler metin olarak da sıralıdır, örnek haftanın "weekday:" anahtarları hariçtir. */
    @Query("SELECT * FROM meals WHERE menuKey >= :from AND menuKey NOT LIKE 'weekday:%' ORDER BY menuKey, position")
    suspend fun getDatedMeals(from: String): List<MenuMeal>
}

/** Giriş yapan hesabın çevrimdışı görülebilen kopyası; tek satırdır ve çıkışta silinir. */
@Entity(tableName = "account")
internal data class AccountRow(
    val uid: String,
    val number: String,
    val role: String,
    val balanceKurus: Long?,
    val topUpKurus: Long?,
    val topUpStatus: String?,
    val updatedAtMillis: Long,
    @PrimaryKey val id: Int = 0
)

@Entity(tableName = "account_transactions")
internal data class AccountTransactionRow(
    @PrimaryKey val id: String,
    val position: Int,
    val date: String,
    val kind: String,
    val amountKurus: Long
)

@Dao
internal interface AccountDao {
    @Query("SELECT * FROM account")
    suspend fun getAccount(): AccountRow?

    @Query("SELECT * FROM account_transactions ORDER BY position")
    suspend fun getTransactions(): List<AccountTransactionRow>

    @Insert
    suspend fun putAccount(account: AccountRow)

    @Insert
    suspend fun putTransactions(transactions: List<AccountTransactionRow>)

    @Query("DELETE FROM account")
    suspend fun deleteAccount()

    @Query("DELETE FROM account_transactions")
    suspend fun deleteTransactions()
}

@Database(entities = [MenuMeal::class, AccountRow::class, AccountTransactionRow::class], version = 4)
internal abstract class MenuDatabase : RoomDatabase() {
    abstract fun menuDao(): MenuDao
    abstract fun accountDao(): AccountDao

    companion object {
        @Volatile
        private var instance: MenuDatabase? = null

        fun get(context: Context): MenuDatabase = instance ?: synchronized(this) {
            instance ?: open(context.applicationContext, "yemekhane.db").also { instance = it }
        }

        /** Dosya diskte her zaman şifrelidir; bkz. [EncryptedOpenHelperFactory]. */
        fun open(context: Context, name: String): MenuDatabase =
            Room.databaseBuilder(context, MenuDatabase::class.java, name)
                .openHelperFactory(EncryptedOpenHelperFactory(context))
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
    }
}

/** Sürüm 2: yemeklere alerjen bilgisi; mevcut satırlar "bilgi yok" (NULL) olarak kalır. */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE meals ADD COLUMN allergens TEXT")
    }
}

/** Sürüm 3: giriş/çıkış sayacı kalktı; yoğunluk artık 20 dakikalık dilim tahminlerinden gelir. */
internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS occupancy")
    }
}

/** Sürüm 4: sunucudaki hesabın (numara, bakiye, hareketler) çevrimdışı kopyası; dosya bu sürümden itibaren şifrelidir. */
internal val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `account` (`uid` TEXT NOT NULL, `number` TEXT NOT NULL, `role` TEXT NOT NULL, " +
                "`balanceKurus` INTEGER, `topUpKurus` INTEGER, `topUpStatus` TEXT, `updatedAtMillis` INTEGER NOT NULL, " +
                "`id` INTEGER NOT NULL, PRIMARY KEY(`id`))"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `account_transactions` (`id` TEXT NOT NULL, `position` INTEGER NOT NULL, " +
                "`date` TEXT NOT NULL, `kind` TEXT NOT NULL, `amountKurus` INTEGER NOT NULL, PRIMARY KEY(`id`))"
        )
    }
}
