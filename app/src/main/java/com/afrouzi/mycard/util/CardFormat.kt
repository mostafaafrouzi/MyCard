package com.afrouzi.mycard.util

object CardFormat {
    fun onlyDigits(input: String): String = buildString {
        input.forEach { ch ->
            when (ch) {
                in '0'..'9' -> append(ch)
                in '۰'..'۹' -> append('0' + (ch - '۰'))
                in '٠'..'٩' -> append('0' + (ch - '٠'))
            }
        }
    }

    fun formatCardNumberDisplay(digits: String): String {
        val d = onlyDigits(digits).take(16)
        return d.chunked(4).joinToString("-")
    }

    fun normalizeSheba(input: String): String {
        val cleaned = input.trim().uppercase().replace(" ", "")
        val body = if (cleaned.startsWith("IR")) cleaned.drop(2) else cleaned
        return onlyDigits(body).take(24)
    }

    fun shebaFull(bodyDigits: String): String {
        val d = onlyDigits(bodyDigits).take(24)
        return if (d.isEmpty()) "" else "IR$d"
    }

    fun isValidCardNumber(digits: String): Boolean = onlyDigits(digits).length == 16

    /** Luhn check. Used to warn about typos, not to reject: some issuers may not follow it. */
    fun hasValidCardChecksum(digits: String): Boolean {
        val sum = onlyDigits(digits).reversed().mapIndexed { index, ch ->
            val digit = ch - '0'
            if (index % 2 == 0) digit else (digit * 2).let { if (it > 9) it - 9 else it }
        }.sum()
        return sum % 10 == 0
    }

    /** IBAN mod-97 check for the 24 digits after "IR" (I = 18, R = 27). */
    fun hasValidShebaChecksum(digits: String): Boolean {
        val d = onlyDigits(digits)
        if (d.length != 24) return false
        return (d.drop(2) + "1827" + d.take(2)).fold(0) { rest, ch -> (rest * 10 + (ch - '0')) % 97 } == 1
    }

    fun isValidShebaBody(digits: String): Boolean {
        val d = onlyDigits(digits)
        return d.isEmpty() || d.length == 24
    }

    fun isValidCvv(cvv: String): Boolean {
        val d = onlyDigits(cvv)
        return d.isEmpty() || d.length in 3..4
    }

    fun isValidExpiryMonth(month: String): Boolean {
        val d = onlyDigits(month)
        if (d.isEmpty()) return true
        if (d.length !in 1..2) return false
        val m = d.toIntOrNull() ?: return false
        return m in 1..12
    }

    fun isValidExpiryYear(year: String): Boolean {
        val d = onlyDigits(year)
        return d.isEmpty() || d.length == 2
    }

    fun isExpiryPairComplete(month: String, year: String): Boolean {
        val m = onlyDigits(month)
        val y = onlyDigits(year)
        return (m.isEmpty() && y.isEmpty()) || (m.isNotEmpty() && y.isNotEmpty())
    }

    fun sanitizeMonthInput(incoming: String): String {
        val d = onlyDigits(incoming).take(2)
        if (d.isEmpty()) return ""
        if (d.length == 1) return d
        val n = d.toIntOrNull() ?: return d.dropLast(1)
        return if (n in 1..12) d else d.dropLast(1)
    }

    fun normalizeMonth(month: String): String {
        val d = onlyDigits(month)
        if (d.isEmpty()) return ""
        val n = d.toIntOrNull() ?: return d.take(2)
        if (n !in 1..12) return ""
        return n.toString().padStart(2, '0')
    }

    fun normalizeAccount(input: String): String = buildString {
        input.forEach { ch ->
            when (ch) {
                in '0'..'9' -> append(ch)
                in '۰'..'۹' -> append('0' + (ch - '۰'))
                in '٠'..'٩' -> append('0' + (ch - '٠'))
                '.' -> append('.')
            }
        }
    }.take(40)

    fun splitCardGroups(digits: String): List<String> {
        val d = onlyDigits(digits).take(16)
        return listOf(
            d.take(4),
            d.drop(4).take(4),
            d.drop(8).take(4),
            d.drop(12).take(4),
        )
    }
}
