package com.example.yemekhane.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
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
    fun toMeal() = Meal(name, category, calorie, studentPrice, staffPrice, allergens.decodeAllergens())
}

@Entity(tableName = "occupancy")
internal data class OccupancyRow(
    @androidx.room.PrimaryKey val id: Int = 1,
    val entries: Long,
    val exits: Long,
    val updatedAtMillis: Long
)

@Dao
internal interface MenuDao {
    @Query("SELECT EXISTS(SELECT 1 FROM meals WHERE menuKey = 'weekday:1')")
    suspend fun hasSeedMenu(): Boolean

    @Query("SELECT * FROM meals WHERE menuKey = :menuKey ORDER BY position")
    suspend fun getMeals(menuKey: String): List<MenuMeal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putMeals(meals: List<MenuMeal>)

    @Query("SELECT * FROM occupancy WHERE id = 1")
    suspend fun getOccupancy(): OccupancyRow

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putOccupancy(occupancy: OccupancyRow)
}

@Database(entities = [MenuMeal::class, OccupancyRow::class], version = 2)
internal abstract class MenuDatabase : RoomDatabase() {
    abstract fun menuDao(): MenuDao

    companion object {
        @Volatile
        private var instance: MenuDatabase? = null

        fun get(context: Context): MenuDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                MenuDatabase::class.java,
                "yemekhane.db"
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}

/** Sürüm 2: yemeklere alerjen bilgisi; mevcut satırlar "bilgi yok" (NULL) olarak kalır. */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE meals ADD COLUMN allergens TEXT")
    }
}
