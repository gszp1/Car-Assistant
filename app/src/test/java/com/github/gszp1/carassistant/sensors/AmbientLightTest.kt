package com.github.gszp1.carassistant.sensors

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val DarkLux = 2f
private const val DimLux = 25f
private const val BrightLux = 500f

class AmbientLightTest {

    @Test
    fun `recognises dark and bright surroundings`() {
        assertTrue(isDark(DarkLux, wasDark = false))
        assertFalse(isDark(BrightLux, wasDark = true))
    }

    @Test
    fun `dim light keeps the previous state`() {
        assertTrue(isDark(DimLux, wasDark = true))
        assertFalse(isDark(DimLux, wasDark = false))
    }

    @Test
    fun `reports the first reading without waiting`() = runBlocking {
        assertTrue(flowOf(DarkLux).toDarkSurroundings(settleDurationMillis = Long.MAX_VALUE).first())
    }

    @Test
    fun `reports a change that lasts`() = runBlocking {
        val illuminance = flow {
            emit(BrightLux)
            delay(50)
            emit(DarkLux)
        }

        assertEquals(listOf(false, true), illuminance.toDarkSurroundings(settleDurationMillis = 50).toList())
    }

    @Test
    fun `ignores a brief shadow`() = runBlocking {
        val illuminance = flow {
            emit(BrightLux)
            delay(50)
            emit(DarkLux)
            delay(50)
            emit(BrightLux)
        }

        assertFalse(illuminance.toDarkSurroundings(settleDurationMillis = 1_000).toList().contains(true))
    }
}
