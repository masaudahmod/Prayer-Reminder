package com.example.data

import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.SunnahTimes
import com.batoulapps.adhan.data.DateComponents
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

data class PrayerScheduleItem(
    val type: PrayerType,
    val startTime: Date,
    val endTime: Date,
    val isActive: Boolean,
    val isNext: Boolean,
    val isPassed: Boolean,
    val adjustmentMinutes: Int,
    val notificationEnabled: Boolean,
)

data class SpecialTimeWindow(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val startTime: Date,
    val endTime: Date,
    val isCurrent: Boolean,
)

data class NextPrayerInfo(
    val type: PrayerType,
    val startTime: Date,
    val previousStartTime: Date,
    val remainingMillis: Long,
    val progressFraction: Float,
    val isTomorrow: Boolean,
)

data class DailyPrayerState(
    val timeZone: TimeZone,
    val tripleDates: TripleDateDisplay,
    val nextPrayer: NextPrayerInfo,
    val currentWaqt: PrayerType?,
    val sehriLastTime: Date,
    val fajrStartTime: Date,
    val sunriseTime: Date,
    val iftarTime: Date,
    val schedule: List<PrayerScheduleItem>,
    val prohibitedTimes: List<SpecialTimeWindow>,
    val nafalTimes: List<SpecialTimeWindow>,
)

object PrayerEngine {

    private const val ONE_MINUTE_MS = 60_000L

    fun resolveTimeZone(latitude: Double, longitude: Double): TimeZone =
        if (BangladeshLocations.isInsideBangladesh(latitude, longitude)) {
            TimeZone.getTimeZone("Asia/Dhaka")
        } else {
            TimeZone.getDefault()
        }

