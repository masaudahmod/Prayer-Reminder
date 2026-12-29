package com.example.data

import android.icu.util.IslamicCalendar
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class TripleDateDisplay(
    val banglaDate: String,
    val gregorianDate: String,
    val hijriDate: String,
    val weekdayBn: String,
)

object CalendarUtils {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val banglaMonths = arrayOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র",
    )

    private val gregorianMonthsBn = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর",
    )

    private val hijriMonthsBn = arrayOf(
        "মুহররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
        "জুমাদাল উলা", "জুমাদাল উখরা", "রজব", "শাবান",
        "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ",
    )

    private val weekdaysBn = mapOf(
        Calendar.SUNDAY to "রবিবার",
        Calendar.MONDAY to "সোমবার",
        Calendar.TUESDAY to "মঙ্গলবার",
        Calendar.WEDNESDAY to "বুধবার",
        Calendar.THURSDAY to "বৃহস্পতিবার",
        Calendar.FRIDAY to "শুক্রবার",
        Calendar.SATURDAY to "শনিবার",
    )

    fun toLocalizedDigits(input: String, digitFormat: DigitFormat): String {
        if (digitFormat == DigitFormat.ENGLISH) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Int, digitFormat: DigitFormat, minDigits: Int = 1): String {
        val raw = if (minDigits > 1) value.toString().padStart(minDigits, '0') else value.toString()
        return toLocalizedDigits(raw, digitFormat)
    }

    fun formatTime(date: Date, timeZone: TimeZone, digitFormat: DigitFormat, includeAmPm: Boolean = true): String {
        val pattern = if (includeAmPm) "hh:mm a" else "hh:mm"
        val sdf = SimpleDateFormat(pattern, Locale.US)
        sdf.timeZone = timeZone
        val formatted = sdf.format(date)
        return toLocalizedDigits(formatted, digitFormat)
    }

    fun formatPeriodLabel(date: Date, timeZone: TimeZone): String {
        val cal = Calendar.getInstance(timeZone).apply { time = date }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..5 -> "ভোর"
            in 6..11 -> "সকাল"
            in 12..14 -> "দুপুর"
            in 15..17 -> "বিকাল"
            in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
    }

    fun formatTimeBnCompact(date: Date, timeZone: TimeZone, digitFormat: DigitFormat): String {
        val sdf = SimpleDateFormat("hh:mm", Locale.US).apply { this.timeZone = timeZone }
        val cal = Calendar.getInstance(timeZone).apply { time = date }
        val suffix = if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
        val timePart = toLocalizedDigits(sdf.format(date), digitFormat)
        return "$timePart $suffix"
    }

    fun formatCountdown(remainingMillis: Long, digitFormat: DigitFormat): String {
        val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val raw = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        return toLocalizedDigits(raw, digitFormat)
    }

    fun getTripleDates(date: Date, timeZone: TimeZone, digitFormat: DigitFormat): TripleDateDisplay {
        val cal = Calendar.getInstance(timeZone).apply { time = date }
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH)
        val gDay = cal.get(Calendar.DAY_OF_MONTH)
        val weekday = weekdaysBn[cal.get(Calendar.DAY_OF_WEEK)] ?: ""

        val gregorian = "${toLocalizedDigits(gDay.toString(), digitFormat)} ${gregorianMonthsBn[gMonth]}, ${toLocalizedDigits(gYear.toString(), digitFormat)}"
        val bangla = calculateRevisedBanglaDate(gYear, gMonth, gDay, digitFormat)
        val hijri = calculateHijriDate(date, timeZone, digitFormat)

        return TripleDateDisplay(
            banglaDate = bangla,
            gregorianDate = gregorian,
            hijriDate = hijri,
            weekdayBn = weekday,
        )
    }

    /**
     * Bangladesh revised Bangla Academy (2019) calendar:
     * - Pohela Boishakh is always April 14.
     * - Boishakh..Ashwin = 31 days each (6 months)
     * - Kartik..Magh = 30 days each (4 months)
     * - Falgun = 29 days (30 in Gregorian leap year of the following Feb)
     * - Chaitra = 30 days
     */
    private fun calculateRevisedBanglaDate(
        gYear: Int,
        gMonthZeroBased: Int,
        gDay: Int,
        digitFormat: DigitFormat,
    ): String {
        val beforePohelaBoishakh = gMonthZeroBased < Calendar.APRIL ||
            (gMonthZeroBased == Calendar.APRIL && gDay < 14)

        val banglaYear = if (beforePohelaBoishakh) gYear - 594 else gYear - 593
        val startYear = if (beforePohelaBoishakh) gYear - 1 else gYear
        val falgunLeapYear = startYear + 1
        val isLeap = isGregorianLeapYear(falgunLeapYear)

        val monthLengths = intArrayOf(
            31, 31, 31, 31, 31, 31, // Boishakh .. Ashwin
            30, 30, 30, 30,         // Kartik .. Magh
            if (isLeap) 30 else 29, // Falgun
            30,                     // Chaitra
        )

        val startUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(startYear, Calendar.APRIL, 14)
        }
        val currentUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(gYear, gMonthZeroBased, gDay)
        }
        var dayOffset = ((currentUtc.timeInMillis - startUtc.timeInMillis) / 86_400_000L).toInt()
        if (dayOffset < 0) dayOffset = 0

        var monthIndex = 0
        while (monthIndex < monthLengths.size - 1 && dayOffset >= monthLengths[monthIndex]) {
            dayOffset -= monthLengths[monthIndex]
            monthIndex++
        }
        val banglaDay = dayOffset + 1
        return "${toLocalizedDigits(banglaDay.toString(), digitFormat)} ${banglaMonths[monthIndex]}, ${toLocalizedDigits(banglaYear.toString(), digitFormat)}"
    }

    private fun isGregorianLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    private fun calculateHijriDate(date: Date, timeZone: TimeZone, digitFormat: DigitFormat): String {
        val icuTimeZone = android.icu.util.TimeZone.getTimeZone(timeZone.id)
        val islamic = IslamicCalendar(icuTimeZone).apply {
            time = date
        }
        val hDay = islamic.get(android.icu.util.Calendar.DAY_OF_MONTH)
        val hMonth = islamic.get(android.icu.util.Calendar.MONTH).coerceIn(0, 11)
        val hYear = islamic.get(android.icu.util.Calendar.YEAR)
        return "${toLocalizedDigits(hDay.toString(), digitFormat)} ${hijriMonthsBn[hMonth]}, ${toLocalizedDigits(hYear.toString(), digitFormat)} হি."
    }
}
