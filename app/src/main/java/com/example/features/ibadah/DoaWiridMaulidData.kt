package com.example.features.ibadah

enum class DevotionalCategory(val label: String) {
    DOA("Doa Harian"),
    DOA_SOLAT("Doa Solat"),
    WIRID("Wirid & Dzikir")
}

data class DevotionalItem(
    val id: String,
    val category: DevotionalCategory,
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val reference: String = "",
    val targetCount: Int = 0
)

object DoaWiridMaulidData {
    val items: List<DevotionalItem> = listOf(
        // ==================== DOA HARIAN (30) ====================
        DevotionalItem(
            id = "doa_orang_tua",
            category = DevotionalCategory.DOA,
            title = "Doa untuk Kedua Orang Tua",
            arabic = "رَبِّ اغْفِرْ لِيْ وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِيْ صَغِيْرًا",
            latin = "Rabbighfirlī wa liwālidayya warḥamhumā kamā rabbayānī ṣaghīrā.",
            translation = "Ya Tuhanku, ampunilah dosaku dan dosa kedua orang tuaku, serta sayangilah keduanya sebagaimana mereka telah mendidikku sewaktu kecil.",
            reference = "QS. Al-Isra' : 24"
        ),
        DevotionalItem(
            id = "doa_sapu_jagat",
            category = DevotionalCategory.DOA,
            title = "Doa Kebaikan Dunia & Akhirat",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            latin = "Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā ‘ażāban-nār.",
            translation = "Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, serta lindungilah kami dari siksa neraka.",
            reference = "QS. Al-Baqarah : 201"
        ),
        DevotionalItem(
            id = "doa_ilmu",
            category = DevotionalCategory.DOA,
            title = "Doa Mohon Ilmu Bermanfaat",
            arabic = "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            latin = "Allāhumma innī as’aluka ‘ilman nāfi‘an, wa rizqan ṭayyiban, wa ‘amalan mutaqabbalā.",
            translation = "Ya Allah, sungguh aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang baik (halal), dan amal yang diterima.",
            reference = "HR. Ibnu Majah"
        ),
        DevotionalItem(
            id = "doa_lapang_hati",
            category = DevotionalCategory.DOA,
            title = "Doa Kelapangan Hati",
            arabic = "رَبِّ اشْرَحْ لِيْ صَدْرِيْ وَيَسِّرْ لِيْ أَمْرِيْ وَاحْلُلْ عُقْدَةً مِّنْ لِّسَانِيْ يَفْقَهُوْا قَوْلِيْ",
            latin = "Rabbisyraḥ lī ṣadrī wa yassir lī amrī waḥlul ‘uqdatam mil lisānī yafqahū qaulī.",
            translation = "Ya Tuhanku, lapangkanlah dadaku, mudahkanlah urusanku, dan lepaskanlah kekakuan dari lidahku agar mereka mengerti perkataanku.",
            reference = "QS. Taha : 25-28"
        ),
        DevotionalItem(
            id = "doa_qunut",
            category = DevotionalCategory.DOA,
            title = "Doa Qunut Subuh",
            arabic = "اَللّٰهُمَّ اهْدِنِيْ فِيْمَنْ هَدَيْتَ، وَعَافِنِيْ فِيْمَنْ عَافَيْتَ، وَتَوَلَّنِيْ فِيْمَنْ تَوَلَّيْتَ، وَبَارِكْ لِيْ فِيْمَا أَعْطَيْتَ، وَقِنِيْ شَرَّ مَا قَضَيْتَ، فَإِنَّكَ تَقْضِيْ وَلَا يُقْضٰى عَلَيْكَ، وَإِنَّهٗ لَا يَذِلُّ مَنْ وَّالَيْتَ، وَلَا يَعِزُّ مَنْ عَادَيْتَ، تَبَارَكْتَ رَبَّنَا وَتَعَالَيْتَ، فَلَكَ الْحَمْدُ عَلٰى مَا قَضَيْتَ، وَأَسْتَغْفِرُكَ وَأَتُوْبُ إِلَيْكَ، وَصَلَّى اللّٰهُ عَلٰى سَيِّدِنَا مُحَمَّدٍ النَّبِيِّ الْأُمِّيِّ وَعَلٰى آلِهٖ وَصَحْبِهٖ وَسَلَّمْ",
            latin = "Allāhummahdinī fīman hadait, wa ‘āfinī fīman ‘āfait, wa tawallanī fīman tawallait, wa bārik lī fīmā a‘ṭait, wa qinī syarra mā qaḍait, fa innaka taqḍī wa lā yuqḍā ‘alaik, wa innahū lā yażillu maw-wālait, wa lā ya‘izzu man ‘ādait, tabārakta rabbanā wa ta‘ālait, falakal-ḥamdu ‘alā mā qaḍait, wa astaghfiruka wa atūbu ilaik, wa ṣallallāhu ‘alā sayyidinā Muḥammadinin-nabiyyil-ummiyyi wa ‘alā ālihī wa ṣaḥbihī wa sallam.",
            translation = "Ya Allah, berilah aku petunjuk sebagaimana orang yang telah Engkau beri petunjuk. Berilah aku kesehatan, lindungilah aku, berkahilah pemberian-Mu, dan lindungilah aku dari keburukan ketetapan-Mu. Sungguh Engkau menetapkan dan tiada yang menetapkan atas-Mu. Maha Suci Engkau ya Tuhan kami dan Maha Tinggi, bagi-Mu segala puji, aku mohon ampun dan bertaubat kepada-Mu.",
            reference = "Doa NU / Mazhab Syafi'i"
        ),
        DevotionalItem(
            id = "doa_selamat",
            category = DevotionalCategory.DOA,
            title = "Doa Selamat (Tolak Bala)",
            arabic = "اَللّٰهُمَّ إِنَّا نَسْأَلُكَ سَلَامَةً فِي الدِّيْنِ، وَعَافِيَةً فِي الْجَسَدِ، وَزِيَادَةً فِي الْعِلْمِ، وَبَرَكَةً فِي الرِّزْقِ، وَتَوْبَةً قَبْلَ الْمَوْتِ، وَرَحْمَةً عِنْدَ الْمَوْتِ، وَمَغْفِرَةً بَعْدَ الْمَوْتِ، اَللّٰهُمَّ هَوِّنْ عَلَيْنَا فِيْ سَكَرَاتِ الْمَوْتِ، وَالنَّجَاةَ مِنَ النَّارِ، وَالْعَفْوَ عِنْدَ الْحِسَابِ",
            latin = "Allāhumma innā nas’aluka salāmatan fid-dīn, wa ‘āfiyatan fil-jasad, wa ziyādatan fil-‘ilm, wa barakatan fir-rizq, wa taubatan qablal-maut, wa raḥmatan ‘indal-maut, wa maghfiratan ba‘dal-maut. Allāhumma hawwin ‘alainā fī sakarātil-maut, wan-najāta minan-nār, wal-‘afwa ‘indal-ḥisāb.",
            translation = "Ya Allah, kami memohon keselamatan dalam agama, kesehatan jasmani, tambahan ilmu, keberkahan rezeki, taubat sebelum mati, rahmat saat mati, dan ampunan setelah mati. Ya Allah, ringankanlah kami dalam sakaratul maut, selamatkanlah dari api neraka, dan berilah maaf pada hari hisab.",
            reference = "Doa Tradisi NU"
        ),
        DevotionalItem(
            id = "doa_sebelum_makan",
            category = DevotionalCategory.DOA,
            title = "Doa Sebelum Makan",
            arabic = "اَللّٰهُمَّ بَارِكْ لَنَا فِيْمَا رَزَقْتَنَا وَقِنَا عَذَابَ النَّارِ",
            latin = "Allāhumma bārik lanā fīmā razaqtanā wa qinā ‘ażāban-nār.",
            translation = "Ya Allah, berkahilah kami dalam rezeki yang telah Engkau berikan kepada kami dan peliharalah kami dari siksa neraka.",
            reference = "Doa Harian"
        ),
        DevotionalItem(
            id = "doa_sesudah_makan",
            category = DevotionalCategory.DOA,
            title = "Doa Sesudah Makan",
            arabic = "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِيْنَ",
            latin = "Alḥamdulillāhillażī aṭ‘amanā wa saqānā wa ja‘alanā muslimīn.",
            translation = "Segala puji bagi Allah yang telah memberi kami makan dan minum, serta menjadikan kami termasuk golongan orang-orang muslim.",
            reference = "HR. Abu Daud"
        ),
        DevotionalItem(
            id = "doa_sebelum_tidur",
            category = DevotionalCategory.DOA,
            title = "Doa Sebelum Tidur",
            arabic = "بِسْمِكَ اللّٰهُمَّ أَحْيَا وَبِسْمِكَ أَمُوْتُ",
            latin = "Bismikallāhumma aḥyā wa bismika amūt.",
            translation = "Dengan nama-Mu ya Allah aku hidup dan dengan nama-Mu aku mati.",
            reference = "HR. Bukhari"
        ),
        DevotionalItem(
            id = "doa_bangun_tidur",
            category = DevotionalCategory.DOA,
            title = "Doa Bangun Tidur",
            arabic = "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُوْرُ",
            latin = "Alḥamdulillāhillażī aḥyānā ba‘da mā amātanā wa ilaihin-nusyūr.",
            translation = "Segala puji bagi Allah yang telah menghidupkan kami kembali setelah mematikan kami, dan kepada-Nya kami dibangkitkan.",
            reference = "HR. Bukhari"
        ),
        DevotionalItem(
            id = "doa_keluar_rumah",
            category = DevotionalCategory.DOA,
            title = "Doa Keluar Rumah",
            arabic = "بِسْمِ اللّٰهِ تَوَكَّلْتُ عَلَى اللّٰهِ، لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ",
            latin = "Bismillāhi tawakkaltu ‘alallāh, lā ḥaula wa lā quwwata illā billāh.",
            translation = "Dengan nama Allah, aku bertawakal kepada Allah; tidak ada daya dan kekuatan melainkan dengan pertolongan Allah.",
            reference = "HR. Abu Daud & Tirmidzi"
        ),
        DevotionalItem(
            id = "doa_masuk_rumah",
            category = DevotionalCategory.DOA,
            title = "Doa Masuk Rumah",
            arabic = "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ خَيْرَ الْمَوْلِجِ وَخَيْرَ الْمَخْرَجِ، بِسْمِ اللّٰهِ وَلَجْنَا، وَبِسْمِ اللّٰهِ خَرَجْنَا، وَعَلَى اللّٰهِ رَبِّنَا تَوَكَّلْنَا",
            latin = "Allāhumma innī as’aluka khairal-mauliji wa khairal-makhraji, bismillāhi walajnā wa bismillāhi kharajnā wa ‘alallāhi rabbinā tawakkalnā.",
            translation = "Ya Allah, aku memohon kebaikan saat masuk dan keluar rumah. Dengan nama Allah kami masuk, dengan nama Allah kami keluar, dan kepada Allah Tuhan kami kami bertawakal.",
            reference = "HR. Abu Daud"
        ),
        DevotionalItem(
            id = "doa_naik_kendaraan",
            category = DevotionalCategory.DOA,
            title = "Doa Naik Kendaraan",
            arabic = "سُبْحَانَ الَّذِيْ سَخَّرَ لَنَا هٰذَا وَمَا كُنَّا لَهٗ مُقْرِنِيْنَ وَإِنَّا إِلٰى رَبِّنَا لَمُنْقَلِبُوْنَ",
            latin = "Subḥānallażī sakhkhara lanā hāżā wa mā kunnā lahū muqrinīna wa innā ilā rabbinā lamunqalibūn.",
            translation = "Maha Suci Allah yang telah menundukkan kendaraan ini bagi kami, padahal sebelumnya kami tidak mampu menguasainya. Dan sesungguhnya hanya kepada Tuhan kami, kami akan kembali.",
            reference = "QS. Az-Zukhruf : 13-14"
        ),
        DevotionalItem(
            id = "doa_masuk_masjid",
            category = DevotionalCategory.DOA,
            title = "Doa Masuk Masjid",
            arabic = "اَللّٰهُمَّ افْتَحْ لِيْ أَبْوَابَ رَحْمَتِكَ",
            latin = "Allāhummaftaḥ lī abwāba raḥmatik.",
            translation = "Ya Allah, bukakanlah untukku pintu-pintu rahmat-Mu.",
            reference = "HR. Muslim"
        ),
        DevotionalItem(
            id = "doa_keluar_masjid",
            category = DevotionalCategory.DOA,
            title = "Doa Keluar Masjid",
            arabic = "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ مِنْ فَضْلِكَ",
            latin = "Allāhumma innī as’aluka min faḍlik.",
            translation = "Ya Allah, sungguh aku memohon kepada-Mu sebagian dari karunia-Mu.",
            reference = "HR. Muslim"
        ),
        DevotionalItem(
            id = "doa_masuk_wc",
            category = DevotionalCategory.DOA,
            title = "Doa Masuk Kamar Mandi",
            arabic = "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            latin = "Allāhumma innī a‘ūżu bika minal-khubuṡi wal-khabā’iṡ.",
            translation = "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari segala kejahatan dan kotoran (setan laki-laki dan perempuan).",
            reference = "HR. Bukhari & Muslim"
        ),
        DevotionalItem(
            id = "doa_keluar_wc",
            category = DevotionalCategory.DOA,
            title = "Doa Keluar Kamar Mandi",
            arabic = "غُفْرَانَكَ الْحَمْدُ لِلّٰهِ الَّذِيْ أَذْهَبَ عَنِّي الْأَذٰى وَعَافَانِيْ",
            latin = "Ghufrānaka alḥamdulillāhillażī ażhaba ‘annil-ażā wa ‘āfānī.",
            translation = "Aku memohon ampunan-Mu. Segala puji bagi Allah yang telah menghilangkan kotoran dariku dan menyehatkanku.",
            reference = "HR. Ibnu Majah & Abu Daud"
        ),
        DevotionalItem(
            id = "doa_bercermin",
            category = DevotionalCategory.DOA,
            title = "Doa Bercermin",
            arabic = "اَللّٰهُمَّ كَمَا حَسَّنْتَ خَلْقِيْ فَحَسِّنْ خُلُقِيْ",
            latin = "Allāhumma kamā ḥassanta khalqī fa ḥassin khuluqī.",
            translation = "Ya Allah, sebagaimana Engkau telah memperindah rupaku, maka perindahlah pula akhlakku.",
            reference = "HR. Ahmad"
        ),
        DevotionalItem(
            id = "doa_berpakaian",
            category = DevotionalCategory.DOA,
            title = "Doa Mengenakan Pakaian",
            arabic = "اَلْحَمْدُ لِلّٰهِ الَّذِيْ كَسَانِيْ هٰذَا وَرَزَقَنِيْهِ مِنْ غَيْرِ حَوْلٍ مِنِّيْ وَلَا قُوَّةٍ",
            latin = "Alḥamdulillāhillażī kasānī hāżā wa razaqanīhi min ghairi ḥaulin minnī wa lā quwwah.",
            translation = "Segala puji bagi Allah yang telah memakaikan pakaian ini kepadaku dan mengaruniakannya tanpa daya dan kekuatan dariku.",
            reference = "HR. Abu Daud & Tirmidzi"
        ),
        DevotionalItem(
            id = "doa_sebelum_wudhu",
            category = DevotionalCategory.DOA,
            title = "Doa Niat Wudhu",
            arabic = "نَوَيْتُ الْوُضُوْءَ لِرَفْعِ الْحَدَثِ الْأَصْغَرِ فَرْضًا لِلّٰهِ تَعَالٰى",
            latin = "Nawaitul-wuḍū’a liraf‘il-ḥadaṡil-aṣghari farḍan lillāhi ta‘ālā.",
            translation = "Aku berniat wudhu untuk menghilangkan hadats kecil fardhu karena Allah Ta'ala.",
            reference = "Fikih NU"
        ),
        DevotionalItem(
            id = "doa_sesudah_wudhu",
            category = DevotionalCategory.DOA,
            title = "Doa Sesudah Wudhu",
            arabic = "أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهٗ لَا شَرِيْكَ لَهٗ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهٗ وَرَسُوْلُهٗ، اَللّٰهُمَّ اجْعَلْنِيْ مِنَ التَّوَّابِيْنَ وَاجْعَلْنِيْ مِنَ الْمُتَطَهِّرِيْنَ، وَاجْعَلْنِيْ مِنْ عِبَادِكَ الصَّالِحِيْنَ",
            latin = "Asyhadu an lā ilāha illallāhu waḥdahū lā syarīka lah, wa asyhadu anna Muḥammadan ‘abduhū wa rasūluh. Allāhummaj‘alnī minat-tawwābīna waj‘alnī minal-mutaṭahhirīna waj‘alnī min ‘ibādikaṣ-ṣāliḥīn.",
            translation = "Aku bersaksi tiada tuhan selain Allah Yang Maha Esa, dan aku bersaksi Muhammad adalah hamba dan utusan-Nya. Ya Allah, jadikanlah aku termasuk orang yang bertaubat, orang yang bersuci, dan hamba-hamba-Mu yang shalih.",
            reference = "HR. Muslim & Tirmidzi"
        ),
        DevotionalItem(
            id = "doa_sebelum_belajar",
            category = DevotionalCategory.DOA,
            title = "Doa Sebelum Belajar",
            arabic = "رَضِيْتُ بِاللّٰهِ رَبًّا وَبِالْإِسْلَامِ دِيْنًا وَبِمُحَمَّدٍ نَبِيًّا وَرَسُوْلًا، رَبِّ زِدْنِيْ عِلْمًا وَارْزُقْنِيْ فَهْمًا",
            latin = "Raḍītu billāhi rabbā, wa bil-islāmi dīnā, wa bi Muḥammadin nabiyyaw wa rasūlā. Rabbi zidnī ‘ilman warzuqnī fahmā.",
            translation = "Aku ridha Allah sebagai Tuhanku, Islam sebagai agamaku, serta Muhammad sebagai nabi dan rasul. Ya Tuhanku, tambahkanlah kepadaku ilmu dan berilah aku pemahaman.",
            reference = "Doa Penuntut Ilmu"
        ),
        DevotionalItem(
            id = "doa_sesudah_belajar",
            category = DevotionalCategory.DOA,
            title = "Doa Sesudah Belajar",
            arabic = "اَللّٰهُمَّ إِنِّيْ أَسْتَوْدِعُكَ مَا عَلَّمْتَنِيْهِ فَارْدُدْهُ إِلَيَّ عِنْدَ حَاجَتِيْ إِلَيْهِ وَلَا تُنْسِنِيْهِ يَا رَبَّ الْعَالَمِيْنَ",
            latin = "Allāhumma innī astaudi‘uka mā ‘allamtanīhi fardudhu ilayya ‘inda ḥājatī ilaihi wa lā tunsinīhi yā rabbal-‘ālamīn.",
            translation = "Ya Allah, sesungguhnya aku menitipkan kepada-Mu apa yang telah Engkau ajarkan kepadaku, maka kembalikanlah ia kepadaku saat aku membutuhkannya dan janganlah Engkau buat aku melupakannya.",
            reference = "Doa Santri / NU"
        ),
        DevotionalItem(
            id = "doa_kesembuhan",
            category = DevotionalCategory.DOA,
            title = "Doa Mohon Kesembuhan",
            arabic = "اَللّٰهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَأْسَ، اشْفِ أَنْتَ الشَّافِيْ لَا شِفَاءَ إِلَّا شِفَاؤُكَ شِفَاءً لَا يُغَادِرُ سَقَمًا",
            latin = "Allāhumma rabban-nāsi ażhibil-ba’s, isyfi antasy-syāfī lā syifā’a illā syifā’uka syifā’an lā yughādiru saqamā.",
            translation = "Ya Allah, Tuhan seluruh manusia, hilangkanlah penyakit ini. Sembuhkanlah, Engkaulah Maha Penyembuh; tiada kesembuhan selain kesembuhan-Mu yang tidak meninggalkan sedikit pun sakit.",
            reference = "HR. Bukhari & Muslim"
        ),
        DevotionalItem(
            id = "doa_bebas_hutang",
            category = DevotionalCategory.DOA,
            title = "Doa Terhindar dari Hutang & Gelisah",
            arabic = "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ",
            latin = "Allāhumma innī a‘ūżu bika minal-hammi wal-ḥazan, wal-‘ajzi wal-kasal, wal-bukhli wal-jubn, wa ḍala‘id-daini wa ghalabatir-rijāl.",
            translation = "Ya Allah, aku berlindung kepada-Mu dari kegelisahan dan kesedihan, kelemahan dan kemalasan, sifat kikir dan pengecut, serta lilitan hutang dan tekanan orang lain.",
            reference = "HR. Bukhari"
        ),
        DevotionalItem(
            id = "doa_turun_hujan",
            category = DevotionalCategory.DOA,
            title = "Doa Ketika Turun Hujan",
            arabic = "اَللّٰهُمَّ صَيِّبًا نَافِعًا",
            latin = "Allāhumma ṣayyiban nāfi‘ā.",
            translation = "Ya Allah, turunkanlah hujan yang membawa manfaat.",
            reference = "HR. Bukhari"
        ),
        DevotionalItem(
            id = "doa_buka_puasa",
            category = DevotionalCategory.DOA,
            title = "Doa Berbuka Puasa",
            arabic = "اَللّٰهُمَّ لَكَ صُمْتُ وَبِكَ آمَنْتُ وَعَلٰى رِزْقِكَ أَفْطَرْتُ بِرَحْمَتِكَ يَا أَرْحَمَ الرَّاحِمِيْنَ",
            latin = "Allāhumma laka ṣumtu wa bika āmantu wa ‘alā rizqika afṭartu biraḥmatika yā arḥamar-rāḥimīn.",
            translation = "Ya Allah, karena-Mu aku berpuasa, kepada-Mu aku beriman, dan dengan rezeki-Mu aku berbuka, dengan rahmat-Mu wahai Dzat Yang Maha Penyayang.",
            reference = "HR. Abu Daud"
        ),
        DevotionalItem(
            id = "doa_keteguhan_hati",
            category = DevotionalCategory.DOA,
            title = "Doa Keteguhan Hati",
            arabic = "يَا مُقَلِّبَ الْقُلُوْبِ ثَبِّتْ قَلْبِيْ عَلٰى دِيْنِكَ",
            latin = "Yā muqallibal-qulūbi ṡabbit qalbī ‘alā dīnik.",
            translation = "Wahai Dzat yang membolak-balikkan hati, teguhkanlah hatiku di atas agama-Mu.",
            reference = "HR. Tirmidzi"
        ),
        DevotionalItem(
            id = "doa_khatam_quran",
            category = DevotionalCategory.DOA,
            title = "Doa Khatam Al-Qur'an (Lengkap)",
            arabic = "اَللّٰهُمَّ ارْحَمْنَا بِالْقُرْآنِ وَاجْعَلْهُ لَنَا إِمَامًا وَنُوْرًا وَهُدًى وَرَحْمَةً، اَللّٰهُمَّ ذَكِّرْنَا مِنْهُ مَا نَسِيْنَا وَعَلِّمْنَا مِنْهُ مَا جَهِلْنَا وَارْزُقْنَا تِلَاوَتَهٗ آنَاءَ اللَّيْلِ وَأَطْرَافَ النَّهَارِ وَاجْعَلْهُ لَنَا حُجَّةً يَا رَبَّ الْعَالَمِيْنَ",
            latin = "Allāhummarḥamnā bil-Qur’ān, waj‘alhu lanā imāmaw wa nūraw wa hudaw wa raḥmah. Allāhumma żakkirnā minhu mā nasīnā wa ‘allimnā minhu mā jahilnā warzuqnā tilāwatahū ānā’al-laili wa aṭrāfan-nahār, waj‘alhu lanā ḥujjatan yā rabbal-‘ālamīn.",
            translation = "Ya Allah, rahmatilah kami dengan Al-Qur'an. Jadikanlah ia pemimpin, cahaya, petunjuk, dan rahmat bagi kami. Ingatkan kami atas apa yang kami lupa darinya, ajarkan kami apa yang belum kami tahu, karuniakan kami kemampuan membacanya di waktu malam dan siang, serta jadikanlah ia hujjah (pembela) bagi kami wahai Tuhan semesta alam.",
            reference = "Doa Khatam Qur'an / NU"
        ),
        DevotionalItem(
            id = "sayyidul_istighfar",
            category = DevotionalCategory.DOA,
            title = "Sayyidul Istighfar",
            arabic = "اَللّٰهُمَّ أَنْتَ رَبِّيْ لَا إِلٰهَ إِلَّا أَنْتَ خَلَقْتَنِيْ وَأَنَا عَبْدُكَ وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوْذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوْءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوْءُ بِذَنْبِيْ فَاغْفِرْ لِيْ فَإِنَّهٗ لَا يَغْفِرُ الذُّنُوْبَ إِلَّا أَنْتَ",
            latin = "Allāhumma anta rabbī lā ilāha illā anta khalaqtanī wa ana ‘abduka wa ana ‘alā ‘ahdika wa wa‘dika mastaṭa‘tu, a‘ūżu bika min syarri mā ṣana‘tu, abū’u laka bini‘matika ‘alayya wa abū’u biżambī faghfirlī fa innahū lā yaghfiruż-żunūba illā ant.",
            translation = "Ya Allah, Engkau adalah Tuhanku, tiada tuhan selain Engkau. Engkau menciptakanku dan aku hamba-Mu. Aku berada dalam janji-Mu semampuku. Aku berlindung kepada-Mu dari keburukan yang aku perbuat, mengakui nikmat-Mu dan mengakui dosaku, maka ampunilah aku.",
            reference = "HR. Bukhari"
        ),
        DevotionalItem(
            id = "doa_safar",
            category = DevotionalCategory.DOA,
            title = "Doa Safar (Bepergian Jauh)",
            arabic = "اَللّٰهُ أَكْبَرُ (٣×) سُبْحَانَ الَّذِيْ سَخَّرَ لَنَا هٰذَا وَمَا كُنَّا لَهٗ مُقْرِنِيْنَ، وَإِنَّا إِلٰى رَبِّنَا لَمُنْقَلِبُوْنَ، اَللّٰهُمَّ إِنَّا نَسْأَلُكَ فِيْ سَفَرِنَا هٰذَا الْبِرَّ وَالتَّقْوٰى، وَمِنَ الْعَمَلِ مَا تَرْضٰى، اَللّٰهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هٰذَا وَاطْوِ عَنَّا بُعْدَهٗ، اَللّٰهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ وَالْخَلِيْفَةُ فِي الْأَهْلِ",
            latin = "Allāhu Akbar (3×). Subḥānallażī sakhkhara lanā hāżā wa mā kunnā lahū muqrinīn, wa innā ilā rabbinā lamunqalibūn. Allāhumma innā nas’aluka fī safarinā hāżal-birra wat-taqwā, wa minal-‘amali mā tarḍā. Allāhumma hawwin ‘alainā safaranā hāżā waṭwi ‘annā bu‘dah. Allāhumma antaṣ-ṣāḥibu fis-safari wal-khalīfatu fil-ahl.",
            translation = "Allah Maha Besar (3×). Maha Suci Allah yang menundukkan kendaraan ini bagi kami. Ya Allah, kami memohon kebaikan dan ketakwaan dalam perjalanan ini serta amal yang Engkau ridhai. Mudahkanlah perjalanan kami dan dekatkanlah jaraknya. Engkaulah teman dalam perjalanan dan penjaga bagi keluarga yang kami tinggalkan.",
            reference = "HR. Muslim"
        ),
        DevotionalItem(
            id = "doa_masuk_pasar",
            category = DevotionalCategory.DOA,
            title = "Doa Masuk Pasar / Tempat Usaha",
            arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهٗ لَا شَرِيْكَ لَهٗ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِيْ وَيُمِيْتُ وَهُوَ حَيٌّ لَا يَمُوْتُ، بِيَدِهِ الْخَيْرُ وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ",
            latin = "Lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu yuḥyī wa yumītu wa huwa ḥayyun lā yamūt, biyadihil-khairu wa huwa ‘alā kulli syai’in qadīr.",
            translation = "Tiada tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya. Milik-Nya kerajaan dan pujian, Dia menghidupkan dan mematikan serta Maha Hidup tiada mati. Di tangan-Nya segala kebaikan dan Dia Maha Kuasa atas segala sesuatu.",
            reference = "HR. Tirmidzi"
        ),
        DevotionalItem(
            id = "doa_menjenguk_sakit",
            category = DevotionalCategory.DOA,
            title = "Doa Menjenguk Orang Sakit",
            arabic = "لَا بَأْسَ طَهُوْرٌ إِنْ شَاءَ اللّٰهُ، أَسْأَلُ اللّٰهَ الْعَظِيْمَ رَبَّ الْعَرْشِ الْعَظِيْمِ أَنْ يَشْفِيَكَ",
            latin = "Lā ba’sa ṭahūrun in syā’allāh. As’alullāhal-‘aẓīm rabbal-‘arsyil-‘aẓīm ay-yasyfiyak.",
            translation = "Tidak mengapa, semoga sakit ini menjadi pembersih dosa insya Allah. Aku memohon kepada Allah Yang Maha Agung, Tuhan pemilik ‘Arsy yang agung, agar menyembuhkanmu.",
            reference = "HR. Bukhari & Abu Daud (7×)"
        ),
        DevotionalItem(
            id = "doa_mendengar_petir",
            category = DevotionalCategory.DOA,
            title = "Doa Ketika Mendengar Petir",
            arabic = "سُبْحَانَ الَّذِيْ يُسَبِّحُ الرَّعْدُ بِحَمْدِهٖ وَالْمَلَائِكَةُ مِنْ خِيْفَتِهٖ",
            latin = "Subḥānallażī yusabbiḥur-ra‘du biḥamdihī wal-malā’ikatu min khīfatih.",
            translation = "Maha Suci Allah yang petir bertasbih memuji-Nya, dan para malaikat pun bertasbih karena takut kepada-Nya.",
            reference = "Al-Muwaththa' Imam Malik"
        ),
        DevotionalItem(
            id = "doa_sesudah_adzan",
            category = DevotionalCategory.DOA,
            title = "Doa Sesudah Mendengar Adzan",
            arabic = "اَللّٰهُمَّ رَبَّ هٰذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ، آتِ سَيِّدَنَا مُحَمَّدًا الْوَسِيْلَةَ وَالْفَضِيْلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُوْدًا الَّذِيْ وَعَدْتَهٗ، إِنَّكَ لَا تُخْلِفُ الْمِيْعَادَ",
            latin = "Allāhumma rabba hāżihid-da‘watit-tāmmah waṣ-ṣalātil-qā’imah, āti sayyidanā Muḥammadanil-wasīlata wal-faḍīlah, wab‘aṡhu maqāmam maḥmūdanillażī wa‘adtah, innaka lā tukhliful-mī‘ād.",
            translation = "Ya Allah, Tuhan pemilik seruan yang sempurna ini dan shalat yang akan ditegakkan, berikanlah kepada Nabi Muhammad al-wasilah dan keutamaan, serta bangkitkanlah beliau pada kedudukan yang terpuji sebagaimana Engkau janjikan. Sungguh Engkau tidak menyalahi janji.",
            reference = "HR. Bukhari"
        ),
        DevotionalItem(
            id = "doa_anak_sholeh",
            category = DevotionalCategory.DOA,
            title = "Doa Keluarga & Keturunan Sholeh",
            arabic = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِيْنَ إِمَامًا",
            latin = "Rabbanā hab lanā min azwājinā wa żurriyyātinā qurrata a‘yuniw waj‘alnā lil-muttaqīna imāmā.",
            translation = "Ya Tuhan kami, anugerahkanlah kepada kami pasangan dan keturunan yang menjadi penyejuk hati kami, serta jadikanlah kami pemimpin bagi orang-orang yang bertakwa.",
            reference = "QS. Al-Furqan : 74"
        ),
        DevotionalItem(
            id = "doa_pengantin_baru",
            category = DevotionalCategory.DOA,
            title = "Doa untuk Pengantin Baru",
            arabic = "بَارَكَ اللّٰهُ لَكَ وَبَارَكَ عَلَيْكَ وَجَمَعَ بَيْنَكُمَا فِيْ خَيْرٍ",
            latin = "Bārakallāhu laka wa bāraka ‘alaika wa jama‘a bainakumā fī khair.",
            translation = "Semoga Allah memberkahimu di waktu bahagia dan memberkahimu di waktu sulit, serta mengumpulkan kalian berdua dalam kebaikan.",
            reference = "HR. Abu Daud & Tirmidzi"
        ),
        DevotionalItem(
            id = "doa_rezeki_halal",
            category = DevotionalCategory.DOA,
            title = "Doa Kecukupan & Rezeki Halal",
            arabic = "اَللّٰهُمَّ اكْفِنِيْ بِحَلَالِكَ عَنْ حَرَامِكَ وَأَغْنِنِيْ بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            latin = "Allāhummakfinī biḥalālika ‘an ḥarāmika wa aghninī bifaḍlika ‘amman siwāk.",
            translation = "Ya Allah, cukupilah aku dengan rezeki-Mu yang halal sehingga terhindar dari yang haram, dan kayakanlah aku dengan karunia-Mu sehingga tidak bergantung selain kepada-Mu.",
            reference = "HR. Tirmidzi"
        ),
        DevotionalItem(
            id = "doa_awal_tahun",
            category = DevotionalCategory.DOA,
            title = "Doa Awal Tahun Hijriah",
            arabic = "اَللّٰهُمَّ أَنْتَ الْأَبَدِيُّ الْقَدِيْمُ الْأَوَّلُ، وَعَلٰى فَضْلِكَ الْعَظِيْمِ وَكَرِيْمِ جُوْدِكَ الْمُعَوَّلُ، وَهٰذَا عَامٌ جَدِيْدٌ قَدْ أَقْبَلَ، أَسْأَلُكَ الْعِصْمَةَ فِيْهِ مِنَ الشَّيْطَانِ وَأَوْلِيَائِهٖ وَجُنُوْدِهٖ، وَالْعَوْنَ عَلٰى هٰذِهِ النَّفْسِ الْأَمَّارَةِ بِالسُّوْءِ، وَالْاِشْتِغَالَ بِمَا يُقَرِّبُنِيْ إِلَيْكَ زُلْفٰى يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            latin = "Allāhumma antal-abadiyyul-qadīmul-awwal, wa ‘alā faḍlikal-‘aẓīmi wa karīmi jūdikall-mu‘awwal. Wa hāżā ‘āmun jadīdun qad aqbal, as’alukal-‘iṣmata fīhi minasy-syaiṭāni wa auliyā’ihī wa junūdih, wal-‘auna ‘alā hāżihin-nafsil-ammārati bis-sū’, wal-isytighāla bimā yuqarribunī ilaika zulfā yā żal-jalāli wal-ikrām.",
            translation = "Ya Allah, Engkaulah Yang Kekal, Qadim, dan Awal. Tahun baru telah tiba; aku memohon perlindungan-Mu dari setan dan bala tentaranya, pertolongan melawan hawa nafsu, serta kesibukan dalam amal yang mendekatkanku kepada-Mu wahai Pemilik keagungan dan kemuliaan.",
            reference = "Doa Awal Tahun NU (3×)"
        ),
        DevotionalItem(
            id = "doa_akhir_tahun",
            category = DevotionalCategory.DOA,
            title = "Doa Akhir Tahun Hijriah",
            arabic = "اَللّٰهُمَّ مَا عَمِلْتُ فِيْ هٰذِهِ السَّنَةِ مِمَّا نَهَيْتَنِيْ عَنْهُ فَلَمْ أَتُبْ مِنْهُ وَلَمْ تَرْضَهٗ وَنَسِيْتُهٗ وَلَمْ تَنْسَهٗ، وَحَلِمْتَ عَلَيَّ بَعْدَ قُدْرَتِكَ عَلٰى عُقُوْبَتِيْ، فَإِنِّيْ أَسْتَغْفِرُكَ مِنْهُ فَاغْفِرْ لِيْ، وَمَا عَمِلْتُ فِيْهَا مِمَّا تَرْضَاهُ وَوَعَدْتَنِيْ عَلَيْهِ الثَّوَابَ فَأَسْأَلُكَ أَنْ تَتَقَبَّلَهٗ مِنِّيْ وَلَا تَقْطَعْ رَجَائِيْ مِنْكَ يَا كَرِيْمُ",
            latin = "Allāhumma mā ‘amiltu fī hāżihis-sanati mimmā nahaitanī ‘anhu falam atub minhu wa lam tarḍahū wa nasītuhū wa lam tansah, fa innī astaghfiruka minhu faghfir lī. Wa mā ‘amiltu fīhā mimmā tarḍāhu wa wa‘adtanī ‘alaihiṡ-ṡawāba fa as’aluka an tataqabbalahū minnī wa lā taqṭa‘ rajā’ī minka yā karīm.",
            translation = "Ya Allah, segala perbuatan yang Engkau larang namun aku lakukan di tahun ini dan belum sempat bertaubat, aku memohon ampun kepada-Mu maka ampunilah aku. Dan segala amal yang Engkau ridhai, aku memohon agar Engkau menerimanya dan jangan putuskan harapanku kepada-Mu wahai Dzat Yang Maha Mulia.",
            reference = "Doa Akhir Tahun NU (3×)"
        ),
        DevotionalItem(
            id = "doa_tahlil_ringkas",
            category = DevotionalCategory.DOA,
            title = "Doa Tahlil & Arwah Ringkas",
            arabic = "اَللّٰهُمَّ اغْفِرْ لَهُمْ وَارْحَمْهُمْ وَعَافِهِمْ وَاعْفُ عَنْهُمْ، اَللّٰهُمَّ أَنْزِلِ الرَّحْمَةَ وَالْمَغْفِرَةَ عَلٰى أَهْلِ الْقُبُوْرِ مِنْ أَهْلِ لَا إِلٰهَ إِلَّا اللّٰهُ مُحَمَّدٌ رَسُوْلُ اللّٰهِ، رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            latin = "Allāhummaghfir lahum warḥamhum wa ‘āfihim wa‘fu ‘anhum. Allāhumma anzilir-raḥmata wal-maghfirata ‘alā ahlil-qubūri min ahli lā ilāha illallāhu Muḥammadur-rasūlullāh. Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā ‘ażāban-nār.",
            translation = "Ya Allah, ampunilah mereka, rahmatilah mereka, sejahterakanlah mereka, dan maafkanlah mereka. Turunkanlah rahmat dan ampunan kepada ahli kubur dari kalangan pengucap kalimat tauhid Lā ilāha illallāh Muḥammadur-rasūlullāh. Berilah kami kebaikan di dunia dan akhirat serta lindungilah kami dari api neraka.",
            reference = "Doa Tahlil NU"
        ),

        // ==================== DOA SESUDAH SOLAT (10) ====================
        DevotionalItem(
            id = "doa_solat_fardhu",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Sesudah Solat Fardhu",
            arabic = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ، اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ حَمْدًا يُّوَافِيْ نِعَمَهٗ وَيُكَافِئُ مَزِيْدَهٗ، يَا رَبَّنَا لَكَ الْحَمْدُ كَمَا يَنْبَغِيْ لِجَلَالِ وَجْهِكَ وَعَظِيْمِ سُلْطَانِكَ، اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلٰى آلِ سَيِّدِنَا مُحَمَّدٍ، اَللّٰهُمَّ رَبَّنَا تَقَبَّلْ مِنَّا صَلَاتَنَا وَصِيَامَنَا وَرُكُوْعَنَا وَسُجُوْدَنَا وَقُعُوْدَنَا وَتَضَرُّعَنَا وَتَخَشُّعَنَا وَتَعَبُّدَنَا وَتَمِّمْ تَقْصِيْرَنَا يَا اللّٰهُ يَا رَبَّ الْعَالَمِيْنَ، رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ، وَصَلَّى اللّٰهُ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلٰى آلِهٖ وَصَحْبِهٖ وَسَلَّمَ، وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ",
            latin = "Bismillāhir-raḥmānir-raḥīm. Al-ḥamdulillāhi rabbil-‘ālamīn ḥamday yuwāfī ni‘amahū wa yukāfi’u mazīdah. Yā rabbanā lakal-ḥamdu kamā yambaghī lijalāli wajhika wa ‘aẓīmi sulṭānik. Allāhumma ṣalli ‘alā sayyidinā Muḥammadin wa ‘alā āli sayyidinā Muḥammad. Allāhumma rabbanā taqabbal minnā ṣalātanā wa ṣiyāmanā wa rukū‘anā wa sujūdanā wa qu‘ūdanā wa taḍarru‘anā wa takhasysyu‘anā wa ta‘abbudanā wa tammim taqṣīranā yā Allāhu yā rabbal-‘ālamīn. Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā ‘ażāban-nār. Wa ṣallallāhu ‘alā sayyidinā Muḥammadin wa ‘alā ālihī wa ṣaḥbihī wa sallam, wal-ḥamdulillāhi rabbil-‘ālamīn.",
            translation = "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang. Segala puji bagi Allah Tuhan semesta alam. Shalawat serta salam semoga tercurah kepada Nabi Muhammad SAW dan keluarganya. Ya Allah, terimalah shalat, puasa, rukuk, sujud, duduk, kerendahan hati, kekhusyukan, dan ibadah kami; sempurnakanlah kekurangan kami. Berilah kami kebaikan di dunia dan akhirat serta lindungilah kami dari siksa neraka.",
            reference = "Doa Ba'da Solat NU"
        ),
        DevotionalItem(
            id = "doa_solat_dhuha",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Sesudah Solat Dhuha",
            arabic = "اَللّٰهُمَّ إِنَّ الضُّحَاءَ ضُحَاءُكَ، وَالْبَهَاءَ بَهَاءُكَ، وَالْجَمَالَ جَمَالُكَ، وَالْقُوَّةَ قُوَّتُكَ، وَالْقُدْرَةَ قُدْرَتُكَ، وَالْعِصْمَةَ عِصْمَتُكَ، اَللّٰهُمَّ إِنْ كَانَ رِزْقِيْ فِي السَّمَاءِ فَأَنْزِلْهُ، وَإِنْ كَانَ فِي الْأَرْضِ فَأَخْرِجْهُ، وَإِنْ كَانَ مُعَسِّرًا فَيَسِّرْهُ، وَإِنْ كَانَ حَرَامًا فَطَهِّرْهُ، وَإِنْ كَانَ بَعِيْدًا فَقَرِّبْهُ، بِحَقِّ ضُحَائِكَ وَبَهَائِكَ وَجَمَالِكَ وَقُوَّتِكَ وَقُدْرَتِكَ، آتِنِيْ مَا آتَيْتَ عِبَادَكَ الصَّالِحِيْنَ",
            latin = "Allāhumma innaḍ-ḍuḥā’a ḍuḥā’uka, wal-bahā’a bahā’uka, wal-jamāla jamāluka, wal-quwwata quwwatuka, wal-qudrata qudratuka, wal-‘iṣmata ‘iṣmatuka. Allāhumma in kāna rizqī fis-samā’i fa anzilhu, wa in kāna fil-arḍi fa akhrijhu, wa in kāna mu‘assiran fayassirhu, wa in kāna ḥarāman faṭahhirhu, wa in kāna ba‘īdan fa qarribhu, biḥaqqi ḍuḥā’ika wa bahā’ika wa jamālika wa quwwatika wa qudratika, ātinī mā ātaita ‘ibādakaṣ-ṣāliḥīn.",
            translation = "Ya Allah, sesungguhnya waktu dhuha itu adalah dhuha-Mu, keagungan itu keagungan-Mu, keindahan itu keindahan-Mu, kekuatan itu kekuatan-Mu, kekuasaan itu kekuasaan-Mu, dan penjagaan itu penjagaan-Mu. Jika rezekiku di langit turunkanlah, jika di bumi keluarkanlah, jika sulit mudahkanlah, jika haram sucikanlah, jika jauh dekatkanlah. Berikanlah kepadaku apa yang Engkau berikan kepada hamba-hamba-Mu yang shalih.",
            reference = "Doa Solat Dhuha"
        ),
        DevotionalItem(
            id = "doa_solat_tahajjud",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Sesudah Solat Tahajjud",
            arabic = "اَللّٰهُمَّ لَكَ الْحَمْدُ أَنْتَ قَيِّمُ السَّمٰوٰتِ وَالْأَرْضِ وَمَنْ فِيْهِنَّ، وَلَكَ الْحَمْدُ لَكَ مُلْكُ السَّمٰوٰتِ وَالْأَرْضِ وَمَنْ فِيْهِنَّ، وَلَكَ الْحَمْدُ أَنْتَ نُوْرُ السَّمٰوٰتِ وَالْأَرْضِ وَمَنْ فِيْهِنَّ، وَلَكَ الْحَمْدُ أَنْتَ الْحَقُّ، وَوَعْدُكَ الْحَقُّ، وَلِقَاؤُكَ حَقٌّ، وَقَوْلُكَ حَقٌّ، وَالْجَنَّةُ حَقٌّ، وَالنَّارُ حَقٌّ، وَالنَّبِيُّوْنَ حَقٌّ، وَمُحَمَّدٌ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ حَقٌّ، وَالسَّاعَةُ حَقٌّ. اَللّٰهُمَّ لَكَ أَسْلَمْتُ، وَبِكَ آمَنْتُ، وَعَلَيْكَ تَوَكَّلْتُ، وَإِلَيْكَ أَنَبْتُ، وَبِكَ خَاصَمْتُ، وَإِلَيْكَ حَاكَمْتُ، فَاغْفِرْ لِيْ مَا قَدَّمْتُ وَمَا أَخَّرْتُ، وَمَا أَسْرَرْتُ وَمَا أَعْلَنْتُ، وَمَا أَنْتَ أَعْلَمُ بِهٖ مِنِّيْ، أَنْتَ الْمُقَدِّمُ وَأَنْتَ الْمُؤَخِّرُ، لَا إِلٰهَ إِلَّا أَنْتَ وَلَا إِلٰهَ غَيْرُكَ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ",
            latin = "Allāhumma lakal-ḥamdu anta qayyimus-samāwāti wal-arḍi wa man fīhinn, wa lakal-ḥamdu laka mulkus-samāwāti wal-arḍi wa man fīhinn, wa lakal-ḥamdu anta nūrus-samāwāti wal-arḍi wa man fīhinn, wa lakal-ḥamdu antal-ḥaqqu, wa wa‘dukal-ḥaqqu, wa liqā’uka ḥaqqun, wa qauluka ḥaqqun, wal-jannatu ḥaqqun, wan-nāru ḥaqqun, wan-nabiyyūna ḥaqqun, wa Muḥammadun ṣallallāhu ‘alaihi wa sallama ḥaqqun, was-sā‘atu ḥaqqun. Allāhumma laka aslamtu, wa bika āmantu, wa ‘alaika tawakkaltu, wa ilaika anabtu, wa bika khāṣamtu, wa ilaika ḥākamtu, faghfirlī mā qaddamtu wa mā akhkhartu, wa mā asrartu wa mā a‘lantu, wa mā anta a‘lamu bihī minnī, antal-muqaddimu wa antal-mu’akhkhiru, lā ilāha illā anta wa lā ilāha ghairuka, wa lā ḥaula wa lā quwwata illā billāh.",
            translation = "Ya Allah, bagi-Mu segala puji, Engkau penegak langit dan bumi serta segala yang ada di dalamnya. Bagi-Mu segala puji, Engkau pemilik kerajaan langit dan bumi serta segala yang ada di dalamnya. Bagi-Mu segala puji, Engkau cahaya langit dan bumi serta segala yang ada di dalamnya. Bagi-Mu segala puji, Engkau Maha Benar, janji-Mu benar, pertemuan dengan-Mu benar, firman-Mu benar, surga benar, neraka benar, para nabi benar, Nabi Muhammad SAW benar, dan hari kiamat benar. Ya Allah, kepada-Mu aku berserah diri, kepada-Mu aku beriman, kepada-Mu aku bertawakal, kepada-Mu aku kembali (bertaubat), dengan pertolongan-Mu aku menghadapi musuh, dan kepada-Mu aku berhukum. Maka ampunilah dosaku yang telah lalu maupun yang akan datang, yang aku sembunyikan maupun yang aku tampakkan, dan yang Engkau lebih mengetahui daripadaku. Engkaulah Yang Maha Mendahulukan dan Yang Maha Mengakhirkan. Tiada tuhan yang berhak disembah selain Engkau dan tiada tuhan selain-Mu, serta tiada daya dan kekuatan kecuali dengan pertolongan Allah.",
            reference = "HR. Bukhari & Muslim"
        ),
        DevotionalItem(
            id = "doa_solat_witir",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Sesudah Solat Witir",
            arabic = "سُبْحَانَ الْمَلِكِ الْقُدُّوْسِ (٣×) اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِرِضَاكَ مِنْ سَخَطِكَ، وَبِمُعَافَاتِكَ مِنْ عُقُوْبَتِكَ، وَأَعُوْذُ بِكَ مِنْكَ، لَا أُحْصِيْ ثَنَاءً عَلَيْكَ أَنْتَ كَمَا أَثْنَيْتَ عَلٰى نَفْسِكَ",
            latin = "Subḥānal-malikil-quddūs (3×). Allāhumma innī a‘ūżu biriḍāka min sakhaṭika, wa bimu‘āfātika min ‘uqūbatika, wa a‘ūżu bika minka, lā uḥṣī ṡanā’an ‘alaika anta kamā aṡnaita ‘alā nafsik.",
            translation = "Maha Suci Raja Yang Maha Quddus (3×). Ya Allah, aku berlindung dengan ridha-Mu dari murka-Mu, dengan ampunan-Mu dari siksa-Mu, dan aku berlindung kepada-Mu dari-Mu. Aku tidak mampu menghitung pujian atas-Mu sebagaimana Engkau memuji diri-Mu sendiri.",
            reference = "HR. Muslim & Abu Daud"
        ),
        DevotionalItem(
            id = "doa_solat_hajat",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Sesudah Solat Hajat",
            arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ الْحَلِيْمُ الْكَرِيْمُ، سُبْحَانَ اللّٰهِ رَبِّ الْعَرْشِ الْعَظِيْمِ، اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ، أَسْأَلُكَ مُوْجِبَاتِ رَحْمَتِكَ، وَعَزَائِمَ مَغْفِرَتِكَ، وَالْغَنِيْمَةَ مِنْ كُلِّ بِرٍّ، وَالسَّلَامَةَ مِنْ كُلِّ إِثْمٍ، لَا تَدَعْ لِيْ ذَنْبًا إِلَّا غَفَرْتَهٗ، وَلَا هَمًّا إِلَّا فَرَّجْتَهٗ، وَلَا حَاجَةً هِيَ لَكَ رِضًا إِلَّا قَضَيْتَهَا يَا أَرْحَمَ الرَّاحِمِيْنَ",
            latin = "Lā ilāha illallāhul-ḥalīmul-karīm, subḥānallāhi rabbil-‘arsyil-‘aẓīm, al-ḥamdulillāhi rabbil-‘ālamīn. As’aluka mūjibāti raḥmatika, wa ‘azā’ima maghfiratika, wal-ghanīmata min kulli birrin, was-salāmata min kulli iṡmin. Lā tada‘ lī żamban illā ghafartahū, wa lā hamman illā farrajtahū, wa lā ḥājatan hiya laka riḍan illā qaḍaitahā yā arḥamar-rāḥimīn.",
            translation = "Tiada tuhan selain Allah Yang Maha Penyantun lagi Maha Mulia. Aku memohon kepada-Mu sebab-sebab rahmat-Mu, keteguhan ampunan-Mu, keuntungan dari segala kebaikan, dan keselamatan dari segala dosa. Jangan biarkan dosaku kecuali Engkau ampuni, kegelisahanku kecuali Engkau lapangkan, dan hajat yang Engkau ridhai kecuali Engkau kabulkan.",
            reference = "HR. Tirmidzi & Ibnu Majah"
        ),
        DevotionalItem(
            id = "doa_solat_istikharah",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Sesudah Solat Istikharah",
            arabic = "اَللّٰهُمَّ إِنِّيْ أَسْتَخِيْرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيْمِ، فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ، وَتَعْلَمُ وَلَا أَعْلَمُ، وَأَنْتَ عَلَّامُ الْغُيُوْبِ، اَللّٰهُمَّ إِنْ كُنْتَ تَعْلَمُ أَنَّ هٰذَا الْأَمْرَ خَيْرٌ لِيْ فِيْ دِيْنِيْ وَمَعَاشِيْ وَعَاقِبَةِ أَمْرِيْ فَاقْدُرْهُ لِيْ وَيَسِّرْهُ لِيْ ثُمَّ بَارِكْ لِيْ فِيْهِ، وَإِنْ كُنْتَ تَعْلَمُ أَنَّ هٰذَا الْأَمْرَ شَرٌّ لِيْ فِيْ دِيْنِيْ وَمَعَاشِيْ وَعَاقِبَةِ أَمْرِيْ فَاصْرِفْهُ عَنِّيْ وَاصْرِفْنِيْ عَنْهُ وَاقْدُرْ لِيَ الْخَيْرَ حَيْثُ كَانَ ثُمَّ أَرْضِنِيْ بِهٖ",
            latin = "Allāhumma innī astakhīruka bi‘ilmika, wa astaqdiruka biqudratika, wa as’aluka min faḍlikal-‘aẓīm, fa innaka taqdiru wa lā aqdiru, wa ta‘lamu wa lā a‘lamu, wa anta ‘allāmul-ghuyūb. Allāhumma in kunta ta‘lamu anna hāżal-amra khairun lī fī dīnī wa ma‘āsyī wa ‘āqibati amrī faqdurhu lī wa yassirhu lī ṡumma bārik lī fīh. Wa in kunta ta‘lamu anna hāżal-amra syarrun lī fī dīnī wa ma‘āsyī wa ‘āqibati amrī faṣrifhu ‘annī waṣrifnī ‘anhu waqdur liyal-khaira ḥaiṡu kāna ṡumma arḍinī bih.",
            translation = "Ya Allah, aku memohon pilihan yang tepat dengan ilmu-Mu dan kekuatan dengan kekuasaan-Mu. Jika Engkau mengetahui urusan ini baik bagiku dalam agama, kehidupan, dan akhir urusanku, takdirkanlah, mudahkanlah, dan berkahilah ia untukku. Namun jika urusan ini buruk bagiku dalam agama, kehidupan, dan akhir urusanku, jauhkanlah ia dariku dan jauhkanlah aku darinya, lalu takdirkanlah kebaikan untukku di mana pun berada dan jadikanlah aku ridha dengannya.",
            reference = "HR. Bukhari"
        ),
        DevotionalItem(
            id = "doa_solat_taubat",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Sesudah Solat Taubat",
            arabic = "أَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ الَّذِيْ لَا إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ وَأَتُوْبُ إِلَيْهِ تَوْبَةَ عَبْدٍ ظَالِمٍ لَا يَمْلِكُ لِنَفْسِهٖ ضَرًّا وَلَا نَفْعًا وَلَا مَوْتًا وَلَا حَيَاةً وَلَا نُشُوْرًا",
            latin = "Astaghfirullāhal-‘aẓīm allażī lā ilāha illā huwal-ḥayyul-qayyūmu wa atūbu ilaihi taubata ‘abdin ẓālimin lā yamliku linafsihī ḍarran wa lā naf‘an wa lā mautan wa lā ḥayātan wa lā nusyūrā.",
            translation = "Aku memohon ampun kepada Allah Yang Maha Agung, tiada tuhan selain Dia Yang Maha Hidup lagi Maha Berdiri Sendiri. Aku bertaubat kepada-Nya dengan taubat hamba yang zalim yang tidak memiliki daya bagi dirinya atas mudarat, manfaat, mati, hidup, maupun kebangkitan.",
            reference = "Doa Solat Taubat NU"
        ),
        DevotionalItem(
            id = "doa_solat_tarawih",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Kamilin (Sesudah Tarawih)",
            arabic = "اَللّٰهُمَّ اجْعَلْنَا بِالْإِيْمَانِ كَامِلِيْنَ، وَلِلْفَرَائِضِ مُؤَدِّيْنَ، وَلِلصَّلَاةِ حَافِظِيْنَ، وَلِلزَّكَاةِ فَاعِلِيْنَ، وَلِمَا عِنْدَكَ طَالِبِيْنَ، وَلِعَفْوِكَ رَاجِيْنَ، وَبِالْهُدٰى مُتَمَسِّكِيْنَ، وَعَنِ اللَّغْوِ مُعْرِضِيْنَ، وَفِي الدُّنْيَا زَاهِدِيْنَ، وَفِي الْآخِرَةِ رَاغِبِيْنَ، وَبِالْقَضَاءِ رَاضِيْنَ، وَلِلنَّعْمَاءِ شَاكِرِيْنَ، وَعَلَى الْبَلَاءِ صَابِرِيْنَ، وَتَحْتَ لِوَاءِ مُحَمَّدٍ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ يَوْمَ الْقِيَامَةِ سَائِرِيْنَ، وَعَلَى الْحَوْضِ وَارِدِيْنَ، وَإِلَى الْجَنَّةِ دَاخِلِيْنَ، وَمِنَ النَّارِ نَاجِيْنَ، وَعَلٰى سَرِيْرِ الْكَرَامَةِ قَاعِدِيْنَ، وَاجْعَلْنَا فِيْ هٰذَا الشَّهْرِ الشَّرِيْفِ الْمُبَارَكِ مِنَ السُّعَدَاءِ الْمَقْبُوْلِيْنَ، وَلَا تَجْعَلْنَا مِنَ الْأَشْقِيَاءِ الْمَرْدُوْدِيْنَ، وَصَلَّى اللّٰهُ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَآلِهٖ وَصَحْبِهٖ أَجْمَعِيْنَ، وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ",
            latin = "Allāhummaj‘alnā bil-īmāni kāmilīn, wa lil-farā’iḍi mu’addīn, wa liṣ-ṣalāti ḥāfiẓīn, wa liz-zakāti fā‘ilīn, wa limā ‘indaka ṭālibīn, wa li‘afwika rājīn, wa bil-hudā mutamassikīn, wa ‘anil-laghwi mu‘riḍīn, wa fid-dunyā zāhidīn, wa fil-ākhirati rāghibīn, wa bil-qaḍā’i rāḍīn, wa lin-na‘mā’i syākirīn, wa ‘alal-balā’i ṣābirīn, wa taḥta liwā’i Muḥammadin ṣallallāhu ‘alaihi wa sallama yaumal-qiyāmati sā’irīn, wa ‘alal-ḥauḍi wāridīn, wa ilal-jannati dākhilīn, wa minan-nāri nājīn, wa ‘alā sarīril-karāmati qā‘idīn. Waj‘alnā fī hāżasy-syahrisy-syarīfil-mubāraki minas-su‘adā’il-maqbūlīn, wa lā taj‘alnā minal-asyqiyā’il-mardūdīn. Wa ṣallallāhu ‘alā sayyidinā Muḥammadin wa ālihī wa ṣaḥbihī ajma‘īn, wal-ḥamdulillāhi rabbil-‘ālamīn.",
            translation = "Ya Allah, jadikanlah kami orang-orang yang sempurna imannya, menunaikan kewajiban, menjaga shalat, menunaikan zakat, mencari karunia-Mu, mengharap ampunan-Mu, berpegang pada petunjuk, menjauhi kesia-siaan, zuhud di dunia, mencintai akhirat, ridha atas qadha, bersyukur atas nikmat, sabar atas cobaan, berjalan di bawah panji Nabi Muhammad di hari kiamat, mendatangi telaga beliau, masuk surga, dan selamat dari neraka. Jadikanlah kami di bulan yang mulia ini termasuk orang yang beruntung dan diterima amalnya, bukan yang celaka dan ditolak.",
            reference = "Doa Tarawih NU"
        ),
        DevotionalItem(
            id = "doa_solat_tasbih",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Sesudah Solat Tasbih",
            arabic = "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ تَوْفِيْقَ أَهْلِ الْهُدٰى، وَأَعْمَالَ أَهْلِ الْيَقِيْنِ، وَمُنَاصَحَةَ أَهْلِ التَّوْبَةِ، وَعَزْمَ أَهْلِ الصَّبْرِ، وَوَجَلَ أَهْلِ الْخَشْيَةِ، وَطَلَبَ أَهْلِ الرَّغْبَةِ، وَتَعَبُّدَ أَهْلِ الْوَرَعِ، وَعِرْفَانَ أَهْلِ الْعِلْمِ حَتّٰى أَخَافَكَ",
            latin = "Allāhumma innī as’aluka taufīqa ahlil-hudā, wa a‘māla ahlil-yaqīn, wa munāṣaḥata ahlit-taubah, wa ‘azma ahliṣ-ṣabr, wa wajala ahlil-khasyyah, wa ṭalaba ahlir-raghbah, wa ta‘abbuda ahlil-wara‘, wa ‘irfāna ahlil-‘ilmi ḥattā akhāfak.",
            translation = "Ya Allah, aku memohon taufik ahli petunjuk, amal ahli yakin, ketulusan ahli taubat, keteguhan ahli sabar, rasa takut ahli khasyyah, harapan ahli raghbah, ibadah ahli wara', dan pemahaman ahli ilmu hingga aku benar-benar takut kepada-Mu.",
            reference = "Doa Solat Tasbih"
        ),
        DevotionalItem(
            id = "doa_solat_jenazah",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Solat Jenazah (Takbir ke-3)",
            arabic = "اَللّٰهُمَّ اغْفِرْ لَهٗ وَارْحَمْهُ وَعَافِهٖ وَاعْفُ عَنْهُ، وَأَكْرِمْ نُزُلَهٗ وَوَسِّعْ مَدْخَلَهٗ، وَاغْسِلْهُ بِالْمَاءِ وَالثَّلْجِ وَالْبَرَدِ، وَنَقِّهٖ مِنَ الْخَطَايَا كَمَا يُنَقَّى الثَّوْبُ الْأَبْيَضُ مِنَ الدَّنَسِ، وَأَبْدِلْهُ دَارًا خَيْرًا مِنْ دَارِهٖ، وَأَهْلًا خَيْرًا مِنْ أَهْلِهٖ، وَأَدْخِلْهُ الْجَنَّةَ، وَأَعِذْهُ مِنْ عَذَابِ الْقَبْرِ وَفِتْنَتِهٖ وَمِنْ عَذَابِ النَّارِ",
            latin = "Allāhummaghfir lahū warḥamhu wa ‘āfihī wa‘fu ‘anhu, wa akrim nuzulahū wa wassi‘ madkhalahū, waghsilhu bil-mā’i waṡ-ṡalji wal-barad, wa naqqihī minal-khaṭāyā kamā yunaqqaṡ-ṡaubul-abyaḍu minad-danas, wa abdilhu dāran khairan min dārih, wa ahlan khairan min ahlih, wa adkhilhul-jannata wa a‘iżhu min ‘ażābil-qabri wa fitnatihī wa min ‘ażābin-nār.",
            translation = "Ya Allah, ampunilah dia, rahmatilah, sejahterakanlah, dan maafkanlah dia. Muliakanlah tempatnya, luaskanlah kuburnya, bersihkanlah dari dosa seperti kain putih dibersihkan dari kotoran, gantilah dengan rumah dan keluarga yang lebih baik, masukkanlah ia ke surga, serta lindungilah dari siksa kubur dan siksa neraka.",
            reference = "HR. Muslim (untuk jenazah perempuan: ganti -hu menjadi -hā)"
        ),
        DevotionalItem(
            id = "doa_solat_qunut_nazilah",
            category = DevotionalCategory.DOA_SOLAT,
            title = "Doa Qunut Nazilah (Ringkas)",
            arabic = "اَللّٰهُمَّ أَصْلِحْ أَحْوَالَ الْمُسْلِمِيْنَ، وَانْصُرْهُمْ عَلٰى مَنْ عَادَاهُمْ، وَادْفَعْ عَنَّا الْبَلَاءَ وَالْوَبَاءَ وَالْفَحْشَاءَ وَالْمُنْكَرَ وَالْمِحَنَ مَا ظَهَرَ مِنْهَا وَمَا بَطَنَ، مِنْ بَلَدِنَا إِنْدُوْنِيْسِيَا خَاصَّةً وَمِنْ بُلْدَانِ الْمُسْلِمِيْنَ عَامَّةً يَا رَبَّ الْعَالَمِيْنَ",
            latin = "Allāhumma aṣliḥ aḥwālal-muslimīn, wanṣurhum ‘alā man ‘ādāhum, wadfa‘ ‘annal-balā’a wal-wabā’a wal-faḥsyā’a wal-munkara wal-miḥana mā ẓahara minhā wa mā baṭan, min baladinā Indūnīsiyā khāṣṣatan wa min buldānil-muslimīna ‘āmmatan yā rabbal-‘ālamīn.",
            translation = "Ya Allah, perbaikilah keadaan kaum muslimin dan tolonglah mereka. Tolaklah dari kami bala, wabah, perbuatan keji, kemungkaran, dan cobaan yang tampak maupun tersembunyi, dari negeri kami Indonesia khususnya dan negeri kaum muslimin pada umumnya.",
            reference = "Tradisi Qunut Nazilah NU"
        ),

        // ==================== WIRID & DZIKIR (20) ====================
        DevotionalItem(
            id = "wirid_istighfar",
            category = DevotionalCategory.WIRID,
            title = "Istighfar Pembuka Wirid Ba'da Solat",
            arabic = "أَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ، اَلَّذِيْ لَا إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ وَأَتُوْبُ إِلَيْهِ",
            latin = "Astaghfirullāhal-‘aẓīm, allażī lā ilāha illā huwal-ḥayyul-qayyūmu wa atūbu ilaih.",
            translation = "Aku memohon ampun kepada Allah Yang Maha Agung, yang tiada tuhan selain Dia Yang Maha Hidup lagi Maha Berdiri Sendiri, dan aku bertaubat kepada-Nya.",
            reference = "Wirid NU / Ba'da Solat",
            targetCount = 3
        ),
        DevotionalItem(
            id = "wirid_tahlil_pendek",
            category = DevotionalCategory.WIRID,
            title = "Tahlil & Tauhid (Ba'da Subuh & Maghrib)",
            arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهٗ لَا شَرِيْكَ لَهٗ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِيْ وَيُمِيْتُ وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ",
            latin = "Lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu yuḥyī wa yumītu wa huwa ‘alā kulli syai’in qadīr.",
            translation = "Tiada tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya. Bagi-Nya kerajaan dan segala pujian, Yang menghidupkan dan mematikan, dan Dia Maha Kuasa atas segala sesuatu.",
            reference = "Wirid NU (3× / 10×)",
            targetCount = 10
        ),
        DevotionalItem(
            id = "wirid_ajirna",
            category = DevotionalCategory.WIRID,
            title = "Allahumma Ajirna Minan-Nar",
            arabic = "اَللّٰهُمَّ أَجِرْنَا مِنَ النَّارِ",
            latin = "Allāhumma ajirnā minan-nār.",
            translation = "Ya Allah, lindungilah kami dari siksa api neraka.",
            reference = "HR. Abu Daud (Subuh & Maghrib)",
            targetCount = 7
        ),
        DevotionalItem(
            id = "wirid_salam",
            category = DevotionalCategory.WIRID,
            title = "Allahumma Antas-Salam",
            arabic = "اَللّٰهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ وَإِلَيْكَ يَعُوْدُ السَّلَامُ، فَحَيِّنَا رَبَّنَا بِالسَّلَامِ وَأَدْخِلْنَا الْجَنَّةَ دَارَ السَّلَامِ، تَبَارَكْتَ رَبَّنَا وَتَعَالَيْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            latin = "Allāhumma antas-salāmu wa minkas-salāmu wa ilaika ya‘ūdus-salām, faḥayyinā rabbanā bis-salāmi wa adkhilnal-jannata dāras-salām, tabārakta rabbanā wa ta‘ālaita yā żal-jalāli wal-ikrām.",
            translation = "Ya Allah, Engkau adalah Maha Sejahtera, dari-Mu kesejahteraan, dan kepada-Mu kembali kesejahteraan. Hidupkanlah kami dengan sejahtera dan masukkan kami ke surga Darussalam.",
            reference = "HR. Muslim / Wirid NU",
            targetCount = 1
        ),
        DevotionalItem(
            id = "wirid_ayat_kursi",
            category = DevotionalCategory.WIRID,
            title = "Ayat Kursi (QS. Al-Baqarah : 255)",
            arabic = "اَللّٰهُ لَا إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ، لَا تَأْخُذُهٗ سِنَةٌ وَّلَا نَوْمٌ، لَهٗ مَا فِي السَّمٰوٰتِ وَمَا فِي الْأَرْضِ، مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهٗ إِلَّا بِإِذْنِهٖ، يَعْلَمُ مَا بَيْنَ أَيْدِيْهِمْ وَمَا خَلْفَهُمْ، وَلَا يُحِيْطُوْنَ بِشَيْءٍ مِّنْ عِلْمِهٖ إِلَّا بِمَا شَاءَ، وَسِعَ كُرْسِيُّهُ السَّمٰوٰتِ وَالْأَرْضَ، وَلَا يَئُوْدُهٗ حِفْظُهُمَا وَهُوَ الْعَلِيُّ الْعَظِيْمُ",
            latin = "Allāhu lā ilāha illā huwal-ḥayyul-qayyūm, lā ta’khużuhū sinatuw wa lā naum, lahū mā fis-samāwāti wa mā fil-arḍ, man żallażī yasyfa‘u ‘indahū illā bi’iżnih, ya‘lamu mā baina aidīhim wa mā khalfahum, wa lā yuḥīṭūna bisyai’im min ‘ilmihī illā bimā syā’, wasi‘a kursiyyuhus-samāwāti wal-arḍ, wa lā ya’ūduhū ḥifẓuhumā wa huwal-‘aliyyul-‘aẓīm.",
            translation = "Allah, tidak ada tuhan selain Dia Yang Maha Hidup lagi Maha Mengurus makhluk-Nya. Tidak mengantuk dan tidak tidur. Milik-Nya segala di langit dan bumi. Kursi-Nya meliputi langit dan bumi dan Dia Maha Tinggi lagi Maha Agung.",
            reference = "Wirid Ba'da Solat",
            targetCount = 1
        ),
        DevotionalItem(
            id = "wirid_subhanallah",
            category = DevotionalCategory.WIRID,
            title = "Tasbih (Subhanallah)",
            arabic = "سُبْحَانَ اللّٰهِ",
            latin = "Subḥānallāh",
            translation = "Maha Suci Allah.",
            reference = "Tasbih Fatimah",
            targetCount = 33
        ),
        DevotionalItem(
            id = "wirid_alhamdulillah",
            category = DevotionalCategory.WIRID,
            title = "Tahmid (Alhamdulillah)",
            arabic = "اَلْحَمْدُ لِلّٰهِ",
            latin = "Alḥamdulillāh",
            translation = "Segala puji bagi Allah.",
            reference = "Tasbih Fatimah",
            targetCount = 33
        ),
        DevotionalItem(
            id = "wirid_allahuakbar",
            category = DevotionalCategory.WIRID,
            title = "Takbir (Allahu Akbar)",
            arabic = "اَللّٰهُ أَكْبَرُ",
            latin = "Allāhu Akbar",
            translation = "Allah Maha Besar.",
            reference = "Tasbih Fatimah",
            targetCount = 33
        ),
        DevotionalItem(
            id = "wirid_tahlil_100",
            category = DevotionalCategory.WIRID,
            title = "Tahlil (La ilaha illallah)",
            arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ",
            latin = "Lā ilāha illallāh",
            translation = "Tiada tuhan selain Allah.",
            reference = "Sebaik-baik dzikir (HR. Tirmidzi)",
            targetCount = 100
        ),
        DevotionalItem(
            id = "wirid_tahlil_penutup",
            category = DevotionalCategory.WIRID,
            title = "Tahlil Penutup Tasbih (Afḍaluż-żikri)",
            arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ حَيٌّ مَوْجُوْدٌ • لَا إِلٰهَ إِلَّا اللّٰهُ حَيٌّ مَعْبُوْدٌ • لَا إِلٰهَ إِلَّا اللّٰهُ حَيٌّ بَاقٍ",
            latin = "Lā ilāha illallāhu ḥayyum maujūd • Lā ilāha illallāhu ḥayyum ma‘būd • Lā ilāha illallāhu ḥayyum bāq.",
            translation = "Tiada tuhan selain Allah Yang Maha Hidup lagi Maha Ada, Yang Maha Hidup lagi disembah, Yang Maha Hidup lagi Maha Kekal.",
            reference = "Tahlil NU",
            targetCount = 3
        ),
        DevotionalItem(
            id = "wirid_subhanallahi_wabihamdihi",
            category = DevotionalCategory.WIRID,
            title = "Subhanallahi wa Bihamdihi",
            arabic = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهٖ",
            latin = "Subḥānallāhi wa biḥamdih",
            translation = "Maha Suci Allah dan segala puji bagi-Nya.",
            reference = "HR. Bukhari & Muslim",
            targetCount = 100
        ),
        DevotionalItem(
            id = "wirid_subhanallah_adzim",
            category = DevotionalCategory.WIRID,
            title = "Tasbih Berat Timbangan",
            arabic = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهٖ سُبْحَانَ اللّٰهِ الْعَظِيْمِ",
            latin = "Subḥānallāhi wa biḥamdih, subḥānallāhil-‘aẓīm.",
            translation = "Maha Suci Allah dengan segala pujian-Nya, Maha Suci Allah Yang Maha Agung.",
            reference = "HR. Bukhari",
            targetCount = 33
        ),
        DevotionalItem(
            id = "wirid_hasbunallah",
            category = DevotionalCategory.WIRID,
            title = "Hasbunallah wa Ni'mal Wakil",
            arabic = "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيْلُ نِعْمَ الْمَوْلٰى وَنِعْمَ النَّصِيْرُ",
            latin = "Ḥasbunallāhu wa ni‘mal-wakīl, ni‘mal-maulā wa ni‘man-naṣīr.",
            translation = "Cukuplah Allah menjadi Penolong kami dan Dia adalah sebaik-baik Pelindung, sebaik-baik Penguasa, dan sebaik-baik Penolong.",
            reference = "QS. Ali 'Imran : 173 & Al-Anfal : 40",
            targetCount = 7
        ),
        DevotionalItem(
            id = "wirid_hauqalah",
            category = DevotionalCategory.WIRID,
            title = "Hauqalah",
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ الْعَلِيِّ الْعَظِيْمِ",
            latin = "Lā ḥaula wa lā quwwata illā billāhil-‘aliyyil-‘aẓīm.",
            translation = "Tidak ada daya dan tidak ada kekuatan kecuali dengan pertolongan Allah Yang Maha Tinggi lagi Maha Agung.",
            reference = "Perbendaharaan Surga",
            targetCount = 10
        ),
        DevotionalItem(
            id = "wirid_ya_hayyu",
            category = DevotionalCategory.WIRID,
            title = "Dzikir Ya Hayyu Ya Qayyum",
            arabic = "يَا حَيُّ يَا قَيُّوْمُ بِرَحْمَتِكَ أَسْتَغِيْثُ",
            latin = "Yā ḥayyu yā qayyūmu biraḥmatika astaghīṡ.",
            translation = "Wahai Dzat Yang Maha Hidup lagi Maha Berdiri Sendiri, dengan rahmat-Mu aku memohon pertolongan.",
            reference = "HR. Tirmidzi (Dzikir Pagi & Petang)",
            targetCount = 7
        ),
        DevotionalItem(
            id = "wirid_istighfar_mukminin",
            category = DevotionalCategory.WIRID,
            title = "Istighfar untuk Kaum Mukminin",
            arabic = "رَبِّ اغْفِرْ لِيْ وَلِوَالِدَيَّ وَلِلْمُؤْمِنِيْنَ وَالْمُؤْمِنَاتِ",
            latin = "Rabbighfirlī wa liwālidayya wa lil-mu’minīna wal-mu’mināt.",
            translation = "Ya Tuhanku, ampunilah aku, kedua orang tuaku, serta seluruh kaum mukminin dan mukminat.",
            reference = "QS. Nuh : 28 / Wirid Harian",
            targetCount = 27
        ),
        DevotionalItem(
            id = "wirid_baqiyatus_shalihat",
            category = DevotionalCategory.WIRID,
            title = "Al-Baqiyat Ash-Shalihat",
            arabic = "سُبْحَانَ اللّٰهِ وَالْحَمْدُ لِلّٰهِ وَلَا إِلٰهَ إِلَّا اللّٰهُ وَاللّٰهُ أَكْبَرُ",
            latin = "Subḥānallāhi wal-ḥamdulillāhi wa lā ilāha illallāhu wallāhu akbar.",
            translation = "Maha Suci Allah, segala puji bagi Allah, tiada tuhan selain Allah, dan Allah Maha Besar.",
            reference = "HR. Muslim",
            targetCount = 33
        ),
        DevotionalItem(
            id = "wirid_la_ilaha_illa_anta",
            category = DevotionalCategory.WIRID,
            title = "Dzikir Nabi Yunus AS",
            arabic = "لَا إِلٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّيْ كُنْتُ مِنَ الظَّالِمِيْنَ",
            latin = "Lā ilāha illā anta subḥānaka innī kuntu minaẓ-ẓālimīn.",
            translation = "Tiada tuhan selain Engkau, Maha Suci Engkau, sungguh aku termasuk orang-orang yang zalim.",
            reference = "QS. Al-Anbiya' : 87",
            targetCount = 40
        ),
        DevotionalItem(
            id = "wirid_ya_latif",
            category = DevotionalCategory.WIRID,
            title = "Asmaul Husna: Ya Latif",
            arabic = "يَا لَطِيْفُ",
            latin = "Yā Laṭīf",
            translation = "Wahai Dzat Yang Maha Lembut.",
            reference = "Wirid Kelapangan Urusan",
            targetCount = 129
        ),
        DevotionalItem(
            id = "wirid_sayyidul_istighfar_dzikir",
            category = DevotionalCategory.WIRID,
            title = "Shalawat Pendek (Ummi)",
            arabic = "صَلَّى اللّٰهُ عَلٰى مُحَمَّدٍ",
            latin = "Ṣallallāhu ‘alā Muḥammad.",
            translation = "Semoga rahmat Allah senantiasa tercurah kepada Nabi Muhammad SAW.",
            reference = "Dzikir Shalawat Harian",
            targetCount = 100
        ),
        DevotionalItem(
            id = "wirid_dzikir_pagi",
            category = DevotionalCategory.WIRID,
            title = "Dzikir Pagi (Allahumma Bika Ashbahna)",
            arabic = "اَللّٰهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوْتُ وَإِلَيْكَ النُّشُوْرُ",
            latin = "Allāhumma bika aṣbaḥnā, wa bika amsainā, wa bika naḥyā, wa bika namūtu wa ilaikan-nusyūr.",
            translation = "Ya Allah, dengan rahmat dan pertolongan-Mu kami memasuki waktu pagi, memasuki waktu sore, kami hidup, kami mati, dan kepada-Mu tempat kebangkitan.",
            reference = "HR. Tirmidzi (Dzikir Pagi)",
            targetCount = 1
        ),
        DevotionalItem(
            id = "wirid_dzikir_petang",
            category = DevotionalCategory.WIRID,
            title = "Dzikir Petang (Allahumma Bika Amsaina)",
            arabic = "اَللّٰهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوْتُ وَإِلَيْكَ الْمَصِيْرُ",
            latin = "Allāhumma bika amsainā, wa bika aṣbaḥnā, wa bika naḥyā, wa bika namūtu wa ilaikal-maṣīr.",
            translation = "Ya Allah, dengan rahmat dan pertolongan-Mu kami memasuki waktu sore, memasuki waktu pagi, kami hidup, kami mati, dan kepada-Mu tempat kembali.",
            reference = "HR. Tirmidzi (Dzikir Petang)",
            targetCount = 1
        ),
        DevotionalItem(
            id = "wirid_bismillahilladzi",
            category = DevotionalCategory.WIRID,
            title = "Dzikir Perlindungan (Bismillahilladzi)",
            arabic = "بِسْمِ اللّٰهِ الَّذِيْ لَا يَضُرُّ مَعَ اسْمِهٖ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيْعُ الْعَلِيْمُ",
            latin = "Bismillāhillażī lā yaḍurru ma‘asmihī syai’un fil-arḍi wa lā fis-samā’i wa huwas-samī‘ul-‘alīm.",
            translation = "Dengan nama Allah yang bersama nama-Nya tidak ada sesuatu pun di bumi maupun di langit yang dapat membahayakan. Dan Dialah Yang Maha Mendengar lagi Maha Mengetahui.",
            reference = "HR. Abu Daud & Tirmidzi (Pagi & Petang)",
            targetCount = 3
        ),
        DevotionalItem(
            id = "wirid_radhitu_billahi",
            category = DevotionalCategory.WIRID,
            title = "Dzikir Ridha (Radhitu Billahi Rabba)",
            arabic = "رَضِيْتُ بِاللّٰهِ رَبًّا، وَبِالْإِسْلَامِ دِيْنًا، وَبِمُحَمَّدٍ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            latin = "Raḍītu billāhi rabbā, wa bil-islāmi dīnā, wa bi Muḥammadin ṣallallāhu ‘alaihi wa sallama nabiyyā.",
            translation = "Aku ridha Allah sebagai Tuhanku, Islam sebagai agamaku, dan Nabi Muhammad SAW sebagai nabiku.",
            reference = "HR. Abu Daud (Pagi & Petang)",
            targetCount = 3
        ),
        DevotionalItem(
            id = "wirid_audzu_bikalimatillah",
            category = DevotionalCategory.WIRID,
            title = "Dzikir Penjagaan Malam (A'udzu bikalimatillah)",
            arabic = "أَعُوْذُ بِكَلِمَاتِ اللّٰهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            latin = "A‘ūżu bikalimātillāhit-tāmmāti min syarri mā khalaq.",
            translation = "Aku berlindung dengan kalimat-kalimat Allah yang sempurna dari keburukan apa yang Dia ciptakan.",
            reference = "HR. Muslim (Petang)",
            targetCount = 3
        ),
        DevotionalItem(
            id = "wirid_shalawat_nariyah",
            category = DevotionalCategory.WIRID,
            title = "Shalawat Nariyah",
            arabic = "اَللّٰهُمَّ صَلِّ صَلَاةً كَامِلَةً وَسَلِّمْ سَلَامًا تَامًّا عَلٰى سَيِّدِنَا مُحَمَّدِ ࣙالَّذِيْ تَنْحَلُّ بِهِ الْعُقَدُ وَتَنْفَرِجُ بِهِ الْكُرَبُ وَتُقْضٰى بِهِ الْحَوَائِجُ وَتُنَالُ بِهِ الرَّغَائِبُ وَحُسْنُ الْخَوَاتِمِ وَيُسْتَسْقَى الْغَمَامُ بِوَجْهِهِ الْكَرِيْمِ وَعَلٰى آلِهٖ وَصَحْبِهٖ فِيْ كُلِّ لَمْحَةٍ وَنَفَسٍ بِعَدَدِ كُلِّ مَعْلُوْمٍ لَكَ",
            latin = "Allāhumma ṣalli ṣalātan kāmilatan wa sallim salāman tāmman ‘alā sayyidinā Muḥammadinillażī tanḥallu bihil-‘uqadu wa tanfariju bihil-kurabu wa tuqḍā bihil-ḥawā’iju wa tunālu bihir-raghā’ibu wa ḥusnul-khawātimi wa yustasqal-ghamāmu biwajhihil-karīmi wa ‘alā ālihī wa ṣaḥbihī fī kulli lamḥatin wa nafasin bi‘adadi kulli ma‘lūmin lak.",
            translation = "Ya Allah, limpahkanlah shalawat yang sempurna dan salam yang utuh kepada junjungan kami Nabi Muhammad, yang dengan berkahnya terurai segala ikatan, terlepas kesusahan, terpenuhi hajat, diraih harapan serta husnul khatimah, dan tercurah hujan rahmat melalui kemuliaannya; juga kepada keluarga dan sahabatnya di setiap kedipan mata dan hembusan nafas sebanyak ilmu-Mu.",
            reference = "Shalawat Ahlussunnah / NU",
            targetCount = 11
        ),
        DevotionalItem(
            id = "wirid_shalawat_tibbil_qulub",
            category = DevotionalCategory.WIRID,
            title = "Shalawat Tibbil Qulub (Penyembuh Hati)",
            arabic = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ طِبِّ الْقُلُوْبِ وَدَوَائِهَا، وَعَافِيَةِ الْأَبْدَانِ وَشِفَائِهَا، وَنُوْرِ الْأَبْصَارِ وَضِيَائِهَا، وَعَلٰى آلِهٖ وَصَحْبِهٖ وَسَلِّمْ",
            latin = "Allāhumma ṣalli ‘alā sayyidinā Muḥammadin ṭibbil-qulūbi wa dawā’ihā, wa ‘āfiyatil-abdāni wa syifā’ihā, wa nūril-abṣāri wa ḍiyā’ihā, wa ‘alā ālihī wa ṣaḥbihī wa sallim.",
            translation = "Ya Allah, curahkanlah shalawat dan salam kepada junjungan kami Nabi Muhammad, penawar dan obat hati, kesehatan dan kesembuhan jasmani, serta cahaya dan sinar penglihatan; juga kepada keluarga dan sahabatnya.",
            reference = "Shalawat Syifa' / NU",
            targetCount = 7
        ),
        DevotionalItem(
            id = "wirid_shalawat_munjiyat",
            category = DevotionalCategory.WIRID,
            title = "Shalawat Munjiyat (Penyelamat)",
            arabic = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ صَلَاةً تُنْجِيْنَا بِهَا مِنْ جَمِيْعِ الْأَهْوَالِ وَالْآفَاتِ، وَتَقْضِيْ لَنَا بِهَا جَمِيْعَ الْحَاجَاتِ، وَتُطَهِّرُنَا بِهَا مِنْ جَمِيْعِ السَّيِّئَاتِ، وَتَرْفَعُنَا بِهَا عِنْدَكَ أَعْلَى الدَّرَجَاتِ، وَتُبَلِّغُنَا بِهَا أَقْصَى الْغَايَاتِ مِنْ جَمِيْعِ الْخَيْرَاتِ فِي الْحَيَاةِ وَبَعْدَ الْمَمَاتِ",
            latin = "Allāhumma ṣalli ‘alā sayyidinā Muḥammadin ṣalātan tunjīnā bihā min jamī‘il-ahwāli wal-āfāt, wa taqḍī lanā bihā jamī‘al-ḥājāt, wa tuṭahhirunā bihā min jamī‘is-sayyi’āt, wa tarfa‘unā bihā ‘indaka a‘lad-darajāt, wa tuballighunā bihā aqṣal-ghāyāti min jamī‘il-khairāti fil-ḥayāti wa ba‘dal-mamāt.",
            translation = "Ya Allah, curahkanlah shalawat kepada junjungan kami Nabi Muhammad, yang dengan berkahnya Engkau selamatkan kami dari segala ketakutan dan malapetaka, Engkau penuhi segala hajat kami, Engkau sucikan dari segala keburukan, Engkau angkat derajat kami di sisi-Mu, dan Engkau sampaikan pada puncak segala kebaikan di dunia dan setelah wafat.",
            reference = "Shalawat Munjiyat / NU",
            targetCount = 11
        )
    )
}
