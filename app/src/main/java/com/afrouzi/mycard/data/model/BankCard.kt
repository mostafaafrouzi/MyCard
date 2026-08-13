package com.afrouzi.mycard.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CardOwnerType {
    MINE,
    OTHERS,
}

@Entity(tableName = "cards")
data class BankCard(
    @PrimaryKey val id: String,
    val ownerType: CardOwnerType,
    val cardNumber: String,
    val ownerName: String = "",
    val accountNumber: String = "",
    val sheba: String = "",
    val bankId: String = "unknown",
    val cvv2: String = "",
    val expiryMonth: String = "",
    val expiryYear: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val sortOrder: Int = 0,
)
