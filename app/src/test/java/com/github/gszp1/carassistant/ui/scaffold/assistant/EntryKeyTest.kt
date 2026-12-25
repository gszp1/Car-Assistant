package com.github.gszp1.carassistant.ui.scaffold.assistant

import org.junit.Assert.assertEquals
import org.junit.Test

class EntryKeyTest {

    private val picked = setOf(
        EntryKey(EntryKind.REFUEL, 3),
        EntryKey(EntryKind.REFUEL, 7),
        EntryKey(EntryKind.SERVICE, 3),
        EntryKey(EntryKind.READING, 11),
    )

    @Test
    fun `splits a mixed selection per log`() {
        assertEquals(listOf(3, 7), picked.idsOf(EntryKind.REFUEL).sorted())
        assertEquals(listOf(3), picked.idsOf(EntryKind.SERVICE))
        assertEquals(listOf(11), picked.idsOf(EntryKind.READING))
    }

    @Test
    fun `tells apart rows that share an identifier across logs`() {
        assertEquals(1, picked.idsOf(EntryKind.SERVICE).size)
    }

    @Test
    fun `finds nothing for a log with no rows picked`() {
        assertEquals(
            emptyList<Int>(),
            setOf(EntryKey(EntryKind.REFUEL, 1)).idsOf(EntryKind.READING),
        )
    }
}
