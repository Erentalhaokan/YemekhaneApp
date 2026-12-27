package com.example.yemekhane.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Veritabanı anahtarı. Anahtar kodda yazmaz: ilk açılışta rastgele üretilir ve Android Keystore'daki,
 * cihazdan dışarı çıkarılamayan bir AES anahtarıyla şifrelenerek saklanır. Diskte yalnızca şifreli hâli bulunur.
 */
internal class DatabaseKey(context: Context, private val databaseName: String) {
    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val alias = "yemekhane.db_key.$databaseName"

    /** Kayıtlı anahtar; hiç üretilmediyse ya da Keystore artık açamıyorsa null. */
    fun load(): ByteArray? {
        val stored = prefs.getString(databaseName, null) ?: return null
        // Keystore bazı cihazlarda geçici hata verebilir; veriden vazgeçmeden önce bir kez daha denenir.
        repeat(2) {
            try {
                return unwrap(Base64.decode(stored, Base64.NO_WRAP))
            } catch (_: GeneralSecurityException) {
            } catch (_: ProviderException) {
            } catch (_: IOException) {
            } catch (_: IllegalArgumentException) {
            }
        }
        return null
    }

    /** Yeni anahtar üretir ve eskisinin yerine koyar. */
    fun create(): ByteArray {
        val key = ByteArray(KEY_BYTES).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, newWrappingKey()) }
        val wrapped = cipher.iv + cipher.doFinal(key)
        // commit: anahtar diske yazılmadan onunla şifrelenmiş bir veritabanı oluşmamalı.
        val saved = prefs.edit().putString(databaseName, Base64.encodeToString(wrapped, Base64.NO_WRAP)).commit()
        if (!saved) throw IOException("Veritabanı anahtarı kaydedilemedi")
        return key
    }

    fun delete() {
        prefs.edit().remove(databaseName).commit()
        keyStore().deleteEntry(alias)
    }

    private fun unwrap(wrapped: ByteArray): ByteArray? {
        val wrappingKey = keyStore().getKey(alias, null) as? SecretKey ?: return null
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, wrappingKey, GCMParameterSpec(TAG_BITS, wrapped, 0, IV_BYTES))
        return cipher.doFinal(wrapped, IV_BYTES, wrapped.size - IV_BYTES)
    }

    private fun newWrappingKey(): SecretKey {
        val spec = KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(KEY_BYTES * 8)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply { init(spec) }.generateKey()
    }

    private fun keyStore(): KeyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }

    companion object {
        const val FILE = "database_key"
        private const val KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_BYTES = 32
        private const val IV_BYTES = 12
        private const val TAG_BITS = 128
    }
}