    fun calculate(settings: UserSettings, nowMillis: Long = System.currentTimeMillis()): DailyPrayerState {
        val tz = resolveTimeZone(settings.latitude, settings.longitude)
        val now = Date(nowMillis)
        val coordinates = Coordinates(settings.latitude, settings.longitude)

        val params = settings.method.adhanMethod.parameters.apply {
            madhab = settings.madhab.adhanMadhab
            adjustments.fajr = settings.adjustments[PrayerType.FAJR] ?: 0
            adjustments.dhuhr = settings.adjustments[PrayerType.DHUHR] ?: 0
            adjustments.asr = settings.adjustments[PrayerType.ASR] ?: 0
            adjustments.maghrib = settings.adjustments[PrayerType.MAGHRIB] ?: 0
            adjustments.isha = settings.adjustments[PrayerType.ISHA] ?: 0
        }

        val todayCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val todayTimes = buildPrayerTimes(coordinates, todayCal, params)

        val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowTimes = buildPrayerTimes(coordinates, tomorrowCal, params)

        val yesterdayCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayTimes = buildPrayerTimes(coordinates, yesterdayCal, params)

        // Start & end windows for today's 5 waqt
        val fajrStart = todayTimes.fajr
        val sunrise = todayTimes.sunrise
        val dhuhrStart = todayTimes.dhuhr
        val asrStart = todayTimes.asr
        val maghribStart = todayTimes.maghrib
        val ishaStart = todayTimes.isha
        val tomorrowFajrStart = tomorrowTimes.fajr

        val activeWaqt: PrayerType? = when {
            nowMillis >= fajrStart.time && nowMillis < sunrise.time -> PrayerType.FAJR
            nowMillis >= dhuhrStart.time && nowMillis < asrStart.time -> PrayerType.DHUHR
            nowMillis >= asrStart.time && nowMillis < maghribStart.time -> PrayerType.ASR
            nowMillis >= maghribStart.time && nowMillis < ishaStart.time -> PrayerType.MAGHRIB
            nowMillis >= ishaStart.time && nowMillis < tomorrowFajrStart.time -> PrayerType.ISHA
            nowMillis < fajrStart.time -> PrayerType.ISHA // Nighttime after midnight before Fajr
            else -> null
        }

        val nextPrayerInfo = when {
            nowMillis < fajrStart.time -> NextPrayerInfo(
                type = PrayerType.FAJR,
                startTime = fajrStart,
                previousStartTime = yesterdayTimes.isha,
                remainingMillis = fajrStart.time - nowMillis,
                progressFraction = computeProgress(yesterdayTimes.isha.time, fajrStart.time, nowMillis),
                isTomorrow = false,
            )
            nowMillis < dhuhrStart.time -> NextPrayerInfo(
                type = PrayerType.DHUHR,
                startTime = dhuhrStart,
                previousStartTime = fajrStart,
                remainingMillis = dhuhrStart.time - nowMillis,
                progressFraction = computeProgress(fajrStart.time, dhuhrStart.time, nowMillis),
                isTomorrow = false,
            )
            nowMillis < asrStart.time -> NextPrayerInfo(
                type = PrayerType.ASR,
                startTime = asrStart,
                previousStartTime = dhuhrStart,
                remainingMillis = asrStart.time - nowMillis,
                progressFraction = computeProgress(dhuhrStart.time, asrStart.time, nowMillis),
                isTomorrow = false,
            )
            nowMillis < maghribStart.time -> NextPrayerInfo(
                type = PrayerType.MAGHRIB,
                startTime = maghribStart,
                previousStartTime = asrStart,
                remainingMillis = maghribStart.time - nowMillis,
                progressFraction = computeProgress(asrStart.time, maghribStart.time, nowMillis),
                isTomorrow = false,
            )
            nowMillis < ishaStart.time -> NextPrayerInfo(
                type = PrayerType.ISHA,
                startTime = ishaStart,
                previousStartTime = maghribStart,
                remainingMillis = ishaStart.time - nowMillis,
                progressFraction = computeProgress(maghribStart.time, ishaStart.time, nowMillis),
                isTomorrow = false,
            )
            else -> NextPrayerInfo(
                type = PrayerType.FAJR,
                startTime = tomorrowFajrStart,
                previousStartTime = ishaStart,
                remainingMillis = tomorrowFajrStart.time - nowMillis,
                progressFraction = computeProgress(ishaStart.time, tomorrowFajrStart.time, nowMillis),
                isTomorrow = true,
            )
        }

        val schedule = listOf(
            PrayerScheduleItem(
                type = PrayerType.FAJR,
                startTime = fajrStart,
                endTime = sunrise,
                isActive = activeWaqt == PrayerType.FAJR,
                isNext = nextPrayerInfo.type == PrayerType.FAJR && !nextPrayerInfo.isTomorrow,
                isPassed = nowMillis >= sunrise.time,
                adjustmentMinutes = settings.adjustments[PrayerType.FAJR] ?: 0,
                notificationEnabled = settings.notifications[PrayerType.FAJR] ?: false,
            ),
            PrayerScheduleItem(
                type = PrayerType.DHUHR,
                startTime = dhuhrStart,
                endTime = asrStart,
                isActive = activeWaqt == PrayerType.DHUHR,
                isNext = nextPrayerInfo.type == PrayerType.DHUHR,
                isPassed = nowMillis >= asrStart.time,
                adjustmentMinutes = settings.adjustments[PrayerType.DHUHR] ?: 0,
                notificationEnabled = settings.notifications[PrayerType.DHUHR] ?: false,
            ),
            PrayerScheduleItem(
                type = PrayerType.ASR,
                startTime = asrStart,
                endTime = maghribStart,
                isActive = activeWaqt == PrayerType.ASR,
                isNext = nextPrayerInfo.type == PrayerType.ASR,
                isPassed = nowMillis >= maghribStart.time,
                adjustmentMinutes = settings.adjustments[PrayerType.ASR] ?: 0,
                notificationEnabled = settings.notifications[PrayerType.ASR] ?: false,
            ),
            PrayerScheduleItem(
                type = PrayerType.MAGHRIB,
                startTime = maghribStart,
                endTime = ishaStart,
                isActive = activeWaqt == PrayerType.MAGHRIB,
                isNext = nextPrayerInfo.type == PrayerType.MAGHRIB,
                isPassed = nowMillis >= ishaStart.time,
                adjustmentMinutes = settings.adjustments[PrayerType.MAGHRIB] ?: 0,
                notificationEnabled = settings.notifications[PrayerType.MAGHRIB] ?: false,
            ),
            PrayerScheduleItem(
                type = PrayerType.ISHA,
                startTime = ishaStart,
                endTime = tomorrowFajrStart,
                isActive = activeWaqt == PrayerType.ISHA && nowMillis >= ishaStart.time,
                isNext = nextPrayerInfo.type == PrayerType.ISHA,
                isPassed = false,
                adjustmentMinutes = settings.adjustments[PrayerType.ISHA] ?: 0,
                notificationEnabled = settings.notifications[PrayerType.ISHA] ?: false,
            ),
        )

        // Sehri last time: precautionary 1 minute before Fajr start (standard BD practice)
        val sehriEnd = Date(fajrStart.time - ONE_MINUTE_MS)
        val iftar = maghribStart

        // Prohibited Times (নিষিদ্ধ সময়)
        val sunriseEnd = Date(sunrise.time + 15 * ONE_MINUTE_MS)
        val zawalStart = Date(dhuhrStart.time - 10 * ONE_MINUTE_MS)
        val sunsetStart = Date(maghribStart.time - 15 * ONE_MINUTE_MS)

        val prohibited = listOf(
            SpecialTimeWindow(
                id = "sunrise",
                titleBn = "সূর্যোদয়",
                subtitleBn = "সূর্য ওঠার পর ১৫ মিনিট",
                startTime = sunrise,
                endTime = sunriseEnd,
                isCurrent = nowMillis in sunrise.time..sunriseEnd.time,
            ),
            SpecialTimeWindow(
                id = "zawal",
                titleBn = "জাওয়াল (দুপুর)",
                subtitleBn = "ঠিক দুপুরের ১০ মিনিট আগে থেকে যোহর",
                startTime = zawalStart,
                endTime = dhuhrStart,
                isCurrent = nowMillis in zawalStart.time..dhuhrStart.time,
            ),
            SpecialTimeWindow(
                id = "sunset",
                titleBn = "সূর্যাস্ত",
                subtitleBn = "সূর্য ডোবার ১৫ মিনিট আগে থেকে মাগরিব",
                startTime = sunsetStart,
                endTime = maghribStart,
                isCurrent = nowMillis in sunsetStart.time..maghribStart.time,
            ),
        )

        // Optional / Nafal Times (নফল সময়)
        val ishraqStart = Date(sunrise.time + 15 * ONE_MINUTE_MS)
        val ishraqEnd = Date(sunrise.time + 35 * ONE_MINUTE_MS)
        val chashtStart = ishraqEnd
        val chashtEnd = zawalStart

        // Tahajjud: last third of the night via Adhan's SunnahTimes
        val tahajjudStart: Date
        val tahajjudEnd: Date
        if (nowMillis < fajrStart.time) {
            val prevSunnah = SunnahTimes(yesterdayTimes)
            tahajjudStart = prevSunnah.lastThirdOfTheNight
            tahajjudEnd = fajrStart
        } else {
            val sunnah = SunnahTimes(todayTimes)
            tahajjudStart = sunnah.lastThirdOfTheNight
            tahajjudEnd = tomorrowFajrStart
        }

        val nafal = listOf(
            SpecialTimeWindow(
                id = "ishraq",
                titleBn = "ইশরাক",
                subtitleBn = "সূর্যোদয়ের ১৫–২০ মিনিট পর",
                startTime = ishraqStart,
                endTime = ishraqEnd,
                isCurrent = nowMillis in ishraqStart.time..ishraqEnd.time,
            ),
            SpecialTimeWindow(
                id = "chasht",
                titleBn = "চাশত / দুহা",
                subtitleBn = "সকাল থেকে জাওয়ালের আগে পর্যন্ত",
                startTime = chashtStart,
                endTime = chashtEnd,
                isCurrent = nowMillis in chashtStart.time..chashtEnd.time,
            ),
            SpecialTimeWindow(
                id = "tahajjud",
                titleBn = "তাহাজ্জুদ",
                subtitleBn = "রাতের শেষ তৃতীয়াংশ (ফজর পর্যন্ত)",
                startTime = tahajjudStart,
                endTime = tahajjudEnd,
                isCurrent = nowMillis in tahajjudStart.time..tahajjudEnd.time,
            ),
        )

        val tripleDates = CalendarUtils.getTripleDates(now, tz, settings.digitFormat)

        return DailyPrayerState(
            timeZone = tz,
            tripleDates = tripleDates,
            nextPrayer = nextPrayerInfo,
            currentWaqt = activeWaqt,
            sehriLastTime = sehriEnd,
            fajrStartTime = fajrStart,
            sunriseTime = sunrise,
            iftarTime = iftar,
            schedule = schedule,
            prohibitedTimes = prohibited,
            nafalTimes = nafal,
        )
    }

