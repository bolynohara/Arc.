package com.example.features.ibadah

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

enum class TajwidRuleType(
    val shortName: String,
    val title: String,
    val lightColor: Color,
    val darkColor: Color,
    val harakat: String,
    val summary: String,
    val category: String
) {
    GHUNNAH(
        shortName = "Ghunnah",
        title = "Ghunnah Musyaddadah",
        lightColor = Color(0xFF059669),
        darkColor = Color(0xFF34D399),
        harakat = "2 harakat",
        summary = "Nun (نّ) atau Mim (مّ) bertasydid dibaca mendengung dari rongga hidung selama 2 harakat.",
        category = "Nun & Tanwin"
    ),
    IDGHAM_BIGHUNNAH(
        shortName = "Idgham Bighunnah",
        title = "Idgham Bighunnah",
        lightColor = Color(0xFF0D9488),
        darkColor = Color(0xFF2DD4BF),
        harakat = "2 harakat",
        summary = "Nun sukun atau tanwin bertemu ي ن م و dilebur ke huruf berikutnya sambil mendengung.",
        category = "Nun & Tanwin"
    ),
    IDGHAM_BILAGHUNNAH(
        shortName = "Idgham Bilaghunnah",
        title = "Idgham Bilaghunnah",
        lightColor = Color(0xFF475569),
        darkColor = Color(0xFF94A3B8),
        harakat = "Tanpa dengung",
        summary = "Nun sukun atau tanwin bertemu ل atau ر dilebur sempurna tanpa suara dengung.",
        category = "Nun & Tanwin"
    ),
    IQLAB(
        shortName = "Iqlab",
        title = "Iqlab",
        lightColor = Color(0xFF0284C7),
        darkColor = Color(0xFF38BDF8),
        harakat = "2 harakat",
        summary = "Nun sukun atau tanwin bertemu ب diubah bunyinya menjadi Mim samar disertai dengung.",
        category = "Nun & Tanwin"
    ),
    IKHFA(
        shortName = "Ikhfa'",
        title = "Ikhfa' Haqiqi",
        lightColor = Color(0xFFD97706),
        darkColor = Color(0xFFFBBF24),
        harakat = "2 harakat",
        summary = "Nun sukun atau tanwin bertemu 15 huruf ikhfa' dibaca samar antara izhar dan idgham disertai dengung.",
        category = "Nun & Tanwin"
    ),
    IKHFA_SYAFAWI(
        shortName = "Ikhfa' Syafawi",
        title = "Ikhfa' Syafawi",
        lightColor = Color(0xFFEA580C),
        darkColor = Color(0xFFFB923C),
        harakat = "2 harakat",
        summary = "Mim sukun (مْ) bertemu ب dibaca samar di antara dua bibir sambil mendengung.",
        category = "Mim Sukun"
    ),
    IDGHAM_MIMI(
        shortName = "Idgham Mimi",
        title = "Idgham Mimi (Mutamatsilain)",
        lightColor = Color(0xFF16A34A),
        darkColor = Color(0xFF4ADE80),
        harakat = "2 harakat",
        summary = "Mim sukun (مْ) bertemu Mim (م) dilebur menjadi satu Mim bertasydid dengan dengung.",
        category = "Mim Sukun"
    ),
    QALQALAH(
        shortName = "Qalqalah",
        title = "Qalqalah (Sughra / Kubra)",
        lightColor = Color(0xFFE11D48),
        darkColor = Color(0xFFFB7185),
        harakat = "Memantul",
        summary = "Huruf ق ط ب ج د berharakat sukun (atau diwaqafkan) dibaca dengan pantulan suara yang jelas.",
        category = "Qalqalah"
    ),
    MAD_FAR_I(
        shortName = "Mad Panjang",
        title = "Mad Wajib / Jaiz / Lazim",
        lightColor = Color(0xFF7C3AED),
        darkColor = Color(0xFFA78BFA),
        harakat = "4–6 harakat",
        summary = "Bacaan bertanda bendera mad (ـٓ / ۤ) dipanjangkan 4–5 harakat (Wajib/Jaiz) atau 6 harakat (Lazim).",
        category = "Mad"
    ),
    MAD_THABII(
        shortName = "Mad Thabi'i",
        title = "Mad Thabi'i / Asli",
        lightColor = Color(0xFF9333EA),
        darkColor = Color(0xFFC084FC),
        harakat = "2 harakat",
        summary = "Fathah diikuti alif/alif khanjariyah (ٰ), kasrah diikuti ya sukun, atau dammah diikuti waw sukun dibaca panjang 2 harakat.",
        category = "Mad"
    );

    fun color(isDark: Boolean): Color = if (isDark) darkColor else lightColor
}

data class DetectedTajwid(
    val rule: TajwidRuleType,
    val snippet: String,
    val detail: String
)

data class TajwidRuleGuide(
    val id: String,
    val category: String,
    val name: String,
    val arabicName: String,
    val accentLight: Color,
    val accentDark: Color,
    val letters: List<String>,
    val duration: String,
    val explanation: String,
    val howToRead: String,
    val exampleArabic: String,
    val exampleLatin: String,
    val exampleNote: String
)

enum class MakhrajGroup(
    val label: String,
    val arabic: String,
    val area: String,
    val colorLight: Color,
    val colorDark: Color,
    val description: String
) {
    AL_JAUF(
        label = "Al-Jauf",
        arabic = "الجَوْفُ",
        area = "Rongga Mulut & Tenggorokan",
        colorLight = Color(0xFF7C3AED),
        colorDark = Color(0xFFA78BFA),
        description = "Tempat keluarnya huruf-huruf mad (Alif setelah fathah, Waw sukun setelah dammah, Ya sukun setelah kasrah) yang mengalir bebas tanpa hambatan."
    ),
    AL_HALQ(
        label = "Al-Halq",
        arabic = "الحَلْقُ",
        area = "Tenggorokan",
        colorLight = Color(0xFF0284C7),
        colorDark = Color(0xFF38BDF8),
        description = "Terbagi menjadi 3 bagian: pangkal tenggorokan (ء ه), tengah tenggorokan (ع ح), dan ujung tenggorokan (غ خ)."
    ),
    AL_LISAN(
        label = "Al-Lisan",
        arabic = "اللِّسَانُ",
        area = "Lidah",
        colorLight = Color(0xFF059669),
        colorDark = Color(0xFF34D399),
        description = "Bagian makhraj terbanyak (18 huruf): meliputi pangkal lidah, tengah lidah, sisi lidah, dan ujung lidah."
    ),
    ASY_SYAFATAN(
        label = "Asy-Syafatan",
        arabic = "الشَّفَتَانِ",
        area = "Dua Bibir",
        colorLight = Color(0xFFD97706),
        colorDark = Color(0xFFFBBF24),
        description = "Tempat keluarnya huruf ف (bibir bawah & ujung gigi atas), serta ب م و (pertemuan/pembulatan dua bibir)."
    ),
    AL_KHAISYUM(
        label = "Al-Khaisyum",
        arabic = "الخَيْشُوْمُ",
        area = "Rongga Hidung",
        colorLight = Color(0xFFE11D48),
        colorDark = Color(0xFFFB7185),
        description = "Tempat keluarnya suara dengung (ghunnah) yang menyertai huruf Nun (ن) dan Mim (م), terutama saat bertasydid, idgham, iqlab, atau ikhfa'."
    )
}

