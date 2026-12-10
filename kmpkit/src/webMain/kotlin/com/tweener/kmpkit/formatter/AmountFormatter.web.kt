package com.tweener.kmpkit.formatter

/**
 * @author Vivien Mahe
 * @since 17/12/2024
 */

internal actual fun getFormattedAmount(value: Double, currency: String, localeLanguage: String, showDecimals: Boolean): String =
    formatWithIntl(value = value, currency = currency, localeLanguage = localeLanguage, showDecimals = showDecimals)

/**
 * The browser's `Intl.NumberFormat`, which rounds halves away from zero (`halfExpand`) as the other platforms do. With [showDecimals],
 * the currency keeps its own number of decimals (none for JPY), as on Android and JVM.
 */
@Suppress("UNUSED_PARAMETER")
private fun formatWithIntl(value: Double, currency: String, localeLanguage: String, showDecimals: Boolean): String =
    js(
        "(new Intl.NumberFormat(localeLanguage, showDecimals ? { style: 'currency', currency: currency } : " +
            "{ style: 'currency', currency: currency, minimumFractionDigits: 0, maximumFractionDigits: 0 })).format(value)"
    )
