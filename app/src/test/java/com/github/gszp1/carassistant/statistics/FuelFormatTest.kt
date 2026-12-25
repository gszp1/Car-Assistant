package com.github.gszp1.carassistant.statistics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FuelFormatTest {

    @Test
    fun `drops a trailing zero from whole litres`() {
        assertEquals("45 l", formatLiters(45.0))
        assertEquals("41.5 l", formatLiters(41.47))
    }

    @Test
    fun `keeps both decimals on money`() {
        assertEquals("287.40 zł", formatMoney(287.4))
        assertEquals("6.19 zł/l", formatPricePerLiter(6.19))
    }

    @Test
    fun `spells out how long ago the last refuelling was`() {
        assertEquals("Today", formatDaysSince(0))
        assertEquals("1 day", formatDaysSince(1))
        assertEquals("12 days", formatDaysSince(12))
    }

    @Test
    fun `reads amounts typed with either decimal separator`() {
        assertEquals(41.5, parseAmount("41,5")!!, 0.001)
        assertEquals(41.5, parseAmount(" 41.5 ")!!, 0.001)
        assertEquals(6.0, parseAmount("6")!!, 0.001)
    }

    @Test
    fun `rejects amounts that cannot be charged for`() {
        assertNull(parseAmount(""))
        assertNull(parseAmount("abc"))
        assertNull(parseAmount("0"))
        assertNull(parseAmount("-3"))
    }

    @Test
    fun `shows a placeholder when there is nothing to format`() {
        assertEquals(UnknownValue, formatDaysSince(null))
        assertEquals(UnknownValue, formatPricePerLiter(null))
    }
}