data class MakhrajLetter(
    val letter: String,
    val name: String,
    val arabicName: String,
    val group: MakhrajGroup,
    val subMakhraj: String,
    val sifat: String,
    val tip: String,
    val exampleArabic: String,
    val exampleLatin: String
)

data class SifatHurufItem(
    val name: String,
    val arabic: String,
    val opposite: String?,
    val letters: String,
    val explanation: String
)

private data class ArabicCluster(
    val start: Int,
    val end: Int,
    val base: Char,
    val marks: String
) {
    val hasSukun: Boolean get() = marks.any { it == '\u0652' || it == '\u06E1' || it == '\u06DF' }
    val hasShadda: Boolean get() = marks.contains('\u0651')
    val hasTanwin: Boolean get() = marks.any { it == '\u064B' || it == '\u064C' || it == '\u064D' }
    val hasMaddah: Boolean get() = marks.any { it == '\u0653' || it == '\u06E4' }
    val hasSuperscriptAlef: Boolean get() = marks.contains('\u0670')
    val hasSmallHighMeem: Boolean get() = marks.any { it == '\u06E2' || it == '\u06ED' }
    val hasFatha: Boolean get() = marks.contains('\u064E')
    val hasDamma: Boolean get() = marks.contains('\u064F')
    val hasKasra: Boolean get() = marks.contains('\u0650')
    val isBareLetter: Boolean get() = marks.none {
        it == '\u064E' || it == '\u064F' || it == '\u0650' ||
            it == '\u064B' || it == '\u064C' || it == '\u064D' ||
            it == '\u0651' || it == '\u0652' || it == '\u06E1'
    }
    val isArabicLetter: Boolean get() = base in '\u0621'..'\u063A' || base in '\u0641'..'\u064A' || base == '\u0671'
}

