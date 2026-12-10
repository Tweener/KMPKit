package com.tweener.kmpkit.formatter

import kotlin.test.Test
import kotlin.test.assertEquals

class AmountAbbreviationTest {

    @Test
    fun noAbbreviationLeavesTheAmountUntouched() {
        assertEquals("0,58 €", insertAbbreviationInFormattedCurrency("0,58 €", ""))
        assertEquals("$0.58", insertAbbreviationInFormattedCurrency("$0.58", ""))
    }

    @Test
    fun abbreviationFollowsTheNumberWhenTheSymbolComesFirst() {
        assertEquals("$1.23K", insertAbbreviationInFormattedCurrency("$1.23", "K"))
        assertEquals("-$1.23K", insertAbbreviationInFormattedCurrency("-$1.23", "K"))
        assertEquals("€ 1,23K", insertAbbreviationInFormattedCurrency("€ 1,23", "K"))
    }

    @Test
    fun abbreviationGoesBeforeTheSymbolWhenTheSymbolComesLast() {
        assertEquals("1,23 k €", insertAbbreviationInFormattedCurrency("1,23 €", " k"))
        assertEquals("-1,23 k €", insertAbbreviationInFormattedCurrency("-1,23 €", " k"))
    }

    @Test
    fun anAmountWithoutDigitsIsReturnedAsIs() {
        assertEquals("", insertAbbreviationInFormattedCurrency("", "K"))
        assertEquals("", insertAbbreviationInFormattedCurrency("", ""))
        assertEquals("n/a", insertAbbreviationInFormattedCurrency("n/a", ""))
    }

    @Test
    fun englishUsesCldrLetters() {
        assertEquals(Pair(999.0, ""), abbreviateAmount(999.0, "en"))
        assertEquals(Pair(1.5, "K"), abbreviateAmount(1_500.0, "en"))
        assertEquals(Pair(2.5, "M"), abbreviateAmount(2_500_000.0, "en"))
        assertEquals(Pair(3.0, "B"), abbreviateAmount(3_000_000_000.0, "en"))
        assertEquals(Pair(-1.5, "K"), abbreviateAmount(-1_500.0, "en"))
    }

    @Test
    fun eachLanguageUsesItsOwnLetters() {
        assertEquals(Pair(1.5, " k"), abbreviateAmount(1_500.0, "fr"))
        assertEquals(Pair(3.0, " Md"), abbreviateAmount(3_000_000_000.0, "fr-FR"))
        assertEquals(Pair(1.5, " mil"), abbreviateAmount(1_500.0, "es_ES"))
        assertEquals(Pair(2.5, " Mio."), abbreviateAmount(2_500_000.0, "DE"))
        assertEquals(Pair(1.5, "K"), abbreviateAmount(1_500.0, "it"))
        assertEquals(Pair(2.5, " mi"), abbreviateAmount(2_500_000.0, "pt-BR"))
        assertEquals(Pair(3.0, " mld."), abbreviateAmount(3_000_000_000.0, "nl"))
    }

    @Test
    fun germanKeepsThousandsWhole() {
        assertEquals(Pair(1_500.0, ""), abbreviateAmount(1_500.0, "de"))
    }

    @Test
    fun spanishCountsBillionsInMillions() {
        assertEquals(Pair(1_500.0, " M"), abbreviateAmount(1_500_000_000.0, "es"))
    }

    @Test
    fun anUnknownLanguageReadsAsEnglish() {
        assertEquals(Pair(1.5, "K"), abbreviateAmount(1_500.0, "sv"))
        assertEquals(Pair(1.5, "K"), abbreviateAmount(1_500.0, ""))
    }
}
