package com.knownassurajit.app.game.impstr.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Lightweight AES-256-GCM key-value wrapper backed by AndroidKeyStore.
 *
 * Replaces the deprecated `androidx.security:security-crypto` library with
 * direct platform Keystore APIs. Falls back to private SharedPreferences in
 * JVM unit tests where AndroidKeyStore is unavailable.
 */
class SecurePreferences private constructor(
    private val delegate: SharedPreferences,
    private val keyAlias: String?,
) {
    fun getString(
        key: String,
        defaultValue: String?,
    ): String? {
        val raw = delegate.getString(key, null) ?: return defaultValue
        val alias = keyAlias ?: return raw
        if (!raw.startsWith(CIPHER_PREFIX)) return raw
        return decrypt(alias, raw.removePrefix(CIPHER_PREFIX)) ?: defaultValue
    }

    fun getInt(
        key: String,
        defaultValue: Int,
    ): Int {
        val alias = keyAlias
        if (alias == null) return delegate.getInt(key, defaultValue)
        val decrypted = getString(key, null)
        return decrypted?.toIntOrNull()
            ?: runCatching { delegate.getInt(key, defaultValue) }.getOrDefault(defaultValue)
    }

    fun getBoolean(
        key: String,
        defaultValue: Boolean,
    ): Boolean {
        val alias = keyAlias
        if (alias == null) return delegate.getBoolean(key, defaultValue)
        val decrypted = getString(key, null)
        return decrypted?.toBooleanStrictOrNull()
            ?: runCatching { delegate.getBoolean(key, defaultValue) }.getOrDefault(defaultValue)
    }

    fun edit(block: Editor.() -> Unit) {
        val editor = Editor(delegate.edit(), keyAlias)
        editor.block()
        editor.apply()
    }

    class Editor internal constructor(
        private val delegate: SharedPreferences.Editor,
        private val keyAlias: String?,
    ) {
        fun putString(
            key: String,
            value: String,
        ) {
            val alias = keyAlias
            if (alias == null) {
                delegate.putString(key, value)
                return
            }
            val encrypted = encrypt(alias, value)
            if (encrypted != null) {
                delegate.putString(key, CIPHER_PREFIX + encrypted)
            } else {
                delegate.putString(key, value)
            }
        }

        fun putInt(
            key: String,
            value: Int,
        ) {
            if (keyAlias == null) {
                delegate.putInt(key, value)
            } else {
                putString(key, value.toString())
            }
        }

        fun putBoolean(
            key: String,
            value: Boolean,
        ) {
            if (keyAlias == null) {
                delegate.putBoolean(key, value)
            } else {
                putString(key, value.toString())
            }
        }

        internal fun apply() {
            delegate.apply()
        }
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_ALIAS = "impstr_prefs_aes256_gcm"
        private const val GCM_TAG_BITS = 128
        private const val GCM_IV_BYTES = 12
        private const val CIPHER_PREFIX = "gcm1:"

        fun open(context: Context): SecurePreferences {
            val aliasReady =
                runCatching {
                    ensureKey(KEY_ALIAS)
                    KEY_ALIAS
                }.getOrNull()

            val prefsName = if (aliasReady != null) "imposter_prefs_aes" else "imposter_prefs"
            val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            return SecurePreferences(prefs, aliasReady)
        }

        private fun ensureKey(alias: String): SecretKey {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getKey(alias, null) as? SecretKey
            if (existing != null) return existing

            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec =
                KeyGenParameterSpec
                    .Builder(
                        alias,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                    ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            generator.init(spec)
            return generator.generateKey()
        }

        private fun getKey(alias: String): SecretKey? =
            runCatching {
                val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
                keyStore.getKey(alias, null) as? SecretKey
            }.getOrNull()

        private fun encrypt(
            alias: String,
            plaintext: String,
        ): String? =
            runCatching {
                val key = getKey(alias) ?: ensureKey(alias)
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, key)
                val iv = cipher.iv
                val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
                val combined = ByteArray(iv.size + encrypted.size)
                System.arraycopy(iv, 0, combined, 0, iv.size)
                System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
                Base64.encodeToString(combined, Base64.NO_WRAP)
            }.getOrNull()

        private fun decrypt(
            alias: String,
            encoded: String,
        ): String? =
            runCatching {
                val key = getKey(alias) ?: return null
                val combined = Base64.decode(encoded, Base64.NO_WRAP)
                if (combined.size <= GCM_IV_BYTES) return null
                val iv = combined.copyOfRange(0, GCM_IV_BYTES)
                val ciphertext = combined.copyOfRange(GCM_IV_BYTES, combined.size)
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
                String(cipher.doFinal(ciphertext), Charsets.UTF_8)
            }.getOrNull()
    }
}