object TajwidEngine {
    private val IDGHAM_BIGHUNNAH = setOf('ي', 'ن', 'م', 'و', 'ى')
    private val IDGHAM_BILAGHUNNAH = setOf('ل', 'ر')
    private val IKHFA_LETTERS = setOf('ت', 'ث', 'ج', 'د', 'ذ', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ف', 'ق', 'ك')
    private val QALQALAH_LETTERS = setOf('ق', 'ط', 'ب', 'ج', 'د')

    val legendRules: List<TajwidRuleType> = listOf(
        TajwidRuleType.GHUNNAH,
        TajwidRuleType.IDGHAM_BIGHUNNAH,
        TajwidRuleType.IDGHAM_BILAGHUNNAH,
        TajwidRuleType.IQLAB,
        TajwidRuleType.IKHFA,
        TajwidRuleType.QALQALAH,
        TajwidRuleType.MAD_FAR_I,
        TajwidRuleType.IKHFA_SYAFAWI
    )

    private fun isCombiningMark(c: Char): Boolean {
        val code = c.code
        return code in 0x064B..0x065F ||
            code == 0x0670 ||
            code in 0x06D6..0x06ED ||
            code == 0x0640 // tatweel
    }

    private fun tokenize(text: String): List<ArabicCluster> {
        val result = ArrayList<ArabicCluster>(text.length)
        var i = 0
        while (i < text.length) {
            val start = i
            val base = text[i]
            i++
            val marks = StringBuilder()
            while (i < text.length && isCombiningMark(text[i])) {
                marks.append(text[i])
                i++
            }
            result.add(ArabicCluster(start = start, end = i, base = base, marks = marks.toString()))
        }
        return result
    }

    private fun nextLetterIndex(clusters: List<ArabicCluster>, fromIdx: Int): Int {
        var idx = fromIdx + 1
        while (idx < clusters.size) {
            val c = clusters[idx]
            if (c.isArabicLetter) return idx
            // Stop if punctuation / ayah marker
            if (c.base == '﴿' || c.base == '﴾' || c.base == '۞') return -1
            idx++
        }
        return -1
    }

    private fun isLastArabicLetter(clusters: List<ArabicCluster>, idx: Int): Boolean {
        return nextLetterIndex(clusters, idx) == -1
    }

    private fun detectSpans(text: String): List<Pair<IntRange, TajwidRuleType>> {
        val clusters = tokenize(text)
        val spans = ArrayList<Pair<IntRange, TajwidRuleType>>()

        fun addCluster(cluster: ArabicCluster, rule: TajwidRuleType) {
            spans.add(cluster.start until cluster.end to rule)
        }

        for (i in clusters.indices) {
            val c = clusters[i]
            if (!c.isArabicLetter) continue

            // 1. Ghunnah Musyaddadah (نّ / مّ)
            if ((c.base == 'ن' || c.base == 'م') && c.hasShadda) {
                addCluster(c, TajwidRuleType.GHUNNAH)
                continue
            }

            // 2. Mad Wajib / Jaiz / Lazim (maddah sign ٓ / ۤ)
            if (c.hasMaddah) {
                addCluster(c, TajwidRuleType.MAD_FAR_I)
                continue
            }

            // 3. Iqlab (small high meem sign on nun/tanwin)
            if (c.hasSmallHighMeem) {
                addCluster(c, TajwidRuleType.IQLAB)
                val nextIdx = nextLetterIndex(clusters, i)
                if (nextIdx != -1 && clusters[nextIdx].base == 'ب') {
                    addCluster(clusters[nextIdx], TajwidRuleType.IQLAB)
                }
                continue
            }

            // 4. Nun Sukun / Tanwin rules
            val isNunSukun = c.base == 'ن' && c.hasSukun
            val isTanwin = c.hasTanwin
            if (isNunSukun || isTanwin) {
                var nextIdx = nextLetterIndex(clusters, i)
                // Skip silent alif/alif maqsurah right after fathatan (e.g. سِنَةً وَ / هُدًى لِّ)
                if (isTanwin && nextIdx != -1) {
                    val nx = clusters[nextIdx]
                    if ((nx.base == 'ا' || nx.base == 'ى') && nx.isBareLetter) {
                        nextIdx = nextLetterIndex(clusters, nextIdx)
                    }
                }
                if (nextIdx != -1) {
                    val nextBase = clusters[nextIdx].base
                    val rule = when {
                        nextBase == 'ب' -> TajwidRuleType.IQLAB
                        nextBase in IDGHAM_BIGHUNNAH -> TajwidRuleType.IDGHAM_BIGHUNNAH
                        nextBase in IDGHAM_BILAGHUNNAH -> TajwidRuleType.IDGHAM_BILAGHUNNAH
                        nextBase in IKHFA_LETTERS -> TajwidRuleType.IKHFA
                        else -> null
                    }
                    if (rule != null) {
                        addCluster(c, rule)
                        if (rule == TajwidRuleType.IDGHAM_BIGHUNNAH || rule == TajwidRuleType.IDGHAM_BILAGHUNNAH) {
                            addCluster(clusters[nextIdx], rule)
                        }
                        continue
                    }
                }
            }

            // 5. Mim Sukun rules (Ikhfa' Syafawi / Idgham Mimi)
            if (c.base == 'م' && c.hasSukun) {
                val nextIdx = nextLetterIndex(clusters, i)
                if (nextIdx != -1) {
                    when (clusters[nextIdx].base) {
                        'ب' -> {
                            addCluster(c, TajwidRuleType.IKHFA_SYAFAWI)
                            continue
                        }
                        'م' -> {
                            addCluster(c, TajwidRuleType.IDGHAM_MIMI)
                            addCluster(clusters[nextIdx], TajwidRuleType.IDGHAM_MIMI)
                            continue
                        }
                    }
                }
            }

            // 6. Qalqalah Sughra (sukun) & Kubra (last letter of ayah)
            if (c.base in QALQALAH_LETTERS && (c.hasSukun || isLastArabicLetter(clusters, i))) {
                addCluster(c, TajwidRuleType.QALQALAH)
                continue
            }

            // 7. Superscript Alef (Mad Khanjariyah / Thabi'i subtle highlight)
            if (c.hasSuperscriptAlef && c.base != 'ل') {
                addCluster(c, TajwidRuleType.MAD_THABII)
            }
        }

        // First-write wins if ranges overlap
        return spans.sortedBy { it.first.first }
    }

    fun annotate(text: String, isDark: Boolean): AnnotatedString {
        if (text.isEmpty()) return AnnotatedString("")
        val spans = detectSpans(text)
        return buildAnnotatedString {
            append(text)
            var lastEnd = -1
            for ((range, rule) in spans) {
                // Skip overlapping ranges so HarfBuzz Arabic shaping never collides
                if (range.first > lastEnd && range.first >= 0 && range.last < text.length && range.first <= range.last) {
                    addStyle(
                        style = SpanStyle(color = rule.color(isDark)),
                        start = range.first,
                        end = range.last + 1
                    )
                    lastEnd = range.last
                }
            }
        }
    }

    fun analyzeAyah(text: String): List<DetectedTajwid> {
        val clusters = tokenize(text)
        val detected = ArrayList<DetectedTajwid>()
        val seenKeys = HashSet<String>()

        fun snippetAround(idx: Int, endIdx: Int = idx): String {
            val s = clusters[idx.coerceAtLeast(0)].start
            val e = clusters[endIdx.coerceAtMost(clusters.lastIndex)].end
            return text.substring(s, e).trim()
        }

        for (i in clusters.indices) {
            val c = clusters[i]
            if (!c.isArabicLetter) continue

            if ((c.base == 'ن' || c.base == 'م') && c.hasShadda) {
                val snip = snippetAround(i)
                val key = "GHUNNAH_${c.base}"
                if (seenKeys.add(key)) {
                    detected.add(
                        DetectedTajwid(
                            TajwidRuleType.GHUNNAH,
                            snip,
                            "Huruf ${if (c.base == 'ن') "Nun" else "Mim"} bertasydid dibaca mendengung dari Al-Khaisyum (rongga hidung) 2 harakat."
                        )
                    )
                }
                continue
            }

            if (c.hasMaddah) {
                val snip = snippetAround((i - 1).coerceAtLeast(0), i)
                if (seenKeys.add("MAD_${c.base}")) {
                    detected.add(
                        DetectedTajwid(
                            TajwidRuleType.MAD_FAR_I,
                            snip,
                            "Terdapat tanda mad panjang (ـٓ/ۤ). Panjangkan 4–5 harakat (Mad Wajib/Jaiz) atau 6 harakat (Mad Lazim)."
                        )
                    )
                }
                continue
            }

            if (c.hasSmallHighMeem) {
                val nextIdx = nextLetterIndex(clusters, i)
                val snip = snippetAround(i, if (nextIdx != -1) nextIdx else i)
                if (seenKeys.add("IQLAB")) {
                    detected.add(
                        DetectedTajwid(
                            TajwidRuleType.IQLAB,
                            snip,
                            "Nun sukun/tanwin bertemu Ba (ب) ditukar bunyinya menjadi Mim samar disertai dengung 2 harakat."
                        )
                    )
                }
                continue
            }

            val isNunSukun = c.base == 'ن' && c.hasSukun
            val isTanwin = c.hasTanwin
            if (isNunSukun || isTanwin) {
                var nextIdx = nextLetterIndex(clusters, i)
                if (isTanwin && nextIdx != -1) {
                    val nx = clusters[nextIdx]
                    if ((nx.base == 'ا' || nx.base == 'ى') && nx.isBareLetter) {
                        nextIdx = nextLetterIndex(clusters, nextIdx)
                    }
                }
                if (nextIdx != -1) {
                    val nextBase = clusters[nextIdx].base
                    val snip = snippetAround(i, nextIdx)
                    val rule = when {
                        nextBase == 'ب' -> TajwidRuleType.IQLAB
                        nextBase in IDGHAM_BIGHUNNAH -> TajwidRuleType.IDGHAM_BIGHUNNAH
                        nextBase in IDGHAM_BILAGHUNNAH -> TajwidRuleType.IDGHAM_BILAGHUNNAH
                        nextBase in IKHFA_LETTERS -> TajwidRuleType.IKHFA
                        else -> null
                    }
                    if (rule != null && seenKeys.add("${rule.name}_$nextBase")) {
                        val triggerLabel = if (isNunSukun) "Nun sukun (نْ)" else "Tanwin"
                        detected.add(
                            DetectedTajwid(
                                rule,
                                snip,
                                "$triggerLabel bertemu huruf $nextBase — ${rule.summary}"
                            )
                        )
                    }
                }
                continue
            }

            if (c.base == 'م' && c.hasSukun) {
                val nextIdx = nextLetterIndex(clusters, i)
                if (nextIdx != -1) {
                    val nextBase = clusters[nextIdx].base
                    val snip = snippetAround(i, nextIdx)
                    if (nextBase == 'ب' && seenKeys.add("IKHFA_SYAFAWI")) {
                        detected.add(
                            DetectedTajwid(
                                TajwidRuleType.IKHFA_SYAFAWI,
                                snip,
                                "Mim sukun (مْ) bertemu Ba (ب) dibaca samar di dua bibir sambil mendengung 2 harakat."
                            )
                        )
                    } else if (nextBase == 'م' && seenKeys.add("IDGHAM_MIMI")) {
                        detected.add(
                            DetectedTajwid(
                                TajwidRuleType.IDGHAM_MIMI,
                                snip,
                                "Mim sukun (مْ) bertemu Mim (م) dilebur menjadi satu dengan dengung 2 harakat."
                            )
                        )
                    }
                }
                continue
            }

            if (c.base in QALQALAH_LETTERS) {
                val isKubra = isLastArabicLetter(clusters, i)
                val isSughra = c.hasSukun && !isKubra
                if (isSughra || isKubra) {
                    val snip = snippetAround(i)
                    val kind = if (isKubra) "Kubra (akhir ayat/waqaf)" else "Sughra (tengah kata)"
                    if (seenKeys.add("QALQALAH_${c.base}_$isKubra")) {
                        detected.add(
                            DetectedTajwid(
                                TajwidRuleType.QALQALAH,
                                snip,
                                "Qalqalah $kind pada huruf ${c.base}: pantulkan suara dengan ${if (isKubra) "mantap dan jelas" else "pantulan ringan"}."
                            )
                        )
                    }
                }
            }
        }

        return detected
    }

    fun extractUniqueLetters(text: String): List<MakhrajLetter> {
        val present = HashSet<String>()
        for (ch in text) {
            val normalized = when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> "ا"
                'ئ', 'ؤ', 'ء' -> "ء"
                'ة' -> "ت"
                'ى' -> "ي"
                else -> ch.toString()
            }
            present.add(normalized)
        }
        return MakhrajCatalog.letters.filter { it.letter in present }
    }
}

