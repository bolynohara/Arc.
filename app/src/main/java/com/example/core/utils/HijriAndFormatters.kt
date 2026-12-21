package com.example.core.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.floor

data class HijriDate(val day: Int, val month: Int, val year: Int) {
    val monthName: String get() = HijriCalendar.monthNames.getOrElse(month - 1) { "" }
    val shortMonthName: String get() = HijriCalendar.shortMonthNames.getOrElse(month - 1) { "" }
    val formatted: String get() = "$day $monthName $year H"
}

data class IslamicEvent(
    val id: String,
    val title: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val description: String,
    val isMajor: Boolean = false
)

data class UpcomingIslamicEvent(
    val event: IslamicEvent,
    val targetHijri: HijriDate,
    val targetCal: Calendar,
    val daysRemaining: Int
)

data class RamadhanCountdown(
    val isRamadhan: Boolean,
    val currentRamadhanDay: Int,
    val targetHijriYear: Int,
    val targetCal: Calendar,
    val days: Int,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val progressToTarget: Float,
    val daysUntilEid: Int
)

object HijriCalendar {
    val monthNames = listOf(
        "Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir",
        "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
        "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
    )

    val shortMonthNames = listOf(
        "Muh", "Saf", "R.Awal", "R.Akhir",
        "J.Awal", "J.Akhir", "Raj", "Sya'b",
        "Ram", "Syw", "Dzq", "Dzh"
    )

    val islamicEvents = listOf(
        IslamicEvent("muharram_1", "Tahun Baru Islam", 1, 1, "Awal tahun penanggalan Hijriyah", true),
        IslamicEvent("asyura_10", "Hari Asyura", 1, 10, "Dianjurkan puasa sunnah Asyura (9 & 10 Muharram)"),
        IslamicEvent("maulid_12", "Maulid Nabi Muhammad ﷺ", 3, 12, "Peringatan kelahiran Rasulullah ﷺ", true),
        IslamicEvent("isra_27", "Isra' Mi'raj Nabi ﷺ", 7, 27, "Perjalanan malam & turunnya perintah solat 5 waktu", true),
        IslamicEvent("nisfu_15", "Nisfu Sya'ban", 8, 15, "Pertengahan bulan Sya'ban, perbanyak doa & istighfar"),
        IslamicEvent("ramadhan_1", "Awal Ramadhan", 9, 1, "Dimulainya kewajiban puasa sebulan penuh", true),
        IslamicEvent("nuzulul_17", "Nuzulul Qur'an", 9, 17, "Peringatan turunnya Al-Qur'an pertama kali"),
        IslamicEvent("idul_fitri_1", "Hari Raya Idul Fitri", 10, 1, "Hari kemenangan umat Islam setelah Ramadhan", true),
        IslamicEvent("arafah_9", "Hari Arafah", 12, 9, "Dianjurkan puasa Arafah bagi yang tidak berhaji"),
        IslamicEvent("idul_adha_10", "Hari Raya Idul Adha", 12, 10, "Hari Raya Kurban & puncak ibadah haji", true)
    )

