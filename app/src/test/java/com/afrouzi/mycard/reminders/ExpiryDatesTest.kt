package com.afrouzi.mycard.reminders

import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ExpiryDatesTest {
    private fun months(year: String, month: String, today: String, type: CardOwnerType = CardOwnerType.MINE) =
        ExpiryDates.monthsUntilExpiry(
            BankCard(id = "1", ownerType = type, cardNumber = "", expiryYear = year, expiryMonth = month),
            LocalDate.parse(today),
        )

    @Test
    fun convertsKnownDates() {
        assertEquals(Triple(1400, 1, 1), ExpiryDates.gregorianToJalali(LocalDate.of(2021, 3, 21)))
        assertEquals(Triple(1403, 12, 30), ExpiryDates.gregorianToJalali(LocalDate.of(2025, 3, 20)))
        assertEquals(Triple(1404, 1, 1), ExpiryDates.gregorianToJalali(LocalDate.of(2025, 3, 21)))
        assertEquals(Triple(1357, 11, 22), ExpiryDates.gregorianToJalali(LocalDate.of(1979, 2, 11)))
        assertEquals(Triple(1408, 5, 31), ExpiryDates.gregorianToJalali(LocalDate.of(2029, 8, 21)))
        assertEquals(Triple(1408, 6, 1), ExpiryDates.gregorianToJalali(LocalDate.of(2029, 8, 22)))
    }

    @Test
    fun jalaliCardIsValidUntilTheLastDayOfItsMonth() {
        assertEquals(1, months("08", "05", "2029-07-21"))
        assertEquals(0, months("08", "05", "2029-07-22"))
        assertEquals(0, months("08", "05", "2029-08-01"))
        assertEquals(0, months("08", "05", "2029-08-21"))
        assertEquals(-1, months("08", "05", "2029-08-22"))
    }

    @Test
    fun yearsInThe1390sAreInThePast() {
        assertEquals(-1, months("99", "12", "2021-03-21"))
    }

    @Test
    fun gregorianCardUsesGregorianMonths() {
        assertEquals(0, months("28", "08", "2028-08-31"))
        assertEquals(-1, months("28", "08", "2028-09-01"))
    }

    @Test
    fun ignoresIncompleteDatesAndOtherPeoplesCards() {
        assertNull(months("", "05", "2029-08-01"))
        assertNull(months("08", "13", "2029-08-01"))
        assertNull(months("08", "05", "2029-08-01", CardOwnerType.OTHERS))
    }
}