object TajwidCatalog {
    val categories = listOf("Semua", "Nun & Tanwin", "Mim Sukun", "Mad", "Qalqalah", "Lainnya")

    val guides: List<TajwidRuleGuide> = listOf(
        TajwidRuleGuide(
            id = "izhar_halqi",
            category = "Nun & Tanwin",
            name = "Izhar Halqi",
            arabicName = "إِظْهَارٌ حَلْقِيٌّ",
            accentLight = Color(0xFF0F766E),
            accentDark = Color(0xFF2DD4BF),
            letters = listOf("ء", "ه", "ع", "ح", "غ", "خ"),
            duration = "Jelas (1 ketuk)",
            explanation = "Membaca Nun sukun (نْ) atau tanwin (ـً ـٍ ـٌ) secara jelas, tegas, dan tanpa dengung ketika bertemu salah satu dari 6 huruf tenggorokan.",
            howToRead = "Tempelkan ujung lidah ke gusi atas untuk membunyikan N secara jernih, lalu segera berpindah ke huruf tenggorokan tanpa menahan dengung.",
            exampleArabic = "مِنْ خَوْفٍ • كُفُوًا اَحَدٌ",
            exampleLatin = "Min khaufin • Kufuwan aḥad",
            exampleNote = "نْ bertemu خ dan tanwin bertemu ا dibaca jelas."
        ),
        TajwidRuleGuide(
            id = "idgham_bighunnah",
            category = "Nun & Tanwin",
            name = "Idgham Bighunnah",
            arabicName = "إِدْغَامٌ بِغُنَّةٍ",
            accentLight = Color(0xFF0D9488),
            accentDark = Color(0xFF2DD4BF),
            letters = listOf("ي", "ن", "م", "و"),
            duration = "2 harakat (dengung)",
            explanation = "Memasukkan/melebur bunyi Nun sukun atau tanwin ke huruf ي ن م و (yanmu) sambil mendengung dari rongga hidung.",
            howToRead = "Ubah bunyi N/tanwin langsung melebur ke huruf berikutnya sambil ditahan dengung 2 harakat. Pengecualian dalam satu kata (دُنْيَا، بُنْيَانٌ، صِنْوَانٌ، قِنْوَانٌ) dibaca Izhar Mutlaq.",
            exampleArabic = "مَنْ يَّقُوْلُ • سِنَةٌ وَّلَا",
            exampleLatin = "May yaqūlu • Sinatuw wa lā",
            exampleNote = "Dilebur ke ي / و dengan suara dengung."
        ),
        TajwidRuleGuide(
            id = "idgham_bilaghunnah",
            category = "Nun & Tanwin",
            name = "Idgham Bilaghunnah",
            arabicName = "إِدْغَامٌ بِلَا غُنَّةٍ",
            accentLight = Color(0xFF475569),
            accentDark = Color(0xFF94A3B8),
            letters = listOf("ل", "ر"),
            duration = "Tanpa dengung",
            explanation = "Melebur Nun sukun atau tanwin ke huruf Lam (ل) atau Ra (ر) secara sempurna tanpa menyisakan dengung.",
            howToRead = "Bunyi N hilang seluruhnya dan langsung menekan tasydid pada huruf ل atau ر secara bersih.",
            exampleArabic = "مِنْ رَّبِّهِمْ • وَيْلٌ لِّكُلِّ",
            exampleLatin = "Mir rabbihim • Wailul likulli",
            exampleNote = "Langsung masuk ke ر / ل tanpa dengung."
        ),
        TajwidRuleGuide(
            id = "iqlab",
            category = "Nun & Tanwin",
            name = "Iqlab",
            arabicName = "إِقْلَابٌ",
            accentLight = Color(0xFF0284C7),
            accentDark = Color(0xFF38BDF8),
            letters = listOf("ب"),
            duration = "2 harakat (dengung)",
            explanation = "Membalikkan bunyi Nun sukun atau tanwin menjadi bunyi Mim (م) yang samar ketika bertemu huruf Ba (ب).",
            howToRead = "Katupkan kedua bibir secara ringan (tidak ditekan kuat) saat membunyikan Mim samar, tahan dengung di hidung 2 harakat, lalu lepaskan ke huruf ب.",
            exampleArabic = "مِنْۢ بَعْدِ • سَمِيْعٌۢ بَصِيْرٌ",
            exampleLatin = "Mim ba‘di • Samī‘um baṣīr",
            exampleNote = "Terdapat tanda Mim kecil (ۢ) pada mushaf Kemenag."
        ),
        TajwidRuleGuide(
            id = "ikhfa_haqiqi",
            category = "Nun & Tanwin",
            name = "Ikhfa' Haqiqi",
            arabicName = "إِخْفَاءٌ حَقِيْقِيٌّ",
            accentLight = Color(0xFFD97706),
            accentDark = Color(0xFFFBBF24),
            letters = listOf("ت", "ث", "ج", "د", "ذ", "ز", "س", "ش", "ص", "ض", "ط", "ظ", "ف", "ق", "ك"),
            duration = "2 harakat (dengung)",
            explanation = "Menyamarkan bunyi Nun sukun atau tanwin antara Izhar dan Idgham disertai dengung ketika bertemu 15 huruf ikhfa'.",
            howToRead = "Posisikan lidah bersiap menuju makhraj huruf setelahnya sambil mengalirkan dengung dari hidung. Jika huruf berikutnya tebal (ص ض ط ظ ق), dengung ikut terdengar tebal (tafkhim).",
            exampleArabic = "مِنْ شَرِّ • الْاِنْسَانَ • عِنْدَهٗٓ",
            exampleLatin = "Min syarri • Al-insāna • ‘Indahū",
            exampleNote = "Suara N disamarkan 2 harakat mengikuti makhraj huruf berikutnya."
        ),
        TajwidRuleGuide(
            id = "ghunnah",
            category = "Nun & Tanwin",
            name = "Ghunnah Musyaddadah",
            arabicName = "غُنَّةٌ مُشَدَّدَةٌ",
            accentLight = Color(0xFF059669),
            accentDark = Color(0xFF34D399),
            letters = listOf("نّ", "مّ"),
            duration = "2 harakat (dengung)",
            explanation = "Setiap huruf Nun bertasydid (نّ) atau Mim bertasydid (مّ) wajib dibaca mendengung sempurna dari rongga hidung (Al-Khaisyum).",
            howToRead = "Tahan tekanan tasydid pada ن atau م sekitar dua ketukan stabil hingga getaran suara terasa di pangkal hidung.",
            exampleArabic = "اِنَّآ • عَمَّ • مِنَ الْجِنَّةِ وَالنَّاسِ",
            exampleLatin = "Innā • ‘Amma • Minal-jinnati wan-nās",
            exampleNote = "Tingkatan ghunnah paling kuat (akmal)."
        ),
        TajwidRuleGuide(
            id = "ikhfa_syafawi",
            category = "Mim Sukun",
            name = "Ikhfa' Syafawi",
            arabicName = "إِخْفَاءٌ شَفَوِيٌّ",
            accentLight = Color(0xFFEA580C),
            accentDark = Color(0xFFFB923C),
            letters = listOf("مْ", "ب"),
            duration = "2 harakat (dengung)",
            explanation = "Apabila Mim sukun (مْ) bertemu huruf Ba (ب), dibaca samar di kedua bibir dengan disertai dengung.",
            howToRead = "Pertemukan dua bibir dengan lembut tanpa ditekan keras, alirkan dengung 2 harakat, lalu lanjutkan ke huruf ب.",
            exampleArabic = "تَرْمِيْهِمْ بِحِجَارَةٍ",
            exampleLatin = "Tarmīhim biḥijārah",
            exampleNote = "Syafawi artinya berkaitan dengan dua bibir."
        ),
        TajwidRuleGuide(
            id = "idgham_mimi",
            category = "Mim Sukun",
            name = "Idgham Mimi (Mutamatsilain)",
            arabicName = "إِدْغَامٌ مِيْمِيٌّ",
            accentLight = Color(0xFF16A34A),
            accentDark = Color(0xFF4ADE80),
            letters = listOf("مْ", "م"),
            duration = "2 harakat (dengung)",
            explanation = "Apabila Mim sukun (مْ) bertemu huruf Mim (م), kedua huruf dilebur menjadi satu Mim bertasydid dengan dengung.",
            howToRead = "Rapatkan kedua bibir seperti mengucapkan satu Mim panjang yang berdengung selama 2 harakat.",
            exampleArabic = "لَهُمْ مَّغْفِرَةٌ • عَلَيْهِمْ مُّؤْصَدَةٌ",
            exampleLatin = "Lahum magfirah • ‘Alaihim mu’ṣadah",
            exampleNote = "Disebut juga Idgham Mutamatsilain Shaghir."
        ),
        TajwidRuleGuide(
            id = "izhar_syafawi",
            category = "Mim Sukun",
            name = "Izhar Syafawi",
            arabicName = "إِظْهَارٌ شَفَوِيٌّ",
            accentLight = Color(0xFF0E7490),
            accentDark = Color(0xFF22D3EE),
            letters = listOf("مْ", "26 huruf"),
            duration = "Jelas (tanpa dengung panjang)",
            explanation = "Apabila Mim sukun (مْ) bertemu semua huruf hijaiyah selain م dan ب, wajib dibaca jelas tanpa dengung.",
            howToRead = "Hati-hati terutama saat Mim sukun bertemu و atau ف — jangan sampai melebur atau terdengar samar karena makhrajnya berdekatan.",
            exampleArabic = "اَلَمْ نَشْرَحْ • لَكُمْ دِيْنُكُمْ وَلِيَ",
            exampleLatin = "Alam nasyraḥ • Lakum dīnukum wa liya",
            exampleNote = "Rapatkan bibir dengan mantap lalu lepas cepat."
        ),
        TajwidRuleGuide(
            id = "qalqalah_sughra",
            category = "Qalqalah",
            name = "Qalqalah Sughra",
            arabicName = "قَلْقَلَةٌ صُغْرَى",
            accentLight = Color(0xFFE11D48),
            accentDark = Color(0xFFFB7185),
            letters = listOf("ق", "ط", "ب", "ج", "د"),
            duration = "Pantulan ringan",
            explanation = "Huruf ق ط ب ج د (baju di toko) yang berharakat sukun asli di tengah kata atau kalimat.",
            howToRead = "Berikan pantulan suara yang halus dan cepat tanpa menyerupai vokal fathah/kasrah/dammah penuh.",
            exampleArabic = "يَدْخُلُوْنَ • الْاَبْتَرُ • يَجْعَلْ",
            exampleLatin = "Yadkhulūna • Al-abtar • Yaj‘al",
            exampleNote = "Sughra artinya kecil/ringan."
        ),
        TajwidRuleGuide(
            id = "qalqalah_kubra",
            category = "Qalqalah",
            name = "Qalqalah Kubra",
            arabicName = "قَلْقَلَةٌ كُبْرَى",
            accentLight = Color(0xFFBE123C),
            accentDark = Color(0xFFFDA4AF),
            letters = listOf("ق", "ط", "ب", "ج", "د"),
            duration = "Pantulan mantap",
            explanation = "Huruf ق ط ب ج د yang berada di akhir kalimat/ayat sehingga disukunkan karena waqaf (berhenti).",
            howToRead = "Pantulkan dengan jelas dan lebih mantap dibanding Sughra. Jika bertasydid (seperti بِالْحَقِّ), tahan tasydidnya sebentar lalu pantulkan (Akbar).",
            exampleArabic = "قُلْ هُوَ اللّٰهُ اَحَدٌ • بِرَبِّ الْفَلَقِ",
            exampleLatin = "Qul huwallāhu aḥad • Birabbil-falaq",
            exampleNote = "Kubra artinya besar/jelas."
        ),
        TajwidRuleGuide(
            id = "mad_thabii",
            category = "Mad",
            name = "Mad Thabi'i (Asli)",
            arabicName = "مَدٌّ طَبِيْعِيٌّ",
            accentLight = Color(0xFF9333EA),
            accentDark = Color(0xFFC084FC),
            letters = listOf("ا", "و", "ي", "ٰ"),
            duration = "2 harakat",
            explanation = "Fathah diikuti Alif, Kasrah diikuti Ya sukun, atau Dammah diikuti Waw sukun tanpa sebab hamzah atau sukun sesudahnya.",
            howToRead = "Panjangkan suara tepat 2 ketukan alami (sekitar 1 detik), tidak terpotong dan tidak berlebihan.",
            exampleArabic = "الرَّحْمٰنِ • الرَّحِيْمِ • يُوْلَدْ",
            exampleLatin = "Ar-raḥmāni • Ar-raḥīm • Yūlad",
            exampleNote = "Termasuk tanda harakat berdiri / alif khanjariyah (ٰ)."
        ),
        TajwidRuleGuide(
            id = "mad_wajib",
            category = "Mad",
            name = "Mad Wajib Muttashil",
            arabicName = "مَدٌّ وَاجِبٌ مُتَّصِلٌ",
            accentLight = Color(0xFF7C3AED),
            accentDark = Color(0xFFA78BFA),
            letters = listOf("ـٓ", "ء"),
            duration = "4–5 harakat",
            explanation = "Mad Thabi'i bertemu Hamzah (ء) dalam satu kata yang sama.",
            howToRead = "Tahan panjang suara secara konsisten antara 4 hingga 5 harakat (dan 6 harakat bila diwaqafkan pada huruf hamzah).",
            exampleArabic = "اِذَا جَاۤءَ • بِمَا شَاۤءَ",
            exampleLatin = "Iżā jā’a • Bimā syā’a",
            exampleNote = "Ditandai bendera mad (ۤ) pada mushaf."
        ),
        TajwidRuleGuide(
            id = "mad_jaiz",
            category = "Mad",
            name = "Mad Jaiz Munfashil",
            arabicName = "مَدٌّ جَائِزٌ مُنْفَصِلٌ",
            accentLight = Color(0xFF6D28D9),
            accentDark = Color(0xFF8B5CF6),
            letters = listOf("ـٓ", "ا"),
            duration = "4–5 harakat",
            explanation = "Mad Thabi'i di akhir kata bertemu Hamzah di awal kata berikutnya.",
            howToRead = "Dalam riwayat Hafs 'an Ashim (standar Kemenag RI), umumnya dibaca panjang 4–5 harakat (sebagian thariq membolehkan 2 harakat).",
            exampleArabic = "اِنَّآ اَعْطَيْنٰكَ • لَآ اَعْبُدُ",
            exampleLatin = "Innā a‘ṭaināka • Lā a‘budu",
            exampleNote = "Jaga konsistensi panjang sepanjang satu sesi bacaan."
        ),
        TajwidRuleGuide(
            id = "mad_lazim",
            category = "Mad",
            name = "Mad Lazim Mutsaqqal Kalimi",
            arabicName = "مَدٌّ لَازِمٌ مُثَقَّلٌ كَلِمِيٌّ",
            accentLight = Color(0xFF5B21B6),
            accentDark = Color(0xFFDDD6FE),
            letters = listOf("ـٓ", "ّ"),
            duration = "6 harakat (wajib)",
            explanation = "Mad Thabi'i bertemu huruf bertasydid dalam satu kata.",
            howToRead = "Wajib dipanjangkan penuh 6 harakat lalu langsung ditekan pada huruf bertasydid berikutnya.",
            exampleArabic = "وَلَا الضَّاۤلِّيْنَ",
            exampleLatin = "Wa laḍ-ḍāllīn",
            exampleNote = "Terdapat pada akhir Surah Al-Fatihah."
        ),
        TajwidRuleGuide(
            id = "ra_tafkhim_tarqiq",
            category = "Lainnya",
            name = "Hukum Ra (Tafkhim & Tarqiq)",
            arabicName = "تَفْخِيْمٌ وَتَرْقِيْقُ الرَّاءِ",
            accentLight = Color(0xFF0369A1),
            accentDark = Color(0xFF7DD3FC),
            letters = listOf("ر"),
            duration = "Tebal / Tipis",
            explanation = "Ra dibaca tebal (Tafkhim) saat berharakat fathah/dammah atau sukun didahului fathah/dammah; dibaca tipis (Tarqiq) saat kasrah atau sukun didahului kasrah asli.",
            howToRead = "Untuk Tafkhim angkat pangkal lidah sehingga bunyi menggema bulat. Untuk Tarqiq biarkan pangkal lidah datar dan ringan.",
            exampleArabic = "الرَّحْمٰنِ (Tebal) • بِرَبِّ • فِرْعَوْنَ (Tipis)",
            exampleLatin = "Ar-raḥmāni • Fir‘auna",
            exampleNote = "Hindari getaran berlebih (takrir) saat melafalkan Ra."
        ),
        TajwidRuleGuide(
            id = "lam_jalalah",
            category = "Lainnya",
            name = "Lam Jalalah (Lafadz Allah)",
            arabicName = "لَامُ الْجَلَالَةِ",
            accentLight = Color(0xFF047857),
            accentDark = Color(0xFF6EE7B7),
            letters = listOf("ل", "اللّٰه"),
            duration = "Tebal / Tipis",
            explanation = "Huruf Lam pada lafadz اللّٰه dibaca tebal (Tafkhim) jika didahului fathah atau dammah, dan tipis (Tarqiq) jika didahului kasrah.",
            howToRead = "Perhatikan harakat huruf sebelum lafadz Allah: pada بِسْمِ اللّٰهِ dibaca tipis, pada هُوَ اللّٰهُ dibaca tebal.",
            exampleArabic = "هُوَ اللّٰهُ (Tebal) • بِسْمِ اللّٰهِ (Tipis)",
            exampleLatin = "Huwallāhu • Bismillāhi",
            exampleNote = "Salah satu kaidah paling sering muncul di setiap halaman Al-Qur'an."
        ),
        TajwidRuleGuide(
            id = "alif_lam",
            category = "Lainnya",
            name = "Alif Lam Qamariyah & Syamsiyah",
            arabicName = "اَلْ قَمَرِيَّةٌ وَشَمْسِيَّةٌ",
            accentLight = Color(0xFFB45309),
            accentDark = Color(0xFFFCD34D),
            letters = listOf("اَلْ", "ّ"),
            duration = "Jelas / Dilebur",
            explanation = "Qamariyah: Lam sukun dibaca jelas (contoh الْحَمْدُ). Syamsiyah: Lam melebur ke huruf bertasydid sesudahnya (contoh الرَّحْمٰنِ).",
            howToRead = "Di mushaf Indonesia sangat mudah dibedakan: Qamariyah memakai tanda sukun pada ل, Syamsiyah memakai tanda tasydid pada huruf berikutnya.",
            exampleArabic = "الْحَمْدُ (Qamariyah) • النَّاسُ (Syamsiyah)",
            exampleLatin = "Al-ḥamdu • An-nāsu",
            exampleNote = "14 huruf Qamariyah dan 14 huruf Syamsiyah."
        )
    )
}

