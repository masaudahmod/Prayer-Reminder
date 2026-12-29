package com.example

import com.example.data.BangladeshLocations
import com.example.data.CalendarUtils
import com.example.data.DigitFormat
import com.example.data.MadhabOption
import com.example.data.PrayerEngine
import com.example.data.PrayerType
import com.example.data.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
class PrayerEngineTest {

    @Test
    fun hanafiAsrIsLaterThanShafiAsrInSylhet() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val cal = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 29, 10, 0, 0) }
        val hanafi = PrayerEngine.calculate(
            UserSettings(
                latitude = BangladeshLocations.SYLHET.latitude,
                longitude = BangladeshLocations.SYLHET.longitude,
                madhab = MadhabOption.HANAFI,
            ),
            cal.timeInMillis,
        )
        val shafi = PrayerEngine.calculate(
            UserSettings(
                latitude = BangladeshLocations.SYLHET.latitude,
                longitude = BangladeshLocations.SYLHET.longitude,
                madhab = MadhabOption.SHAFI,
            ),
            cal.timeInMillis,
        )
        val hanafiAsr = hanafi.schedule.first { it.type == PrayerType.ASR }.startTime.time
        val shafiAsr = shafi.schedule.first { it.type == PrayerType.ASR }.startTime.time
        assertTrue("Hanafi Asr should be later than Shafi Asr", hanafiAsr > shafiAsr)
        assertTrue("Triple dates should include Hijri", hanafi.tripleDates.hijriDate.contains("হি."))
        assertTrue("Triple dates should include Bangla month", hanafi.tripleDates.banglaDate.contains("পৌষ"))
        assertTrue("Triple dates should include Gregorian month", hanafi.tripleDates.gregorianDate.contains("ডিসেম্বর"))
    }

    @Test
    fun manualAdjustmentShiftsPrayerTimeExactly() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val cal = Calendar.getInstance(tz).apply { set(2026, Calendar.DECEMBER, 29, 10, 0, 0) }
        val base = PrayerEngine.calculate(UserSettings(), cal.timeInMillis)
        val shifted = PrayerEngine.calculate(
            UserSettings(adjustments = PrayerType.entries.associateWith { if (it == PrayerType.DHUHR) 5 else 0 }),
            cal.timeInMillis,
        )
        val baseDhuhr = base.schedule.first { it.type == PrayerType.DHUHR }.startTime.time
        val shiftedDhuhr = shifted.schedule.first { it.type == PrayerType.DHUHR }.startTime.time
        val diffMillis = shiftedDhuhr - baseDhuhr
        assertTrue(
            "Expected ~5 min shift (300000ms), got ${diffMillis}ms",
            kotlin.math.abs(diffMillis - 5 * 60_000L) < 1_000L,
        )
    }

    @Test
    fun pohelaBoishakhIsApril14() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val cal = Calendar.getInstance(tz).apply { set(2026, Calendar.APRIL, 14, 9, 0, 0) }
        val dates = CalendarUtils.getTripleDates(cal.time, tz, DigitFormat.BANGLA)
        assertTrue("April 14 must be 1 Boishakh, got: ${dates.banglaDate}", dates.banglaDate.startsWith("১ বৈশাখ"))
    }

    @Test
    fun banglaDigitsConvertProperly() {
        assertEquals("১২:৩০", CalendarUtils.toLocalizedDigits("12:30", DigitFormat.BANGLA))
        assertEquals("12:30", CalendarUtils.toLocalizedDigits("12:30", DigitFormat.ENGLISH))
    }

    @Test
    fun countdownFormatsCorrectly() {
        val millis = (2 * 3600 + 15 * 60 + 9) * 1000L
        assertEquals("০২:১৫:০৯", CalendarUtils.formatCountdown(millis, DigitFormat.BANGLA))
        assertEquals("02:15:09", CalendarUtils.formatCountdown(millis, DigitFormat.ENGLISH))
    }
}
