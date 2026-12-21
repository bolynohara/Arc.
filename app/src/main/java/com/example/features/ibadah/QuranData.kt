package com.example.features.ibadah

data class Ayah(
    val number: Int,
    val arabic: String,
    val latin: String,
    val translation: String
)

data class SurahInfo(
    val number: Int,
    val name: String,
    val arabicName: String,
    val meaning: String,
    val ayahCount: Int,
    val revelation: String,
    val juz: Int,
    val ayat: List<Ayah> = emptyList()
)

object QuranData {
    val completeAyatBySurah: Map<Int, List<Ayah>> = mapOf(
        1 to listOf(
            Ayah(1, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", "Bismillāhir-raḥmānir-raḥīm", "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang."),
            Ayah(2, "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ", "Al-ḥamdu lillāhi rabbil-‘ālamīn", "Segala puji bagi Allah, Tuhan seluruh alam,"),
            Ayah(3, "الرَّحْمٰنِ الرَّحِيْمِ", "Ar-raḥmānir-raḥīm", "Yang Maha Pengasih, Maha Penyayang,"),
            Ayah(4, "مٰلِكِ يَوْمِ الدِّيْنِ", "Māliki yaumid-dīn", "Pemilik hari pembalasan."),
            Ayah(5, "اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَعِيْنُ", "Iyyāka na‘budu wa iyyāka nasta‘īn", "Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami mohon pertolongan."),
            Ayah(6, "اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَ", "Ihdinaṣ-ṣirāṭal-mustaqīm", "Tunjukilah kami jalan yang lurus,"),
            Ayah(7, "صِرَاطَ الَّذِيْنَ اَنْعَمْتَ عَلَيْهِمْ ەۙ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّاۤلِّيْنَ", "Ṣirāṭallażīna an‘amta ‘alaihim gairil-magḍūbi ‘alaihim wa laḍ-ḍāllīn", "(yaitu) jalan orang-orang yang telah Engkau beri nikmat kepadanya; bukan (jalan) mereka yang dimurkai, dan bukan (pula jalan) mereka yang sesat.")
        ),
        2 to listOf(
            Ayah(255, "اَللّٰهُ لَآ اِلٰهَ اِلَّا هُوَۚ الْحَيُّ الْقَيُّوْمُ ەۚ لَا تَأْخُذُهٗ سِنَةٌ وَّلَا نَوْمٌۗ لَهٗ مَا فِى السَّمٰوٰتِ وَمَا فِى الْاَرْضِۗ مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهٗٓ اِلَّا بِاِذْنِهٖۗ يَعْلَمُ مَا بَيْنَ اَيْدِيْهِمْ وَمَا خَلْفَهُمْۚ وَلَا يُحِيْطُوْنَ بِشَيْءٍ مِّنْ عِلْمِهٖٓ اِلَّا بِمَا شَاۤءَۚ وَسِعَ كُرْسِيُّهُ السَّمٰوٰتِ وَالْاَرْضَۚ وَلَا يَـُٔوْدُهٗ حِفْظُهُمَاۚ وَهُوَ الْعَلِيُّ الْعَظِيْمُ", "Allāhu lā ilāha illā huwal-ḥayyul-qayyūm, lā ta’khużuhū sinatuw wa lā naum, lahū mā fis-samāwāti wa mā fil-arḍ...", "Ayat Kursi: Allah, tidak ada tuhan selain Dia. Yang Mahahidup, Yang terus menerus mengurus (makhluk-Nya), tidak mengantuk dan tidak tidur..."),
            Ayah(286, "لَا يُكَلِّفُ اللّٰهُ نَفْسًا اِلَّا وُسْعَهَا", "Lā yukallifullāhu nafsan illā wus‘ahā", "Allah tidak membebani seseorang melainkan sesuai dengan kesanggupannya.")
        ),
        94 to listOf(
            Ayah(1, "اَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Alam nasyraḥ laka ṣadrak", "Bukankah Kami telah melapangkan dadamu (Muhammad)?"),
            Ayah(2, "وَوَضَعْنَا عَنْكَ وِزْرَكَ", "Wa waḍa‘nā ‘anka wizrak", "Dan Kami pun telah menurunkan bebanmu darimu,"),
            Ayah(3, "الَّذِيْٓ اَنْقَضَ ظَهْرَكَ", "Allażī anqaḍa ẓahrak", "yang memberatkan punggungmu,"),
            Ayah(4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "Wa rafa‘nā laka żikrak", "dan Kami tinggikan sebutan (nama)mu bagimu."),
            Ayah(5, "فَاِنَّ مَعَ الْعُسْرِ يُسْرًا", "Fa inna ma‘al-‘usri yusrā", "Maka sesungguhnya beserta kesulitan ada kemudahan,"),
            Ayah(6, "اِنَّ مَعَ الْعُسْرِ يُسْرًا", "Inna ma‘al-‘usri yusrā", "sesungguhnya beserta kesulitan itu ada kemudahan."),
            Ayah(7, "فَاِذَا فَرَغْتَ فَانْصَبْ", "Fa iżā faragta fanṣab", "Maka apabila engkau telah selesai (dari sesuatu urusan), tetaplah bekerja keras (untuk urusan yang lain),"),
            Ayah(8, "وَاِلٰى رَبِّكَ فَارْغَبْ", "Wa ilā rabbika fargab", "dan hanya kepada Tuhanmulah engkau berharap.")
        ),
        103 to listOf(
            Ayah(1, "وَالْعَصْرِ", "Wal-‘aṣr", "Demi masa,"),
            Ayah(2, "اِنَّ الْاِنْسَانَ لَفِيْ خُسْرٍ", "Innal-insāna lafī khusr", "sungguh, manusia berada dalam kerugian,"),
            Ayah(3, "اِلَّا الَّذِيْنَ اٰمَنُوْا وَعَمِلُوا الصّٰلِحٰتِ وَتَوَاصَوْا بِالْحَقِّ ەۙ وَتَوَاصَوْا بِالصَّبْرِ", "Illallażīna āmanū wa ‘amiluṣ-ṣāliḥāti wa tawāṣau bil-ḥaqqi wa tawāṣau biṣ-ṣabr", "kecuali orang-orang yang beriman dan mengerjakan kebajikan serta saling menasihati untuk kebenaran dan saling menasihati untuk kesabaran.")
        ),
        108 to listOf(
            Ayah(1, "اِنَّآ اَعْطَيْنٰكَ الْكَوْثَرَ", "Innā a‘ṭainākal-kauṡar", "Sungguh, Kami telah memberimu (Muhammad) nikmat yang banyak."),
            Ayah(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Fa ṣalli lirabbika wanḥar", "Maka laksanakanlah salat karena Tuhanmu, dan berkurbanlah."),
            Ayah(3, "اِنَّ شَانِئَكَ هُوَ الْاَبْتَرُ", "Inna syāni’aka huwal-abtar", "Sungguh, orang-orang yang membencimu dialah yang terputus.")
        ),
        109 to listOf(
            Ayah(1, "قُلْ يٰٓاَيُّهَا الْكٰفِرُوْنَ", "Qul yā ayyuhal-kāfirūn", "Katakanlah (Muhammad), \"Wahai orang-orang kafir!\""),
            Ayah(2, "لَآ اَعْبُدُ مَا تَعْبُدُوْنَ", "Lā a‘budu mā ta‘budūn", "aku tidak akan menyembah apa yang kamu sembah,"),
            Ayah(3, "وَلَآ اَنْتُمْ عٰبِدُوْنَ مَآ اَعْبُدُ", "Wa lā antum ‘ābidūna mā a‘bud", "dan kamu bukan penyembah apa yang aku sembah,"),
            Ayah(4, "وَلَآ اَنَا۠ عَابِدٌ مَّا عَبَدْتُّمْ", "Wa lā ana ‘ābidum mā ‘abattum", "dan aku tidak pernah menjadi penyembah apa yang kamu sembah,"),
            Ayah(5, "وَلَآ اَنْتُمْ عٰبِدُوْنَ مَآ اَعْبُدُ", "Wa lā antum ‘ābidūna mā a‘bud", "dan kamu tidak pernah (pula) menjadi penyembah apa yang aku sembah."),
            Ayah(6, "لَكُمْ دِيْنُكُمْ وَلِيَ دِيْنِ", "Lakum dīnukum wa liya dīn", "Untukmu agamamu, dan untukku agamaku.")
        ),
        110 to listOf(
            Ayah(1, "اِذَا جَاۤءَ نَصْرُ اللّٰهِ وَالْفَتْحُ", "Iżā jā’a naṣrullāhi wal-fatḥ", "Apabila telah datang pertolongan Allah dan kemenangan,"),
            Ayah(2, "وَرَاَيْتَ النَّاسَ يَدْخُلُوْنَ فِيْ دِيْنِ اللّٰهِ اَفْوَاجًا", "Wa ra’aitan-nāsa yadkhulūna fī dīnillāhi afwājā", "dan engkau melihat manusia berbondong-bondong masuk agama Allah,"),
            Ayah(3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُۗ اِنَّهٗ كَانَ تَوَّابًا", "Fa sabbiḥ biḥamdi rabbika wastagfirh, innahū kāna tawwābā", "maka bertasbihlah dengan memuji Tuhanmu dan mohonlah ampunan kepada-Nya. Sungguh, Dia Maha Penerima tobat.")
        ),
        112 to listOf(
            Ayah(1, "قُلْ هُوَ اللّٰهُ اَحَدٌ", "Qul huwallāhu aḥad", "Katakanlah (Muhammad), \"Dialah Allah, Yang Maha Esa."),
            Ayah(2, "اَللّٰهُ الصَّمَدُ", "Allāhuṣ-ṣamad", "Allah tempat meminta segala sesuatu."),
            Ayah(3, "لَمْ يَلِدْ وَلَمْ يُوْلَدْ", "Lam yalid wa lam yūlad", "(Allah) tidak beranak dan tidak pula diperanakkan."),
            Ayah(4, "وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ", "Wa lam yakul lahū kufuwan aḥad", "Dan tidak ada sesuatu yang setara dengan Dia.\"")
        ),
        113 to listOf(
            Ayah(1, "قُلْ اَعُوْذُ بِرَبِّ الْفَلَقِ", "Qul a‘ūżu birabbil-falaq", "Katakanlah, \"Aku berlindung kepada Tuhan yang menguasai subuh (fajar),"),
            Ayah(2, "مِنْ شَرِّ مَا خَلَقَ", "Min syarri mā khalaq", "dari kejahatan (makhluk yang) Dia ciptakan,"),
            Ayah(3, "وَمِنْ شَرِّ غَاسِقٍ اِذَا وَقَبَ", "Wa min syarri gāsiqin iżā waqab", "dan dari kejahatan malam apabila telah gelap gulita,"),
            Ayah(4, "وَمِنْ شَرِّ النَّفّٰثٰتِ فِى الْعُقَدِ", "Wa min syarrin-naffāṡāti fil-‘uqad", "dan dari kejahatan (perempuan-perempuan) penyihir yang meniup pada buhul-buhul (talinya),"),
            Ayah(5, "وَمِنْ شَرِّ حَاسِدٍ اِذَا حَسَدَ", "Wa min syarri ḥāsidin iżā ḥasad", "dan dari kejahatan orang yang dengki apabila dia dengki.\"")
        ),
        114 to listOf(
            Ayah(1, "قُلْ اَعُوْذُ بِرَبِّ النَّاسِ", "Qul a‘ūżu birabbin-nās", "Katakanlah, \"Aku berlindung kepada Tuhannya manusia,"),
            Ayah(2, "مَلِكِ النَّاسِ", "Malikin-nās", "Raja manusia,"),
            Ayah(3, "اِلٰهِ النَّاسِ", "Ilāhin-nās", "sembahan manusia,"),
            Ayah(4, "مِنْ شَرِّ الْوَسْوَاسِ ەۙ الْخَنَّاسِ", "Min syarril-waswāsil-khannās", "dari kejahatan (bisikan) setan yang bersembunyi,"),
            Ayah(5, "الَّذِيْ يُوَسْوِسُ فِيْ صُدُوْرِ النَّاسِ", "Allażī yuwaswisu fī ṣudūrin-nās", "yang membisikkan (kejahatan) ke dalam dada manusia,"),
            Ayah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Minal-jinnati wan-nās", "dari (golongan) jin dan manusia.\"")
        )
    )

    private val rawIndex = listOf(
        Triple(1, "Al-Fatihah", "الفاتحة") to listOf("Pembukaan", "7", "Makkiyah", "1"),
        Triple(2, "Al-Baqarah", "البقرة") to listOf("Sapi Betina", "286", "Madaniyah", "1"),
        Triple(3, "Ali 'Imran", "آل عمران") to listOf("Keluarga Imran", "200", "Madaniyah", "3"),
        Triple(4, "An-Nisa'", "النساء") to listOf("Wanita", "176", "Madaniyah", "4"),
        Triple(5, "Al-Ma'idah", "المائدة") to listOf("Hidangan", "120", "Madaniyah", "6"),
        Triple(6, "Al-An'am", "الأنعام") to listOf("Binatang Ternak", "165", "Makkiyah", "7"),
        Triple(7, "Al-A'raf", "الأعراف") to listOf("Tempat Tertinggi", "206", "Makkiyah", "8"),
        Triple(8, "Al-Anfal", "الأنفال") to listOf("Rampasan Perang", "75", "Madaniyah", "9"),
        Triple(9, "At-Taubah", "التوبة") to listOf("Pengampunan", "129", "Madaniyah", "10"),
        Triple(10, "Yunus", "يونس") to listOf("Yunus", "109", "Makkiyah", "11"),
        Triple(11, "Hud", "هود") to listOf("Hud", "123", "Makkiyah", "11"),
        Triple(12, "Yusuf", "يوسف") to listOf("Yusuf", "111", "Makkiyah", "12"),
        Triple(13, "Ar-Ra'd", "الرعد") to listOf("Guruh", "43", "Madaniyah", "13"),
        Triple(14, "Ibrahim", "إبراهيم") to listOf("Ibrahim", "52", "Makkiyah", "13"),
        Triple(15, "Al-Hijr", "الحجر") to listOf("Hijr", "99", "Makkiyah", "14"),
        Triple(16, "An-Nahl", "النحل") to listOf("Lebah", "128", "Makkiyah", "14"),
        Triple(17, "Al-Isra'", "الإسراء") to listOf("Memperjalankan Malam", "111", "Makkiyah", "15"),
        Triple(18, "Al-Kahf", "الكهف") to listOf("Goa", "110", "Makkiyah", "15"),
        Triple(19, "Maryam", "مريم") to listOf("Maryam", "98", "Makkiyah", "16"),
        Triple(20, "Taha", "طه") to listOf("Taha", "135", "Makkiyah", "16"),
        Triple(21, "Al-Anbiya'", "الأنبياء") to listOf("Para Nabi", "112", "Makkiyah", "17"),
        Triple(22, "Al-Hajj", "الحج") to listOf("Haji", "78", "Madaniyah", "17"),
        Triple(23, "Al-Mu'minun", "المؤمنون") to listOf("Orang Beriman", "118", "Makkiyah", "18"),
        Triple(24, "An-Nur", "النور") to listOf("Cahaya", "64", "Madaniyah", "18"),
        Triple(25, "Al-Furqan", "الفرقان") to listOf("Pembeda", "77", "Makkiyah", "18"),
        Triple(26, "Asy-Syu'ara'", "الشعراء") to listOf("Para Penyair", "227", "Makkiyah", "19"),
        Triple(27, "An-Naml", "النمل") to listOf("Semut", "93", "Makkiyah", "19"),
        Triple(28, "Al-Qasas", "القصص") to listOf("Kisah-Kisah", "88", "Makkiyah", "20"),
        Triple(29, "Al-'Ankabut", "العنكبوت") to listOf("Laba-Laba", "69", "Makkiyah", "20"),
        Triple(30, "Ar-Rum", "الروم") to listOf("Bangsa Romawi", "60", "Makkiyah", "21"),
        Triple(31, "Luqman", "لقمان") to listOf("Luqman", "34", "Makkiyah", "21"),
        Triple(32, "As-Sajdah", "السجدة") to listOf("Sujud", "30", "Makkiyah", "21"),
        Triple(33, "Al-Ahzab", "الأحزاب") to listOf("Golongan Bersekutu", "73", "Madaniyah", "21"),
        Triple(34, "Saba'", "سبأ") to listOf("Kaum Saba", "54", "Makkiyah", "22"),
        Triple(35, "Fatir", "فاطر") to listOf("Pencipta", "45", "Makkiyah", "22"),
        Triple(36, "Yasin", "يس") to listOf("Yasin", "83", "Makkiyah", "22"),
        Triple(37, "As-Saffat", "الصافات") to listOf("Berbaris-baris", "182", "Makkiyah", "23"),
        Triple(38, "Sad", "ص") to listOf("Sad", "88", "Makkiyah", "23"),
        Triple(39, "Az-Zumar", "الزمر") to listOf("Rombongan", "75", "Makkiyah", "23"),
        Triple(40, "Gafir", "غافر") to listOf("Maha Pengampun", "85", "Makkiyah", "24"),
        Triple(41, "Fussilat", "فصلت") to listOf("Yang Dijelaskan", "54", "Makkiyah", "24"),
        Triple(42, "Asy-Syura", "الشورى") to listOf("Musyawarah", "53", "Makkiyah", "25"),
        Triple(43, "Az-Zukhruf", "الزخرف") to listOf("Perhiasan", "89", "Makkiyah", "25"),
        Triple(44, "Ad-Dukhan", "الدخان") to listOf("Kabut", "59", "Makkiyah", "25"),
        Triple(45, "Al-Jasiyah", "الجاثية") to listOf("Berlutut", "37", "Makkiyah", "25"),
        Triple(46, "Al-Ahqaf", "الأحقاف") to listOf("Bukit Pasir", "35", "Makkiyah", "26"),
        Triple(47, "Muhammad", "محمد") to listOf("Muhammad", "38", "Madaniyah", "26"),
        Triple(48, "Al-Fath", "الفتح") to listOf("Kemenangan", "29", "Madaniyah", "26"),
        Triple(49, "Al-Hujurat", "الحجرات") to listOf("Kamar-Kamar", "18", "Madaniyah", "26"),
        Triple(50, "Qaf", "ق") to listOf("Qaf", "45", "Makkiyah", "26"),
        Triple(51, "Az-Zariyat", "الذاريات") to listOf("Angin Menerbangkan", "60", "Makkiyah", "26"),
        Triple(52, "At-Tur", "الطور") to listOf("Bukit Tursina", "49", "Makkiyah", "27"),
        Triple(53, "An-Najm", "النجم") to listOf("Bintang", "62", "Makkiyah", "27"),
        Triple(54, "Al-Qamar", "القمر") to listOf("Bulan", "55", "Makkiyah", "27"),
        Triple(55, "Ar-Rahman", "الرحمن") to listOf("Maha Pemurah", "78", "Madaniyah", "27"),
        Triple(56, "Al-Waqi'ah", "الواقعة") to listOf("Hari Kiamat", "96", "Makkiyah", "27"),
        Triple(57, "Al-Hadid", "الحديد") to listOf("Besi", "29", "Madaniyah", "27"),
        Triple(58, "Al-Mujadilah", "المجادلة") to listOf("Wanita Mengajukan", "22", "Madaniyah", "28"),
        Triple(59, "Al-Hasyr", "الحشر") to listOf("Pengusiran", "24", "Madaniyah", "28"),
        Triple(60, "Al-Mumtahanah", "الممتحنة") to listOf("Wanita Diuji", "13", "Madaniyah", "28"),
        Triple(61, "As-Saff", "الصف") to listOf("Barisan", "14", "Madaniyah", "28"),
        Triple(62, "Al-Jumu'ah", "الجمعة") to listOf("Hari Jumat", "11", "Madaniyah", "28"),
        Triple(63, "Al-Munafiqun", "المنافقون") to listOf("Orang Munafik", "11", "Madaniyah", "28"),
        Triple(64, "At-Tagabun", "التغابن") to listOf("Hari Ditampakkan", "18", "Madaniyah", "28"),
        Triple(65, "At-Talaq", "الطلاق") to listOf("Talak", "12", "Madaniyah", "28"),
        Triple(66, "At-Tahrim", "التحريم") to listOf("Mengharamkan", "12", "Madaniyah", "28"),
        Triple(67, "Al-Mulk", "الملك") to listOf("Kerajaan", "30", "Makkiyah", "29"),
        Triple(68, "Al-Qalam", "القلم") to listOf("Pena", "52", "Makkiyah", "29"),
        Triple(69, "Al-Haqqah", "الحاقة") to listOf("Hari Kiamat", "52", "Makkiyah", "29"),
        Triple(70, "Al-Ma'arij", "المعارج") to listOf("Tempat Naik", "44", "Makkiyah", "29"),
        Triple(71, "Nuh", "نوح") to listOf("Nuh", "28", "Makkiyah", "29"),
        Triple(72, "Al-Jinn", "الجن") to listOf("Jin", "28", "Makkiyah", "29"),
        Triple(73, "Al-Muzzammil", "المزمل") to listOf("Orang Berselimut", "20", "Makkiyah", "29"),
        Triple(74, "Al-Muddassir", "المدثر") to listOf("Orang Berkemul", "56", "Makkiyah", "29"),
        Triple(75, "Al-Qiyamah", "القيامة") to listOf("Hari Kiamat", "40", "Makkiyah", "29"),
        Triple(76, "Al-Insan", "الإنسان") to listOf("Manusia", "31", "Madaniyah", "29"),
        Triple(77, "Al-Mursalat", "المرسلات") to listOf("Malaikat Diutus", "50", "Makkiyah", "29"),
        Triple(78, "An-Naba'", "النبأ") to listOf("Berita Besar", "40", "Makkiyah", "30"),
        Triple(79, "An-Nazi'at", "النازعات") to listOf("Malaikat Pencabut", "46", "Makkiyah", "30"),
        Triple(80, "'Abasa", "عبس") to listOf("Bermuka Masam", "42", "Makkiyah", "30"),
        Triple(81, "At-Takwir", "التكوير") to listOf("Menggulung", "29", "Makkiyah", "30"),
        Triple(82, "Al-Infitar", "الانفطار") to listOf("Terbelah", "19", "Makkiyah", "30"),
        Triple(83, "Al-Mutaffifin", "المطففين") to listOf("Orang Curang", "36", "Makkiyah", "30"),
        Triple(84, "Al-Insyiqaq", "الانشقاق") to listOf("Terbelah", "25", "Makkiyah", "30"),
        Triple(85, "Al-Buruj", "البروج") to listOf("Gugusan Bintang", "22", "Makkiyah", "30"),
        Triple(86, "At-Tariq", "الطارق") to listOf("Yang Datang Malam", "17", "Makkiyah", "30"),
        Triple(87, "Al-A'la", "الأعلى") to listOf("Yang Paling Tinggi", "19", "Makkiyah", "30"),
        Triple(88, "Al-Gasyiyah", "الغاشية") to listOf("Hari Pembalasan", "26", "Makkiyah", "30"),
        Triple(89, "Al-Fajr", "الفجر") to listOf("Fajar", "30", "Makkiyah", "30"),
        Triple(90, "Al-Balad", "البلد") to listOf("Negeri", "20", "Makkiyah", "30"),
        Triple(91, "Asy-Syams", "الشمس") to listOf("Matahari", "15", "Makkiyah", "30"),
        Triple(92, "Al-Lail", "الليل") to listOf("Malam", "21", "Makkiyah", "30"),
        Triple(93, "Ad-Duha", "الضحى") to listOf("Waktu Duha", "11", "Makkiyah", "30"),
        Triple(94, "Al-Insyirah", "الشرح") to listOf("Kelapangan", "8", "Makkiyah", "30"),
        Triple(95, "At-Tin", "التين") to listOf("Buah Tin", "8", "Makkiyah", "30"),
        Triple(96, "Al-'Alaq", "العلق") to listOf("Segumpal Darah", "19", "Makkiyah", "30"),
        Triple(97, "Al-Qadr", "القدر") to listOf("Kemuliaan", "5", "Makkiyah", "30"),
        Triple(98, "Al-Bayyinah", "البينة") to listOf("Pembuktian", "8", "Madaniyah", "30"),
        Triple(99, "Az-Zalzalah", "الزلزلة") to listOf("Kegoncangan", "8", "Madaniyah", "30"),
        Triple(100, "Al-'Adiyat", "العاديات") to listOf("Kuda Perang", "11", "Makkiyah", "30"),
        Triple(101, "Al-Qari'ah", "القارعة") to listOf("Hari Kiamat", "11", "Makkiyah", "30"),
        Triple(102, "At-Takasur", "التكاثر") to listOf("Bermegah-megahan", "8", "Makkiyah", "30"),
        Triple(103, "Al-'Asr", "العصر") to listOf("Masa", "3", "Makkiyah", "30"),
        Triple(104, "Al-Humazah", "الهمزة") to listOf("Pengumpat", "9", "Makkiyah", "30"),
        Triple(105, "Al-Fil", "الفيل") to listOf("Gajah", "5", "Makkiyah", "30"),
        Triple(106, "Quraisy", "قريش") to listOf("Suku Quraisy", "4", "Makkiyah", "30"),
        Triple(107, "Al-Ma'un", "الماعون") to listOf("Barang Berguna", "7", "Makkiyah", "30"),
        Triple(108, "Al-Kausar", "الكوثر") to listOf("Nikmat Berlimpah", "3", "Makkiyah", "30"),
        Triple(109, "Al-Kafirun", "الكافرون") to listOf("Orang-Orang Kafir", "6", "Makkiyah", "30"),
        Triple(110, "An-Nasr", "النصر") to listOf("Pertolongan", "3", "Madaniyah", "30"),
        Triple(111, "Al-Lahab", "المسد") to listOf("Gejolak Api", "5", "Makkiyah", "30"),
        Triple(112, "Al-Ikhlas", "الإخلاص") to listOf("Ikhlas", "4", "Makkiyah", "30"),
        Triple(113, "Al-Falaq", "الفلق") to listOf("Waktu Subuh", "5", "Makkiyah", "30"),
        Triple(114, "An-Nas", "الناس") to listOf("Manusia", "6", "Makkiyah", "30")
    )

    val surahs: List<SurahInfo> = rawIndex.map { (head, meta) ->
        SurahInfo(
            number = head.first,
            name = head.second,
            arabicName = head.third,
            meaning = meta[0],
            ayahCount = meta[1].toInt(),
            revelation = meta[2],
            juz = meta[3].toInt(),
            ayat = completeAyatBySurah[head.first].orEmpty()
        )
    }

    val dailyDzikir = listOf(
        Triple("سُبْحَانَ اللّٰهِ", "Subhanallah", "Maha Suci Allah"),
        Triple("اَلْحَمْدُ لِلّٰهِ", "Alhamdulillah", "Segala puji bagi Allah"),
        Triple("اَللّٰهُ اَكْبَرُ", "Allahu Akbar", "Allah Maha Besar"),
        Triple("اَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ", "Astaghfirullahal 'Azhim", "Aku memohon ampun kepada Allah Yang Maha Agung")
    )
}
