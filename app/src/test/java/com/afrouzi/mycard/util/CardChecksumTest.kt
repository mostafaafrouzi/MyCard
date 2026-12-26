package com.afrouzi.mycard.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardChecksumTest {
    @Test
    fun acceptsValidCardNumbers() {
        assertTrue(CardFormat.hasValidCardChecksum("4111111111111111"))
        assertTrue(CardFormat.hasValidCardChecksum("۴۱۱۱۱۱۱۱۱۱۱۱۱۱۱۱"))
    }

    @Test
    fun noticesAWrongOrSwappedDigit() {
        assertFalse(CardFormat.hasValidCardChecksum("4111111111111112"))
        assertFalse(CardFormat.hasValidCardChecksum("1411111111111111"))
    }

    @Test
    fun checksSheba() {
        // The example IBAN for Iran in the SWIFT registry.
        assertTrue(CardFormat.hasValidShebaChecksum("580540105180021273113007"))
        assertFalse(CardFormat.hasValidShebaChecksum("580540105180021273113008"))
        assertFalse(CardFormat.hasValidShebaChecksum("58054010518002127311300"))
    }
}
