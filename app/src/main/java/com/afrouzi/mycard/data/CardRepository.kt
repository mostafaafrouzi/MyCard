package com.afrouzi.mycard.data

import com.afrouzi.mycard.data.bank.IranianBanks
import com.afrouzi.mycard.data.db.CardDao
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CardRepository(private val dao: CardDao) {
    fun observe(type: CardOwnerType): Flow<List<BankCard>> = dao.observeByType(type)

    suspend fun getAll(): List<BankCard> = dao.getAll()

    suspend fun get(id: String): BankCard? = dao.getById(id)

    suspend fun save(card: BankCard): Result<Unit> {
        val number = card.cardNumber
        val dup = dao.countDuplicate(number, card.id, card.ownerType)
        if (dup > 0) return Result.failure(IllegalStateException("شماره کارت تکراری است"))
        val now = System.currentTimeMillis()
        val existing = dao.getById(card.id)
        val toSave = if (existing == null) {
            val maxOrder = dao.maxSortOrder(card.ownerType) ?: -1
            card.copy(sortOrder = maxOrder + 1, updatedAt = now)
        } else {
            card.copy(sortOrder = existing.sortOrder, updatedAt = now)
        }
        dao.upsert(toSave)
        return Result.success(Unit)
    }

    suspend fun delete(card: BankCard) = dao.delete(card)

    suspend fun reorder(orderedIds: List<String>) {
        orderedIds.forEachIndexed { index, id ->
            dao.updateSortOrder(id, index)
        }
    }

    suspend fun replaceAll(cards: List<BankCard>) {
        dao.deleteAll()
        dao.upsertAll(cards)
    }

    /** Re-align stored bankId values with current BIN table (fixes legacy mis-detections). */
    suspend fun repairBankIdsFromBins(): Int {
        val all = dao.getAll()
        var repaired = 0
        all.forEach { card ->
            val detected = IranianBanks.detectFromCardNumber(card.cardNumber).id
            if (detected != "unknown" && detected != card.bankId) {
                dao.upsert(
                    card.copy(
                        bankId = detected,
                        updatedAt = System.currentTimeMillis(),
                    ),
                )
                repaired++
            }
        }
        return repaired
    }

    fun newId(): String = UUID.randomUUID().toString()
}
