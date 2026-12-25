package com.github.gszp1.carassistant.statistics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OdometerFormatTest {

    @Test
    fun `groups long readings so they stay readable`() {
        assertEquals("184,320 km", formatKilometers(184_320))
        assertEquals("980 km", formatKilometers(980))
        assertEquals("42 km/day", formatDistancePerDay(41.7))
    }

    @Test
    fun `shows a placeholder when there is nothing to format`() {
        assertEquals(UnknownValue, formatKilometers(null))
        assertEquals(UnknownValue, formatDistancePerDay(null))
    }

    @Test
    fun `reads a reading typed in with grouping spaces`() {
        assertEquals(184_320, parseKilometers("184 320"))
        assertEquals(980, parseKilometers(" 980 "))
        assertEquals(0, parseKilometers("0"))
    }

    @Test
    fun `rejects anything an odometer cannot show`() {
        assertNull(parseKilometers(""))
        assertNull(parseKilometers("12.5"))
        assertNull(parseKilometers("-3"))
        assertNull(parseKilometers("abc"))
    }
}
