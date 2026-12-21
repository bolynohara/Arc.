package com.example.core.utils

import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class CityLocation(
    val id: String,
    val name: String,
    val village: String = "",
    val district: String,
    val regency: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Double
) {
    /** Formatted full Indonesian administrative area: Desa, Kecamatan, Kabupaten, Provinsi */
    val fullRegionLabel: String
        get() = listOf(village, district, regency, province)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
            .ifBlank { "$name, $province" }
}

data class PrayerTimeEntry(
    val name: String,
    val arabicName: String,
    val hour: Int,
    val minute: Int,
    val isMandatoryPrayer: Boolean = true
) {
    val formatted: String get() = String.format(Locale.US, "%02d:%02d", hour, minute)
    val totalMinutes: Int get() = hour * 60 + minute
}

data class DailyPrayerSchedule(
    val city: CityLocation,
    val entries: List<PrayerTimeEntry>,
    val qiblaBearingDeg: Double
)

object PrayerTimeCalculator {
    val cities: List<CityLocation> = listOf(
        CityLocation(id = "ciawi_tasikmalaya", name = "Ciawi", village = "Ciawi", district = "Ciawi", regency = "Tasikmalaya", province = "Jawa Barat", latitude = -7.1636, longitude = 108.1528, utcOffsetHours = 7.0),
        CityLocation(id = "jakarta", name = "Jakarta", village = "Gambir", district = "Gambir", regency = "Jakarta Pusat", province = "DKI Jakarta", latitude = -6.2088, longitude = 106.8456, utcOffsetHours = 7.0),
        CityLocation(id = "bandung", name = "Bandung", village = "Dago", district = "Coblong", regency = "Kota Bandung", province = "Jawa Barat", latitude = -6.9175, longitude = 107.6191, utcOffsetHours = 7.0),
        CityLocation(id = "tasikmalaya", name = "Tasikmalaya", village = "Empangsari", district = "Tawang", regency = "Kota Tasikmalaya", province = "Jawa Barat", latitude = -7.3274, longitude = 108.2207, utcOffsetHours = 7.0),
        CityLocation(id = "bogor", name = "Bogor", village = "Paledang", district = "Bogor Tengah", regency = "Kota Bogor", province = "Jawa Barat", latitude = -6.5971, longitude = 106.8060, utcOffsetHours = 7.0),
        CityLocation(id = "bekasi", name = "Bekasi", village = "Kayuringin Jaya", district = "Bekasi Selatan", regency = "Kota Bekasi", province = "Jawa Barat", latitude = -6.2383, longitude = 106.9756, utcOffsetHours = 7.0),
        CityLocation(id = "cirebon", name = "Cirebon", village = "Kejaksan", district = "Kejaksan", regency = "Kota Cirebon", province = "Jawa Barat", latitude = -6.7320, longitude = 108.5523, utcOffsetHours = 7.0),
        CityLocation(id = "garut", name = "Garut", village = "Pakuwon", district = "Garut Kota", regency = "Garut", province = "Jawa Barat", latitude = -7.2279, longitude = 107.9087, utcOffsetHours = 7.0),
        CityLocation(id = "surabaya", name = "Surabaya", village = "Gubeng", district = "Gubeng", regency = "Kota Surabaya", province = "Jawa Timur", latitude = -7.2575, longitude = 112.7521, utcOffsetHours = 7.0),
        CityLocation(id = "yogyakarta", name = "Yogyakarta", village = "Terban", district = "Gondokusuman", regency = "Kota Yogyakarta", province = "DI Yogyakarta", latitude = -7.7956, longitude = 110.3695, utcOffsetHours = 7.0),
        CityLocation(id = "semarang", name = "Semarang", village = "Sekayu", district = "Semarang Tengah", regency = "Kota Semarang", province = "Jawa Tengah", latitude = -6.9667, longitude = 110.4167, utcOffsetHours = 7.0),
        CityLocation(id = "malang", name = "Malang", village = "Klojen", district = "Klojen", regency = "Kota Malang", province = "Jawa Timur", latitude = -7.9666, longitude = 112.6326, utcOffsetHours = 7.0),
        CityLocation(id = "medan", name = "Medan", village = "Babura", district = "Medan Baru", regency = "Kota Medan", province = "Sumatera Utara", latitude = 3.5952, longitude = 98.6722, utcOffsetHours = 7.0),
        CityLocation(id = "padang", name = "Padang", village = "Flamboyan Baru", district = "Padang Barat", regency = "Kota Padang", province = "Sumatera Barat", latitude = -0.9471, longitude = 100.4172, utcOffsetHours = 7.0),
        CityLocation(id = "palembang", name = "Palembang", village = "Bukit Lama", district = "Ilir Barat I", regency = "Kota Palembang", province = "Sumatera Selatan", latitude = -2.9761, longitude = 104.7754, utcOffsetHours = 7.0),
        CityLocation(id = "aceh", name = "Banda Aceh", village = "Kampung Baru", district = "Baiturrahman", regency = "Kota Banda Aceh", province = "Aceh", latitude = 5.5483, longitude = 95.3238, utcOffsetHours = 7.0),
        CityLocation(id = "denpasar", name = "Denpasar", village = "Sesetan", district = "Denpasar Selatan", regency = "Kota Denpasar", province = "Bali", latitude = -8.6705, longitude = 115.2126, utcOffsetHours = 8.0),
        CityLocation(id = "makassar", name = "Makassar", village = "Losari", district = "Ujung Pandang", regency = "Kota Makassar", province = "Sulawesi Selatan", latitude = -5.1477, longitude = 119.4327, utcOffsetHours = 8.0),
        CityLocation(id = "balikpapan", name = "Balikpapan", village = "Klandasan Ilir", district = "Balikpapan Kota", regency = "Kota Balikpapan", province = "Kalimantan Timur", latitude = -1.2379, longitude = 116.8529, utcOffsetHours = 8.0),
        CityLocation(id = "banjarmasin", name = "Banjarmasin", village = "Kertak Baru", district = "Banjarmasin Tengah", regency = "Kota Banjarmasin", province = "Kalimantan Selatan", latitude = -3.3194, longitude = 114.5908, utcOffsetHours = 8.0),
        CityLocation(id = "manado", name = "Manado", village = "Wenang Selatan", district = "Wenang", regency = "Kota Manado", province = "Sulawesi Utara", latitude = 1.4748, longitude = 124.8421, utcOffsetHours = 8.0),
        CityLocation(id = "jayapura", name = "Jayapura", village = "Gurabesi", district = "Jayapura Utara", regency = "Kota Jayapura", province = "Papua", latitude = -2.5916, longitude = 140.6690, utcOffsetHours = 9.0),
        CityLocation(id = "makkah", name = "Makkah", village = "", district = "Al-Haram", regency = "Makkah", province = "Arab Saudi", latitude = 21.4225, longitude = 39.8262, utcOffsetHours = 3.0)
    )

