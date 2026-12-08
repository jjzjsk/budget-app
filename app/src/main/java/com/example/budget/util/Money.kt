package com.example.budget.util

import java.math.BigDecimal
import java.math.RoundingMode

object Money {
    const val MAX_AMOUNT_CENTS = 99_999_999_99L

    fun parseToCents(input: String): Long? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        if (!trimmed.matches(Regex("^\\d{1,9}(\\.\\d{1,2})?$"))) return null
        return try {
            BigDecimal(trimmed)
                .setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2)
                .longValueExact()
        } catch (_: ArithmeticException) {
            null
        }
    }

    fun format(cents: Long): String {
        val negative = cents < 0
        val abs = kotlin.math.abs(cents)
        val yuanText = (abs / 100).toString().reversed().chunked(3).joinToString(",").reversed()
        val body = "%s.%02d".format(yuanText, abs % 100)
        return if (negative) "-$body" else body
    }

    fun formatPlain(cents: Long): String {
        val abs = kotlin.math.abs(cents)
        val sign = if (cents < 0) "-" else ""
        return "%s%d.%02d".format(sign, abs / 100, abs % 100)
    }
}
