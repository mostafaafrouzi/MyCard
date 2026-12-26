package com.afrouzi.mycard.reminders

import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpiryNoticesTest {
    private fun card(id: String, year: String = "05") =
        BankCard(id = id, ownerType = CardOwnerType.MINE, cardNumber = id, expiryMonth = "10", expiryYear = year)

    private fun keys(vararg due: Pair<BankCard, Int>) =
        due.map { (card, months) -> ExpiryNotices.keyOf(card, months) }.toSet()

    @Test
    fun ignoresCardsThatExpiredLongAgo() {
        assertFalse(ExpiryNotices.isDue(2))
        assertTrue(ExpiryNotices.isDue(1))
        assertTrue(ExpiryNotices.isDue(0))
        assertTrue(ExpiryNotices.isDue(-1))
        assertFalse(ExpiryNotices.isDue(-2))
    }

    @Test
    fun sameStageIsShownOnce() {
        val due = listOf(card("a") to 1)
        assertEquals(due, ExpiryNotices.newFirst(due, emptySet()))
        assertTrue(ExpiryNotices.newFirst(due, keys(due[0])).isEmpty())
    }

    @Test
    fun nextStageIsShownAgain() {
        val due = listOf(card("a") to 0)
        assertEquals(due, ExpiryNotices.newFirst(due, keys(card("a") to 1)))
    }

    @Test
    fun changedExpiryIsShownAgain() {
        val due = listOf(card("a", year = "06") to 1)
        assertEquals(due, ExpiryNotices.newFirst(due, keys(card("a") to 1)))
    }

    @Test
    fun newCardComesFirst() {
        val old = card("old") to 1
        val new = card("new") to 1
        assertEquals(listOf(new, old), ExpiryNotices.newFirst(listOf(old, new), keys(old)))
    }
}
