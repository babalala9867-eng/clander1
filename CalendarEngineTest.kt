package com.noorcalendar.app

import com.noorcalendar.app.calendar.CalendarEngine
import com.noorcalendar.app.calendar.CalendarSystem
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarEngineTest {

    @Test
    fun `2026-12-07 matches 1405-09-16 Shamsi and 1448-06-27 Qamari`() {
        val jdn = CalendarEngine.gregorianToJdn(2026, 12, 7)
        val bundle = CalendarEngine.convertFromJdn(jdn, 0)
        assertEquals(1405, bundle.shamsi.year)
        assertEquals(9, bundle.shamsi.month)
        assertEquals(16, bundle.shamsi.day)

        assertEquals(1448, bundle.qamari.year)
        assertEquals(6, bundle.qamari.month)
        assertEquals(27, bundle.qamari.day)
    }

    @Test
    fun `1000-day round trip across all three calendars`() {
        val baseJdn = CalendarEngine.gregorianToJdn(2026, 12, 7)
        for (offset in -500..500) {
            val jdn = baseJdn + offset
            val b = CalendarEngine.convertFromJdn(jdn, 0)
            assertEquals(jdn, CalendarEngine.dateToJdn(CalendarSystem.SHAMSI, b.shamsi, 0))
            assertEquals(jdn, CalendarEngine.dateToJdn(CalendarSystem.QAMARI, b.qamari, 0))
            assertEquals(jdn, CalendarEngine.dateToJdn(CalendarSystem.GREGORIAN, b.gregorian, 0))
        }
    }
}
