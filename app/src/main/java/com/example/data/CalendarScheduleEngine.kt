package com.example.data

import android.icu.util.IslamicCalendar
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class MonthlyPrayerRow(
    val dayOfMonth: Int,
    val hijriDayShort: String,
    val isToday: Boolean,
    val sehriTime: Date,
    val fajrTime: Date,
    val dhuhrTime: Date,
    val asrTime: Date,
    val maghribTime: Date,
    val ishaTime: Date,
)

data class IslamicEventItem(
    val id: String,
    val titleBn: String,
    val hijriLabelBn: String,
    val approxGregorianBn: String,
    val noteBn: String,
)

object CalendarScheduleEngine {

    private val gregorianMonthsBn = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর",
    )

    private val hijriMonthsShortBn = arrayOf(
        "মুহ", "সফর", "র.আ", "র.সা", "জু.উ", "জু.উখ",
        "রজব", "শাব", "রমজ", "শাও", "জিলক", "জিলহ",
    )

    fun formatMonthYearTitle(year: Int, monthZeroBased: Int, digitFormat: DigitFormat): String {
        return "${gregorianMonthsBn[monthZeroBased]} ${CalendarUtils.formatNumber(year, digitFormat)}"
    }

    fun formatShortTime24hOr12h(date: Date, timeZone: TimeZone, digitFormat: DigitFormat): String {
        val sdf = SimpleDateFormat("h:mm", Locale.US).apply { this.timeZone = timeZone }
        return CalendarUtils.toLocalizedDigits(sdf.format(date), digitFormat)
    }

    fun buildMonthSchedule(
        settings: UserSettings,
        year: Int,
        monthZeroBased: Int,
        todayMillis: Long = System.currentTimeMillis(),
    ): List<MonthlyPrayerRow> {
        val tz = PrayerEngine.resolveTimeZone(settings.latitude, settings.longitude)
        val coordinates = Coordinates(settings.latitude, settings.longitude)
        val params = settings.method.adhanMethod.parameters.apply {
            madhab = settings.madhab.adhanMadhab
            adjustments.fajr = settings.adjustments[PrayerType.FAJR] ?: 0
            adjustments.dhuhr = settings.adjustments[PrayerType.DHUHR] ?: 0
            adjustments.asr = settings.adjustments[PrayerType.ASR] ?: 0
            adjustments.maghrib = settings.adjustments[PrayerType.MAGHRIB] ?: 0
            adjustments.isha = settings.adjustments[PrayerType.ISHA] ?: 0
        }

        val todayCal = Calendar.getInstance(tz).apply { timeInMillis = todayMillis }
        val todayYear = todayCal.get(Calendar.YEAR)
        val todayMonth = todayCal.get(Calendar.MONTH)
        val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)

        val monthCal = Calendar.getInstance(tz).apply {
            clear()
            set(year, monthZeroBased, 1, 12, 0, 0)
        }
        val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val icuTz = android.icu.util.TimeZone.getTimeZone(tz.id)

        val rows = ArrayList<MonthlyPrayerRow>(daysInMonth)
        for (day in 1..daysInMonth) {
            monthCal.set(Calendar.DAY_OF_MONTH, day)
            val components = DateComponents(year, monthZeroBased + 1, day)
            val times = PrayerTimes(coordinates, components, params)
            val islamic = IslamicCalendar(icuTz).apply { time = monthCal.time }
            val hDay = islamic.get(android.icu.util.Calendar.DAY_OF_MONTH)
            val hMonth = islamic.get(android.icu.util.Calendar.MONTH).coerceIn(0, 11)
            val hijriShort = "${CalendarUtils.formatNumber(hDay, settings.digitFormat)} ${hijriMonthsShortBn[hMonth]}"

            rows.add(
                MonthlyPrayerRow(
                    dayOfMonth = day,
                    hijriDayShort = hijriShort,
                    isToday = year == todayYear && monthZeroBased == todayMonth && day == todayDay,
                    sehriTime = Date(times.fajr.time - 60_000L),
                    fajrTime = times.fajr,
                    dhuhrTime = times.dhuhr,
                    asrTime = times.asr,
                    maghribTime = times.maghrib,
                    ishaTime = times.isha,
                ),
            )
        }
        return rows
    }

    fun getUpcomingIslamicEvents(
        timeZone: TimeZone,
        digitFormat: DigitFormat,
        nowMillis: Long = System.currentTimeMillis(),
    ): List<IslamicEventItem> {
        val icuTz = android.icu.util.TimeZone.getTimeZone(timeZone.id)
        val nowIslamic = IslamicCalendar(icuTz).apply { timeInMillis = nowMillis }
        val baseHijriYear = nowIslamic.get(android.icu.util.Calendar.YEAR)

        data class EventDef(
            val id: String,
            val titleBn: String,
            val hijriMonthZeroBased: Int,
            val hijriDay: Int,
            val hijriLabelBn: String,
            val noteBn: String,
        )

        val defs = listOf(
            EventDef("shab_e_barat", "শবে বরাত", 7, 15, "১৫ শাবান", "লাইলাতুল বারাআত (মাগফিরাতের রাত)"),
            EventDef("ramadan_start", "রমজান শুরু", 8, 1, "১ রমজান", "পবিত্র মাহে রমজানের প্রথম দিন"),
            EventDef("shab_e_qadr", "শবে কদর", 8, 27, "২৭ রমজান", "লাইলাতুল কদর (সম্ভাব্য রাত)"),
            EventDef("eid_ul_fitr", "ঈদুল ফিতর", 9, 1, "১ শাওয়াল", "রমজান পরবর্তী খুশির ঈদ"),
            EventDef("eid_ul_adha", "ঈদুল আজহা", 11, 10, "১০ জিলহজ", "কুরবানির ঈদ"),
            EventDef("ashura", "পবিত্র আশুরা", 0, 10, "১০ মুহররম", "ইয়াওমে আশুরা (নফল রোজার দিন)"),
        )

        return defs.map { def ->
            val candidate = IslamicCalendar(icuTz).apply {
                clear()
                set(baseHijriYear, def.hijriMonthZeroBased, def.hijriDay)
            }
            // If event already passed more than 5 days ago, advance to next Hijri year
            if (candidate.timeInMillis < nowMillis - 5 * 86_400_000L) {
                candidate.set(android.icu.util.Calendar.YEAR, baseHijriYear + 1)
            }
            val gCal = Calendar.getInstance(timeZone).apply { timeInMillis = candidate.timeInMillis }
            val gDay = gCal.get(Calendar.DAY_OF_MONTH)
            val gMonth = gCal.get(Calendar.MONTH)
            val gYear = gCal.get(Calendar.YEAR)
            val approxDate = "${CalendarUtils.formatNumber(gDay, digitFormat)} ${gregorianMonthsBn[gMonth]}, ${
                CalendarUtils.formatNumber(gYear, digitFormat)
            }"

            IslamicEventItem(
                id = def.id,
                titleBn = def.titleBn,
                hijriLabelBn = CalendarUtils.toLocalizedDigits(def.hijriLabelBn, digitFormat),
                approxGregorianBn = approxDate,
                noteBn = def.noteBn,
            )
        }
    }
}
