package com.example.yemekhane.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.LocalDate

/** Gerçek dosya ve gerçek Android Keystore ile: veritabanı diskte şifreli mi, eski veri korunuyor mu? */
@RunWith(AndroidJUnit4::class)
class DatabaseEncryptionTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "sifreli-test-${System.nanoTime()}.db"
    private val file: File = context.getDatabasePath(name)
    private val monday = LocalDate.of(2026, 12, 7)

    @After
    fun cleanUp() {
        SQLiteDatabase.deleteDatabase(file)
        DatabaseKey(context, name).delete()
    }

    private fun <T> withDatabase(block: suspend (MenuRepository) -> T): T {
        val database = MenuDatabase.open(context, name)
        try {
            return runBlocking { block(MenuRepository(database)) }
        } finally {
            database.close()
        }
    }

    /** Veritabanının diskteki tüm dosyaları (ana dosya, -wal, -shm, -journal). */
    private fun bytesOnDisk(): String = requireNotNull(file.parentFile).listFiles().orEmpty()
        .filter { it.name.startsWith(name) }
        .joinToString("") { it.readBytes().toString(Charsets.ISO_8859_1) }

    private fun createPlaintextVersion3(target: File = file, whileOpen: () -> Unit = {}) {
        requireNotNull(target.parentFile).mkdirs()
        SQLiteDatabase.openOrCreateDatabase(target, null).use { db ->
            db.enableWriteAheadLogging()
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `meals` (`menuKey` TEXT NOT NULL, `position` INTEGER NOT NULL, `name` TEXT NOT NULL, " +
                    "`category` TEXT NOT NULL, `calorie` INTEGER NOT NULL, `studentPrice` REAL NOT NULL, `staffPrice` REAL NOT NULL, " +
                    "`allergens` TEXT, PRIMARY KEY(`menuKey`, `position`))"
            )
            db.execSQL("INSERT INTO meals VALUES ('weekday:1', 0, 'GizliPilav', 'Ana Yemek', 200, 0, 0, NULL)")
            db.execSQL("INSERT INTO meals VALUES ('2026-12-07', 0, 'YetkiliDuzeltmesi', 'Ana Yemek', 300, 0, 0, 'gluten')")
            db.version = 3
            whileOpen()
        }
    }

    @Test
    fun aNewDatabaseIsUnreadableOnDisk() {
        val database = MenuDatabase.open(context, name)
        try {
            val menu = runBlocking { MenuRepository(database).getDayMenu(monday) }
            assertEquals("Mercimek Çorbası", menu?.meals?.first()?.name)
            // Açıkken de (WAL dosyası dahil) diske açık metin yazılmaz.
            val raw = bytesOnDisk()
            assertTrue(raw.isNotEmpty())
            assertFalse(raw.contains("SQLite format 3"))
            assertFalse(raw.contains("Tavuk Sote"))
            assertFalse(raw.contains("weekday:1"))
        } finally {
            database.close()
        }
    }

    @Test
    fun reopeningUsesTheSameKeyAndKeepsTheData() {
        withDatabase { it.saveMenu(monday, listOf(Meal("Kalici", "Çorba", 90))) }
        assertEquals("Kalici", withDatabase { it.getDayMenu(monday) }?.meals?.first()?.name)
    }

    @Test
    fun aPlaintextDatabaseFromVersionOneIsEncryptedWithoutLosingEdits() {
        createPlaintextVersion3()
        assertTrue(bytesOnDisk().contains("YetkiliDuzeltmesi"))

        val meal = withDatabase { it.getDayMenu(monday) }?.meals?.single()

        assertEquals("YetkiliDuzeltmesi", meal?.name)
        assertEquals(setOf(Allergen.GLUTEN), meal?.allergens)
        assertEquals("GizliPilav", withDatabase { it.getDayMenu(monday.plusWeeks(1)) }?.meals?.single()?.name)
        val raw = bytesOnDisk()
        assertFalse(raw.contains("SQLite format 3"))
        assertFalse(raw.contains("YetkiliDuzeltmesi"))
        assertFalse(raw.contains("GizliPilav"))
    }

    @Test
    fun recordsStillInTheWriteAheadLogAreConvertedToo() {
        // Uygulama öldürülünce kayıtlar ana dosyaya geçmeden -wal dosyasında kalır; güncelleme bu hâlde gelir.
        val source = context.getDatabasePath("kaynak-$name")
        try {
            createPlaintextVersion3(source) {
                listOf("", "-wal").forEach { File(source.path + it).copyTo(File(file.path + it)) }
            }
            assertTrue(File(file.path + "-wal").readBytes().toString(Charsets.ISO_8859_1).contains("YetkiliDuzeltmesi"))

            assertEquals("YetkiliDuzeltmesi", withDatabase { it.getDayMenu(monday) }?.meals?.single()?.name)
            assertFalse(bytesOnDisk().contains("YetkiliDuzeltmesi"))
        } finally {
            SQLiteDatabase.deleteDatabase(source)
        }
    }

    @Test
    fun anInterruptedConversionStartsOverFromTheOriginal() {
        createPlaintextVersion3()
        File(file.path + ".sifreli").writeText("yarım kalmış dosya")

        assertEquals("YetkiliDuzeltmesi", withDatabase { it.getDayMenu(monday) }?.meals?.single()?.name)
        assertFalse(File(file.path + ".sifreli").exists())
    }

    @Test
    fun aLostKeyRebuildsTheSampleWeekInsteadOfCrashing() {
        withDatabase { it.saveMenu(monday, listOf(Meal("Kaybolacak", "Çorba", 90))) }
        DatabaseKey(context, name).delete()

        assertEquals("Mercimek Çorbası", withDatabase { it.getDayMenu(monday) }?.meals?.first()?.name)
    }

    @Test
    fun theStoredKeyIsWrappedAndOnlyTheKeystoreOpensIt() {
        val key = DatabaseKey(context, name)
        assertNull(key.load())
        val raw = key.create()

        assertEquals(32, raw.size)
        assertArrayEquals(raw, DatabaseKey(context, name).load())
        val stored = context.getSharedPreferences(DatabaseKey.FILE, Context.MODE_PRIVATE).getString(name, null)
        assertNotNull(stored)
        val storedBytes = android.util.Base64.decode(stored, android.util.Base64.NO_WRAP)
        assertFalse(storedBytes.toList().windowed(raw.size).any { it == raw.toList() })
    }

    @Test
    fun eachInstallationGetsItsOwnRandomKey() {
        val first = DatabaseKey(context, name).create()
        val second = DatabaseKey(context, name).create()
        assertFalse(first.contentEquals(second))
    }
}
