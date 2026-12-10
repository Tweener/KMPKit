package com.tweener.kmpkit.formatter

import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * @author Vivien Mahe
 * @since 17/12/2024
 */

internal actual fun getFormattedAmount(value: Double, currency: String, localeLanguage: String, showDecimals: Boolean): String {
    val numberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag(localeLanguage)).apply {
        this.currency = Currency.getInstance(currency)
        roundingMode = RoundingMode.HALF_UP
        if (showDecimals.not()) maximumFractionDigits = 0
        if (showDecimals.not()) minimumFractionDigits = 0
    }

    return numberFormat.format(value)
}