    fun gregorianToJulianDay(year: Int, month: Int, day: Int): Int {
        var y = year
        var m = month
        if (m < 3) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0).toInt()
        val b = 2 - a + floor(a / 4.0).toInt()
        return floor(365.25 * (y + 4716)).toInt() + floor(30.6001 * (m + 1)).toInt() + day + b - 1524
    }

    fun julianDayToCalendar(jd: Int): Calendar {
        val l = jd + 68569
        val n = (4 * l) / 146097
        val l2 = l - (146097 * n + 3) / 4
        val i = (4000 * (l2 + 1)) / 1461001
        val l3 = l2 - (1461 * i) / 4 + 31
        val j = (80 * l3) / 2447
        val day = l3 - (2447 * j) / 80
        val l4 = j / 11
        val month = j + 2 - 12 * l4
        val year = 100 * (n - 49) + i + l4
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun julianDayToHijri(jd: Int): HijriDate {
        val l0 = jd - 1948440 + 10632
        val n = floor((l0 - 1) / 10631.0).toInt()
        val l1 = l0 - 10631 * n + 354
        val j = (floor((10985 - l1) / 5316.0).toInt()) * (floor((50 * l1) / 17719.0).toInt()) +
            (floor(l1 / 5670.0).toInt()) * (floor((43 * l1) / 15238.0).toInt())
        val l2 = l1 - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val hMonth = floor((24 * l2) / 709.0).toInt()
        val hDay = l2 - floor((709 * hMonth) / 24.0).toInt()
        val hYear = 30 * n + j - 30
        return HijriDate(hDay.coerceIn(1, 30), hMonth.coerceIn(1, 12), hYear)
    }

    fun hijriToJulianDay(year: Int, month: Int, day: Int): Int {
        return floor((11 * year + 3) / 30.0).toInt() +
            354 * year +
            30 * month -
            floor((month - 1) / 2.0).toInt() +
            day + 1948440 - 385
    }

    fun fromCalendar(cal: Calendar = Calendar.getInstance(), dayOffset: Int = 0): HijriDate {
        val jd = gregorianToJulianDay(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        ) + dayOffset
        return julianDayToHijri(jd)
    }

    fun toCalendar(hijri: HijriDate, dayOffset: Int = 0): Calendar {
        val jd = hijriToJulianDay(hijri.year, hijri.month, hijri.day) - dayOffset
        return julianDayToCalendar(jd)
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val startJd = hijriToJulianDay(year, month, 1)
        val nextMonth = if (month == 12) 1 else month + 1
        val nextYear = if (month == 12) year + 1 else year
        val nextJd = hijriToJulianDay(nextYear, nextMonth, 1)
        return (nextJd - startJd).coerceIn(29, 30)
    }

    fun eventsOn(hijri: HijriDate): List<IslamicEvent> {
        return islamicEvents.filter { it.hijriMonth == hijri.month && it.hijriDay == hijri.day }
    }

    fun sunnahNoteFor(hijri: HijriDate, cal: Calendar): String? {
        if (hijri.month == 9) return "Puasa Wajib Ramadhan"
        if ((hijri.month == 10 && hijri.day == 1) ||
            (hijri.month == 12 && hijri.day in 10..13)
        ) return "Haram Berpuasa"
        val notes = mutableListOf<String>()
        if (hijri.day in 13..15) notes.add("Ayyamul Bidh")
        if (hijri.month == 1 && hijri.day == 9) notes.add("Puasa Tasu'a")
        if (hijri.month == 1 && hijri.day == 10) notes.add("Puasa Asyura")
        if (hijri.month == 12 && hijri.day == 9) notes.add("Puasa Arafah")
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        if (dow == Calendar.MONDAY) notes.add("Puasa Senin")
        if (dow == Calendar.THURSDAY) notes.add("Puasa Kamis")
        return notes.takeIf { it.isNotEmpty() }?.joinToString(" • ")
    }

    fun calculateRamadhanCountdown(
        now: Calendar = Calendar.getInstance(),
        dayOffset: Int = 0
    ): RamadhanCountdown {
        val hijriNow = fromCalendar(now, dayOffset)
        val isRamadhan = hijriNow.month == 9

        val targetHijriYear = if (hijriNow.month < 9) hijriNow.year else hijriNow.year + 1
        val targetRamadhanCal = toCalendar(HijriDate(1, 9, targetHijriYear), dayOffset)
        val prevRamadhanCal = toCalendar(HijriDate(1, 9, targetHijriYear - 1), dayOffset)

        val eidCal = toCalendar(HijriDate(1, 10, hijriNow.year), dayOffset)
        val startOfToday = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val daysUntilEid = (((eidCal.timeInMillis - startOfToday.timeInMillis) / 86_400_000L).toInt()).coerceAtLeast(0)

        val diffMillis = (targetRamadhanCal.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
        val totalSeconds = diffMillis / 1000L
        val days = (totalSeconds / 86_400L).toInt()
        val hours = ((totalSeconds % 86_400L) / 3_600L).toInt()
        val minutes = ((totalSeconds % 3_600L) / 60L).toInt()
        val seconds = (totalSeconds % 60L).toInt()

        val cycleSpan = (targetRamadhanCal.timeInMillis - prevRamadhanCal.timeInMillis).coerceAtLeast(1L)
        val elapsed = (now.timeInMillis - prevRamadhanCal.timeInMillis).coerceIn(0L, cycleSpan)
        val progress = if (isRamadhan) {
            hijriNow.day / 30f
        } else {
            (elapsed.toFloat() / cycleSpan.toFloat()).coerceIn(0f, 1f)
        }

        return RamadhanCountdown(
            isRamadhan = isRamadhan,
            currentRamadhanDay = if (isRamadhan) hijriNow.day else 0,
            targetHijriYear = targetHijriYear,
            targetCal = targetRamadhanCal,
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            progressToTarget = progress,
            daysUntilEid = daysUntilEid
        )
    }

    fun upcomingEvents(
        now: Calendar = Calendar.getInstance(),
        dayOffset: Int = 0
    ): List<UpcomingIslamicEvent> {
        val hijriNow = fromCalendar(now, dayOffset)
        val startOfToday = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return islamicEvents.map { ev ->
            var targetYear = hijriNow.year
            var targetHijri = HijriDate(ev.hijriDay, ev.hijriMonth, targetYear)
            var targetCal = toCalendar(targetHijri, dayOffset)
            var diffDays = ((targetCal.timeInMillis - startOfToday.timeInMillis) / 86_400_000L).toInt()
            if (diffDays < 0) {
                targetYear += 1
                targetHijri = HijriDate(ev.hijriDay, ev.hijriMonth, targetYear)
                targetCal = toCalendar(targetHijri, dayOffset)
                diffDays = ((targetCal.timeInMillis - startOfToday.timeInMillis) / 86_400_000L).toInt()
            }
            UpcomingIslamicEvent(ev, targetHijri, targetCal, diffDays)
        }.sortedBy { it.daysRemaining }
    }
}

data class JavaneseDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val dayName: String,
    val pasaran: String,
    val pasaranShort: String,
    val dayNeptu: Int,
    val pasaranNeptu: Int,
    val monthName: String
) {
    val neptu: Int get() = dayNeptu + pasaranNeptu
    val weton: String get() = "$dayName $pasaran"
    val formatted: String get() = "$day $monthName $year AJ"
}

