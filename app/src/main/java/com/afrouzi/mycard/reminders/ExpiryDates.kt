package com.afrouzi.mycard.reminders

import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import com.afrouzi.mycard.util.CardFormat
import java.time.YearMonth

internal object ExpiryDates {
    fun yearMonth(card: BankCard): YearMonth? {
        if (card.ownerType != CardOwnerType.MINE) return null
        val month = CardFormat.onlyDigits(card.expiryMonth).toIntOrNull() ?: return null
        val year = CardFormat.onlyDigits(card.expiryYear).toIntOrNull() ?: return null
        if (month !in 1..12) return null
        return if (year >= 20) {
            YearMonth.of(2000 + year, month)
        } else {
            val (gy, gm, _) = jalaliToGregorian(1400 + year, month, 1)
            YearMonth.of(gy, gm)
        }
    }

    fun monthsUntilExpiry(card: BankCard, now: YearMonth = YearMonth.now()): Int? {
        val expiry = yearMonth(card) ?: return null
        return (expiry.year * 12 + expiry.monthValue) - (now.year * 12 + now.monthValue)
    }

    fun last4(card: BankCard): String {
        val digits = CardFormat.onlyDigits(card.cardNumber)
        return digits.takeLast(4).ifBlank { "----" }
    }

    private fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val jDaysInMonth = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)
        var jy0 = jy - 979
        var jm0 = jm - 1
        var jd0 = jd - 1
        var jDayNo = 365 * jy0 + (jy0 / 33) * 8 + ((jy0 % 33) + 3) / 4
        for (i in 0 until jm0) jDayNo += jDaysInMonth[i]
        jDayNo += jd0
        var gDayNo = jDayNo + 79
        var gy = 1600 + 400 * (gDayNo / 146097)
        gDayNo %= 146097
        var leap = true
        if (gDayNo >= 36525) {
            gDayNo--
            gy += 100 * (gDayNo / 36524)
            gDayNo %= 36524
            if (gDayNo >= 365) gDayNo++ else leap = false
        }
        gy += 4 * (gDayNo / 1461)
        gDayNo %= 1461
        if (gDayNo >= 366) {
            leap = false
            gDayNo--
            gy += gDayNo / 365
            gDayNo %= 365
        }
        val mdays = intArrayOf(31, if (leap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var i = 0
        while (i < 12 && gDayNo >= mdays[i]) {
            gDayNo -= mdays[i]
            i++
        }
        return Triple(gy, i + 1, gDayNo + 1)
    }
}
