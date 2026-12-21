package com.example.features.tools

import java.util.Locale
import kotlin.math.abs

enum class SpecialConversionType {
    NONE,
    TEMPERATURE,
    FUEL_ECONOMY,
    NUMBER_BASE,
    SHOE_SIZE
}

data class UnitDef(
    val label: String,
    val toBase: Double,
    val radix: Int = 10,
    val code: String? = null
)

data class UnitCategory(
    val name: String,
    val subtitle: String,
    val units: List<UnitDef>,
    val specialType: SpecialConversionType = SpecialConversionType.NONE
)

object ConverterCatalog {
    val currencyUnits: List<UnitDef> = listOf(
        UnitDef("IDR (Rp) — Indonesia", 1.0, code = "IDR"),
        UnitDef("USD ($) — Amerika Serikat", 16_000.0, code = "USD"),
        UnitDef("EUR (€) — Uni Eropa", 17_200.0, code = "EUR"),
        UnitDef("SGD (S$) — Singapura", 11_900.0, code = "SGD"),
        UnitDef("MYR (RM) — Malaysia", 3_550.0, code = "MYR"),
        UnitDef("JPY (¥) — Jepang", 105.0, code = "JPY"),
        UnitDef("SAR (SR) — Arab Saudi", 4_265.0, code = "SAR"),
        UnitDef("GBP (£) — Inggris", 20_200.0, code = "GBP"),
        UnitDef("AUD (A$) — Australia", 10_400.0, code = "AUD"),
        UnitDef("CNY (¥) — Tiongkok", 2_210.0, code = "CNY"),
        UnitDef("KRW (₩) — Korea Selatan", 11.6, code = "KRW"),
        UnitDef("THB (฿) — Thailand", 465.0, code = "THB"),
        UnitDef("AED (د.إ) — Uni Emirat Arab", 4_355.0, code = "AED"),
        UnitDef("HKD (HK$) — Hong Kong", 2_055.0, code = "HKD"),
        UnitDef("TWD (NT$) — Taiwan", 495.0, code = "TWD"),
        UnitDef("PHP (₱) — Filipina", 275.0, code = "PHP"),
        UnitDef("VND (₫) — Vietnam", 0.63, code = "VND"),
        UnitDef("INR (₹) — India", 190.0, code = "INR"),
        UnitDef("CHF (Fr) — Swiss", 18_100.0, code = "CHF"),
        UnitDef("CAD (C$) — Kanada", 11_450.0, code = "CAD"),
        UnitDef("NZD (NZ$) — Selandia Baru", 9_400.0, code = "NZD"),
        UnitDef("TRY (₺) — Turki", 460.0, code = "TRY"),
        UnitDef("QAR (QR) — Qatar", 4_395.0, code = "QAR"),
        UnitDef("KWD (KD) — Kuwait", 52_000.0, code = "KWD"),
        UnitDef("BND (B$) — Brunei", 11_900.0, code = "BND"),
        UnitDef("RUB (₽) — Rusia", 165.0, code = "RUB")
    )