    fun findCity(id: String): CityLocation = cities.find { it.id == id } ?: cities.first()

    /**
     * Resolves active CityLocation from either saved device/custom location or preset city list.
     */
    fun resolveActiveLocation(
        cityId: String,
        useCustomLocation: Boolean,
        village: String = "",
        district: String,
        regency: String,
        province: String,
        latitude: Double,
        longitude: Double,
        utcOffsetHours: Double
    ): CityLocation {
        if (useCustomLocation && (village.isNotBlank() || district.isNotBlank() || regency.isNotBlank() || province.isNotBlank() || latitude != 0.0 || longitude != 0.0)) {
            val shortName = village.ifBlank { district.ifBlank { regency.ifBlank { province.ifBlank { "Lokasi Perangkat" } } } }
            return CityLocation(
                id = "custom_device",
                name = shortName,
                village = village,
                district = district,
                regency = regency,
                province = province,
                latitude = latitude,
                longitude = longitude,
                utcOffsetHours = utcOffsetHours
            )
        }
        val fallback = findCity(cityId)
        return fallback.copy(
            name = "Default",
            village = "",
            district = "Default",
            regency = "",
            province = ""
        )
    }

    /**
     * Calculates daily prayer times offline using solar position equations (Kemenag RI angles:
     * Fajr 20°, Isha 18°, Shafii Asr shadow factor 1, Ihtiyat +2 min).
     */
    fun calculate(city: CityLocation, calendar: Calendar = Calendar.getInstance()): DailyPrayerSchedule {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day)
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinD(g) + 0.020 * sinD(2 * g))

        val e = 23.439 - 0.00000036 * d
        val ra = atan2D(cosD(e) * sinD(l), cosD(l)) / 15.0
        val decl = asinD(sinD(e) * sinD(l))
        val eqTime = (q / 15.0) - fixHour(ra)

        val dhuhr = 12.0 + city.utcOffsetHours - (city.longitude / 15.0) - eqTime
        val fajrOffset = sunAngleOffset(20.0, city.latitude, decl)
        val sunriseOffset = sunAngleOffset(0.833, city.latitude, decl)
        val ishaOffset = sunAngleOffset(18.0, city.latitude, decl)
        val asrOffset = asrTimeOffset(1.0, city.latitude, decl)

        val ihtiyatMin = 2.0 / 60.0
        val subuhH = dhuhr - fajrOffset + ihtiyatMin
        val terbitH = dhuhr - sunriseOffset - ihtiyatMin
        val dzuhurH = dhuhr + ihtiyatMin
        val asharH = dhuhr + asrOffset + ihtiyatMin
        val maghribH = dhuhr + sunriseOffset + ihtiyatMin
        val isyaH = dhuhr + ishaOffset + ihtiyatMin

        val entries = listOf(
            toEntry("Subuh", "الفجر", subuhH, true),
            toEntry("Terbit", "الشروق", terbitH, false),
            toEntry("Dzuhur", "الظهر", dzuhurH, true),
            toEntry("Ashar", "العصر", asharH, true),
            toEntry("Maghrib", "المغرب", maghribH, true),
            toEntry("Isya", "العشاء", isyaH, true)
        )

        return DailyPrayerSchedule(
            city = city,
            entries = entries,
            qiblaBearingDeg = calculateQiblaBearing(city.latitude, city.longitude)
        )
    }

    fun getNextPrayer(schedule: DailyPrayerSchedule, now: Calendar = Calendar.getInstance()): Pair<PrayerTimeEntry, Int> {
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val mandatory = schedule.entries.filter { it.isMandatoryPrayer }
        val next = mandatory.firstOrNull { it.totalMinutes > nowMin }
        return if (next != null) {
            next to (next.totalMinutes - nowMin)
        } else {
            val subuh = mandatory.first()
            subuh to ((24 * 60 - nowMin) + subuh.totalMinutes)
        }
    }

    fun calculateQiblaBearing(lat: Double, lon: Double): Double {
        val kaabaLat = 21.4225
        val kaabaLon = 39.8262
        val dLon = (kaabaLon - lon) * PI / 180.0
        val lat1 = lat * PI / 180.0
        val lat2 = kaabaLat * PI / 180.0
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val brng = atan2(y, x) * 180.0 / PI
        return (brng + 360.0) % 360.0
    }

    private fun toEntry(name: String, arabic: String, hours: Double, isPrayer: Boolean): PrayerTimeEntry {
        val fixed = fixHour(hours)
        var h = floor(fixed).toInt()
        var m = floor((fixed - h) * 60.0 + 0.5).toInt()
        if (m >= 60) {
            m -= 60
            h = (h + 1) % 24
        }
        return PrayerTimeEntry(name, arabic, h, m, isPrayer)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunAngleOffset(angle: Double, lat: Double, decl: Double): Double {
        val top = -sinD(angle) - sinD(lat) * sinD(decl)
        val bottom = cosD(lat) * cosD(decl)
        val ratio = (top / bottom).coerceIn(-1.0, 1.0)
        return acosD(ratio) / 15.0
    }

    private fun asrTimeOffset(factor: Double, lat: Double, decl: Double): Double {
        val angle = -acotD(factor + tanD(kotlin.math.abs(lat - decl)))
        return sunAngleOffset(angle, lat, decl)
    }

    private fun sinD(d: Double) = sin(d * PI / 180.0)
    private fun cosD(d: Double) = cos(d * PI / 180.0)
    private fun tanD(d: Double) = tan(d * PI / 180.0)
    private fun asinD(x: Double) = asin(x) * 180.0 / PI
    private fun acosD(x: Double) = acos(x) * 180.0 / PI
    private fun atan2D(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun acotD(x: Double) = atan(1.0 / x) * 180.0 / PI
    private fun fixAngle(a: Double): Double = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(a: Double): Double = ((a % 24.0) + 24.0) % 24.0
}
