package com.github.gszp1.carassistant.statistics

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val DayPattern = "d MMM yyyy"

private val DayFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern(DayPattern, Locale.ENGLISH)

internal fun formatDay(day: LocalDate?): String =
    day?.format(DayFormat) ?: UnknownValue