data class UpcomingWeton(
    val title: String,
    val subtitle: String,
    val targetCal: Calendar,
    val jawaDate: JavaneseDate,
    val daysRemaining: Int
)

object JavaneseCalendar {
    // Verified: JD 2431685 (17 Agu 1945) % 5 == 0 -> Legi (Jumat Legi)
    // Verified: JD 2440588 (1 Jan 1970) % 5 == 3 -> Wage (Kamis Wage)
    val pasaranNames = listOf("Legi", "Pahing", "Pon", "Wage", "Kliwon")
    val pasaranShorts = listOf("Lg", "Ph", "Pn", "Wg", "Kl")
    val pasaranNeptuValues = listOf(5, 9, 7, 4, 8)

    val dayNames = listOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    val dayNeptuValues = listOf(5, 4, 3, 7, 8, 6, 9)

    val monthNames = listOf(
        "Suro", "Sapar", "Mulud", "Bakda Mulud",
        "Jumadil Awal", "Jumadil Akhir", "Rejeb", "Ruwah",
        "Poso", "Sawal", "Dulkangidah", "Besar"
    )

    fun fromCalendar(cal: Calendar = Calendar.getInstance(), hijriDayOffset: Int = 0): JavaneseDate {
        val jd = HijriCalendar.gregorianToJulianDay(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val pasaranIdx = ((jd % 5) + 5) % 5
        val dowIdx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        val hijri = HijriCalendar.julianDayToHijri(jd + hijriDayOffset)
        val javaMonthName = monthNames.getOrElse(hijri.month - 1) { "" }

        return JavaneseDate(
            day = hijri.day,
            month = hijri.month,
            year = hijri.year + 512,
            dayName = dayNames[dowIdx],
            pasaran = pasaranNames[pasaranIdx],
            pasaranShort = pasaranShorts[pasaranIdx],
            dayNeptu = dayNeptuValues[dowIdx],
            pasaranNeptu = pasaranNeptuValues[pasaranIdx],
            monthName = javaMonthName
        )
    }

    fun nextPasaranDays(
        baseCal: Calendar = Calendar.getInstance(),
        count: Int = 5,
        hijriDayOffset: Int = 0
    ): List<Pair<Calendar, JavaneseDate>> {
        return (0 until count).map { offset ->
            val c = (baseCal.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_MONTH, offset)
            }
            c to fromCalendar(c, hijriDayOffset)
        }
    }

