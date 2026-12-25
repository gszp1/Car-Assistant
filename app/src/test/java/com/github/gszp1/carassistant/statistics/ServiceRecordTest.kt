package com.github.gszp1.carassistant.statistics

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

private val OilChangedOn = LocalDate.of(2026, 9, 14)
private val InspectedOn = LocalDate.of(2026, 4, 2)

class ServiceRecordTest {

    @Test
    fun `finds nothing in an empty log`() {
        assertEquals(emptyMap<ServiceType, LocalDate>(), emptyList<ServiceRecord>().latestByType())
    }

    @Test
    fun `reports the day of each kind of job`() {
        val records = listOf(
            ServiceRecord(type = ServiceType.OIL_CHANGE, performedOn = OilChangedOn),
            ServiceRecord(type = ServiceType.INSPECTION, performedOn = InspectedOn),
        )

        assertEquals(
            mapOf(
                ServiceType.OIL_CHANGE to OilChangedOn,
                ServiceType.INSPECTION to InspectedOn,
            ),
            records.latestByType(),
        )
    }

    @Test
    fun `keeps only the most recent time a job was done`() {
        val records = listOf(
            ServiceRecord(type = ServiceType.OIL_CHANGE, performedOn = OilChangedOn),
            ServiceRecord(type = ServiceType.OIL_CHANGE, performedOn = OilChangedOn.minusYears(1)),
            ServiceRecord(type = ServiceType.OIL_CHANGE, performedOn = OilChangedOn.minusDays(40)),
        )

        assertEquals(mapOf(ServiceType.OIL_CHANGE to OilChangedOn), records.latestByType())
    }

    @Test
    fun `leaves out a job that was never logged`() {
        val records = listOf(
            ServiceRecord(type = ServiceType.OIL_CHANGE, performedOn = OilChangedOn),
        )

        assertEquals(setOf(ServiceType.OIL_CHANGE), records.latestByType().keys)
    }

    @Test
    fun `spells out the day a job was done`() {
        assertEquals("14 Sep 2026", formatDay(OilChangedOn))
        assertEquals(UnknownValue, formatDay(null))
    }
}
