package com.afrouzi.mycard.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Query("SELECT * FROM cards WHERE ownerType = :type ORDER BY sortOrder ASC, updatedAt DESC")
    fun observeByType(type: CardOwnerType): Flow<List<BankCard>>

    @Query("SELECT * FROM cards ORDER BY sortOrder ASC, updatedAt DESC")
    suspend fun getAll(): List<BankCard>

    @Query("SELECT * FROM cards WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): BankCard?

    @Query("SELECT COUNT(*) FROM cards WHERE cardNumber = :cardNumber AND id != :exceptId AND ownerType = :type")
    suspend fun countDuplicate(cardNumber: String, exceptId: String, type: CardOwnerType): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: BankCard)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(cards: List<BankCard>)

    @Update
    suspend fun update(card: BankCard)

    @Delete
    suspend fun delete(card: BankCard)

    @Query("DELETE FROM cards")
    suspend fun deleteAll()

    @Query("SELECT MAX(sortOrder) FROM cards WHERE ownerType = :type")
    suspend fun maxSortOrder(type: CardOwnerType): Int?

    @Query("UPDATE cards SET sortOrder = :order WHERE id = :id")
    suspend fun updateSortOrder(id: String, order: Int)

    /** All or nothing: if inserting fails, the previous cards stay in place. */
    @Transaction
    suspend fun replaceAll(cards: List<BankCard>) {
        deleteAll()
        upsertAll(cards)
    }

    @Transaction
    suspend fun updateSortOrders(orderedIds: List<String>) {
        orderedIds.forEachIndexed { index, id -> updateSortOrder(id, index) }
    }
}
