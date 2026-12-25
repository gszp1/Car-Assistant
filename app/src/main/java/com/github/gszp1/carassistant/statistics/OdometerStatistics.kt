package com.github.gszp1.carassistant.statistics

import androidx.compose.runtime.Immutable
import java.time.temporal.ChronoUnit

@Immutable
data class OdometerStatistics(
    val readingCount: Int,
    val currentKilometers: Int?,
    val distanceLogged: Int?,
    val sinceLastReading: Int?,
    val averagePerDay: Double?,
) {
    companion object {
        val Empty = OdometerStatistics(
            readingCount = 0,
            currentKilometers = null,
            distanceLogged = null,
            sinceLastReading = null,
            averagePerDay = null,
        )
    }
}

fun List<OdometerReading>.odometerStatistics(): OdometerStatistics {
    if (isEmpty()) return OdometerStatistics.Empty

    val byDay = sortedWith(compareBy(OdometerReading::readOn, OdometerReading::kilometers))
    val oldest = byDay.first()
    val latest = byDay.last()
    val previous = byDay.getOrNull(byDay.lastIndex - 1)
    val loggedDays = ChronoUnit.DAYS.between(oldest.readOn, latest.readOn)

    return OdometerStatistics(
        readingCount = size,
        currentKilometers = latest.kilometers,
        distanceLogged = if (previous != null) latest.kilometers - oldest.kilometers else null,
        sinceLastReading = previous?.let { latest.kilometers - it.kilometers },
        averagePerDay = if (loggedDays > 0) {
            (latest.kilometers - oldest.kilometers) / loggedDays.toDouble()
        } else {
            null
        },
    )
}
