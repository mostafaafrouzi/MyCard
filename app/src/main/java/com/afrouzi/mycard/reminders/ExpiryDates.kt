package com.afrouzi.mycard.reminders

import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import com.afrouzi.mycard.util.CardFormat
import java.time.LocalDate

internal object ExpiryDates {
    /**
     * Months left until the card's expiry month: 0 while that month is running, negative after it.
     *
     * Counted in the card's own calendar, because a Jalali month spans two Gregorian ones and the
     * card stays valid until the last day of the month printed on it.
     */
    fun monthsUntilExpiry(card: BankCard, today: LocalDate = LocalDate.now()): Int? {
        if (card.ownerType != CardOwnerType.MINE) return null
        val month = CardFormat.onlyDigits(card.expiryMonth).toIntOrNull() ?: return null
        val year = CardFormat.onlyDigits(card.expiryYear).toIntOrNull() ?: return null
        if (month !in 1..12 || year !in 0..99) return null
        return when (year) {
            in 0..19 -> monthIndex(1400 + year, month) - jalaliMonthIndex(today)
            in 90..99 -> monthIndex(1300 + year, month) - jalaliMonthIndex(today)
            else -> monthIndex(2000 + year, month) - monthIndex(today.year, today.monthValue)
        }
    }

    fun last4(card: BankCard): String {
        val digits = CardFormat.onlyDigits(card.cardNumber)
        return digits.takeLast(4).ifBlank { "----" }
    }

    private fun monthIndex(year: Int, month: Int): Int = year * 12 + month

    private fun jalaliMonthIndex(date: LocalDate): Int {
        val (year, month) = gregorianToJalali(date)
        return monthIndex(year, month)
    }

    /** Returns Jalali year, month and day. */
    fun gregorianToJalali(date: LocalDate): Triple<Int, Int, Int> {
        val daysBeforeMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy = date.year
        val leapYear = if (date.monthValue > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + (leapYear + 3) / 4 - (leapYear + 99) / 100 +
            (leapYear + 399) / 400 + date.dayOfMonth + daysBeforeMonth[date.monthValue - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        return if (days < 186) {
            Triple(jy, 1 + days / 31, 1 + days % 31)
        } else {
            Triple(jy, 7 + (days - 186) / 30, 1 + (days - 186) % 30)
        }
    }
}
