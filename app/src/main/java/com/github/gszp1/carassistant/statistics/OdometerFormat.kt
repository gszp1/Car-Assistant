package com.github.gszp1.carassistant.statistics

import java.util.Locale
import kotlin.math.roundToInt

private const val GroupedFormat = "%,d"

internal fun formatKilometers(kilometers: Int?): String =
    kilometers?.let { "${grouped(it)} km" } ?: UnknownValue

internal fun formatDistancePerDay(kilometers: Double?): String =
    kilometers?.let { "${grouped(it.roundToInt())} km/day" } ?: UnknownValue

internal fun parseKilometers(text: String): Int? =
    text.filterNot(Char::isWhitespace).toIntOrNull()?.takeIf { kilometers -> kilometers >= 0 }

private fun grouped(value: Int): String = String.format(Locale.ROOT, GroupedFormat, value)