    fun upcomingSpecialWetons(
        now: Calendar = Calendar.getInstance(),
        hijriDayOffset: Int = 0
    ): List<UpcomingWeton> {
        val targets = listOf(
            Triple("Jumat Kliwon", "Weton tradisional malam doa & tirakat", Calendar.FRIDAY to 4),
            Triple("Selasa Kliwon", "Anggara Kasih dalam tradisi Jawa", Calendar.TUESDAY to 4),
            Triple("Jumat Legi", "Hari pasaran penuh keberkahan", Calendar.FRIDAY to 0)
        )
        val start = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return targets.map { (title, subtitle, pair) ->
            val (targetDow, targetPasaranIdx) = pair
            var foundOffset = 0
            var foundCal = start.clone() as Calendar
            for (d in 0..35) {
                val c = (start.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, d) }
                val jd = HijriCalendar.gregorianToJulianDay(
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH) + 1,
                    c.get(Calendar.DAY_OF_MONTH)
                )
                val pIdx = ((jd % 5) + 5) % 5
                if (c.get(Calendar.DAY_OF_WEEK) == targetDow && pIdx == targetPasaranIdx) {
                    foundOffset = d
                    foundCal = c
                    break
                }
            }
            UpcomingWeton(
                title = title,
                subtitle = subtitle,
                targetCal = foundCal,
                jawaDate = fromCalendar(foundCal, hijriDayOffset),
                daysRemaining = foundOffset
            )
        }.sortedBy { it.daysRemaining }
    }
}

object Formatters {
    private val indoLocale = Locale.forLanguageTag("id-ID")
    private val rupiahFormat = NumberFormat.getNumberInstance(indoLocale)

    fun rupiah(amount: Long, showPrefix: Boolean = true): String {
        val absStr = rupiahFormat.format(kotlin.math.abs(amount))
        val sign = if (amount < 0) "-" else ""
        return if (showPrefix) "${sign}Rp$absStr" else "$sign$absStr"
    }

    fun compactDate(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy", indoLocale).format(Date(millis))
    }

    fun fullIndonesianDate(cal: Calendar = Calendar.getInstance()): String {
        return SimpleDateFormat("EEEE, d MMMM yyyy", indoLocale).format(cal.time)
    }

    fun monthYear(cal: Calendar): String {
        return SimpleDateFormat("MMMM yyyy", indoLocale).format(cal.time)
    }

    fun clockTime(cal: Calendar = Calendar.getInstance()): String {
        return SimpleDateFormat("HH:mm", indoLocale).format(cal.time)
    }

    fun clockTimeWithSec(cal: Calendar = Calendar.getInstance()): String {
        return SimpleDateFormat("HH:mm:ss", indoLocale).format(cal.time)
    }

    fun countdownText(minutesLeft: Int): String {
        val h = minutesLeft / 60
        val m = minutesLeft % 60
        return when {
            h > 0 && m > 0 -> "$h jam $m mnt lagi"
            h > 0 -> "$h jam lagi"
            m > 0 -> "$m menit lagi"
            else -> "Sekarang"
        }
    }

    fun greeting(cal: Calendar = Calendar.getInstance()): String {
        return when (cal.get(Calendar.HOUR_OF_DAY)) {
            in 4..10 -> "Selamat Pagi"
            in 11..14 -> "Selamat Siang"
            in 15..17 -> "Selamat Sore"
            else -> "Selamat Malam"
        }
    }

    fun dayKey(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    }

    fun parseLongSafe(text: String): Long {
        val cleaned = text.replace(Regex("[^0-9]"), "")
        return cleaned.toLongOrNull() ?: 0L
    }

    fun parseDoubleSafe(text: String): Double {
        return text.replace(",", ".").toDoubleOrNull() ?: 0.0
    }
}
