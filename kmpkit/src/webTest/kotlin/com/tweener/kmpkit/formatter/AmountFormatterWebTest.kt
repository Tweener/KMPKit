package com.tweener.kmpkit.formatter

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Runs [formatAmount] through the browser's `Intl.NumberFormat`, which puts a no-break space (U+00A0) between a French amount and "€".
 */
class AmountFormatterWebTest {

    @Test
    fun englishAmount() {
        assertEquals("$0.58", formatAmount(value = 0.58, currency = "USD", localeLanguage = "en"))
        assertEquals("$1.23K", formatAmount(value = 1_234.0, currency = "USD", localeLanguage = "en", useAbbreviation = true))
    }

    @Test
    fun frenchAmount() {
        assertEquals("0,58 €", formatAmount(value = 0.58, currency = "EUR", localeLanguage = "fr-FR"))
        assertEquals("1,23 k €", formatAmount(value = 1_234.0, currency = "EUR", localeLanguage = "fr", useAbbreviation = true))
    }

    @Test
    fun currencyKeepsItsOwnDecimals() {
        assertEquals("¥1,235", formatAmount(value = 1_234.5, currency = "JPY", localeLanguage = "en"))
    }

    @Test
    fun halvesRoundAwayFromZero() {
        assertEquals("$3", formatAmount(value = 2.5, currency = "USD", localeLanguage = "en", showDecimals = false))
        assertEquals("-$3", formatAmount(value = -2.5, currency = "USD", localeLanguage = "en", showDecimals = false))
    }
}
