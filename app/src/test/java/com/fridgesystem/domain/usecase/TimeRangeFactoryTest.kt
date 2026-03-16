package com.fridgesystem.domain.usecase

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeRangeFactoryTest {
    private val factory = TimeRangeFactory()

    @Test
    fun `today covers a single day window`() {
        val range = factory.today(LocalDate.of(2026, 3, 15))
        assertTrue(range.start != null)
        assertTrue(range.end != null)
        assertEquals(86_399_999L, range.end!! - range.start!!)
    }

    @Test
    fun `week starts on monday`() {
        val range = factory.thisWeek(LocalDate.of(2026, 3, 15))
        assertTrue(range.start != null)
        assertTrue(range.end != null)
        assertEquals(604_799_999L, range.end!! - range.start!!)
    }
}
