package com.tweener.kmpkit.formatter

import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.Foundation.NSNumberFormatterRoundHalfUp

/**
 * @author Vivien Mahe
 * @since 17/12/2024
 */

internal actual fun getFormattedAmount(value: Double, currency: String, localeLanguage: String, showDecimals: Boolean): String {
    val currencyFormatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterCurrencyStyle
        currencyCode = currency
        locale = NSLocale(localeLanguage)
        minimumFractionDigits = if (showDecimals) 2u else 0u
        maximumFractionDigits = if (showDecimals) 2u else 0u
        roundingMode = NSNumberFormatterRoundHalfUp
    }

    return currencyFormatter.stringFromNumber(NSNumber(value)) ?: ""
}