    val categories: List<UnitCategory> = listOf(
        UnitCategory(
            name = "Mata Uang",
            subtitle = "26 kurs dunia & lokal (sync online)",
            units = currencyUnits
        ),
        UnitCategory(
            name = "Panjang",
            subtitle = "Jarak & dimensi",
            units = listOf(
                UnitDef("Milimeter (mm)", 0.001),
                UnitDef("Sentimeter (cm)", 0.01),
                UnitDef("Desimeter (dm)", 0.1),
                UnitDef("Meter (m)", 1.0),
                UnitDef("Dekameter (dam)", 10.0),
                UnitDef("Hektometer (hm)", 100.0),
                UnitDef("Kilometer (km)", 1000.0),
                UnitDef("Inci (in)", 0.0254),
                UnitDef("Kaki (ft)", 0.3048),
                UnitDef("Yard (yd)", 0.9144),
                UnitDef("Mil (mi)", 1609.344),
                UnitDef("Mil Laut (nmi)", 1852.0)
            )
        ),
        UnitCategory(
            name = "Berat",
            subtitle = "Massa & timbangan",
            units = listOf(
                UnitDef("Miligram (mg)", 1e-6),
                UnitDef("Gram (g)", 0.001),
                UnitDef("Ons / hg (100g)", 0.1),
                UnitDef("Kilogram (kg)", 1.0),
                UnitDef("Kuintal (kw)", 100.0),
                UnitDef("Ton (t)", 1000.0),
                UnitDef("Pound (lb)", 0.45359237),
                UnitDef("Ounce US (oz)", 0.028349523125),
                UnitDef("Karat (ct)", 0.0002),
                UnitDef("Grain (gr)", 0.00006479891)
            )
        ),
        UnitCategory(
            name = "Suhu",
            subtitle = "Temperatur",
            units = listOf(
                UnitDef("Celsius (°C)", 1.0),
                UnitDef("Fahrenheit (°F)", 1.0),
                UnitDef("Kelvin (K)", 1.0),
                UnitDef("Réaumur (°R)", 1.0)
            ),
            specialType = SpecialConversionType.TEMPERATURE
        ),
        UnitCategory(
            name = "Luas",
            subtitle = "Tanah & area",
            units = listOf(
                UnitDef("mm²", 1e-6),
                UnitDef("cm²", 0.0001),
                UnitDef("m²", 1.0),
                UnitDef("Bata / Tumbak (14 m²)", 14.0),
                UnitDef("Are (dam²)", 100.0),
                UnitDef("Hektar (ha)", 10_000.0),
                UnitDef("km²", 1_000_000.0),
                UnitDef("in²", 0.00064516),
                UnitDef("ft²", 0.09290304),
                UnitDef("yd²", 0.83612736),
                UnitDef("Acre", 4046.8564224)
            )
        ),
        UnitCategory(
            name = "Volume",
            subtitle = "Cairan & ruang",
            units = listOf(
                UnitDef("Mililiter (mL / cc)", 0.001),
                UnitDef("Liter (L)", 1.0),
                UnitDef("m³", 1000.0),
                UnitDef("Fluid oz US (fl oz)", 0.0295735295625),
                UnitDef("Pint US (pt)", 0.473176473),
                UnitDef("Quart US (qt)", 0.946352946),
                UnitDef("Galon US (gal)", 3.785411784),
                UnitDef("Galon UK (imp gal)", 4.54609)
            )
        ),
        UnitCategory(
            name = "Masak",
            subtitle = "Takaran resep dapur",
            units = listOf(
                UnitDef("Mililiter (mL)", 1.0),
                UnitDef("Sendok Teh / sdt (5 mL)", 5.0),
                UnitDef("Sendok Makan / sdm (15 mL)", 15.0),
                UnitDef("Sendok Sayur (60 mL)", 60.0),
                UnitDef("Cup US (236.6 mL)", 236.588),
                UnitDef("Gelas / Cup (250 mL)", 250.0),
                UnitDef("Liter (L)", 1000.0)
            )
        ),
        UnitCategory(
            name = "Satuan Jml",
            subtitle = "Lusin, kodi, gross, rim",
            units = listOf(
                UnitDef("Pcs / Buah", 1.0),
                UnitDef("Pasang (2 pcs)", 2.0),
                UnitDef("Pack / 10 (10 pcs)", 10.0),
                UnitDef("Lusin (12 pcs)", 12.0),
                UnitDef("Kodi (20 pcs)", 20.0),
                UnitDef("Gross (144 pcs)", 144.0),
                UnitDef("Rim (500 lembar)", 500.0)
            )
        ),
        UnitCategory(
            name = "Kecepatan",
            subtitle = "Laju kendaraan & fisika",
            units = listOf(
                UnitDef("km/jam", 1.0),
                UnitDef("m/detik", 3.6),
                UnitDef("mph (mil/jam)", 1.609344),
                UnitDef("Knot (nmi/jam)", 1.852),
                UnitDef("ft/detik", 1.09728),
                UnitDef("Mach (udara 20°C)", 1234.8)
            )
        ),
        UnitCategory(
            name = "Waktu",
            subtitle = "Durasi & periode",
            units = listOf(
                UnitDef("Milidetik (ms)", 0.001),
                UnitDef("Detik (dtk)", 1.0),
                UnitDef("Menit (mnt)", 60.0),
                UnitDef("Jam", 3600.0),
                UnitDef("Hari", 86_400.0),
                UnitDef("Minggu", 604_800.0),
                UnitDef("Bulan (30 hari)", 2_592_000.0),
                UnitDef("Tahun (365 hari)", 31_536_000.0),
                UnitDef("Dekade (10 thn)", 315_360_000.0),
                UnitDef("Abad (100 thn)", 3_153_600_000.0)
            )
        ),
        UnitCategory(
            name = "Data",
            subtitle = "Ukuran file & memori",
            units = listOf(
                UnitDef("Bit (b)", 0.125),
                UnitDef("Byte (B)", 1.0),
                UnitDef("Kilobyte (KB)", 1024.0),
                UnitDef("Megabyte (MB)", 1_048_576.0),
                UnitDef("Gigabyte (GB)", 1_073_741_824.0),
                UnitDef("Terabyte (TB)", 1_099_511_627_776.0),
                UnitDef("Petabyte (PB)", 1_125_899_906_842_624.0),
                UnitDef("Kibibit (Kibit)", 128.0),
                UnitDef("Mebibit (Mibit)", 131_072.0)
            )
        ),
        UnitCategory(
            name = "Bandwidth",
            subtitle = "Kecepatan internet",
            units = listOf(
                UnitDef("bps", 1.0),
                UnitDef("Kbps", 1_000.0),
                UnitDef("Mbps", 1_000_000.0),
                UnitDef("Gbps", 1_000_000_000.0),
                UnitDef("B/s (Byte/dtk)", 8.0),
                UnitDef("KB/s", 8_000.0),
                UnitDef("MB/s", 8_000_000.0),
                UnitDef("GB/s", 8_000_000_000.0)
            )
        ),
        UnitCategory(
            name = "Energi",
            subtitle = "Kalori & listrik",
            units = listOf(
                UnitDef("Joule (J)", 1.0),
                UnitDef("Kilojoule (kJ)", 1_000.0),
                UnitDef("Megajoule (MJ)", 1_000_000.0),
                UnitDef("Kalori (kal)", 4.184),
                UnitDef("Kilokalori (kkal / Cal)", 4_184.0),
                UnitDef("Watt-jam (Wh)", 3_600.0),
                UnitDef("Kilowatt-jam (kWh)", 3_600_000.0),
                UnitDef("BTU", 1_055.05585),
                UnitDef("Elektronvolt (eV)", 1.602176634e-19)
            )
        ),
        UnitCategory(
            name = "Daya",
            subtitle = "Listrik & mesin",
            units = listOf(
                UnitDef("Watt (W)", 1.0),
                UnitDef("Kilowatt (kW)", 1_000.0),
                UnitDef("Megawatt (MW)", 1_000_000.0),
                UnitDef("Horsepower US (HP)", 745.699872),
                UnitDef("PS / HP Metrik", 735.49875),
                UnitDef("BTU/jam", 0.29307107)
            )
        ),
        UnitCategory(
            name = "Tekanan",
            subtitle = "Ban, udara & fisika",
            units = listOf(
                UnitDef("Pascal (Pa)", 1.0),
                UnitDef("Kilopascal (kPa)", 1_000.0),
                UnitDef("Megapascal (MPa)", 1_000_000.0),
                UnitDef("Bar", 100_000.0),
                UnitDef("Milibar / hPa", 100.0),
                UnitDef("Atmosfer (atm)", 101_325.0),
                UnitDef("PSI (lbf/in²)", 6_894.757293),
                UnitDef("mmHg (Torr)", 133.322368)
            )
        ),
        UnitCategory(
            name = "Sudut",
            subtitle = "Geometri & navigasi",
            units = listOf(
                UnitDef("Derajat (°)", 1.0),
                UnitDef("Radian (rad)", 180.0 / Math.PI),
                UnitDef("Gradian (grad)", 0.9),
                UnitDef("Putaran (rev)", 360.0),
                UnitDef("Menit busur (′)", 1.0 / 60.0),
                UnitDef("Detik busur (″)", 1.0 / 3600.0)
            )
        ),
        UnitCategory(
            name = "BBM",
            subtitle = "Konsumsi bahan bakar",
            units = listOf(
                UnitDef("km/L", 1.0),
                UnitDef("L/100 km", 1.0),
                UnitDef("mpg (US)", 0.425143707),
                UnitDef("mpg (UK)", 0.35400619)
            ),
            specialType = SpecialConversionType.FUEL_ECONOMY
        ),
        UnitCategory(
            name = "Frekuensi",
            subtitle = "Gelombang & putaran",
            units = listOf(
                UnitDef("Hertz (Hz)", 1.0),
                UnitDef("Kilohertz (kHz)", 1_000.0),
                UnitDef("Megahertz (MHz)", 1_000_000.0),
                UnitDef("Gigahertz (GHz)", 1_000_000_000.0),
                UnitDef("RPM (putaran/mnt)", 1.0 / 60.0)
            )
        ),
        UnitCategory(
            name = "Gaya",
            subtitle = "Newton & beban",
            units = listOf(
                UnitDef("Newton (N)", 1.0),
                UnitDef("Kilonewton (kN)", 1_000.0),
                UnitDef("Dyne (dyn)", 1e-5),
                UnitDef("kg-force (kgf)", 9.80665),
                UnitDef("lb-force (lbf)", 4.448221615)
            )
        ),
        UnitCategory(
            name = "Torsi",
            subtitle = "Momen gaya mesin",
            units = listOf(
                UnitDef("N·m", 1.0),
                UnitDef("kN·m", 1_000.0),
                UnitDef("N·cm", 0.01),
                UnitDef("kgf·m", 9.80665),
                UnitDef("lbf·ft", 1.355817948),
                UnitDef("lbf·in", 0.112984829)
            )
        ),
        UnitCategory(
            name = "Massa Jenis",
            subtitle = "Densitas zat",
            units = listOf(
                UnitDef("kg/m³", 1.0),
                UnitDef("g/cm³", 1000.0),
                UnitDef("g/mL", 1000.0),
                UnitDef("kg/L", 1000.0),
                UnitDef("lb/ft³", 16.018463),
                UnitDef("lb/in³", 27_679.9047)
            )
        ),
        UnitCategory(
            name = "Debit Air",
            subtitle = "Aliran pipa & pompa",
            units = listOf(
                UnitDef("L/detik", 1.0),
                UnitDef("L/menit", 1.0 / 60.0),
                UnitDef("L/jam", 1.0 / 3600.0),
                UnitDef("m³/detik", 1000.0),
                UnitDef("m³/menit", 1000.0 / 60.0),
                UnitDef("m³/jam", 1000.0 / 3600.0),
                UnitDef("gpm US (gal/mnt)", 3.785411784 / 60.0),
                UnitDef("cfm (ft³/mnt)", 28.3168466 / 60.0)
            )
        ),
        UnitCategory(
            name = "Arus Listrik",
            subtitle = "Ampere & elektronika",
            units = listOf(
                UnitDef("Picoampere (pA)", 1e-12),
                UnitDef("Nanoampere (nA)", 1e-9),
                UnitDef("Mikroampere (µA)", 1e-6),
                UnitDef("Miliampere (mA)", 0.001),
                UnitDef("Ampere (A)", 1.0),
                UnitDef("Kiloampere (kA)", 1000.0)
            )
        ),
        UnitCategory(
            name = "Tegangan",
            subtitle = "Voltase rangkaian",
            units = listOf(
                UnitDef("Mikrovolt (µV)", 1e-6),
                UnitDef("Milivolt (mV)", 0.001),
                UnitDef("Volt (V)", 1.0),
                UnitDef("Kilovolt (kV)", 1000.0),
                UnitDef("Megavolt (MV)", 1_000_000.0)
            )
        ),
        UnitCategory(
            name = "Hambatan",
            subtitle = "Ohm & resistor",
            units = listOf(
                UnitDef("Miliohm (mΩ)", 0.001),
                UnitDef("Ohm (Ω)", 1.0),
                UnitDef("Kiloohm (kΩ)", 1_000.0),
                UnitDef("Megaohm (MΩ)", 1_000_000.0),
                UnitDef("Gigaohm (GΩ)", 1_000_000_000.0)
            )
        ),
        UnitCategory(
            name = "Muatan",
            subtitle = "Baterai & Coulomb",
            units = listOf(
                UnitDef("Milicoulomb (mC)", 0.001),
                UnitDef("Coulomb (C)", 1.0),
                UnitDef("mAh (baterai)", 3.6),
                UnitDef("Ah (aki/baterai)", 3600.0),
                UnitDef("Kilocoulomb (kC)", 1000.0)
            )
        ),
        UnitCategory(
            name = "Cahaya",
            subtitle = "Iluminansi & fotografi",
            units = listOf(
                UnitDef("Lux (lx)", 1.0),
                UnitDef("Foot-candle (fc)", 10.76391),
                UnitDef("Phot (ph)", 10_000.0),
                UnitDef("Nox (nx)", 0.001)
            )
        ),
        UnitCategory(
            name = "Percepatan",
            subtitle = "Kinematika & gravitasi",
            units = listOf(
                UnitDef("m/s²", 1.0),
                UnitDef("cm/s² (Gal)", 0.01),
                UnitDef("km/jam/detik", 1.0 / 3.6),
                UnitDef("ft/s²", 0.3048),
                UnitDef("Gravitasi (g)", 9.80665)
            )
        ),
        UnitCategory(
            name = "Magnet",
            subtitle = "Medan magnet (Tesla/Gauss)",
            units = listOf(
                UnitDef("Tesla (T)", 1.0),
                UnitDef("Militesla (mT)", 0.001),
                UnitDef("Mikrotesla (µT)", 1e-6),
                UnitDef("Nanotesla (nT / gamma)", 1e-9),
                UnitDef("Gauss (G)", 0.0001),
                UnitDef("Miligauss (mG)", 1e-7)
            )
        ),
        UnitCategory(
            name = "Sepatu*",
            subtitle = "Estimasi EU, US, UK, cm",
            units = listOf(
                UnitDef("Panjang Kaki (cm)", 1.0),
                UnitDef("EU (Eropa / Indonesia)", 1.0),
                UnitDef("UK (Inggris)", 1.0),
                UnitDef("US Pria", 1.0),
                UnitDef("US Wanita", 1.0)
            ),
            specialType = SpecialConversionType.SHOE_SIZE
        ),
        UnitCategory(
            name = "Tipografi",
            subtitle = "Desain UI & cetak",
            units = listOf(
                UnitDef("Pixel / dp / sp (96 dpi)", 1.0),
                UnitDef("Point (pt)", 96.0 / 72.0),
                UnitDef("rem / em (basis 16px)", 16.0),
                UnitDef("Inci (in)", 96.0),
                UnitDef("Sentimeter (cm)", 96.0 / 2.54),
                UnitDef("Milimeter (mm)", 96.0 / 25.4)
            )
        ),
        UnitCategory(
            name = "Bilangan",
            subtitle = "Desimal, Biner, Hex",
            units = listOf(
                UnitDef("Desimal (Base 10)", 1.0, radix = 10),
                UnitDef("Biner (Base 2)", 1.0, radix = 2),
                UnitDef("Oktal (Base 8)", 1.0, radix = 8),
                UnitDef("Heksadesimal (Base 16)", 1.0, radix = 16)
            ),
            specialType = SpecialConversionType.NUMBER_BASE
        )
    )

