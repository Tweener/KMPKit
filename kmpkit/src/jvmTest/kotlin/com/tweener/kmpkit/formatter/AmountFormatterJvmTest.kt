package com.tweener.kmpkit.formatter

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Runs [formatAmount] through the JVM's own currency formats, which put a no-break space (U+00A0) between a French amount and "€".
 */
class AmountFormatterJvmTest {

    @Test
    fun frenchAmountHasNoTrailingSpace() {
        assertEquals("0,58 €", formatAmount(value = 0.58, currency = "EUR", localeLanguage = "fr"))
        assertEquals("0,58 €", formatAmount(value = 0.58, currency = "EUR", localeLanguage = "fr", useAbbreviation = true))
    }

    @Test
    fun englishAmountIsUnchanged() {
        assertEquals("$0.58", formatAmount(value = 0.58, currency = "USD", localeLanguage = "en"))
    }

    @Test
    fun frenchAbbreviationSitsBetweenTheNumberAndTheSymbol() {
        assertEquals("1,23 k €", formatAmount(value = 1_234.0, currency = "EUR", localeLanguage = "fr", useAbbreviation = true))
        assertEquals("-1,23 k €", formatAmount(value = -1_234.0, currency = "EUR", localeLanguage = "fr", useAbbreviation = true))
    }

    @Test
    fun englishAbbreviationFollowsTheNumber() {
        assertEquals("$1.23K", formatAmount(value = 1_234.0, currency = "USD", localeLanguage = "en", useAbbreviation = true))
        assertEquals("-$2.50M", formatAmount(value = -2_500_000.0, currency = "USD", localeLanguage = "en", useAbbreviation = true))
    }

    @Test
    fun halvesRoundAwayFromZero() {
        assertEquals("$3", formatAmount(value = 2.5, currency = "USD", localeLanguage = "en", showDecimals = false))
        assertEquals("-$3", formatAmount(value = -2.5, currency = "USD", localeLanguage = "en", showDecimals = false))
        assertEquals("$3M", formatAmount(value = 2_500_000.0, currency = "USD", localeLanguage = "en", showDecimals = false, useAbbreviation = true))
    }

    @Test
    fun germanAbbreviatesMillionsOnly() {
        assertEquals("1.234,00 €", formatAmount(value = 1_234.0, currency = "EUR", localeLanguage = "de", useAbbreviation = true))
        assertEquals("2,50 Mio. €", formatAmount(value = 2_500_000.0, currency = "EUR", localeLanguage = "de", useAbbreviation = true))
    }

    @Test
    fun regionTagIsUnderstood() {
        assertEquals("1,50 €", formatAmount(value = 1.5, currency = "EUR", localeLanguage = "fr-FR"))
    }
}