object MakhrajCatalog {
    val letters: List<MakhrajLetter> = listOf(
        MakhrajLetter("ا", "Alif", "أَلِفٌ", MakhrajGroup.AL_JAUF, "Rongga mulut & tenggorokan (Mad)", "Jahr, Rakhawah, Istifal, Infitah", "Saat menjadi huruf mad setelah fathah, alirkan suara lega tanpa ditekan ke hidung.", "مَالِكِ", "Māliki"),
        MakhrajLetter("ب", "Ba", "بَاءٌ", MakhrajGroup.ASY_SYAFATAN, "Pertemuan dua bibir (basah)", "Jahr, Syiddah, Istifal, Infitah, Qalqalah", "Rapatkan kedua bibir mantap; saat sukun pantulkan tanpa tercampur huruf P.", "بِسْمِ • اَحَدْ/اَبْ", "Bism / Ab"),
        MakhrajLetter("ت", "Ta", "تَاءٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & pangkal gigi seri atas", "Hams, Syiddah, Istifal, Infitah", "Berikan hembusan nafas tipis (hams) saat sukun agar tidak terdengar seperti dal/tha.", "تَبَّتْ", "Tabbat"),
        MakhrajLetter("ث", "Tsa", "ثَاءٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & tepi gigi seri atas", "Hams, Rakhawah, Istifal, Infitah", "Keluarkan sedikit ujung lidah ke gigi seri atas; bunyinya lembut bukan seperti 'S'.", "الْكَوْثَرَ", "Al-kauṡar"),
        MakhrajLetter("ج", "Jim", "جِيْمٌ", MakhrajGroup.AL_LISAN, "Tengah lidah & langit-langit atas", "Jahr, Syiddah, Istifal, Infitah, Qalqalah", "Tengah lidah menempel rapat ke langit-langit tanpa desisan 'C' atau 'Z'.", "جَاۤءَ • يَجْعَلْ", "Jā’a / Yaj‘al"),
        MakhrajLetter("ح", "Ha", "حَاءٌ", MakhrajGroup.AL_HALQ, "Tengah tenggorokan (Wasathul Halq)", "Hams, Rakhawah, Istifal, Infitah", "Bunyinya bersih, halus, dan sedikit bergesek di tengah tenggorokan — bukan 'H' dada.", "الرَّحْمٰنِ", "Ar-raḥmān"),
        MakhrajLetter("خ", "Kha", "خَاءٌ", MakhrajGroup.AL_HALQ, "Ujung tenggorokan (Adnal Halq)", "Hams, Rakhawah, Isti'la, Infitah", "Tebalkan suara di tenggorokan bagian atas dekat pangkal lidah (bukan 'K' biasa).", "خَلَقَ", "Khalaqa"),
        MakhrajLetter("د", "Dal", "دَالٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & pangkal gigi seri atas", "Jahr, Syiddah, Istifal, Infitah, Qalqalah", "Saat sukun pantulkan dengan jelas tanpa menahan hembusan angin seperti Ta.", "اَحَدٌ • يَدْخُلُوْنَ", "Aḥad / Yadkhulūn"),
        MakhrajLetter("ذ", "Dzal", "ذَالٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & tepi gigi seri atas", "Jahr, Rakhawah, Istifal, Infitah", "Ujung lidah menyentuh ujung gigi atas dengan suara mengalir lembut (bukan 'Z').", "الَّذِيْ • اِذَا", "Allażī / Iżā"),
        MakhrajLetter("ر", "Ra", "رَاءٌ", MakhrajGroup.AL_LISAN, "Ujung lidah dekat gusi gigi seri atas", "Jahr, Tawassuth, Istifal, Infitah, Takrir, Inhiraf", "Jangan digetarkan berlebihan (cukup 1 sentuhan lembut); perhatikan hukum tebal/tipis.", "الرَّحِيْمِ • بِرَبِّ", "Ar-raḥīm / Birabbi"),
        MakhrajLetter("ز", "Zai", "زَايٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & dinding gigi seri bawah", "Jahr, Rakhawah, Istifal, Infitah, Safir", "Suara berdesis lembut dengan getaran pita suara (seperti lebah).", "زَمْزَمَ", "Zamzama"),
        MakhrajLetter("س", "Sin", "سِيْنٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & dinding gigi seri bawah", "Hams, Rakhawah, Istifal, Infitah, Safir", "Tipis dan berdesis ringan di celah gigi seri depan tanpa membulatkan bibir.", "السَّمٰوٰتِ", "As-samāwāt"),
        MakhrajLetter("ش", "Syin", "شِيْنٌ", MakhrajGroup.AL_LISAN, "Tengah lidah & langit-langit atas", "Hams, Rakhawah, Istifal, Infitah, Tafasyyi", "Hembuskan udara menyebar luas (tafasyyi) di dalam rongga mulut.", "شَرِّ • نَشْرَحْ", "Syarri / Nasyraḥ"),
        MakhrajLetter("ص", "Shad", "صَادٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & dinding gigi seri bawah (tebal)", "Hams, Rakhawah, Isti'la, Ithbaq, Safir", "Angkat pangkal lidah dan lengkungkan lidah ke atas agar suara tebal & bulat.", "الصِّرَاطَ", "Aṣ-ṣirāṭ"),
        MakhrajLetter("ض", "Dhad", "ضَادٌ", MakhrajGroup.AL_LISAN, "Sisi/tepi lidah & geraham atas", "Jahr, Rakhawah, Isti'la, Ithbaq, Istithalah", "Tebal dan sedikit memanjang (istithalah). Hindari terdengar seperti Dal atau Dzal.", "الضَّاۤلِّيْنَ", "Aḍ-ḍāllīn"),
        MakhrajLetter("ط", "Tha", "طَاءٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & pangkal gigi seri atas (tebal)", "Jahr, Syiddah, Isti'la, Ithbaq, Qalqalah", "Huruf terkuat dalam hijaiyah: pangkal lidah naik, tanpa desisan nafas (bukan 'T').", "اَعْطَيْنٰكَ", "A‘ṭaināka"),
        MakhrajLetter("ظ", "Zha", "ظَاءٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & tepi gigi seri atas (tebal)", "Jahr, Rakhawah, Isti'la, Ithbaq", "Sama seperti Dzal namun dengan pangkal lidah terangkat sehingga terdengar tebal.", "ظَهْرَكَ", "Ẓahraka"),
        MakhrajLetter("ع", "Ain", "عَيْنٌ", MakhrajGroup.AL_HALQ, "Tengah tenggorokan (Wasathul Halq)", "Jahr, Tawassuth, Istifal, Infitah", "Tekan lembut tengah tenggorokan; bunyinya bukan Hamzah (a) dan bukan 'NG'.", "نَعْبُدُ • الْعٰلَمِيْنَ", "Na‘budu / Al-‘ālamīn"),
        MakhrajLetter("غ", "Ghain", "غَيْنٌ", MakhrajGroup.AL_HALQ, "Ujung tenggorokan (Adnal Halq)", "Jahr, Rakhawah, Isti'la, Infitah", "Suara mengalir tebal di pangkal langit-langit & ujung tenggorokan (mirip kumur halus).", "غَيْرِ • الْمَغْضُوْبِ", "Gairi / Al-magḍūb"),
        MakhrajLetter("ف", "Fa", "فَاءٌ", MakhrajGroup.ASY_SYAFATAN, "Perut bibir bawah & ujung gigi seri atas", "Hams, Rakhawah, Istifal, Infitah", "Sentuhkan ujung gigi atas ke bagian dalam bibir bawah sambil mengalirkan nafas tipis.", "فِيْ • الْفَلَقِ", "Fī / Al-falaq"),
        MakhrajLetter("ق", "Qaf", "قَافٌ", MakhrajGroup.AL_LISAN, "Pangkal lidah & langit-langit lunak", "Jahr, Syiddah, Isti'la, Infitah, Qalqalah", "Lebih dalam & lebih tebal daripada Kaf; pantulkan kuat saat sukun/waqaf.", "قُلْ • الْعُقَدِ", "Qul / Al-‘uqad"),
        MakhrajLetter("ك", "Kaf", "كَافٌ", MakhrajGroup.AL_LISAN, "Pangkal lidah (sedikit di depan Qaf) & langit-langit", "Hams, Syiddah, Istifal, Infitah", "Tipis dan ada hembusan nafas halus saat sukun (hams), bukan pantulan Qalqalah.", "لَكَ • الْكَوْثَرَ", "Laka / Al-kauṡar"),
        MakhrajLetter("ل", "Lam", "لَامٌ", MakhrajGroup.AL_LISAN, "Tepi lidah bagian depan & gusi atas", "Jahr, Tawassuth, Istifal, Infitah, Inhiraf", "Tipis kecuali pada Lam Jalalah yang didahului fathah atau dammah.", "لِلّٰهِ • لَمْ", "Lillāhi / Lam"),
        MakhrajLetter("م", "Mim", "مِيْمٌ", MakhrajGroup.ASY_SYAFATAN, "Pertemuan dua bibir + rongga hidung", "Jahr, Tawassuth, Istifal, Infitah, Ghunnah", "Bibir menutup lembut dengan aliran suara sebagian ke rongga hidung (Al-Khaisyum).", "الْحَمْدُ • مٰلِكِ", "Al-ḥamdu / Māliki"),
        MakhrajLetter("ن", "Nun", "نُوْنٌ", MakhrajGroup.AL_LISAN, "Ujung lidah & gusi atas + rongga hidung", "Jahr, Tawassuth, Istifal, Infitah, Ghunnah", "Saat sukun/tasydid suara dengung berasal dari Al-Khaisyum (rongga hidung).", "النَّاسِ • نَسْتَعِيْنُ", "An-nās / Nasta‘īn"),
        MakhrajLetter("و", "Waw", "وَاوٌ", MakhrajGroup.ASY_SYAFATAN, "Membulatkan dua bibir (atau Al-Jauf saat Mad)", "Jahr, Rakhawah, Istifal, Infitah, Lin", "Bulatkan kedua bibir ke depan dengan rileks; saat menjadi mad mengalir di rongga mulut.", "وَاِيَّاكَ • يَوْمِ", "Wa iyyāka / Yaumi"),
        MakhrajLetter("ه", "Ha Besar", "هَاءٌ", MakhrajGroup.AL_HALQ, "Pangkal tenggorokan (Aqshal Halq)", "Hams, Rakhawah, Istifal, Infitah", "Keluar paling dalam di dada/pangkal tenggorokan secara lembut dan berhembus.", "اِهْدِنَا • هُوَ", "Ihdinā / Huwa"),
        MakhrajLetter("ء", "Hamzah", "هَمْزَةٌ", MakhrajGroup.AL_HALQ, "Pangkal tenggorokan (Aqshal Halq)", "Jahr, Syiddah, Istifal, Infitah", "Putuskan suara tegas tanpa dipantulkan seperti Qalqalah (bukan 'eh').", "اَنْعَمْتَ • شَاۤءَ", "An‘amta / Syā’a"),
        MakhrajLetter("ي", "Ya", "يَاءٌ", MakhrajGroup.AL_LISAN, "Tengah lidah & langit-langit (atau Al-Jauf saat Mad)", "Jahr, Rakhawah, Istifal, Infitah, Lin", "Saat berharakat/lin keluar dari tengah lidah; saat mad mengalir di rongga mulut.", "اِيَّاكَ • الدِّيْنِ", "Iyyāka / Ad-dīn")
    )

