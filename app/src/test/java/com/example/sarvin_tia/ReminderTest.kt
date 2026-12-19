package com.example.sarvin_tia

import java.time.LocalTime
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTest {
    private val now = ZonedDateTime.parse("2026-12-19T17:30:00+07:00[Asia/Jakarta]")
    @Test fun laterToday() = assertEquals(now.plusMinutes(1),nextReminder(now,LocalTime.of(17,31)))
    @Test fun afterDelivery() = assertEquals(now.plusDays(1),nextReminder(now,LocalTime.of(17,30)))
    @Test fun midnight() = assertEquals(now.toLocalDate().plusDays(1).atStartOfDay(now.zone),nextReminder(now,LocalTime.MIDNIGHT))
    @Test fun daylightSaving() {
        val n = ZonedDateTime.parse("2026-03-07T20:00:00-05:00[America/New_York]")
        assertEquals(7,nextReminder(n,LocalTime.of(7,0)).hour)
    }
}
