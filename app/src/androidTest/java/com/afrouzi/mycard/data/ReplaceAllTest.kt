package com.afrouzi.mycard.data

import android.database.sqlite.SQLiteException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afrouzi.mycard.data.db.AppDatabase
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

/** Uses an in-memory database, so it never touches the cards saved on the device. */
@RunWith(AndroidJUnit4::class)
class ReplaceAllTest {
    private val db = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        AppDatabase::class.java,
    ).build()
    private val repository = CardRepository(db.cardDao())

    private fun card(id: String) =
        BankCard(id = id, ownerType = CardOwnerType.MINE, cardNumber = id)

    @After
    fun close() = db.close()

    @Test
    fun replacesEveryCard() = runBlocking {
        db.cardDao().upsertAll(listOf(card("old1"), card("old2")))
        repository.replaceAll(listOf(card("new")))
        assertEquals(listOf("new"), repository.getAll().map { it.id })
    }

    @Test
    fun failedRestoreKeepsThePreviousCards() = runBlocking {
        db.cardDao().upsertAll(listOf(card("old1"), card("old2")))
        db.openHelper.writableDatabase.execSQL(
            "CREATE TRIGGER reject BEFORE INSERT ON cards WHEN NEW.id = 'bad' " +
                "BEGIN SELECT RAISE(ABORT, 'rejected'); END",
        )
        try {
            repository.replaceAll(listOf(card("new"), card("bad")))
            fail("The insert should have been rejected")
        } catch (_: SQLiteException) {
        }
        assertEquals(setOf("old1", "old2"), repository.getAll().map { it.id }.toSet())
    }
}