    fun resolveCurrencyUnits(liveRates: Map<String, Double>?): List<UnitDef> {
        if (liveRates.isNullOrEmpty()) return currencyUnits
        return currencyUnits.map { def ->
            val overrideRate = def.code?.let { liveRates[it] }
            if (overrideRate != null && overrideRate > 0.0) def.copy(toBase = overrideRate) else def
        }
    }

    fun convertNumeric(
        category: UnitCategory,
        fromIdx: Int,
        toIdx: Int,
        value: Double,
        overrideUnits: List<UnitDef>? = null
    ): Double {
        val units = overrideUnits ?: category.units
        return when (category.specialType) {
            SpecialConversionType.TEMPERATURE -> {
                val celsius = when (fromIdx) {
                    0 -> value
                    1 -> (value - 32.0) * 5.0 / 9.0
                    2 -> value - 273.15
                    else -> value * 5.0 / 4.0
                }
                when (toIdx) {
                    0 -> celsius
                    1 -> celsius * 9.0 / 5.0 + 32.0
                    2 -> celsius + 273.15
                    else -> celsius * 4.0 / 5.0
                }
            }
            SpecialConversionType.FUEL_ECONOMY -> {
                val kmPerL = when (fromIdx) {
                    0 -> value
                    1 -> if (value == 0.0) 0.0 else 100.0 / value
                    else -> value * units[fromIdx].toBase
                }
                when (toIdx) {
                    0 -> kmPerL
                    1 -> if (kmPerL == 0.0) 0.0 else 100.0 / kmPerL
                    else -> kmPerL / units[toIdx].toBase
                }
            }
            SpecialConversionType.SHOE_SIZE -> {
                val cm = when (fromIdx) {
                    0 -> value
                    1 -> value / 1.5 - 2.0
                    2 -> (value + 33.0) / 1.5 - 2.0
                    3 -> (value + 32.0) / 1.5 - 2.0
                    else -> (value + 31.0) / 1.5 - 2.0
                }
                when (toIdx) {
                    0 -> cm
                    1 -> (cm + 2.0) * 1.5
                    2 -> (cm + 2.0) * 1.5 - 33.0
                    3 -> (cm + 2.0) * 1.5 - 32.0
                    else -> (cm + 2.0) * 1.5 - 31.0
                }
            }
            SpecialConversionType.NONE -> {
                val baseVal = value * units[fromIdx].toBase
                baseVal / units[toIdx].toBase
            }
            SpecialConversionType.NUMBER_BASE -> value
        }
    }

    fun convertBase(raw: String, fromRadix: Int, toRadix: Int): String {
        val cleaned = raw.trim().replace(" ", "").removePrefix("0x").removePrefix("0X")
            .removePrefix("0b").removePrefix("0B")
        if (cleaned.isEmpty()) return "0"
        val parsed = cleaned.toLongOrNull(fromRadix) ?: return "Input tidak valid"
        return parsed.toString(toRadix).uppercase(Locale.US)
    }

    fun formatValue(result: Double, isCurrency: Boolean = false): String {
        if (result.isNaN() || result.isInfinite()) return "—"
        val a = abs(result)
        if (isCurrency && a >= 1.0 && a < 1e12) {
            val decimals = if (a >= 1000.0) 2 else 4
            return String.format(Locale.US, "%,.${decimals}f", result)
                .trimEnd('0')
                .trimEnd('.')
                .ifEmpty { "0" }
        }
        return if (a >= 1e10 || (a > 0 && a < 1e-5)) {
            String.format(Locale.US, "%.6e", result)
        } else {
            String.format(Locale.US, "%.6f", result)
                .trimEnd('0')
                .trimEnd('.')
                .ifEmpty { "0" }
        }
    }
}
