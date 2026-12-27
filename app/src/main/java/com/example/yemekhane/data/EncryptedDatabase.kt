package com.example.yemekhane.data

import android.content.Context
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase as PlainDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import net.zetetic.database.sqlcipher.SQLiteDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.io.File
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.ProviderException
import java.util.Locale

/**
 * Room dosyasını SQLCipher (AES-256) ile açar. Anahtar ve dönüştürme işi ilk sorguya ertelenir;
 * Room sorguları arka planda çalıştığı için ana iş parçacığı beklemez.
 */
internal class EncryptedOpenHelperFactory(private val context: Context) : SupportSQLiteOpenHelper.Factory {
    override fun create(configuration: SupportSQLiteOpenHelper.Configuration): SupportSQLiteOpenHelper =
        LazyEncryptedHelper(context, configuration)
}

private class LazyEncryptedHelper(
    private val context: Context,
    private val configuration: SupportSQLiteOpenHelper.Configuration
) : SupportSQLiteOpenHelper {
    private var writeAheadLogging = false
    private var opened: SupportSQLiteOpenHelper? = null

    override val databaseName: String? get() = configuration.name

    override val writableDatabase: SupportSQLiteDatabase get() = helper().writableDatabase

    override val readableDatabase: SupportSQLiteDatabase get() = helper().readableDatabase

    @Synchronized
    override fun setWriteAheadLoggingEnabled(enabled: Boolean) {
        writeAheadLogging = enabled
        opened?.setWriteAheadLoggingEnabled(enabled)
    }

    @Synchronized
    override fun close() {
        opened?.close()
        opened = null
    }

    @Synchronized
    private fun helper(): SupportSQLiteOpenHelper = opened ?: run {
        val key = try {
            EncryptedDatabase.prepare(context, requireNotNull(configuration.name))
        } catch (error: GeneralSecurityException) {
            throw cannotOpen(error)
        } catch (error: ProviderException) { // Keystore donanım hatası
            throw cannotOpen(error)
        } catch (error: IOException) {
            throw cannotOpen(error)
        }
        SupportOpenHelperFactory(key.toByteArray(Charsets.US_ASCII)).create(configuration)
            .also { it.setWriteAheadLoggingEnabled(writeAheadLogging) }
            .also { opened = it }
    }

    /** Ekranlar SQLException'ı "menü okunamadı, tekrar dene" olarak gösterir. */
    private fun cannotOpen(cause: Exception) = SQLException("Şifreli veritabanı açılamadı", cause)
}

private object EncryptedDatabase {

    /** Dosyayı açılmaya hazırlar ve SQLCipher anahtarını ("x'…'" biçiminde ham anahtar) döndürür. */
    fun prepare(context: Context, name: String): String {
        System.loadLibrary("sqlcipher")
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        val storedKey = DatabaseKey(context, name).load()
        val plaintext = isPlaintext(file)
        if (storedKey == null && !plaintext) {
            // Anahtarı kaybolmuş dosya açılamaz. İçindekiler sunucudan ve örnek haftadan yeniden oluşur.
            PlainDatabase.deleteDatabase(file)
        }
        val key = rawKey(storedKey ?: DatabaseKey(context, name).create())
        if (plaintext) encrypt(file, key)
        return key
    }

    private fun rawKey(key: ByteArray) = key.joinToString("", prefix = "x'", postfix = "'") { "%02x".format(Locale.ROOT, it) }

    private fun isPlaintext(file: File): Boolean {
        if (!file.exists()) return false
        val header = ByteArray(PLAINTEXT_HEADER.size)
        return file.inputStream().use { it.read(header) } == header.size && header.contentEquals(PLAINTEXT_HEADER)
    }

    /**
     * 1.0 sürümünden kalan şifresiz dosyayı veri kaybetmeden şifreler. Kopya hazır olmadan eski dosyaya dokunulmaz;
     * işlem yarıda kalırsa bir sonraki açılışta baştan yapılır.
     */
    private fun encrypt(file: File, key: String) {
        val target = File(file.path + ".sifreli")
        PlainDatabase.deleteDatabase(target)
        // CREATE_IF_NECESSARY: ATTACH yeni dosyayı bu bağlantının izinleriyle açar; bayrak olmadan oluşturamaz.
        val flags = SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.CREATE_IF_NECESSARY
        val database = SQLiteDatabase.openDatabase(file.path, "", null, flags, null, null)
        try {
            // Yazma günlüğündeki (-wal) kayıtlar ana dosyaya alınır; yoksa yeni dosyanın yanında eski günlük kalırdı.
            database.rawQuery("PRAGMA journal_mode = DELETE", null).use { it.moveToFirst() }
            database.execSQL("ATTACH DATABASE ? AS sifreli KEY ?", arrayOf<Any>(target.path, key))
            database.rawQuery("SELECT sqlcipher_export('sifreli')", null).use { it.moveToFirst() }
            database.execSQL("PRAGMA sifreli.user_version = ${database.version}")
            database.execSQL("DETACH DATABASE sifreli")
        } finally {
            database.close()
        }
        listOf("-wal", "-shm", "-journal").forEach { File(file.path + it).delete() }
        if (!target.renameTo(file)) throw IOException("Şifreli veritabanı yerine konamadı")
    }

    private val PLAINTEXT_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
}
