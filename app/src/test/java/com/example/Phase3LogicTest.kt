package com.example

import com.example.data.AmalContent
import com.example.data.AsmaUlHusnaData
import com.example.data.BangladeshLocations
import com.example.data.CalendarScheduleEngine
import com.example.data.DigitFormat
import com.example.data.UserSettings
import com.example.location.QiblaMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
class Phase3LogicTest {

    @Test
    fun qiblaBearingForDhakaAndSylhetIsAround277() {
        val dhakaBearing = QiblaMath.calculateBearing(
            BangladeshLocations.DHAKA.latitude,
            BangladeshLocations.DHAKA.longitude,
        )
        val sylhetBearing = QiblaMath.calculateBearing(
            BangladeshLocations.SYLHET.latitude,
            BangladeshLocations.SYLHET.longitude,
        )
        assertTrue("Dhaka Qibla bearing should be ~277°, got $dhakaBearing", dhakaBearing in 270.0..285.0)
        assertTrue("Sylhet Qibla bearing should be ~276°, got $sylhetBearing", sylhetBearing in 270.0..285.0)
    }

    @Test
    fun monthlyScheduleHasAllDaysAndHighlightsToday() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val cal = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 29, 10, 0, 0) }
        val rows = CalendarScheduleEngine.buildMonthSchedule(
            settings = UserSettings(),
            year = 2026,
            monthZeroBased = Calendar.DECEMBER,
            todayMillis = cal.timeInMillis,
        )
        assertEquals(31, rows.size)
        assertEquals(1, rows.count { it.isToday })
        assertEquals(29, rows.first { it.isToday }.dayOfMonth)
    }

    @Test
    fun islamicEventsListContainsMajorEvents() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val events = CalendarScheduleEngine.getUpcomingIslamicEvents(tz, DigitFormat.BANGLA)
        assertEquals(6, events.size)
        assertTrue(events.any { it.titleBn == "ঈদুল ফিতর" })
        assertTrue(events.any { it.titleBn == "ঈদুল আজহা" })
    }

    @Test
    fun asmaUlHusnaAndDuasAreComplete() {
        assertEquals(99, AsmaUlHusnaData.allNames.size)
        assertEquals(12, AmalContent.masnoonDuas.size)
        assertEquals(5, AmalContent.dhikrPresets.size)
    }
}
