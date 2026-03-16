package com.fridgesystem.domain.usecase

import com.fridgesystem.domain.model.TimeRange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

class TimeRangeFactory @Inject constructor() {
    private val zoneId: ZoneId = ZoneId.systemDefault()

    fun today(now: LocalDate = LocalDate.now(zoneId)): TimeRange {
        val start = now.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = now.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        return TimeRange(start, end)
    }

    fun thisWeek(now: LocalDate = LocalDate.now(zoneId)): TimeRange {
        val weekStart = now.with(DayOfWeek.MONDAY)
        val start = weekStart.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = weekStart.plusDays(7).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        return TimeRange(start, end)
    }

    fun thisMonth(now: LocalDate = LocalDate.now(zoneId)): TimeRange {
        val monthStart = now.withDayOfMonth(1)
        val start = monthStart.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val end = monthStart.plusMonths(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1
        return TimeRange(start, end)
    }
}
