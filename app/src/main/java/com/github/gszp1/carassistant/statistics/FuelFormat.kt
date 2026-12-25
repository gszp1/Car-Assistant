package com.github.gszp1.carassistant.statistics

import java.util.Locale

internal const val UnknownValue = "—"

private const val Currency = "zł"
private const val MoneyFormat = "%.2f"
private const val LitersFormat = "%.1f"

private const val TodayValue = "Today"
private const val OneDayValue = "1 day"

internal fun formatLiters(liters: Double): String =
    "${decimals(LitersFormat, liters).removeSuffix(".0")} l"

internal fun formatMoney(amount: Double): String = "${decimals(MoneyFormat, amount)} $Currency"

internal fun formatPricePerLiter(price: Double?): String =
    price?.let { "${decimals(MoneyFormat, it)} $Currency/l" } ?: UnknownValue

internal fun formatConsumption(litersPer100Kilometers: Double?): String =
    litersPer100Kilometers?.let { "${decimals(LitersFormat, it)} l/100 km" } ?: UnknownValue

internal fun formatCostPer100Kilometers(cost: Double?): String =
    cost?.let { "${decimals(MoneyFormat, it)} $Currency/100 km" } ?: UnknownValue

internal fun formatDaysSince(days: Long?): String = when {
    days == null -> UnknownValue
    days == 0L -> TodayValue
    days == 1L -> OneDayValue
    else -> "$days days"
}

internal fun parseAmount(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { amount -> amount > 0.0 }

private fun decimals(format: String, value: Double): String =
    String.format(Locale.ROOT, format, value)
