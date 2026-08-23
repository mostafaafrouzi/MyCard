package com.afrouzi.mycard.ui.cards

import com.afrouzi.mycard.data.bank.IranianBanks
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.util.CardFormat

data class CardFormDraft(
    val editingId: String? = null,
    val createdAt: Long = 0L,
    val sortOrder: Int = 0,
    val card1: String = "",
    val card2: String = "",
    val card3: String = "",
    val card4: String = "",
    val ownerName: String = "",
    val account: String = "",
    val sheba: String = "",
    val cvv2: String = "",
    val month: String = "",
    val year: String = "",
    val bankId: String = "unknown",
    val bankManual: Boolean = false,
) {
    companion object {
        fun from(card: BankCard?): CardFormDraft {
            if (card == null) return CardFormDraft()
            val groups = CardFormat.splitCardGroups(card.cardNumber)
            val detectedId = IranianBanks.detectFromCardNumber(card.cardNumber).id
            return CardFormDraft(
                editingId = card.id,
                createdAt = card.createdAt,
                sortOrder = card.sortOrder,
                card1 = groups[0],
                card2 = groups[1],
                card3 = groups[2],
                card4 = groups[3],
                ownerName = card.ownerName,
                account = card.accountNumber,
                sheba = CardFormat.onlyDigits(card.sheba),
                cvv2 = card.cvv2,
                month = card.expiryMonth,
                year = card.expiryYear,
                bankId = if (detectedId != "unknown") detectedId else card.bankId.ifBlank { "unknown" },
                bankManual = false,
            )
        }
    }
}
