package com.afrouzi.mycard.util

import com.afrouzi.mycard.data.prefs.DigitStyle

/**
 * Display-only helper. Stored/copied/shared values stay ASCII 0-9.
 * Persian digits are rendered by FaNum fonts (glyph remap of 0-9).
 * Unicode substitution is only a last-resort fallback.
 */
object DigitDisplay {
    private val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun forDisplay(text: String, style: DigitStyle, useUnicodeFallback: Boolean = false): String {
        if (style == DigitStyle.ENGLISH || !useUnicodeFallback) return text
        return buildString(text.length) {
            text.forEach { ch ->
                append(if (ch in '0'..'9') persian[ch - '0'] else ch)
            }
        }
    }
}