    val sifatList: List<SifatHurufItem> = listOf(
        SifatHurufItem("Hams", "الهَمْسُ", "Jahr", "فَـحَثَّهُ شَخْصٌ سَكَتَ", "Nafas tetap mengalir saat huruf diucapkan (terasa hembusan lembut terutama saat sukun)."),
        SifatHurufItem("Jahr", "الجَهْرُ", "Hams", "19 huruf selain Hams", "Nafas tertahan kuat karena pita suara bergetar rapat sehingga bunyi terdengar jernih & mantap."),
        SifatHurufItem("Syiddah", "الشِّدَّةُ", "Rakhawah", "أَجِدُ قَطٍ بَكَتْ", "Suara tertahan sejenak di makhrajnya sebelum dilepaskan (atau dipantulkan untuk Qalqalah)."),
        SifatHurufItem("Tawassuth", "التَّوَسُّطُ", "Antara Syiddah & Rakhawah", "لِنْ عُمَرَ", "Suara tidak tertahan penuh dan tidak mengalir lepas seluruhnya (sedang)."),
        SifatHurufItem("Isti'la", "الاِسْتِعْلَاءُ", "Istifal", "خُصَّ ضَغْطٍ قِظْ", "Pangkal lidah terangkat ke langit-langit atas sehingga menghasilkan bunyi tebal (Tafkhim)."),
        SifatHurufItem("Ithbaq", "الإِطْبَاقُ", "Infitah", "ص ض ط ظ", "Lidah melengkung rapat mendekati langit-langit atas; bunyi paling tebal dan menggema."),
        SifatHurufItem("Qalqalah", "القَلْقَلَةُ", null, "قُطْبُ جَدٍّ", "Suara memantul saat huruf sukun karena kuatnya sifat Syiddah dan Jahr."),
        SifatHurufItem("Safir", "الصَّفِيْرُ", null, "ص ز س", "Terdengar desisan tajam/lembut menyerupai siulan saat huruf dilafalkan."),
        SifatHurufItem("Tafasyyi", "التَّفَشِّي", null, "ش", "Menyebarnya angin secara merata di dalam rongga mulut."),
        SifatHurufItem("Istithalah", "الاِسْتِطَالَةُ", null, "ض", "Suara/makhraj sedikit memanjang dari tepi pangkal lidah hingga ujung lidah."),
        SifatHurufItem("Ghunnah", "الغُنَّةُ", null, "ن م", "Suara dengung alami yang keluar melalui rongga hidung (Al-Khaisyum).")
    )
}