    fun getNextOccurrence(settings: UserSettings, prayer: PrayerType, nowMillis: Long = System.currentTimeMillis()): Date {
        val tz = resolveTimeZone(settings.latitude, settings.longitude)
        val coordinates = Coordinates(settings.latitude, settings.longitude)
        val params = settings.method.adhanMethod.parameters.apply {
            madhab = settings.madhab.adhanMadhab
            adjustments.fajr = settings.adjustments[PrayerType.FAJR] ?: 0
            adjustments.dhuhr = settings.adjustments[PrayerType.DHUHR] ?: 0
            adjustments.asr = settings.adjustments[PrayerType.ASR] ?: 0
            adjustments.maghrib = settings.adjustments[PrayerType.MAGHRIB] ?: 0
            adjustments.isha = settings.adjustments[PrayerType.ISHA] ?: 0
        }
        val todayCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val todayTimes = buildPrayerTimes(coordinates, todayCal, params)
        val candidate = todayTimes.dateFor(prayer)
        if (candidate.time > nowMillis + 5_000L) return candidate

        val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        return buildPrayerTimes(coordinates, tomorrowCal, params).dateFor(prayer)
    }

    private fun PrayerTimes.dateFor(prayer: PrayerType): Date = when (prayer) {
        PrayerType.FAJR -> fajr
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }

    private fun buildPrayerTimes(
        coordinates: Coordinates,
        calendar: Calendar,
        params: com.batoulapps.adhan.CalculationParameters,
    ): PrayerTimes {
        val components = DateComponents(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH),
        )
        return PrayerTimes(coordinates, components, params)
    }

    private fun computeProgress(startMillis: Long, endMillis: Long, nowMillis: Long): Float {
        val total = (endMillis - startMillis).toFloat()
        if (total <= 0f) return 0f
        return ((nowMillis - startMillis) / total).coerceIn(0f, 1f)
    }
}
