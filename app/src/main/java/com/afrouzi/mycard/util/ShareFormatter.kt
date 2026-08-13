package com.afrouzi.mycard.util

import com.afrouzi.mycard.data.bank.IranianBanks
import com.afrouzi.mycard.data.model.BankCard

object ShareFormatter {
    fun build(card: BankCard): String {
        val lines = mutableListOf<String>()
        val number = CardFormat.onlyDigits(card.cardNumber)
        if (number.isNotEmpty()) {
            lines += "شماره کارت"
            lines += CardFormat.formatCardNumberDisplay(number)
        }
        val account = card.accountNumber.trim()
        if (account.isNotEmpty()) {
            lines += "شماره حساب"
            lines += account
        }
        val sheba = CardFormat.shebaFull(card.sheba)
        if (sheba.isNotEmpty()) {
            lines += "شماره شبا"
            lines += sheba
        }
        if (card.ownerName.isNotBlank()) {
            lines += "به نام ${card.ownerName.trim()}"
        }
        val bank = IranianBanks.findById(card.bankId)
        if (bank.id != "unknown") {
            lines += bank.nameFa
        }
        return lines.joinToString("\n")
    }
}
