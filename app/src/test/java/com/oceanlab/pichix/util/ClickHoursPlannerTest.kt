package com.oceanlab.pichix.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ClickHoursPlannerTest {

    @Test
    fun fewAccepts_alwaysClick() {
        val now = ts(2026, Calendar.NOVEMBER, 6, 12, 0)
        val plan = ClickHoursPlanner.compute(
            acceptAtMs = listOf(ts(2026, Calendar.NOVEMBER, 5, 4, 10)),
            nowMs = now,
            params = ClickHoursPlanner.Params(minAccepts = 10),
        )
        assertTrue(plan.alwaysClick)
        assertEquals("few_data", plan.reason)
        assertTrue(plan.contains(now))
        assertEquals(0L, plan.millisUntilOpen(now))
    }

    @Test
    fun peakHour_getsMarginAndContains() {
        val accepts = (1..12).map { day ->
            ts(2026, Calendar.OCTOBER, day, 4, 15)
        }
        val now = ts(2026, Calendar.OCTOBER, 15, 4, 20)
        val plan = ClickHoursPlanner.compute(
            acceptAtMs = accepts,
            nowMs = now,
            params = ClickHoursPlanner.Params(marginMin = 30, ofBestPct = 50, minAccepts = 10),
        )
        assertFalse(plan.alwaysClick)
        assertTrue(plan.contains(ts(2026, Calendar.OCTOBER, 15, 3, 50)))
        assertTrue(plan.contains(ts(2026, Calendar.OCTOBER, 15, 4, 40)))
        assertFalse(plan.contains(ts(2026, Calendar.OCTOBER, 15, 12, 0)))
    }

    @Test
    fun weakHour_excludedWhenBelowPct() {
        val week = 7L * 24 * 60 * 60 * 1000
        val monday4 = ts(2026, Calendar.OCTOBER, 5, 4, 0)
        val peak = (0..3).map { monday4 + it * week }
        val weak = listOf(ts(2026, Calendar.OCTOBER, 5, 15, 0))
        val now = ts(2026, Calendar.OCTOBER, 26, 15, 10)
        val plan = ClickHoursPlanner.compute(
            acceptAtMs = peak + weak,
            nowMs = now,
            params = ClickHoursPlanner.Params(marginMin = 0, ofBestPct = 50, minAccepts = 4),
        )
        assertFalse(plan.contains(now))
        assertTrue(plan.contains(ts(2026, Calendar.OCTOBER, 26, 4, 10)))
    }

    @Test
    fun wrapMidnight_merges() {
        val mark = ClickHoursPlanner.expandHours(setOf(0, 23), marginMin = 30)
        val windows = ClickHoursPlanner.mergeMarkedMinutes(mark)
        assertEquals(1, windows.size)
        assertTrue(windows[0].contains(23 * 60 + 50))
        assertTrue(windows[0].contains(10))
        assertFalse(windows[0].contains(12 * 60))
    }

    @Test
    fun weekSchedule_mondayFirstAndMarksToday() {
        val accepts = (1..12).map { day ->
            ts(2026, Calendar.OCTOBER, day, 4, 15)
        }
        val now = ts(2026, Calendar.OCTOBER, 15, 4, 20)
        val plan = ClickHoursPlanner.compute(
            acceptAtMs = accepts,
            nowMs = now,
            params = ClickHoursPlanner.Params(marginMin = 30, ofBestPct = 50, minAccepts = 10),
        )
        val text = plan.weekScheduleText(now)
        assertTrue(text.trim().startsWith("Lun"))
        assertTrue(text.indexOf("Lun") < text.indexOf("Dom"))
        assertTrue(text.contains("Jue") && text.contains("← hoy"))
        assertTrue(text.contains("03:30–05:29"))
    }

    @Test
    fun idleDelay_caps() {
        assertEquals(0L, ClickHoursPlanner.idleDelayMs(0L))
        assertEquals(5_000L, ClickHoursPlanner.idleDelayMs(1_000L))
        assertEquals(30_000L, ClickHoursPlanner.idleDelayMs(3_600_000L))
        assertEquals(12_000L, ClickHoursPlanner.idleDelayMs(12_000L))
    }

    @Test
    fun smart_fewOffers_alwaysClick() {
        val now = ts(2026, Calendar.NOVEMBER, 6, 12, 0)
        val plan = ClickHoursPlanner.computeSmart(
            offerAtMs = listOf(ts(2026, Calendar.NOVEMBER, 5, 6, 3)),
            nowMs = now,
            params = ClickHoursPlanner.SmartParams(minOffers = 20),
        )
        assertTrue(plan.alwaysClick)
        assertTrue(plan.smart)
        assertEquals("few_data", plan.reason)
    }

    @Test
    fun smart_peakSlot_onlyThatSlotPlusLead() {
        // 4 lunes (2, 9, 16, 23 nov 2026) con 6 ofertas cada uno entre 06:00 y 06:14.
        val offers = listOf(2, 9, 16, 23).flatMap { day ->
            (0 until 6).map { i -> ts(2026, Calendar.NOVEMBER, day, 6, i * 2) }
        }
        val now = ts(2026, Calendar.NOVEMBER, 29, 12, 0)
        val plan = ClickHoursPlanner.computeSmart(
            offerAtMs = offers,
            nowMs = now,
            params = ClickHoursPlanner.SmartParams(slotMin = 15, ofBestPct = 40, minOffers = 20, leadMin = 2),
        )
        assertFalse(plan.alwaysClick)
        val monday = ts(2026, Calendar.NOVEMBER, 30, 0, 0)
        val h = 60L * 60 * 1000
        val m = 60L * 1000
        assertTrue(plan.contains(monday + 5 * h + 58 * m))
        assertTrue(plan.contains(monday + 6 * h + 14 * m))
        assertFalse(plan.contains(monday + 6 * h + 20 * m))
        assertFalse(plan.contains(monday + 12 * h))
        assertEquals(17, ClickHoursPlanner.minutesPerDay(plan.windowsByWeekday[1]))
    }

    @Test
    fun smart_otherDaysGetSmoothedSlot() {
        val offers = listOf(2, 9, 16, 23).flatMap { day ->
            (0 until 6).map { i -> ts(2026, Calendar.NOVEMBER, day, 6, i * 2) }
        }
        val now = ts(2026, Calendar.NOVEMBER, 29, 12, 0)
        val plan = ClickHoursPlanner.computeSmart(offers, now, ClickHoursPlanner.SmartParams())
        // Martes sin datos propios: hereda (suavizado) el tramo del lunes.
        assertTrue(plan.contains(ts(2026, Calendar.DECEMBER, 1, 6, 5)))
        assertFalse(plan.contains(ts(2026, Calendar.DECEMBER, 1, 9, 0)))
    }

    @Test
    fun smart_slotFiveMinutes() {
        val offers = listOf(2, 9, 16, 23).flatMap { day ->
            (0 until 6).map { ts(2026, Calendar.NOVEMBER, day, 6, 31) }
        }
        val now = ts(2026, Calendar.NOVEMBER, 29, 12, 0)
        val plan = ClickHoursPlanner.computeSmart(offers, now, ClickHoursPlanner.SmartParams(slotMin = 5, leadMin = 2))
        val win = plan.windowsByWeekday[1].single()
        assertEquals(6 * 60 + 28, win.startMin)
        assertEquals(6 * 60 + 34, win.endMin)
    }

    @Test
    fun distinctAppearances_mergesSameOfferRows() {
        val t = ts(2026, Calendar.NOVEMBER, 2, 6, 0)
        val m = 60L * 1000
        val out = ClickHoursPlanner.distinctAppearances(
            listOf(
                ClickHoursPlanner.Sighting("a", t),
                ClickHoursPlanner.Sighting("a", t + 1 * m),
                ClickHoursPlanner.Sighting("b", t + 2 * m),
                ClickHoursPlanner.Sighting("a", t + 40 * m),
            ),
        )
        assertEquals(listOf(t, t + 2 * m, t + 40 * m), out)
    }

    private fun ts(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month, day, hour, minute, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
