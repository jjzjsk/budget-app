package com.example.budget

import com.example.budget.util.DateRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class DateRangeTest {
    @Test
    fun monthRangeCoversWholeMonth() {
        val month = YearMonth.of(2026, 2)
        val start = DateRange.monthStartMillis(month)
        val end = DateRange.monthEndMillis(month)
        assertTrue("end after start", end > start)
        assertEquals(DateRange.toLocalDate(start).dayOfMonth, 1)
        assertEquals(DateRange.toLocalDate(end).monthValue, 2)
        assertEquals(DateRange.toLocalDate(end).dayOfMonth, 28)
    }

    @Test
    fun monthRangeEndsOneMillisecondBeforeNextMonth() {
        val month = YearMonth.of(2026, 3)
        val end = DateRange.monthEndMillis(month)
        val nextStart = DateRange.monthStartMillis(month.plusMonths(1))
        assertEquals(nextStart - 1, end)
    }

    @Test
    fun dayLabelsUseExpectedFormat() {
        val millis = DateRange.startOfDayMillis(java.time.LocalDate.of(2026, 12, 8))
        assertEquals("12月8日", DateRange.dayLabel(millis))
        assertEquals("2026-12-08", DateRange.fullDayLabel(millis))
    }

    @Test
    fun monthLabelUsesExpectedFormat() {
        assertEquals("2026 年 12 月", DateRange.monthLabel(YearMonth.of(2026, 12)))
    }
}
