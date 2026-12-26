package com.afrouzi.mycard.reminders

import android.content.Context
import com.afrouzi.mycard.data.model.BankCard

/**
 * Each card is announced three times at most: the month before it expires, in its last month and
 * right after it has expired. The check itself runs every day.
 */
internal object ExpiryNotices {
    fun isDue(monthsLeft: Int): Boolean = monthsLeft in -1..1

    fun keyOf(card: BankCard, monthsLeft: Int): String =
        "${card.id}:${card.expiryYear}${card.expiryMonth}:$monthsLeft"

    /** All due cards with the unannounced ones first, or nothing when every one was announced. */
    fun newFirst(due: List<Pair<BankCard, Int>>, shown: Set<String>): List<Pair<BankCard, Int>> {
        val (old, new) = due.partition { (card, months) -> keyOf(card, months) in shown }
        return if (new.isEmpty()) emptyList() else new + old
    }

    class Store(context: Context) {
        private val prefs = context.getSharedPreferences("mycard_expiry_notices", Context.MODE_PRIVATE)

        fun load(): Set<String> = prefs.getStringSet(KEY, null).orEmpty()

        fun save(keys: Set<String>) = prefs.edit().putStringSet(KEY, keys).apply()
    }

    private const val KEY = "shown"
}
