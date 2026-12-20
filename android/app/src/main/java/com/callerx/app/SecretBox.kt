package com.callerx.app

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Keeps secrets (SIP passwords, portal passwords) encrypted at rest with a key that lives in the
 * Android Keystore and never leaves the phone. Values are stored as "ks1:<iv>:<cipher>".
 * Anything that is not in that format is treated as legacy plain text, so existing installs keep
 * working and are encrypted the next time they are saved. If the Keystore refuses to work on some
 * phone, the value is stored as it always was rather than lose the account.
 */
object SecretBox {
    private const val ALIAS = "callerx_secret_v1"
    private const val PREFIX = "ks1:"

    @Synchronized
    private fun key(): SecretKey? = try {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey) ?: run {
            val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            gen.init(
                KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            gen.generateKey()
        }
    } catch (_: Throwable) { null }

    fun isEncrypted(value: String): Boolean = value.startsWith(PREFIX)

    fun encrypt(plain: String): String {
        if (plain.isEmpty() || isEncrypted(plain)) return plain
        return try {
            val k = key() ?: return plain
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.ENCRYPT_MODE, k)
            val ct = c.doFinal(plain.toByteArray(Charsets.UTF_8))
            PREFIX + Base64.encodeToString(c.iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(ct, Base64.NO_WRAP)
        } catch (_: Throwable) { plain }
    }

    /** Like [decrypt], but a value that cannot be opened is returned as stored, so saving the account list
     *  again can never turn a temporarily unreadable password into a permanently blank one. */
    fun decryptOrKeep(stored: String): String {
        if (!isEncrypted(stored)) return stored
        val plain = decrypt(stored)
        return if (plain.isEmpty()) stored else plain
    }

    /** Returns the plain text, or "" when an encrypted value can no longer be opened on this phone. */
    fun decrypt(stored: String): String {
        if (!isEncrypted(stored)) return stored
        return try {
            val parts = stored.removePrefix(PREFIX).split(":")
            if (parts.size != 2) return ""
            val k = key() ?: return ""
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.DECRYPT_MODE, k, GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)))
            String(c.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), Charsets.UTF_8)
        } catch (_: Throwable) { "" }
    }
}
