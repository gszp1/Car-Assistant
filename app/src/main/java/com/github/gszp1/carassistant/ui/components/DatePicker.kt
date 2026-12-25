package com.github.gszp1.carassistant.ui.components

import android.app.DatePickerDialog
import android.content.Context
import java.time.LocalDate

internal fun Context.pickDate(current: LocalDate?, onPicked: (LocalDate) -> Unit) {
    val start = current ?: LocalDate.now()
    DatePickerDialog(
        this,
        { _, year, month, dayOfMonth -> onPicked(LocalDate.of(year, month + 1, dayOfMonth)) },
        start.year,
        start.monthValue - 1,
        start.dayOfMonth,
    ).show()
}
