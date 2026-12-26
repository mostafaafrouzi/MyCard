package com.afrouzi.mycard.security

import android.content.Context
import android.os.SystemClock
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class SecurityStore(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    private val throttle = PinThrottle(
        store = object : PinThrottle.Store {
            override fun load() = PinThrottle.State(
                failures = prefs.getInt(KEY_PIN_FAILURES, 0),
                lockedAtMs = prefs.getLong(KEY_PIN_LOCKED_AT, 0L),
            )

            // commit, not apply: a kill right after a wrong PIN must not lose the count.
            override fun save(state: PinThrottle.State) {
                prefs.edit()
                    .putInt(KEY_PIN_FAILURES, state.failures)
                    .putLong(KEY_PIN_LOCKED_AT, state.lockedAtMs)
                    .commit()
            }
        },
        elapsedMs = SystemClock::elapsedRealtime,
    )

    sealed interface PinResult {
        data object Correct : PinResult
        data object Wrong : PinResult
        data class LockedOut(val remainingMs: Long) : PinResult
    }

    fun hasPin(): Boolean = prefs.contains(KEY_PIN_HASH)

    /** Null for PINs set before the length was recorded; filled in on the next correct entry. */
    fun pinLength(): Int? = prefs.getInt(KEY_PIN_LENGTH, 0).takeIf { it > 0 }

    fun lockoutRemainingMs(): Long = throttle.remainingMs()

    /** Fingerprint unlock proves the owner is present, so earlier wrong PINs no longer count. */
    fun clearPinFailures() = throttle.reset()

    /** The only way to check a PIN, so every entry point shares one attempt limit. Slow: keep off the main thread. */
    @Synchronized
    fun tryPin(pin: String): PinResult {
        val wait = throttle.remainingMs()
        if (wait > 0L) return PinResult.LockedOut(wait)
        // Counted before hashing, so killing the app mid-check cannot give a free guess.
        throttle.recordFailure()
        if (verifyPin(pin)) {
            throttle.reset()
            if (pinLength() == null) prefs.edit().putInt(KEY_PIN_LENGTH, pin.length).apply()
            return PinResult.Correct
        }
        val next = throttle.remainingMs()
        return if (next > 0L) PinResult.LockedOut(next) else PinResult.Wrong
    }

    fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = hashPin(pin, salt)
        prefs.edit()
            .putString(KEY_PIN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_PIN_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .putInt(KEY_PIN_LENGTH, pin.length)
            .apply()
        throttle.reset()
    }

    private fun verifyPin(pin: String): Boolean {
        val saltB64 = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val hashB64 = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val expected = Base64.decode(hashB64, Base64.NO_WRAP)
        val actual = hashPin(pin, salt)
        return MessageDigest.isEqual(expected, actual)
    }

    fun clearPin() {
        prefs.edit().remove(KEY_PIN_SALT).remove(KEY_PIN_HASH).remove(KEY_PIN_LENGTH).apply()
        throttle.reset()
    }

    /**
     * Random DB passphrase kept in EncryptedSharedPreferences (not derived from PIN).
     * Never replaced while [databaseExists]: a new one could not open the cards already saved.
     */
    fun getOrCreateDbPassphrase(databaseExists: Boolean): ByteArray {
        val existing = prefs.getString(KEY_DB_PASSPHRASE, null)
        if (existing != null) {
            return Base64.decode(existing, Base64.NO_WRAP)
        }
        check(!databaseExists) { "The database passphrase is missing" }
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        prefs.edit()
            .putString(KEY_DB_PASSPHRASE, Base64.encodeToString(bytes, Base64.NO_WRAP))
            .commit()
        return bytes
    }

    private fun hashPin(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 120_000, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    companion object {
        private const val PREFS_NAME = "mycard_secure"

        fun erase(context: Context) {
            context.deleteSharedPreferences(PREFS_NAME)
            KeyStore.getInstance("AndroidKeyStore").apply {
                load(null)
                deleteEntry(MasterKey.DEFAULT_MASTER_KEY_ALIAS)
            }
        }

        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_LENGTH = "pin_length"
        private const val KEY_PIN_FAILURES = "pin_failures"
        private const val KEY_PIN_LOCKED_AT = "pin_locked_at"
        private const val KEY_DB_PASSPHRASE = "db_passphrase_v1"
    }
}
