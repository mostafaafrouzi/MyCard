package com.afrouzi.mycard.data.backup

import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import com.afrouzi.mycard.data.prefs.AppSettings
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.security.SecureRandom
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Custom .mycard container:
 * MAGIC(6) | version(1) | flags(1) | salt(16) | iv(12) | ciphertext
 * flags bit0 = password-protected
 *
 * A backup holds full card numbers and CVV2 codes, so the container is only ever
 * written with a user-supplied password. Deriving the key from a constant baked
 * into the APK would make the file readable by anyone who has the app.
 */
object BackupManager {
    private val MAGIC = byteArrayOf('M'.code.toByte(), 'Y'.code.toByte(), 'C'.code.toByte(), 'R'.code.toByte(), 'D'.code.toByte(), '1'.code.toByte())
    private const val VERSION: Byte = 1
    private const val FLAG_PASSWORD: Int = 1
    private const val HEADER_SIZE = 36

    const val MIN_PASSWORD_LENGTH = 6

    fun export(
        cards: List<BankCard>,
        settings: AppSettings,
        password: String,
    ): ByteArray {
        if (password.length < MIN_PASSWORD_LENGTH) {
            throw BackupException("رمز بکاپ باید حداقل $MIN_PASSWORD_LENGTH نویسه باشد")
        }
        val payload = JSONObject().apply {
            put("app", "mycard")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("settings", settingsToJson(settings))
            put("cards", JSONArray().also { arr ->
                cards.forEach { arr.put(cardToJson(it)) }
            })
        }.toString().toByteArray(Charsets.UTF_8)

        val compressed = gzip(payload)
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val key = deriveKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(compressed)

        return ByteArrayOutputStream().use { out ->
            out.write(MAGIC)
            out.write(VERSION.toInt())
            out.write(FLAG_PASSWORD)
            out.write(salt)
            out.write(iv)
            out.write(encrypted)
            out.toByteArray()
        }
    }

    fun import(bytes: ByteArray, password: String): BackupPayload {
        if (!isMyCardFile(bytes)) throw BackupException("این فایل متعلق به کارت من نیست")
        if (!isPasswordProtected(bytes)) throw BackupException("این فایل رمز ندارد و قابل بازگردانی نیست")

        val salt = bytes.copyOfRange(8, 24)
        val iv = bytes.copyOfRange(24, HEADER_SIZE)
        val encrypted = bytes.copyOfRange(HEADER_SIZE, bytes.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(128, iv))
        val compressed = try {
            cipher.doFinal(encrypted)
        } catch (_: Exception) {
            throw BackupException("رمز بکاپ نادرست است یا فایل آسیب دیده است")
        }
        return try {
            parsePayload(JSONObject(String(gunzip(compressed), Charsets.UTF_8)))
        } catch (_: Exception) {
            throw BackupException("محتوای فایل پشتیبان قابل خواندن نیست")
        }
    }

