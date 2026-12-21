package com.example.core.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class ResolvedDeviceLocation(
    val village: String,
    val district: String,
    val regency: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Double,
    val isGeocoded: Boolean
) {
    val fullLabel: String
        get() = listOf(village, district, regency, province)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
}

object DeviceLocationHelper {

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return runCatching {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<ResolvedDeviceLocation> {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (!isLocationEnabled(context)) {
            return Result.failure(IllegalStateException("GPS atau lokasi perangkat belum aktif. Aktifkan lokasi di pengaturan perangkat."))
        }

        val freshLocation = withTimeoutOrNull(10_000L) {
            requestLocationFix(context, lm)
        } ?: getBestLastKnownLocation(lm)

        if (freshLocation == null) {
            return Result.failure(IllegalStateException("Lokasi GPS belum dapat ditemukan. Pastikan GPS aktif dan coba lagi."))
        }

        val utcOffset = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
        val address = reverseGeocode(context, freshLocation.latitude, freshLocation.longitude)

        val rawLine = address?.getAddressLine(0).orEmpty()
        val parsedVillageFromLine = Regex(
            """\b(?:Desa|Ds\.|Kelurahan|Kel\.)\s+([^,]+)""",
            RegexOption.IGNORE_CASE
        ).find(rawLine)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        val parsedDistrictFromLine = Regex(
            """\b(?:Kecamatan|Kec\.)\s+([^,]+)""",
            RegexOption.IGNORE_CASE
        ).find(rawLine)?.groupValues?.getOrNull(1)?.trim().orEmpty()

        val rawSubLocality = address?.subLocality.orEmpty().trim()
        val rawLocality = address?.locality.orEmpty().trim()
        val rawSubAdmin = address?.subAdminArea.orEmpty().trim()
        val rawAdmin = address?.adminArea.orEmpty().trim()

        val village = cleanAdminPrefix(
            when {
                parsedVillageFromLine.isNotBlank() -> parsedVillageFromLine
                rawSubLocality.isNotBlank() && !rawSubLocality.startsWith("Kec", ignoreCase = true) -> rawSubLocality
                else -> ""
            }
        )
        val district = cleanAdminPrefix(
            when {
                parsedDistrictFromLine.isNotBlank() -> parsedDistrictFromLine
                rawSubLocality.startsWith("Kec", ignoreCase = true) -> rawSubLocality
                rawLocality.isNotBlank() && !rawLocality.equals(rawSubAdmin, ignoreCase = true) -> rawLocality
                rawSubLocality.isNotBlank() && rawSubLocality != village -> rawSubLocality
                else -> rawLocality
            }
        )
        val regency = cleanAdminPrefix(
            rawSubAdmin.ifBlank { rawLocality }
        )
        val province = cleanAdminPrefix(rawAdmin)

        val nearestFallback = if (village.isBlank() && district.isBlank() && regency.isBlank() && province.isBlank()) {
            findNearestPresetCity(freshLocation.latitude, freshLocation.longitude)
        } else null

        val finalVillage = village.ifBlank { nearestFallback?.village ?: "" }
        val finalDistrict = district.ifBlank { nearestFallback?.district ?: "Lokasi Perangkat" }
        val finalRegency = regency.ifBlank { nearestFallback?.regency ?: "" }
        val finalProvince = province.ifBlank {
            nearestFallback?.province ?: String.format(Locale.US, "%.4f, %.4f", freshLocation.latitude, freshLocation.longitude)
        }

        return Result.success(
            ResolvedDeviceLocation(
                village = finalVillage,
                district = finalDistrict,
                regency = finalRegency,
                province = finalProvince,
                latitude = freshLocation.latitude,
                longitude = freshLocation.longitude,
                utcOffsetHours = utcOffset,
                isGeocoded = address != null
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestLocationFix(context: Context, lm: LocationManager): Location? {
        val provider = when {
            lm.isProviderEnabled(LocationManager.FUSED_PROVIDER) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> LocationManager.FUSED_PROVIDER
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> return null
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return suspendCancellableCoroutine { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    lm.getCurrentLocation(
                        provider,
                        signal,
                        context.mainExecutor
                    ) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            return suspendCancellableCoroutine { cont ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        runCatching { lm.removeUpdates(this) }
                        if (cont.isActive) cont.resume(location)
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                runCatching {
                    @Suppress("DEPRECATION")
                    lm.requestSingleUpdate(provider, listener, context.mainLooper)
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        return providers.mapNotNull { p ->
            runCatching { lm.getLastKnownLocation(p) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    private suspend fun reverseGeocode(context: Context, lat: Double, lon: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.forLanguageTag("id-ID"))
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(4_000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(lat, lon, 1) { list ->
                            if (cont.isActive) cont.resume(list.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                }.getOrNull()
            }
        }
    }

    private fun cleanAdminPrefix(raw: String): String {
        return raw.trim()
            .removePrefix("Desa ")
            .removePrefix("Ds. ")
            .removePrefix("Kelurahan ")
            .removePrefix("Kel. ")
            .removePrefix("Kecamatan ")
            .removePrefix("Kec. ")
            .removePrefix("Kabupaten ")
            .removePrefix("Kab. ")
            .removePrefix("Provinsi ")
            .trim()
    }

    private fun findNearestPresetCity(lat: Double, lon: Double): CityLocation? {
        return PrayerTimeCalculator.cities.minByOrNull { city ->
            val dLat = city.latitude - lat
            val dLon = city.longitude - lon
            dLat * dLat + dLon * dLon
        }
    }
}
