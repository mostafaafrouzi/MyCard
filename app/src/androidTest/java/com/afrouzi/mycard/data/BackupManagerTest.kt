package com.afrouzi.mycard.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.afrouzi.mycard.data.backup.BackupException
import com.afrouzi.mycard.data.backup.BackupManager
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import com.afrouzi.mycard.data.prefs.AppSettings
import com.afrouzi.mycard.data.prefs.ThemeMode
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.InputStream

@RunWith(AndroidJUnit4::class)
class BackupManagerTest {
    private val cards = List(300) {
        BankCard(
            id = "id$it",
            ownerType = if (it % 2 == 0) CardOwnerType.MINE else CardOwnerType.OTHERS,
            cardNumber = "411111111111%04d".format(java.util.Locale.US, it),
            ownerName = "نام $it",
            cvv2 = "123",
            sortOrder = it,
        )
    }
    private val file = BackupManager.export(cards, AppSettings(themeMode = ThemeMode.DARK), "secret1")

    @Test
    fun restoresWhatWasSaved() {
        val read = BackupManager.read(file.inputStream())
        assertArrayEquals(file, read)
        val payload = BackupManager.import(read, "secret1")
        assertEquals(cards, payload.cards)
        assertEquals(ThemeMode.DARK, payload.settings.themeMode)
    }

    @Test
    fun rejectsWrongPasswordAndDamagedFile() {
        assertThrows(BackupException::class.java) { BackupManager.import(file, "secret2") }
        assertThrows(BackupException::class.java) { BackupManager.import(file + 0, "secret1") }
        assertThrows(BackupException::class.java) { BackupManager.import(file.copyOf(file.size - 1), "secret1") }
        assertThrows(BackupException::class.java) { BackupManager.import(ByteArray(5), "secret1") }
    }

    @Test
    fun doesNotReadAWholeForeignFile() {
        val endless = object : InputStream() {
            override fun read() = 7
        }
        val read = BackupManager.read(endless)
        assertTrue(read.size < 100_000)
        assertFalse(BackupManager.isMyCardFile(read))
    }
}