    /** Stops after the header when the file is not a backup, so picking a large video is harmless. */
    fun read(input: InputStream): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            out.write(buffer, 0, count)
            if (out.size() in (HEADER_SIZE + 1)..(HEADER_SIZE + buffer.size) && !isMyCardFile(out.toByteArray())) break
        }
        return out.toByteArray()
    }

    fun isMyCardFile(bytes: ByteArray): Boolean =
        bytes.size > HEADER_SIZE && bytes.copyOfRange(0, 6).contentEquals(MAGIC)

    fun isPasswordProtected(bytes: ByteArray): Boolean =
        isMyCardFile(bytes) && (bytes[7].toInt() and FLAG_PASSWORD) != 0

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return SecretKeySpec(bytes, "AES")
    }

    private fun gzip(data: ByteArray): ByteArray =
        ByteArrayOutputStream().use { bos ->
            GZIPOutputStream(bos).use { it.write(data) }
            bos.toByteArray()
        }

    private fun gunzip(data: ByteArray): ByteArray =
        GZIPInputStream(ByteArrayInputStream(data)).use { it.readBytes() }

    private fun cardToJson(card: BankCard) = JSONObject().apply {
        put("id", card.id)
        put("ownerType", card.ownerType.name)
        put("cardNumber", card.cardNumber)
        put("ownerName", card.ownerName)
        put("accountNumber", card.accountNumber)
        put("sheba", card.sheba)
        put("bankId", card.bankId)
        put("cvv2", card.cvv2)
        put("expiryMonth", card.expiryMonth)
        put("expiryYear", card.expiryYear)
        put("note", card.note)
        put("createdAt", card.createdAt)
        put("updatedAt", card.updatedAt)
        put("sortOrder", card.sortOrder)
    }

    /** Lock settings are deliberately left out: the PIN hash never leaves the device, so a
     *  restored `pinEnabled` flag would lock the user out of an app with no PIN to enter. */
    private fun settingsToJson(s: AppSettings) = JSONObject().apply {
        put("themeMode", s.themeMode.name)
        put("font", s.font.name)
        put("generalDigits", s.generalDigits.name)
        put("cardNumberDigits", s.cardNumberDigits.name)
        put("expiryReminderEnabled", s.expiryReminderEnabled)
        put("groupByBankEnabled", s.groupByBankEnabled)
        put("compactCardList", s.compactCardList)
        put("hapticOnCopy", s.hapticOnCopy)
        put("blockScreenshots", s.blockScreenshots)
        put("autoLockMinutes", s.autoLockMinutes)
    }

    private fun parsePayload(json: JSONObject): BackupPayload {
        val cardsArr = json.getJSONArray("cards")
        val cards = buildList {
            for (i in 0 until cardsArr.length()) {
                val o = cardsArr.getJSONObject(i)
                add(
                    BankCard(
                        id = o.getString("id"),
                        ownerType = CardOwnerType.valueOf(o.getString("ownerType")),
                        cardNumber = o.getString("cardNumber"),
                        ownerName = o.optString("ownerName"),
                        accountNumber = o.optString("accountNumber"),
                        sheba = o.optString("sheba"),
                        bankId = o.optString("bankId", "unknown"),
                        cvv2 = o.optString("cvv2"),
                        expiryMonth = o.optString("expiryMonth"),
                        expiryYear = o.optString("expiryYear"),
                        note = o.optString("note"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                        sortOrder = o.optInt("sortOrder", i),
                    ),
                )
            }
        }
        val settingsJson = json.optJSONObject("settings")
        val settings = if (settingsJson != null) {
            AppSettings(
                themeMode = runCatching {
                    com.afrouzi.mycard.data.prefs.ThemeMode.valueOf(settingsJson.getString("themeMode"))
                }.getOrDefault(com.afrouzi.mycard.data.prefs.ThemeMode.SYSTEM),
                font = runCatching {
                    com.afrouzi.mycard.data.prefs.AppFont.valueOf(settingsJson.getString("font"))
                }.getOrDefault(com.afrouzi.mycard.data.prefs.AppFont.IRAN_YEKAN),
                generalDigits = runCatching {
                    com.afrouzi.mycard.data.prefs.DigitStyle.valueOf(settingsJson.getString("generalDigits"))
                }.getOrDefault(com.afrouzi.mycard.data.prefs.DigitStyle.PERSIAN),
                cardNumberDigits = runCatching {
                    com.afrouzi.mycard.data.prefs.DigitStyle.valueOf(settingsJson.getString("cardNumberDigits"))
                }.getOrDefault(com.afrouzi.mycard.data.prefs.DigitStyle.ENGLISH),
                expiryReminderEnabled = settingsJson.optBoolean("expiryReminderEnabled", false),
                groupByBankEnabled = settingsJson.optBoolean("groupByBankEnabled", false),
                compactCardList = settingsJson.optBoolean("compactCardList", false),
                hapticOnCopy = settingsJson.optBoolean("hapticOnCopy", true),
                blockScreenshots = settingsJson.optBoolean("blockScreenshots", true),
                autoLockMinutes = com.afrouzi.mycard.data.prefs.AutoLock.clamp(
                    settingsJson.optInt("autoLockMinutes", 0),
                ),
            )
        } else AppSettings()
        return BackupPayload(cards, settings)
    }

}

/** [message] is Persian and safe to show to the user. */
class BackupException(override val message: String) : Exception(message)

data class BackupPayload(
    val cards: List<BankCard>,
    val settings: AppSettings,
)
