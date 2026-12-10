package com.tweener.kmpkit.formatter

import kotlin.math.abs

/**
 * @author Vivien Mahe
 * @since 17/12/2024
 */

fun formatAmount(value: Double, currency: String, localeLanguage: String, showDecimals: Boolean = true, useAbbreviation: Boolean = false): String {
    // Abbreviate the number if needed
    val (abbreviatedValue, suffix) = when (useAbbreviation) {
        true -> abbreviateAmount(value = value, localeLanguage = localeLanguage)
        false -> Pair(value, "")
    }

    // Call the actual platform-specific implementation to format the value with the currency
    val formattedValue = getFormattedAmount(value = abbreviatedValue, currency = currency, localeLanguage = localeLanguage, showDecimals = showDecimals)

    // Insert the abbreviation at the correct position in the formatted value
    return insertAbbreviationInFormattedCurrency(formattedValue, suffix)
}

/**
 * Platform-specific implementation that formats [value] as a currency string.
 *
 * @param value The numeric amount to format.
 * @param currency The ISO 4217 currency code (e.g., "USD", "EUR").
 * @param localeLanguage The BCP 47 language tag used to determine locale-specific formatting (e.g., "en-US", "fr-FR").
 * @param showDecimals Whether to include decimal digits in the formatted output. Defaults to `true`.
 * @return A locale- and currency-aware formatted string (e.g., "$1,234.56" or "1 234,56 €").
 */
internal expect fun getFormattedAmount(value: Double, currency: String, localeLanguage: String, showDecimals: Boolean = true): String

/**
 * One step of a language's short amounts: amounts of at least [size] are divided by [divisor] and followed by [suffix].
 */
private class CompactUnit(val size: Double, val divisor: Double, val suffix: String) {
    constructor(size: Double, suffix: String) : this(size = size, divisor = size, suffix = suffix)
}

private const val NBSP = "\u00A0"
private const val THOUSAND = 1_000.0
private const val MILLION = 1_000_000.0
private const val BILLION = 1_000_000_000.0

/**
 * Each language's short currency amounts, largest first, from Unicode CLDR 49 (currencyFormats short, cldr-json `cldr-numbers-full`).
 * The suffix carries the space CLDR puts before it: French writes "1,2 k €", English "$1.2K". German does not shorten thousands and
 * Spanish counts billions in millions ("1500 M €"). Any other language reads as English.
 */
private val compactUnitsByLanguage: Map<String, List<CompactUnit>> = mapOf(
    "en" to listOf(CompactUnit(BILLION, "B"), CompactUnit(MILLION, "M"), CompactUnit(THOUSAND, "K")),
    "fr" to listOf(CompactUnit(BILLION, "${NBSP}Md"), CompactUnit(MILLION, "${NBSP}M"), CompactUnit(THOUSAND, "${NBSP}k")),
    "es" to listOf(CompactUnit(size = BILLION, divisor = MILLION, suffix = "${NBSP}M"), CompactUnit(MILLION, "${NBSP}M"), CompactUnit(THOUSAND, "${NBSP}mil")),
    "de" to listOf(CompactUnit(BILLION, "${NBSP}Mrd."), CompactUnit(MILLION, "${NBSP}Mio.")),
    "it" to listOf(CompactUnit(BILLION, "${NBSP}Mld"), CompactUnit(MILLION, "${NBSP}Mln"), CompactUnit(THOUSAND, "K")),
    "pt" to listOf(CompactUnit(BILLION, "${NBSP}bi"), CompactUnit(MILLION, "${NBSP}mi"), CompactUnit(THOUSAND, "${NBSP}mil")),
    "nl" to listOf(CompactUnit(BILLION, "${NBSP}mld."), CompactUnit(MILLION, "${NBSP}mln."), CompactUnit(THOUSAND, "K")),
)

/**
 * Returns the amount shortened for [localeLanguage] (a language or a tag like "fr-FR") and the suffix that follows it, or [value] and an
 * empty suffix when it is too small to shorten. Negative amounts are shortened like positive ones.
 */
internal fun abbreviateAmount(value: Double, localeLanguage: String): Pair<Double, String> {
    val language = localeLanguage.substringBefore('-').substringBefore('_').lowercase()
    val units = compactUnitsByLanguage[language] ?: compactUnitsByLanguage.getValue("en")
    val unit = units.firstOrNull { abs(value) >= it.size } ?: return Pair(value, "")

    return Pair(value / unit.divisor, unit.suffix)
}

/**
 * Inserts [abbreviation] right after the last digit of [formattedCurrency], so it sits next to the number wherever the locale puts the
 * currency symbol: "$1.23" -> "$1.23K", "1,23 €" -> "1,23 k €", "-1,23 €" -> "-1,23 k €", "€ 1,23" -> "€ 1,23K".
 * Returns [formattedCurrency] unchanged when [abbreviation] is empty or it holds no digit.
 */
internal fun insertAbbreviationInFormattedCurrency(formattedCurrency: String, abbreviation: String): String {
    val lastDigitIndex = formattedCurrency.indexOfLast { it.isDigit() }
    if (abbreviation.isEmpty() || lastDigitIndex == -1) return formattedCurrency

    return formattedCurrency.substring(0, lastDigitIndex + 1) + abbreviation + formattedCurrency.substring(lastDigitIndex + 1)
}
