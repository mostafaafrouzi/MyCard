package com.afrouzi.mycard.data

import com.afrouzi.mycard.data.bank.IranianBanks
import com.afrouzi.mycard.data.db.CardDao
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import com.afrouzi.mycard.ui.cards.CardFormDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManualBankChoiceTest {
    private val karafarinNumber = "6274881234567890"

    private fun card(bankId: String, number: String = karafarinNumber) =
        BankCard(id = bankId, ownerType = CardOwnerType.MINE, cardNumber = number, bankId = bankId)

    @Test
    fun manualOnlyBankWinsOverTheBin() {
        listOf("hibank", "digipay", "bankino", "banket", "metabank", "wallgold").forEach {
            assertEquals(it, IranianBanks.resolve(karafarinNumber, it).id)
        }
    }

    @Test
    fun otherStoredBanksStillFollowTheBin() {
        assertEquals("karafarin", IranianBanks.resolve(karafarinNumber, "mellat").id)
        assertEquals("karafarin", IranianBanks.resolve(karafarinNumber, "unknown").id)
        assertEquals("mellat", IranianBanks.resolve("1234567890123456", "mellat").id)
        assertEquals("unknown", IranianBanks.resolve("1234567890123456", "").id)
    }

    @Test
    fun editingKeepsTheManualChoice() {
        val manual = CardFormDraft.from(card("hibank"))
        assertEquals("hibank", manual.bankId)
        assertTrue(manual.bankManual)
        assertFalse(CardFormDraft.from(card("karafarin")).bankManual)
    }

    @Test
    fun startupRepairKeepsManualChoicesAndFixesWrongOnes() = runBlocking {
        val dao = FakeDao(card("hibank"), card("mellat"))
        assertEquals(1, CardRepository(dao).repairBankIdsFromBins())
        assertEquals("hibank", dao.cards.getValue("hibank").bankId)
        assertEquals("karafarin", dao.cards.getValue("mellat").bankId)
    }

    private class FakeDao(vararg initial: BankCard) : CardDao {
        val cards = initial.associateBy { it.id }.toMutableMap()
        override fun observeByType(type: CardOwnerType): Flow<List<BankCard>> = flowOf(cards.values.toList())
        override suspend fun getAll() = cards.values.toList()
        override suspend fun getById(id: String) = cards[id]
        override suspend fun countDuplicate(cardNumber: String, exceptId: String, type: CardOwnerType) = 0
        override suspend fun upsert(card: BankCard) { cards[card.id] = card }
        override suspend fun upsertAll(cards: List<BankCard>) = cards.forEach { upsert(it) }
        override suspend fun update(card: BankCard) = upsert(card)
        override suspend fun delete(card: BankCard) { cards.remove(card.id) }
        override suspend fun deleteAll() = cards.clear()
        override suspend fun maxSortOrder(type: CardOwnerType): Int? = null
        override suspend fun updateSortOrder(id: String, order: Int) = Unit
    }
}
