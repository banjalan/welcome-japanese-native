package com.welcomejapanese.app

data class KanaItem(val ch: String, val romaji: String, val strokes: List<FloatArray>)
data class KanaBab(val vol: String, val title: String, val items: List<KanaItem>)
data class KotobaItem(val id: String, val jp: String, val reading: String, val meaning: String, val level: String, val category: String)
data class StoryLine(val speaker: String, val jp: String, val furi: String, val meaning: String)
data class StoryEp(val id: String, val vol: String, val title: String, val level: String, val lines: List<StoryLine>)
data class RenshuQ(val id: String, val cat: String, val question: String, val options: List<String>, val answerIdx: Int, val explain: String)

object DataBank {
    val HIRAGANA_COUNT = 46
    val KATAKANA_COUNT = 46

    val HIRAGANA_BABS: List<KanaBab> = listOf(
        KanaBab("Hiragana", "Bab 1 • あ〜お", listOf(
            KanaItem("あ","a", listOf(floatArrayOf(68f,78f,192f,66f), floatArrayOf(122f,42f,118f,142f,126f,204f), floatArrayOf(162f,102f,134f,158f,94f,192f,66f,184f,74f,148f,122f,126f,178f,136f,186f,178f,144f,210f))),
            KanaItem("い","i", listOf(floatArrayOf(68f,68f,66f,144f,78f,188f,102f,162f), floatArrayOf(162f,78f,184f,122f,190f,174f))),
            KanaItem("う","u", listOf(floatArrayOf(104f,48f,146f,66f), floatArrayOf(78f,112f,136f,96f,176f,118f,168f,168f,114f,208f))),
            KanaItem("え","e", listOf(floatArrayOf(102f,48f,150f,62f), floatArrayOf(72f,100f,178f,86f,90f,186f,140f,148f,152f,188f,192f,190f))),
            KanaItem("お","o", listOf(floatArrayOf(68f,84f,144f,76f), floatArrayOf(108f,42f,108f,182f,78f,188f,78f,154f,126f,128f,174f,142f,178f,182f,140f,206f), floatArrayOf(174f,64f,198f,82f)))
        )),
        KanaBab("Hiragana", "Bab 2 • か〜こ", listOf(
            KanaItem("か","ka", listOf(floatArrayOf(58f,108f,128f,94f,134f,158f,108f,198f), floatArrayOf(96f,52f,84f,144f,68f,198f), floatArrayOf(166f,78f,196f,128f))),
            KanaItem("き","ki", listOf(floatArrayOf(70f,84f,176f,72f), floatArrayOf(74f,124f,182f,110f), floatArrayOf(108f,46f,144f,148f), floatArrayOf(78f,166f,106f,196f,168f,194f))),
            KanaItem("く","ku", listOf(floatArrayOf(164f,52f,86f,126f,168f,204f))),
            KanaItem("け","ke", listOf(floatArrayOf(74f,56f,66f,136f,78f,194f), floatArrayOf(116f,96f,192f,86f), floatArrayOf(158f,48f,158f,144f,124f,204f))),
            KanaItem("こ","ko", listOf(floatArrayOf(78f,76f,172f,70f,162f,92f), floatArrayOf(74f,162f,112f,186f,182f,178f)))
        )),
        KanaBab("Hiragana", "Bab 3 • さ〜そ", listOf(
            KanaItem("さ","sa", listOf(floatArrayOf(68f,94f,184f,78f), floatArrayOf(106f,46f,150f,144f), floatArrayOf(78f,168f,114f,198f,176f,192f))),
            KanaItem("し","shi", listOf(floatArrayOf(96f,52f,92f,158f,114f,194f,168f,186f,194f,146f))),
            KanaItem("す","su", listOf(floatArrayOf(58f,86f,196f,76f), floatArrayOf(136f,44f,136f,128f,116f,162f,88f,150f,96f,118f,132f,118f,136f,162f,112f,208f))),
            KanaItem("せ","se", listOf(floatArrayOf(56f,112f,196f,98f), floatArrayOf(154f,58f,154f,132f), floatArrayOf(98f,66f,96f,162f,118f,186f,182f,180f))),
            KanaItem("そ","so", listOf(floatArrayOf(86f,60f,166f,56f,82f,126f,178f,118f,124f,154f,120f,188f,164f,198f)))
        )),
        KanaBab("Hiragana", "Bab 4 • た〜と", listOf(
            KanaItem("た","ta", listOf(floatArrayOf(64f,86f,134f,76f), floatArrayOf(102f,46f,74f,192f), floatArrayOf(132f,120f,182f,114f), floatArrayOf(128f,170f,162f,192f,192f,184f))),
            KanaItem("ち","chi", listOf(floatArrayOf(66f,86f,184f,74f), floatArrayOf(120f,44f,96f,138f,144f,124f,182f,144f,166f,186f,110f,204f))),
            KanaItem("つ","tsu", listOf(floatArrayOf(58f,108f,126f,78f,188f,100f,184f,156f,122f,196f))),
            KanaItem("て","te", listOf(floatArrayOf(60f,78f,188f,62f,122f,108f,110f,162f,138f,194f,176f,194f))),
            KanaItem("と","to", listOf(floatArrayOf(98f,54f,114f,116f), floatArrayOf(172f,88f,108f,128f,84f,174f,112f,198f,182f,190f)))
        )),
        KanaBab("Hiragana", "Bab 5 • な〜の", listOf(
            KanaItem("な","na", emptyList()), KanaItem("に","ni", emptyList()), KanaItem("ぬ","nu", emptyList()), KanaItem("ね","ne", emptyList()), KanaItem("の","no", emptyList())
        )),
        KanaBab("Hiragana", "Bab 6 • は〜ほ", listOf(
            KanaItem("は","ha", emptyList()), KanaItem("ひ","hi", emptyList()), KanaItem("ふ","fu", emptyList()), KanaItem("へ","he", emptyList()), KanaItem("ほ","ho", emptyList())
        )),
        KanaBab("Hiragana", "Bab 7 • ま〜も", listOf(
            KanaItem("ま","ma", emptyList()), KanaItem("み","mi", emptyList()), KanaItem("む","mu", emptyList()), KanaItem("め","me", emptyList()), KanaItem("も","mo", emptyList())
        )),
        KanaBab("Hiragana", "Bab 8 • や〜よ", listOf(
            KanaItem("や","ya", emptyList()), KanaItem("ゆ","yu", emptyList()), KanaItem("よ","yo", emptyList())
        )),
        KanaBab("Hiragana", "Bab 9 • ら〜ろ", listOf(
            KanaItem("ら","ra", emptyList()), KanaItem("り","ri", emptyList()), KanaItem("る","ru", emptyList()), KanaItem("れ","re", emptyList()), KanaItem("ろ","ro", emptyList())
        )),
        KanaBab("Hiragana", "Bab 10 • わ・を・ん", listOf(
            KanaItem("わ","wa", emptyList()), KanaItem("を","wo", emptyList()), KanaItem("ん","n", emptyList())
        ))
    )

    val KOTOBA_LIST: List<KotobaItem> = listOf(
        KotobaItem("k1", "おはよう", "ohayou", "Selamat pagi", "N5", "Salam"),
        KotobaItem("k2", "おはようございます", "ohayou gozaimasu", "Selamat pagi (sopan)", "N5", "Salam"),
        KotobaItem("k3", "こんにちは", "konnichiwa", "Selamat siang / halo", "N5", "Salam"),
        KotobaItem("k4", "こんばんは", "konbanwa", "Selamat malam", "N5", "Salam"),
        KotobaItem("k5", "さようなら", "sayounara", "Selamat tinggal", "N5", "Salam"),
        KotobaItem("k6", "おやすみなさい", "oyasuminasai", "Selamat tidur", "N5", "Salam"),
        KotobaItem("k7", "ありがとう", "arigatou", "Terima kasih", "N5", "Salam"),
        KotobaItem("k8", "ありがとうございます", "arigatou gozaimasu", "Terima kasih (sopan)", "N5", "Salam"),
        KotobaItem("k9", "すみません", "sumimasen", "Permisi / maaf", "N5", "Salam"),
        KotobaItem("k10", "ごめんなさい", "gomen nasai", "Maaf", "N5", "Salam"),
        KotobaItem("k11", "はじめまして", "hajimemashite", "Salam kenal", "N5", "Salam"),
        KotobaItem("k12", "よろしくお願いします", "yoroshiku onegaishimasu", "Mohon bantuannya", "N5", "Salam"),
        KotobaItem("k13", "いただきます", "itadakimasu", "Selamat makan", "N5", "Salam"),
        KotobaItem("k14", "ごちそうさまでした", "gochisousama deshita", "Terima kasih atas makanannya", "N5", "Salam"),
        KotobaItem("k15", "いってきます", "ittekimasu", "Saya berangkat", "N5", "Salam"),
        KotobaItem("k16", "いってらっしゃい", "itterasshai", "Hati-hati di jalan", "N5", "Salam"),
        KotobaItem("k17", "ただいま", "tadaima", "Saya pulang", "N5", "Salam"),
        KotobaItem("k18", "おかえりなさい", "okaerinasai", "Selamat datang kembali", "N5", "Salam"),
        KotobaItem("k19", "おめでとう", "omedetou", "Selamat", "N5", "Salam"),
        KotobaItem("k20", "お疲れ様です", "otsukaresama desu", "Terima kasih atas kerja kerasnya", "N4", "Salam"),
        KotobaItem("k21", "私", "watashi", "Saya", "N5", "Orang"),
        KotobaItem("k22", "あなた", "anata", "Anda", "N5", "Orang"),
        KotobaItem("k23", "人", "hito", "Orang", "N5", "Orang"),
        KotobaItem("k24", "友達", "tomodachi", "Teman", "N5", "Orang"),
        KotobaItem("k25", "家族", "kazoku", "Keluarga", "N5", "Orang"),
        KotobaItem("k26", "父", "chichi", "Ayah (sendiri)", "N5", "Orang"),
        KotobaItem("k27", "母", "haha", "Ibu (sendiri)", "N5", "Orang"),
        KotobaItem("k28", "兄", "ani", "Kakak laki-laki", "N5", "Orang"),
        KotobaItem("k29", "姉", "ane", "Kakak perempuan", "N5", "Orang"),
        KotobaItem("k30", "弟", "otouto", "Adik laki-laki", "N5", "Orang"),
        KotobaItem("k31", "妹", "imouto", "Adik perempuan", "N5", "Orang"),
        KotobaItem("k32", "先生", "sensei", "Guru", "N5", "Orang"),
        KotobaItem("k33", "学生", "gakusei", "Pelajar", "N5", "Orang"),
        KotobaItem("k34", "会社員", "kaishain", "Karyawan", "N5", "Orang"),
        KotobaItem("k35", "医者", "isha", "Dokter", "N5", "Orang"),
        KotobaItem("k36", "男", "otoko", "Laki-laki", "N5", "Orang"),
        KotobaItem("k37", "女", "onna", "Perempuan", "N5", "Orang"),
        KotobaItem("k38", "子供", "kodomo", "Anak-anak", "N5", "Orang"),
        KotobaItem("k39", "名前", "namae", "Nama", "N5", "Orang"),
        KotobaItem("k40", "国", "kuni", "Negara", "N5", "Orang"),
        KotobaItem("k41", "今", "ima", "Sekarang", "N5", "Waktu"),
        KotobaItem("k42", "今日", "kyou", "Hari ini", "N5", "Waktu"),
        KotobaItem("k43", "明日", "ashita", "Besok", "N5", "Waktu"),
        KotobaItem("k44", "昨日", "kinou", "Kemarin", "N5", "Waktu"),
        KotobaItem("k45", "毎日", "mainichi", "Setiap hari", "N5", "Waktu"),
        KotobaItem("k46", "朝", "asa", "Pagi", "N5", "Waktu"),
        KotobaItem("k47", "昼", "hiru", "Siang", "N5", "Waktu"),
        KotobaItem("k48", "夜", "yoru", "Malam", "N5", "Waktu"),
        KotobaItem("k49", "時間", "jikan", "Waktu / jam", "N5", "Waktu"),
        KotobaItem("k50", "週", "shuu", "Minggu (pekan)", "N5", "Waktu"),
        KotobaItem("k51", "月", "tsuki", "Bulan", "N5", "Waktu"),
        KotobaItem("k52", "年", "toshi", "Tahun", "N5", "Waktu"),
        KotobaItem("k53", "月曜日", "getsuyoubi", "Senin", "N5", "Waktu"),
        KotobaItem("k54", "火曜日", "kayoubi", "Selasa", "N5", "Waktu"),
        KotobaItem("k55", "水曜日", "suiyoubi", "Rabu", "N5", "Waktu"),
        KotobaItem("k56", "木曜日", "mokuyoubi", "Kamis", "N5", "Waktu"),
        KotobaItem("k57", "金曜日", "kinyoubi", "Jumat", "N5", "Waktu"),
        KotobaItem("k58", "土曜日", "doyoubi", "Sabtu", "N5", "Waktu"),
        KotobaItem("k59", "日曜日", "nichiyoubi", "Minggu", "N5", "Waktu"),
        KotobaItem("k60", "今週", "konshuu", "Minggu ini", "N5", "Waktu"),
        KotobaItem("k61", "水", "mizu", "Air", "N5", "Makanan"),
        KotobaItem("k62", "お茶", "ocha", "Teh", "N5", "Makanan"),
        KotobaItem("k63", "ご飯", "gohan", "Nasi / makan", "N5", "Makanan"),
        KotobaItem("k64", "パン", "pan", "Roti", "N5", "Makanan"),
        KotobaItem("k65", "肉", "niku", "Daging", "N5", "Makanan"),
        KotobaItem("k66", "魚", "sakana", "Ikan", "N5", "Makanan"),
        KotobaItem("k67", "野菜", "yasai", "Sayur", "N5", "Makanan"),
        KotobaItem("k68", "果物", "kudamono", "Buah", "N5", "Makanan"),
        KotobaItem("k69", "卵", "tamago", "Telur", "N5", "Makanan"),
        KotobaItem("k70", "牛乳", "gyuunyuu", "Susu", "N5", "Makanan"),
        KotobaItem("k71", "コーヒー", "koohii", "Kopi", "N5", "Makanan"),
        KotobaItem("k72", "りんご", "ringo", "Apel", "N5", "Makanan"),
        KotobaItem("k73", "ラーメン", "raamen", "Ramen", "N5", "Makanan"),
        KotobaItem("k74", "料理", "ryouri", "Masakan", "N5", "Makanan"),
        KotobaItem("k75", "弁当", "bentou", "Bekal", "N5", "Makanan"),
        KotobaItem("k76", "朝ご飯", "asagohan", "Sarapan", "N5", "Makanan"),
        KotobaItem("k77", "昼ご飯", "hirugohan", "Makan siang", "N5", "Makanan"),
        KotobaItem("k78", "晩ご飯", "bangohan", "Makan malam", "N5", "Makanan"),
        KotobaItem("k79", "砂糖", "satou", "Gula", "N5", "Makanan"),
        KotobaItem("k80", "塩", "shio", "Garam", "N5", "Makanan"),
        KotobaItem("k81", "日本", "nihon", "Jepang", "N5", "Tempat"),
        KotobaItem("k82", "家", "ie", "Rumah", "N5", "Tempat"),
        KotobaItem("k83", "学校", "gakkou", "Sekolah", "N5", "Tempat"),
        KotobaItem("k84", "会社", "kaisha", "Perusahaan", "N5", "Tempat"),
        KotobaItem("k85", "駅", "eki", "Stasiun", "N5", "Tempat"),
        KotobaItem("k86", "病院", "byouin", "Rumah sakit", "N5", "Tempat"),
        KotobaItem("k87", "銀行", "ginkou", "Bank", "N5", "Tempat"),
        KotobaItem("k88", "店", "mise", "Toko", "N5", "Tempat"),
        KotobaItem("k89", "コンビニ", "konbini", "Minimarket", "N5", "Tempat"),
        KotobaItem("k90", "公園", "kouen", "Taman", "N5", "Tempat"),
        KotobaItem("k91", "部屋", "heya", "Kamar", "N5", "Tempat"),
        KotobaItem("k92", "トイレ", "toire", "Toilet", "N5", "Tempat"),
        KotobaItem("k93", "電車", "densha", "Kereta", "N5", "Transportasi"),
        KotobaItem("k94", "バス", "basu", "Bus", "N5", "Transportasi"),
        KotobaItem("k95", "自転車", "jitensha", "Sepeda", "N5", "Transportasi"),
        KotobaItem("k96", "車", "kuruma", "Mobil", "N5", "Transportasi"),
        KotobaItem("k97", "飛行機", "hikouki", "Pesawat", "N5", "Transportasi"),
        KotobaItem("k98", "地下鉄", "chikatetsu", "Kereta bawah tanah", "N5", "Transportasi"),
        KotobaItem("k99", "切符", "kippu", "Tiket", "N5", "Transportasi"),
        KotobaItem("k100", "道", "michi", "Jalan", "N5", "Transportasi"),
        KotobaItem("k101", "食べる", "taberu", "Makan", "N5", "Kerja"),
        KotobaItem("k102", "飲む", "nomu", "Minum", "N5", "Kerja"),
        KotobaItem("k103", "行く", "iku", "Pergi", "N5", "Kerja"),
        KotobaItem("k104", "来る", "kuru", "Datang", "N5", "Kerja"),
        KotobaItem("k105", "帰る", "kaeru", "Pulang", "N5", "Kerja"),
        KotobaItem("k106", "見る", "miru", "Melihat", "N5", "Kerja"),
        KotobaItem("k107", "聞く", "kiku", "Mendengar / bertanya", "N5", "Kerja"),
        KotobaItem("k108", "読む", "yomu", "Membaca", "N5", "Kerja"),
        KotobaItem("k109", "書く", "kaku", "Menulis", "N5", "Kerja"),
        KotobaItem("k110", "話す", "hanasu", "Berbicara", "N5", "Kerja"),
        KotobaItem("k111", "買う", "kau", "Membeli", "N5", "Kerja"),
        KotobaItem("k112", "売る", "uru", "Menjual", "N5", "Kerja"),
        KotobaItem("k113", "勉強する", "benkyou suru", "Belajar", "N5", "Kerja"),
        KotobaItem("k114", "寝る", "neru", "Tidur", "N5", "Kerja"),
        KotobaItem("k115", "起きる", "okiru", "Bangun", "N5", "Kerja"),
        KotobaItem("k116", "作る", "tsukuru", "Membuat", "N5", "Kerja"),
        KotobaItem("k117", "使う", "tsukau", "Menggunakan", "N5", "Kerja"),
        KotobaItem("k118", "待つ", "matsu", "Menunggu", "N5", "Kerja"),
        KotobaItem("k119", "会う", "au", "Bertemu", "N5", "Kerja"),
        KotobaItem("k120", "分かる", "wakaru", "Mengerti", "N5", "Kerja"),
        KotobaItem("k121", "大きい", "ookii", "Besar", "N5", "Sifat"),
        KotobaItem("k122", "小さい", "chiisai", "Kecil", "N5", "Sifat"),
        KotobaItem("k123", "高い", "takai", "Tinggi / mahal", "N5", "Sifat"),
        KotobaItem("k124", "安い", "yasui", "Murah", "N5", "Sifat"),
        KotobaItem("k125", "新しい", "atarashii", "Baru", "N5", "Sifat"),
        KotobaItem("k126", "古い", "furui", "Lama / tua", "N5", "Sifat"),
        KotobaItem("k127", "暑い", "atsui", "Panas (cuaca)", "N5", "Sifat"),
        KotobaItem("k128", "寒い", "samui", "Dingin (cuaca)", "N5", "Sifat"),
        KotobaItem("k129", "おいしい", "oishii", "Enak", "N5", "Sifat"),
        KotobaItem("k130", "忙しい", "isogashii", "Sibuk", "N5", "Sifat"),
        KotobaItem("k131", "難しい", "muzukashii", "Sulit", "N5", "Sifat"),
        KotobaItem("k132", "易しい", "yasashii", "Mudah", "N5", "Sifat"),
        KotobaItem("k133", "楽しい", "tanoshii", "Menyenangkan", "N5", "Sifat"),
        KotobaItem("k134", "早い", "hayai", "Cepat / awal", "N5", "Sifat"),
        KotobaItem("k135", "遅い", "osoi", "Lambat / terlambat", "N5", "Sifat"),
        KotobaItem("k136", "きれい", "kirei", "Bersih / indah", "N5", "Sifat"),
        KotobaItem("k137", "元気", "genki", "Sehat / semangat", "N5", "Sifat"),
        KotobaItem("k138", "便利", "benri", "Praktis", "N5", "Sifat"),
        KotobaItem("k139", "静か", "shizuka", "Tenang", "N5", "Sifat"),
        KotobaItem("k140", "有名", "yuumei", "Terkenal", "N5", "Sifat"),
        KotobaItem("k141", "仕事", "shigoto", "Pekerjaan", "N4", "Kerja"),
        KotobaItem("k142", "練習", "renshuu", "Latihan", "N4", "Kerja"),
        KotobaItem("k143", "準備", "junbi", "Persiapan", "N4", "Kerja"),
        KotobaItem("k144", "約束", "yakusoku", "Janji", "N4", "Harian"),
        KotobaItem("k145", "経験", "keiken", "Pengalaman", "N4", "Kerja"),
        KotobaItem("k146", "安全", "anzen", "Keselamatan", "N4", "Kerja"),
        KotobaItem("k147", "危険", "kiken", "Bahaya", "N4", "Kerja"),
        KotobaItem("k148", "注意", "chuui", "Perhatian / hati-hati", "N4", "Kerja"),
        KotobaItem("k149", "確認", "kakunin", "Konfirmasi / cek", "N4", "Kerja"),
        KotobaItem("k150", "連絡", "renraku", "Kontak / hubungi", "N4", "Kerja"),
        KotobaItem("k151", "相談", "soudan", "Konsultasi", "N4", "Kerja"),
        KotobaItem("k152", "説明", "setsumei", "Penjelasan", "N4", "Kerja"),
        KotobaItem("k153", "会議", "kaigi", "Rapat", "N4", "Kerja"),
        KotobaItem("k154", "書類", "shorui", "Dokumen", "N4", "Kerja"),
        KotobaItem("k155", "給料", "kyuuryou", "Gaji", "N4", "Kerja"),
        KotobaItem("k156", "残業", "zangyou", "Lembur", "N4", "Kerja"),
        KotobaItem("k157", "休み", "yasumi", "Libur / istirahat", "N4", "Kerja"),
        KotobaItem("k158", "工場", "koujou", "Pabrik", "N4", "Kerja"),
        KotobaItem("k159", "道具", "dougu", "Alat", "N4", "Kerja"),
        KotobaItem("k160", "機械", "kikai", "Mesin", "N4", "Kerja"),
        KotobaItem("k161", "掃除", "souji", "Membersihkan", "N4", "Harian"),
        KotobaItem("k162", "洗濯", "sentaku", "Mencuci baju", "N4", "Harian"),
        KotobaItem("k163", "予約", "yoyaku", "Reservasi", "N4", "Harian"),
        KotobaItem("k164", "地図", "chizu", "Peta", "N4", "Tempat"),
        KotobaItem("k165", "住所", "juusho", "Alamat", "N4", "Harian"),
        KotobaItem("k166", "電話番号", "denwa bangou", "Nomor telepon", "N4", "Harian"),
        KotobaItem("k167", "荷物", "nimotsu", "Barang bawaan", "N4", "Harian"),
        KotobaItem("k168", "財布", "saifu", "Dompet", "N4", "Harian"),
        KotobaItem("k169", "鍵", "kagi", "Kunci", "N4", "Harian"),
        KotobaItem("k170", "薬", "kusuri", "Obat", "N4", "Harian"),
        KotobaItem("k171", "熱", "netsu", "Demam", "N4", "Harian"),
        KotobaItem("k172", "気持ち", "kimochi", "Perasaan", "N4", "Harian"),
        KotobaItem("k173", "趣味", "shumi", "Hobi", "N4", "Harian"),
        KotobaItem("k174", "習慣", "shuukan", "Kebiasaan", "N4", "Harian"),
        KotobaItem("k175", "天気", "tenki", "Cuaca", "N4", "Harian"),
        KotobaItem("k176", "台風", "taifuu", "Topan", "N4", "Harian"),
        KotobaItem("k177", "地震", "jishin", "Gempa bumi", "N4", "Harian"),
        KotobaItem("k178", "始める", "hajimeru", "Memulai", "N4", "Kerja"),
        KotobaItem("k179", "終わる", "owaru", "Selesai", "N4", "Kerja"),
        KotobaItem("k180", "続ける", "tsuzukeru", "Melanjutkan", "N4", "Kerja"),
        KotobaItem("k181", "決める", "kimeru", "Memutuskan", "N4", "Kerja"),
        KotobaItem("k182", "探す", "sagasu", "Mencari", "N4", "Kerja"),
        KotobaItem("k183", "見つける", "mitsukeru", "Menemukan", "N4", "Kerja"),
        KotobaItem("k184", "忘れる", "wasureru", "Melupakan", "N4", "Kerja"),
        KotobaItem("k185", "覚える", "oboeru", "Mengingat / hafal", "N4", "Kerja"),
        KotobaItem("k186", "手伝う", "tetsudau", "Membantu", "N4", "Kerja"),
        KotobaItem("k187", "運ぶ", "hakobu", "Mengangkut", "N4", "Kerja"),
        KotobaItem("k188", "片付ける", "katazukeru", "Membereskan", "N4", "Kerja"),
        KotobaItem("k189", "直す", "naosu", "Memperbaiki", "N4", "Kerja"),
        KotobaItem("k190", "壊れる", "kowareru", "Rusak", "N4", "Kerja"),
        KotobaItem("k191", "頑張る", "ganbaru", "Berusaha keras", "N3", "Sifat"),
        KotobaItem("k192", "努力", "doryoku", "Usaha keras", "N3", "Kerja"),
        KotobaItem("k193", "目的", "mokuteki", "Tujuan", "N3", "Kerja"),
        KotobaItem("k194", "理由", "riyuu", "Alasan", "N3", "Harian"),
        KotobaItem("k195", "結果", "kekka", "Hasil", "N3", "Kerja"),
        KotobaItem("k196", "問題", "mondai", "Masalah / soal", "N3", "Kerja"),
        KotobaItem("k197", "解決", "kaiketsu", "Penyelesaian", "N3", "Kerja"),
        KotobaItem("k198", "意見", "iken", "Pendapat", "N3", "Kerja"),
        KotobaItem("k199", "方法", "houhou", "Cara / metode", "N3", "Kerja"),
        KotobaItem("k200", "規則", "kisoku", "Peraturan", "N3", "Kerja"),
        KotobaItem("k201", "責任", "sekinin", "Tanggung jawab", "N3", "Kerja"),
        KotobaItem("k202", "成功", "seikou", "Keberhasilan", "N3", "Kerja"),
        KotobaItem("k203", "失敗", "shippai", "Kegagalan", "N3", "Kerja"),
        KotobaItem("k204", "関係", "kankei", "Hubungan", "N3", "Harian"),
        KotobaItem("k205", "影響", "eikyou", "Pengaruh", "N3", "Harian"),
        KotobaItem("k206", "環境", "kankyou", "Lingkungan", "N3", "Harian"),
        KotobaItem("k207", "社会", "shakai", "Masyarakat", "N3", "Harian"),
        KotobaItem("k208", "経済", "keizai", "Ekonomi", "N3", "Bisnis"),
        KotobaItem("k209", "文化", "bunka", "Budaya", "N3", "Harian"),
        KotobaItem("k210", "歴史", "rekishi", "Sejarah", "N3", "Harian"),
        KotobaItem("k211", "計画", "keikaku", "Rencana", "N3", "Bisnis"),
        KotobaItem("k212", "目標", "mokuhyou", "Target", "N3", "Bisnis"),
        KotobaItem("k213", "評価", "hyouka", "Evaluasi", "N2", "Bisnis"),
        KotobaItem("k214", "改善", "kaizen", "Perbaikan berkelanjutan", "N2", "Bisnis"),
        KotobaItem("k215", "協力", "kyouryoku", "Kerja sama", "N3", "Kerja"),
        KotobaItem("k216", "提出", "teishutsu", "Pengumpulan dokumen", "N2", "Bisnis"),
        KotobaItem("k217", "承認", "shounin", "Persetujuan", "N2", "Bisnis"),
        KotobaItem("k218", "契約", "keiyaku", "Kontrak", "N2", "Bisnis"),
        KotobaItem("k219", "交渉", "koushou", "Negosiasi", "N2", "Bisnis"),
        KotobaItem("k220", "効率", "kouritsu", "Efisiensi", "N2", "Bisnis"),
        KotobaItem("k221", "進捗", "shinchoku", "Progres", "N2", "Bisnis"),
        KotobaItem("k222", "課題", "kadai", "Tantangan / tugas", "N2", "Bisnis"),
        KotobaItem("k223", "検証", "kenshou", "Verifikasi", "N2", "Bisnis"),
        KotobaItem("k224", "柔軟", "juunan", "Fleksibel", "N2", "Sifat"),
        KotobaItem("k225", "明確", "meikaku", "Jelas / tegas", "N2", "Sifat"),
        KotobaItem("k226", "必須", "hissu", "Wajib / esensial", "N2", "Sifat"),
        KotobaItem("k227", "把握", "haaku", "Memahami penuh", "N1", "Bisnis"),
        KotobaItem("k228", "徹底", "tettei", "Menyeluruh / tuntas", "N1", "Bisnis"),
        KotobaItem("k229", "円滑", "enkatsu", "Lancar tanpa hambatan", "N1", "Bisnis"),
        KotobaItem("k230", "貢献", "kouken", "Kontribusi", "N1", "Bisnis"),
        KotobaItem("k231", "促進", "sokushin", "Mendorong / mempercepat", "N1", "Bisnis"),
        KotobaItem("k232", "維持", "iji", "Mempertahankan", "N2", "Kerja"),
        KotobaItem("k233", "確保", "kakuho", "Mengamankan / memastikan", "N2", "Kerja"),
        KotobaItem("k234", "遵守", "junshu", "Mematuhi aturan", "N1", "Bisnis"),
        KotobaItem("k235", "迅速", "jinsoku", "Cepat & sigap", "N1", "Bisnis"),
        KotobaItem("k236", "配慮", "hairyo", "Pertimbangan / perhatian", "N1", "Bisnis"),
        KotobaItem("k237", "調整", "chousei", "Penyesuaian / koordinasi", "N2", "Bisnis"),
        KotobaItem("k238", "報告", "houkoku", "Laporan", "N3", "Bisnis"),
        KotobaItem("k239", "検討", "kentou", "Pertimbangan / kajian", "N2", "Bisnis"),
        KotobaItem("k240", "実施", "jisshi", "Pelaksanaan", "N2", "Bisnis"),
        KotobaItem("k241", "達成", "tassei", "Pencapaian", "N2", "Bisnis"),
        KotobaItem("k242", "犬", "inu", "Anjing", "N5", "Harian"),
        KotobaItem("k243", "猫", "neko", "Kucing", "N5", "Harian"),
        KotobaItem("k244", "花", "hana", "Bunga", "N5", "Harian"),
        KotobaItem("k245", "山", "yama", "Gunung", "N5", "Harian"),
        KotobaItem("k246", "川", "kawa", "Sungai", "N5", "Harian"),
        KotobaItem("k247", "海", "umi", "Laut", "N5", "Harian"),
        KotobaItem("k248", "空", "sora", "Langit", "N5", "Harian"),
        KotobaItem("k249", "雨", "ame", "Hujan", "N5", "Harian"),
        KotobaItem("k250", "雪", "yuki", "Salju", "N5", "Harian"),
        KotobaItem("k251", "風", "kaze", "Angin", "N5", "Harian"),
        KotobaItem("k252", "本", "hon", "Buku", "N5", "Harian"),
        KotobaItem("k253", "辞書", "jisho", "Kamus", "N5", "Harian"),
        KotobaItem("k254", "鉛筆", "enpitsu", "Pensil", "N5", "Harian"),
        KotobaItem("k255", "机", "tsukue", "Meja", "N5", "Harian"),
        KotobaItem("k256", "椅子", "isu", "Kursi", "N5", "Harian"),
        KotobaItem("k257", "窓", "mado", "Jendela", "N5", "Harian"),
        KotobaItem("k258", "ドア", "doa", "Pintu", "N5", "Harian"),
        KotobaItem("k259", "服", "fuku", "Baju", "N5", "Harian"),
        KotobaItem("k260", "靴", "kutsu", "Sepatu", "N5", "Harian"),
        KotobaItem("k261", "傘", "kasa", "Payung", "N5", "Harian"),
        KotobaItem("k262", "写真", "shashin", "Foto", "N5", "Harian"),
        KotobaItem("k263", "音楽", "ongaku", "Musik", "N5", "Harian"),
        KotobaItem("k264", "映画", "eiga", "Film", "N5", "Harian"),
        KotobaItem("k265", "スポーツ", "supootsu", "Olahraga", "N5", "Harian"),
        KotobaItem("k266", "旅行", "ryokou", "Perjalanan wisata", "N5", "Harian"),
        KotobaItem("k267", "英語", "eigo", "Bahasa Inggris", "N5", "Harian"),
        KotobaItem("k268", "日本語", "nihongo", "Bahasa Jepang", "N5", "Harian"),
        KotobaItem("k269", "漢字", "kanji", "Kanji", "N5", "Harian"),
        KotobaItem("k270", "お金", "okane", "Uang", "N5", "Harian"),
        KotobaItem("k271", "手紙", "tegami", "Surat", "N5", "Harian"),
        KotobaItem("k272", "電話", "denwa", "Telepon", "N5", "Harian"),
        KotobaItem("k273", "カメラ", "kamera", "Kamera", "N5", "Harian"),
        KotobaItem("k274", "時計", "tokei", "Jam tangan/dinding", "N5", "Harian"),
        KotobaItem("k275", "番号", "bangou", "Nomor", "N5", "Harian"),
        KotobaItem("k276", "質問", "shitsumon", "Pertanyaan", "N5", "Harian"),
        KotobaItem("k277", "答え", "kotae", "Jawaban", "N5", "Harian"),
        KotobaItem("k278", "意味", "imi", "Arti", "N5", "Harian"),
        KotobaItem("k279", "言葉", "kotoba", "Kosakata / kata", "N5", "Harian"),
        KotobaItem("k280", "文", "bun", "Kalimat", "N5", "Harian"),
        KotobaItem("k281", "色", "iro", "Warna", "N5", "Harian"),
        KotobaItem("k282", "赤", "aka", "Merah", "N5", "Harian"),
        KotobaItem("k283", "青", "ao", "Biru", "N5", "Harian"),
        KotobaItem("k284", "白", "shiro", "Putih", "N5", "Harian"),
        KotobaItem("k285", "黒", "kuro", "Hitam", "N5", "Harian"),
        KotobaItem("k286", "緑", "midori", "Hijau", "N5", "Harian"),
        KotobaItem("k287", "黄色", "kiiro", "Kuning", "N5", "Harian"),
        KotobaItem("k288", "春", "haru", "Musim semi", "N5", "Waktu"),
        KotobaItem("k289", "夏", "natsu", "Musim panas", "N5", "Waktu"),
        KotobaItem("k290", "秋", "aki", "Musim gugur", "N5", "Waktu"),
        KotobaItem("k291", "冬", "fuyu", "Musim dingin", "N5", "Waktu"),
        KotobaItem("k292", "誕生日", "tanjoubi", "Ulang tahun", "N5", "Waktu"),
        KotobaItem("k293", "空港", "kuukou", "Bandara", "N4", "Tempat"),
        KotobaItem("k294", "図書館", "toshokan", "Perpustakaan", "N5", "Tempat"),
        KotobaItem("k295", "郵便局", "yuubinkyoku", "Kantor pos", "N5", "Tempat"),
        KotobaItem("k296", "交差点", "kousaten", "Perempatan", "N4", "Tempat"),
        KotobaItem("k297", "信号", "shingou", "Lampu lalu lintas", "N4", "Tempat"),
        KotobaItem("k298", "入口", "iriguchi", "Pintu masuk", "N4", "Tempat"),
        KotobaItem("k299", "出口", "deguchi", "Pintu keluar", "N4", "Tempat"),
        KotobaItem("k300", "受付", "uketsuke", "Resepsionis", "N4", "Tempat"),
        KotobaItem("k301", "案内", "annai", "Panduan", "N4", "Tempat"),
        KotobaItem("k302", "運転", "unten", "Mengemudi", "N4", "Kerja"),
        KotobaItem("k303", "翻訳", "honyaku", "Terjemahan tulis", "N3", "Kerja"),
        KotobaItem("k304", "通訳", "tsuuyaku", "Penerjemah lisan", "N3", "Kerja"),
        KotobaItem("k305", "面接", "mensetsu", "Wawancara", "N3", "Kerja"),
        KotobaItem("k306", "履歴書", "rirekisho", "CV / riwayat hidup", "N3", "Kerja"),
        KotobaItem("k307", "合格", "goukaku", "Lulus ujian", "N3", "Kerja")
    )

    val STORIES: List<StoryEp> = listOf(
        StoryEp("s1","Vol. 1 • Irodori A1","Bab 1 • Perkenalan Pertama","N5", listOf(
            StoryLine("A","はじめまして。私はソラです。","はじめまして。わたしはソラです。","Salam kenal. Saya Sora."),
            StoryLine("B","はじめまして。ユキです。よろしくお願いします。","はじめまして。ユキです。よろしくおねがいします。","Salam kenal. Saya Yuki. Mohon bantuannya."),
            StoryLine("A","インドネシアから来ました。","インドネシアからきました。","Saya datang dari Indonesia.")
        )),
        StoryEp("s2","Vol. 1 • Irodori A1","Bab 2 • Memesan di Konbini","N5", listOf(
            StoryLine("Staf","いらっしゃいませ！","いらっしゃいませ！","Selamat datang!"),
            StoryLine("Sora","すみません、このお弁当を温めてください。","すみません、このおべんとうをあたためてください。","Permisi, tolong hangatkan bekal ini."),
            StoryLine("Staf","かしこまりました。袋はいりますか。","かしこまりました。ふくろはいりますか。","Baik. Apakah perlu kantong?")
        )),
        StoryEp("s3","Vol. 1 • Irodori A1","Bab 3 • Menanyakan Jalan ke Stasiun","N5", listOf(
            StoryLine("Sora","すみません、駅はどこですか。","すみません、えきはどこですか。","Permisi, stasiun di mana ya?"),
            StoryLine("Warga","まっすぐ行って、右に曲がってください。","まっすぐいって、みぎにまがってください。","Jalan lurus, lalu belok kanan."),
            StoryLine("Sora","ありがとうございます！","ありがとうございます！","Terima kasih banyak!")
        )),
        StoryEp("s4","Vol. 1 • Irodori A1","Bab 4 • Mengajak Makan Siang","N5", listOf(
            StoryLine("Yuki","一緒に昼ご飯を食べませんか。","いっしょにひるごはんをたべませんか。","Mau makan siang bersama?"),
            StoryLine("Sora","いいですね！ラーメンはどうですか。","いいですね！ラーメンはどうですか。","Bagus! Bagaimana kalau ramen?"),
            StoryLine("Yuki","賛成です。行きましょう。","さんせいです。いきましょう。","Setuju. Ayo berangkat.")
        )),
        StoryEp("s5","Vol. 2 • Irodori A2-1","Bab 5 • Di Tempat Kerja Pagi Hari","N4", listOf(
            StoryLine("Sora","おはようございます。今日の予定を確認します。","おはようございます。きょうのよていをかくにんします。","Selamat pagi. Saya cek jadwal hari ini."),
            StoryLine("Senpai","午前中は道具の準備をお願いします。","ごぜんちゅうはどうぐのじゅんびをおねがいします。","Pagi ini tolong siapkan peralatannya."),
            StoryLine("Sora","分かりました。すぐ始めます。","わかりました。すぐはじめます。","Baik, saya segera mulai.")
        )),
        StoryEp("s6","Vol. 2 • Irodori A2-1","Bab 6 • Izin Sakit via Telepon","N4", listOf(
            StoryLine("Sora","すみません、朝から熱があります。","すみません、あさからねつがあります。","Maaf, dari pagi saya demam."),
            StoryLine("Manajer","大丈夫ですか。今日はゆっくり休んでください。","だいじょうぶですか。きょうはゆっくりやすんでください。","Tidak apa-apa? Hari ini istirahat yang cukup ya."),
            StoryLine("Sora","ありがとうございます。病院へ行きます。","ありがとうございます。びょういんへいきます。","Terima kasih. Saya akan ke rumah sakit.")
        )),
        StoryEp("s7","Vol. 2 • Irodori A2-1","Bab 7 • Reservasi Restoran","N4", listOf(
            StoryLine("Sora","土曜日の七時に四人で予約したいです。","どようびのしちじによにんでよやくしたいです。","Saya mau reservasi hari Sabtu jam 7 untuk 4 orang."),
            StoryLine("Staf","お名前と電話番号をお願いします。","おなまえとでんわばんごうをおねがいします。","Boleh nama dan nomor teleponnya?")
        )),
        StoryEp("s8","Vol. 2 • Irodori A2-2","Bab 8 • Melaporkan Masalah Mesin","N4", listOf(
            StoryLine("Sora","課長、二番の機械が止まりました。","かちょう、にばんのきかいがとまりました。","Pak Kepala, mesin nomor 2 berhenti."),
            StoryLine("Atasan","確認してくれてありがとう。すぐ直します。","かくにんしてくれてありがとう。すぐなおします。","Terima kasih sudah cek. Segera kita perbaiki.")
        )),
        StoryEp("s9","Vol. 2 • Irodori A2-2","Bab 9 • Rencana Akhir Pekan","N4", listOf(
            StoryLine("Yuki","今度の日曜日、公園で花見をしませんか。","こんどのにちようび、こうえんではなみをしませんか。","Minggu nanti mau lihat sakura di taman?"),
            StoryLine("Sora","楽しみですね！お菓子を買って行きます。","たのしみですね！おかしをかっていきます。","Seru sekali! Saya bawa camilan ya.")
        )),
        StoryEp("s10","Vol. 3 • Persiapan SSW","Bab 10 • Simulasi Wawancara (Mensetsu)","N3", listOf(
            StoryLine("Pewawancara","日本に来たい理由を教えてください。","にほんにきたいりゆうをおしえてください。","Tolong jelaskan alasan ingin datang ke Jepang."),
            StoryLine("Sora","日本の技術を学んで、将来に活かしたいからです。","にほんのぎじゅつをまなんで、しょうらいにいかしたいからです。","Karena saya ingin belajar teknologi Jepang untuk masa depan.")
        )),
        StoryEp("s11","Vol. 3 • Persiapan SSW","Bab 11 • Aturan Keselamatan Pabrik","N3", listOf(
            StoryLine("Leader","作業の前は必ず安全確認を徹底してください。","さぎょうのまえはかならずあんぜんかくにんをてっていしてください。","Sebelum kerja wajib lakukan cek keselamatan menyeluruh."),
            StoryLine("Sora","はい、指差し確認を実施します。","はい、ゆびさしかくにんをじっしします。","Siap, saya jalankan pengecekan tunjuk.")
        )),
        StoryEp("s12","Vol. 4 • JLPT N3 Bisnis","Bab 12 • Laporan Progres Rapat","N3", listOf(
            StoryLine("Sora","今週の進捗をご報告します。目標を八割達成しました。","こんしゅうのしんちょくをごほうこくします。もくひょうをはちわりたっせいしました。","Saya laporkan progres minggu ini. Target tercapai 80%."),
            StoryLine("Manajer","順調ですね。来週の改善案も検討しましょう。","じゅんちょうですね。らいしゅうのかいぜんあんもけんとうしましょう。","Bagus lancar. Mari kaji juga rencana perbaikan minggu depan.")
        )),
        StoryEp("s13","Vol. 1 • Irodori A1","Bab 13 • Belanja Baju","N5", listOf(
            StoryLine("Sora","すみません、このシャツを試着してもいいですか。","すみません、このシャツをしちゃくしてもいいですか。","Permisi, boleh saya coba kemeja ini?"),
            StoryLine("Staf","はい、どうぞ。試着室はあちらです。","はい、どうぞ。しちゃくしつはあちらです。","Silakan. Ruang pas ada di sebelah sana.")
        )),
        StoryEp("s14","Vol. 1 • Irodori A1","Bab 14 • Menanyakan Harga","N5", listOf(
            StoryLine("Sora","このりんごはいくらですか。","このりんごはいくらですか。","Apel ini harganya berapa?"),
            StoryLine("Staf","一つ百五十円です。三つで四百円になります。","ひとつひゃくごじゅうえんです。みっつでよんひゃくえんになります。","Satu buah 150 yen. Kalau tiga jadi 400 yen.")
        )),
        StoryEp("s15","Vol. 1 • Irodori A1","Bab 15 • Berkenalan dengan Tetangga","N5", listOf(
            StoryLine("Sora","はじめまして、隣に引っ越してきたソラです。","はじめまして、となりにひっこしてきたソラです。","Salam kenal, saya Sora yang baru pindah di sebelah."),
            StoryLine("Tetangga","こちらこそ、よろしくお願いします。","こちらこそ、よろしくおねがいします。","Sama-sama, mohon bantuannya ya.")
        )),
        StoryEp("s16","Vol. 2 • Irodori A2-1","Bab 16 • Di Kantor Pos","N4", listOf(
            StoryLine("Sora","この荷物をインドネシアへ送りたいです。","このにもつをインドネシアへおくりたいです。","Saya mau kirim paket ini ke Indonesia."),
            StoryLine("Petugas","航空便と船便、どちらになさいますか。","こうくうびんとふなびん、どちらになさいますか。","Mau pakai pos udara atau pos laut?")
        )),
        StoryEp("s17","Vol. 2 • Irodori A2-1","Bab 17 • Membuka Rekening Bank","N4", listOf(
            StoryLine("Sora","新しい口座を作りたいのですが。","あたらしいこうざをつくりたいのですが。","Saya ingin membuka rekening baru."),
            StoryLine("Staf","在留カードと印鑑はお持ちですか。","ざいりゅうカードといんかんはおもちですか。","Apakah membawa kartu tinggal dan stempel?")
        )),
        StoryEp("s18","Vol. 2 • Irodori A2-1","Bab 18 • Pergi ke Klinik","N4", listOf(
            StoryLine("Dokter","今日はどうされましたか。","きょうはどうされましたか。","Hari ini keluhannya apa?"),
            StoryLine("Sora","昨日から喉が痛くて、咳も出ます。","きのうからのどがいたくて、せきもでます。","Sejak kemarin tenggorokan sakit dan batuk juga.")
        )),
        StoryEp("s19","Vol. 2 • Irodori A2-2","Bab 19 • Jadwal Shift Kerja","N4", listOf(
            StoryLine("Sora","来週の火曜日は早番ですか、遅番ですか。","らいしゅうのかようびははやばんですか、おそばんですか。","Selasa minggu depan saya shift pagi atau siang?"),
            StoryLine("Leader","火曜日は早番です。八時に出勤してください。","かようびははやばんです。はちじにしゅっきんしてください。","Selasa shift pagi. Masuk jam 8 ya.")
        )),
        StoryEp("s20","Vol. 2 • Irodori A2-2","Bab 20 • Memilah Sampah di Apartemen","N4", listOf(
            StoryLine("Yuki","燃えるゴミは水曜日と土曜日ですよ。","もえるゴミはすいようびとどようびですよ。","Sampah yang bisa dibakar hari Rabu dan Sabtu ya."),
            StoryLine("Sora","分かりました。ペットボトルは木曜日ですね。","わかりました。ペットボトルはもくようびですね。","Baik. Botol plastik hari Kamis ya.")
        )),
        StoryEp("s21","Vol. 3 • Persiapan SSW","Bab 21 • Instruksi Pembersihan (5S)","N3", listOf(
            StoryLine("Senpai","作業が終わったら整理整頓を忘れないでね。","さぎょうがおわったらせいりせいとんをわすれないでね。","Kalau kerja sudah selesai jangan lupa 5S (seiri seiton)."),
            StoryLine("Sora","はい、道具を元の場所に戻します。","はい、どうぐをもとのばしょにもどします。","Siap, saya kembalikan alat ke tempat semula.")
        )),
        StoryEp("s22","Vol. 3 • Persiapan SSW","Bab 22 • Meminta Izin Cuti","N3", listOf(
            StoryLine("Sora","来月十日に有給休暇をいただいてもよろしいでしょうか。","らいげつとおかにゆうきゅうきゅうかをいただいてもよろしいでしょうか。","Bolehkah saya mengambil cuti berbayar tanggal 10 bulan depan?"),
            StoryLine("Manajer","申請書を今週中に出してください。","しんせいしょをこんしゅうちゅうにだしてください。","Tolong kumpulkan formulirnya minggu ini.")
        )),
        StoryEp("s23","Vol. 4 • JLPT N3 Bisnis","Bab 23 • Konfirmasi Jadwal Rapat","N3", listOf(
            StoryLine("Sora","明日の会議の資料を添付して送りました。","あしたのかいぎのしりょうをてんぷしておくりしました。","Materi rapat besok sudah saya kirim terlampir."),
            StoryLine("Klien","ありがとうございます。確認の上、ご連絡いたします。","ありがとうございます。かくにんのうえ、ごれんらくいたします。","Terima kasih. Setelah saya cek, saya hubungi kembali.")
        )),
        StoryEp("s24","Vol. 4 • JLPT N3 Bisnis","Bab 24 • Evaluasi Target Bulanan","N3", listOf(
            StoryLine("Manajer","今月の目標達成お疲れ様でした。","こんげつのもくひょうたっせいおつかれさまでした。","Terima kasih atas kerja keras mencapai target bulan ini."),
            StoryLine("Sora","皆様のご協力のおかげです。来月も頑張ります。","みなさまのごきょうりょくのおかげです。らいげつもがんばります。","Berkat kerja sama semua. Bulan depan saya akan berusaha lagi.")
        )),
        StoryEp("s25","Vol. 4 • JLPT N2 Bisnis","Bab 25 • Negosiasi Jadwal Pengiriman","N2", listOf(
            StoryLine("Sora","納期の件ですが、来週水曜日までの前倒しは可能でしょうか。","のうきのけんですが、らいしゅうすいようびまでのまえだおしはかのうでしょうか。","Soal tenggat pengiriman, apakah memungkinkan dimajukan ke Rabu depan?"),
            StoryLine("Vendor","工場と調整した上で、本日中に正式に回答いたします。","こうじょうとちょうせいしたうえで、ほんじつちゅうにせいしきにかいとういたします。","Setelah koordinasi dengan pabrik, kami beri jawaban resmi hari ini.")
        )),
        StoryEp("s26","Vol. 4 • JLPT N2 Bisnis","Bab 26 • Analisis Penyebab Masalah","N2", listOf(
            StoryLine("Leader","今回の遅延は単なるミスにとどまらず、工程全体の課題です。","こんかいのちえんはたんなるミスにとどまらず、こうていぜんたいのかだいです。","Keterlambatan ini bukan sekadar kesalahan kecil, melainkan tantangan seluruh proses."),
            StoryLine("Sora","原因を徹底的に検証し、再発防止策を提案いたします。","げんいんをてっていてきにけんしょうし、さいはつぼうしさくをていあんいたします。","Kami verifikasi akar masalah secara menyeluruh dan usulkan pencegahannya.")
        )),
        StoryEp("s27","Vol. 4 • JLPT N2 Bisnis","Bab 27 • Pengajuan Anggaran Proyek","N2", listOf(
            StoryLine("Sora","新規プロジェクトの費用見積もりを作成いたしました。","しんきプロジェクトのひようみつもりを作成いたしました。","Saya telah menyusun estimasi biaya proyek baru."),
            StoryLine("Direktur","効率化の観点を踏まえ、内容を再検討してください。","こうりつかののかんてんをふまえ、ないようをさいけんとうしてください。","Dengan mempertimbangkan efisiensi, mohon kaji ulang isinya.")
        )),
        StoryEp("s28","Vol. 4 • JLPT N2 Akademik","Bab 28 • Diskusi Seminar Universitas","N2", listOf(
            StoryLine("Mahasiswa","少子高齢化に伴い、労働力の確保が急務となっています。","しょうしこうれいかにともない、ろうどうりょくのかくほがきゅうむとなっています。","Seiring penuaan populasi, mengamankan tenaga kerja menjadi mendesak."),
            StoryLine("Dosen","その点について、国際比較のデータを用いて論じてください。","そのてんについて、こくさいひかくのデータをもってろんじてください。","Terkait hal itu, bahaslah menggunakan data perbandingan internasional.")
        )),
        StoryEp("s29","Vol. 4 • JLPT N2 Bisnis","Bab 29 • Evaluasi Kinerja Kuartal","N2", listOf(
            StoryLine("Manajer","前四半期と比べて生産性が大幅に向上しました。","ぜんしはんきとくらべてせいさんせいがおおはばにこうじょうしました。","Dibanding kuartal lalu, produktivitas meningkat signifikan."),
            StoryLine("Sora","チームの柔軟な対応が結果に結びつきました。","チームのじゅうなんなたいおうがけっかにむすびつきました。","Respons fleksibel tim membuahkan hasil ini.")
        )),
        StoryEp("s30","Vol. 4 • JLPT N2 Sosial","Bab 30 • Membaca Berita Lingkungan","N2", listOf(
            StoryLine("Penyiar","脱炭素社会の実現に向け、再生可能エネルギーの導入が進んでいます。","だつたんそしゃかいのじつげんにむけ、さいせいかのうエネルギーのどうにゅうがすすんでいます。","Menuju masyarakat bebas karbon, adopsi energi terbarukan terus meningkat."),
            StoryLine("Komentator","企業だけでなく消費者一人ひとりの意識改革も不可欠です。","きぎょうだけでなくしょうひしゃひとりひとりのいしきかいかくもふかけつです。","Bukan hanya perusahaan, perubahan kesadaran tiap konsumen juga mutlak perlu.")
        )),
        StoryEp("s31","Vol. 5 • JLPT N1 Profesional","Bab 31 • Pidato Pembukaan Konferensi","N1", listOf(
            StoryLine("Pembicara","皆様におかれましては、ご多用の折ご臨席賜り誠にありがとうございます。","みなさまにおかれましては、ごたようのおりごりんせきたまわりまことにありがとうございます。","Terima kasih sebesar-besarnya atas kehadiran Bapak/Ibu di tengah kesibukan."),
            StoryLine("Pembicara","本会議が双方のさらなる発展に寄与することを祈念いたします。","ほんかいぎがそうほうのさらなるはってんにきよすることをきねんいたします。","Saya berharap konferensi ini berkontribusi bagi kemajuan kedua belah pihak.")
        )),
        StoryEp("s32","Vol. 5 • JLPT N1 Hukum/Kontrak","Bab 32 • Peninjauan Klausul Kontrak","N1", listOf(
            StoryLine("Legal","本契約の機密保持条項を厳格に遵守する義務があります。","ほんけいやくのきみつほじじょうこうをげんかくにじゅんしゅするぎむがあります。","Ada kewajiban mematuhi ketat klausul kerahasiaan dalam kontrak ini."),
            StoryLine("Sora","懸念点を網羅的に抽出した上で、修正案をご提示します。","けねんてんをもうらてきにちゅうしゅつしたうえで、しゅうせいあんをごていじします。","Setelah merangkum seluruh poin risiko, kami ajukan usulan revisi.")
        )),
        StoryEp("s33","Vol. 5 • JLPT N1 Bisnis","Bab 33 • Krisis & Pemulihan Layanan","N1", listOf(
            StoryLine("Sora","このたびの障害により多大なご迷惑をおかけし、深くお詫び申し上げます。","このたびのしょうがいによりただいなごめいわくをおかけし、ふかくおわびもうしあげます。","Kami mohon maaf sedalam-dalamnya atas ketidaknyamanan akibat gangguan ini."),
            StoryLine("Klien","迅速な初動対応と再発防止の徹底を強く望みます。","じんそくなしょどうたいおうとさいはつぼうしのてっていをつよくのぞみます。","Kami sangat mengharapkan respons awal cepat dan pencegahan tuntas.")
        )),
        StoryEp("s34","Vol. 5 • JLPT N1 Akademik","Bab 34 • Kolom Esai Ekonomi","N1", listOf(
            StoryLine("Penulis","技術革新は利便性をもたらす反面、既存の雇用に深刻な変化を強いる。","ぎじゅつかくしんはりべんせいをもたらすはんめん、きぞんのこようにしんこくなへんかをしいる。","Inovasi teknologi membawa kemudahan sekaligus memaksa perubahan serius pada lapangan kerja."),
            StoryLine("Pembaca","恩恵を享受するだけでは済まず、継続的な学び直しが求められている。","おんけいをきょうじゅするだけではすまず、けいぞくてきなまなびなおしがもとめられている。","Tidak cukup sekadar menikmati manfaatnya; pembelajaran ulang berkelanjutan sangat dibutuhkan.")
        )),
        StoryEp("s35","Vol. 5 • JLPT N1 Budaya","Bab 35 • Nuansa Etika Jepang","N1", listOf(
            StoryLine("Senpai","目上の人への配慮は言葉遣いのみならず、所作にも表れるものだ。","めうえのひとへのはいりょはことばづかいのみならず、しょさにもあらわれるものだ。","Rasa hormat pada atasan tercermin bukan hanya dari bahasa, tapi juga gerak-gerik."),
            StoryLine("Sora","細部に至るまで気を配れるよう、日々精進してまいります。","さいぶにいたるまできをくばれるよう、ひびしょうじんしてまいります。","Saya akan terus menempa diri agar peka hingga ke detail terkecil.")
        )),
        StoryEp("s36","Vol. 5 • JLPT N1 Profesional","Bab 36 • Menutup Proyek Besar","N1", listOf(
            StoryLine("Direktur","困難を極めた案件であったが、諸君の尽力により無事完遂できた。","こんなんをきわめたあんけんであったが、しょくんのじんりょくによりぶじかんすいできた。","Meski proyek ini sangat sulit, berkat dedikasi kalian semua berhasil tuntas."),
            StoryLine("Sora","この経験を糧に、さらなる高みを目指して邁進いたします。","このけいけんをかてに、さらなるたかみをめざしてまいしんいたします。","Dengan pengalaman ini sebagai bekal, kami melangkah maju menuju target lebih tinggi.")
        ))

    )

    val RENSHU_BANK: List<RenshuQ> = listOf(
        RenshuQ("r1","Partikel","私は毎朝パン（　）食べます。", listOf("を","に","で","へ"), 0, "Objek langsung kata kerja 食べます memakai を."),
        RenshuQ("r2","Partikel","明日、東京（　）行きます。", listOf("を","へ","が","は"), 1, "Arah tujuan perjalanan memakai へ atau に."),
        RenshuQ("r3","Partikel","バス（　）学校へ行きます。", listOf("で","を","の","と"), 0, "Alat transportasi memakai で."),
        RenshuQ("r4","Partikel","七時（　）起きます。", listOf("に","で","を","は"), 0, "Waktu spesifik memakai に."),
        RenshuQ("r5","Partikel","友達（　）映画を見ました。", listOf("と","で","に","へ"), 0, "Bersama seseorang memakai と."),
        RenshuQ("r6","Kotoba","Arti dari 「水」 adalah...", listOf("Api","Air","Angin","Bumi"), 1, "水 (みず / mizu) = air."),
        RenshuQ("r7","Kotoba","Arti dari 「準備」 adalah...", listOf("Istirahat","Persiapan","Selesai","Keselamatan"), 1, "準備 (じゅんび) = persiapan."),
        RenshuQ("r8","Kotoba","Arti dari 「確認」 adalah...", listOf("Negosiasi","Konfirmasi / cek","Lembur","Libur"), 1, "確認 (かくにん) = konfirmasi / mengecek."),
        RenshuQ("r9","Kotoba","Bacaan dari 「日本」 adalah...", listOf("にほん","にんほん","ひもと","にちほん"), 0, "日本 dibaca にほん atau にっぽん."),
        RenshuQ("r10","Kotoba","Arti dari 「頑張る」 adalah...", listOf("Menyerah","Berusaha keras","Beristirahat","Berbicara"), 1, "頑張る (がんばる) = berusaha keras."),
        RenshuQ("r11","Tata Bahasa","「食べてもいいですか」artinya...", listOf("Bolehkah saya makan?","Jangan makan","Saya sudah makan","Ayo makan"), 0, "Pola ～てもいいですか dipakai untuk meminta izin."),
        RenshuQ("r12","Tata Bahasa","「写真を撮らないでください」artinya...", listOf("Tolong ambil foto","Tolong jangan memotret","Boleh memotret","Sudah memotret"), 1, "Pola ～ないでください = tolong jangan..."),
        RenshuQ("r13","Tata Bahasa","Bentuk sopan lampau dari 「行く」 adalah...", listOf("行きます","行きました","行かない","行って"), 1, "Lampau positif bentuk -masu adalah -ました."),
        RenshuQ("r14","Tata Bahasa","「日本語（　）話せます。」", listOf("が","を","に","へ"), 0, "Dengan kata kerja potensial (話せる), objek umumnya memakai が."),
        RenshuQ("r15","Kanji","Bacaan kanji 「駅」 adalah...", listOf("えき","みち","くに","いえ"), 0, "駅 (えき) = stasiun kereta."),
        RenshuQ("r16","Kanji","Arti kanji 「安全」 adalah...", listOf("Bahaya","Keselamatan","Mesin","Peraturan"), 1, "安全 (あんぜん) = aman / keselamatan."),
        RenshuQ("r17","Kanji","Bacaan kanji 「今日」 adalah...", listOf("きょう","きのう","あした","いま"), 0, "今日 (きょう) = hari ini."),
        RenshuQ("r18","Kanji","Arti kanji 「残業」 adalah...", listOf("Gaji","Lembur","Rapat","Libur"), 1, "残業 (ざんぎょう) = lembur."),
        RenshuQ("r19","Bisnis","「ご報告します」artinya...", listOf("Saya melaporkan","Saya menolak","Saya meminjam","Saya membeli"), 0, "報告 (ほうこく) = laporan."),
        RenshuQ("r20","Bisnis","「改善」 paling tepat diartikan...", listOf("Perbaikan berkelanjutan","Penundaan","Penolakan","Pengumuman"), 0, "改善 (かいぜん) adalah budaya perbaikan berkelanjutan."),
        RenshuQ("r21","Hiragana","Huruf 「ぬ」 dibaca...", listOf("ne","nu","no","na"), 1, "ぬ dibaca nu."),
        RenshuQ("r22","Hiragana","Huruf 「め」 dibaca...", listOf("ma","mu","me","mo"), 2, "め dibaca me."),
        RenshuQ("r23","Hiragana","Huruf 「わ」 dibaca...", listOf("wa","ra","ha","ma"), 0, "わ dibaca wa."),
        RenshuQ("r24","Hiragana","Huruf 「る」 dibaca...", listOf("ro","ra","ru","re"), 2, "る dibaca ru."),
        RenshuQ("r25","Hiragana","Huruf 「れ」 dibaca...", listOf("wa","ne","re","ri"), 2, "れ dibaca re."),
        RenshuQ("r26","Katakana","Huruf 「シ」 dibaca...", listOf("tsu","shi","so","n"), 1, "シ miring ke atas/horizontal = shi."),
        RenshuQ("r27","Katakana","Huruf 「ツ」 dibaca...", listOf("shi","tsu","so","n"), 1, "ツ garis vertikal ke bawah = tsu."),
        RenshuQ("r28","Katakana","Huruf 「ソ」 dibaca...", listOf("n","so","shi","tsu"), 1, "ソ = so."),
        RenshuQ("r29","Katakana","Huruf 「ン」 dibaca...", listOf("so","n","tsu","shi"), 1, "ン = n."),
        RenshuQ("r30","Katakana","Kata 「ホテル」 artinya...", listOf("Restoran","Hotel","Kantor","Bank"), 1, "ホテル (hoteru) = hotel."),
        RenshuQ("r31","Partikel","部屋（　）猫がいます。", listOf("に","を","で","へ"), 0, "Keberadaan benda/hewan memakai に."),
        RenshuQ("r32","Partikel","図書館（　）本を借ります。", listOf("で","に","を","へ"), 0, "Tempat melakukan aktivitas memakai で."),
        RenshuQ("r33","Partikel","これは私（　）かばんです。", listOf("の","に","で","を"), 0, "Kepemilikan memakai の."),
        RenshuQ("r34","Partikel","コーヒー（　）お茶、どちらがいいですか。", listOf("と","を","に","で"), 0, "Membandingkan dua pilihan memakai と."),
        RenshuQ("r35","Partikel","日本へ行く前（　）、日本語を勉強します。", listOf("に","で","を","と"), 0, "Pola ～前に = sebelum..."),
        RenshuQ("r36","Kotoba","Arti dari 「連絡」 adalah...", listOf("Menghubungi / kontak","Memasak","Membayar","Mencuci"), 0, "連絡 (れんらく) = kontak / menghubungi."),
        RenshuQ("r37","Kotoba","Arti dari 「予約」 adalah...", listOf("Antrean","Reservasi","Diskon","Kembalian"), 1, "予約 (よやく) = reservasi."),
        RenshuQ("r38","Kotoba","Arti dari 「経験」 adalah...", listOf("Gaji","Pengalaman","Libur","Alamat"), 1, "経験 (けいけん) = pengalaman."),
        RenshuQ("r39","Kotoba","Arti dari 「説明」 adalah...", listOf("Penjelasan","Pertanyaan","Jawaban","Larangan"), 0, "説明 (せつめい) = penjelasan."),
        RenshuQ("r40","Kotoba","Arti dari 「注意」 adalah...", listOf("Perhatian / hati-hati","Bercanda","Tidur","Pulang"), 0, "注意 (ちゅうい) = hati-hati / perhatian."),
        RenshuQ("r41","Tata Bahasa","「窓を開けてください」artinya...", listOf("Tolong tutup jendela","Tolong buka jendela","Bolehkah buka jendela","Jangan buka jendela"), 1, "開ける = membuka."),
        RenshuQ("r42","Tata Bahasa","「食べたことがあります」artinya...", listOf("Ingin makan","Pernah makan","Sedang makan","Harus makan"), 1, "～たことがある = pernah mengalami..."),
        RenshuQ("r43","Tata Bahasa","「明日、雨が降るでしょう」artinya...", listOf("Kemarin hujan","Besok mungkin hujan","Pasti cerah","Tidak pernah hujan"), 1, "～でしょう = kemungkinan / prediksi."),
        RenshuQ("r44","Tata Bahasa","「急がないと遅れますよ」artinya...", listOf("Kalau tidak cepat nanti terlambat","Ayo jalan pelan","Sudah sangat awal","Tidak perlu datang"), 0, "～ないと = kalau tidak..."),
        RenshuQ("r45","Tata Bahasa","Bentuk negatif sopan dari 「飲む」 adalah...", listOf("飲みます","飲みません","飲みました","飲まない"), 1, "Negatif sopan bentuk -masu adalah -ません."),
        RenshuQ("r46","Kanji","Bacaan kanji 「時間」 adalah...", listOf("じかん","ちかてつ","しごと","てんき"), 0, "時間 (じかん) = waktu / jam."),
        RenshuQ("r47","Kanji","Bacaan kanji 「会社」 adalah...", listOf("がっこう","かいしゃ","ぎんこう","びょういん"), 1, "会社 (かいしゃ) = perusahaan."),
        RenshuQ("r48","Kanji","Arti kanji 「工場」 adalah...", listOf("Taman","Pabrik","Bandara","Toko"), 1, "工場 (こうじょう) = pabrik."),
        RenshuQ("r49","Kanji","Bacaan kanji 「電話」 adalah...", listOf("でんしゃ","でんわ","てんき","げんき"), 1, "電話 (でんわ) = telepon."),
        RenshuQ("r50","Kanji","Arti kanji 「出口」 adalah...", listOf("Pintu masuk","Pintu keluar","Perempatan","Lampu merah"), 1, "出口 (でぐち) = pintu keluar."),
        RenshuQ("r51","Bisnis","「提出」artinya...", listOf("Pengumpulan dokumen","Pembatalan","Pembelian","Pengembalian"), 0, "提出 (ていしゅつ) = submit / kumpulkan."),
        RenshuQ("r52","Bisnis","「承認」artinya...", listOf("Penolakan","Persetujuan","Pengunduran","Peringatan"), 1, "承認 (しょうにん) = persetujuan."),
        RenshuQ("r53","Bisnis","「進捗」artinya...", listOf("Masalah","Progres","Biaya","Jadwal libur"), 1, "進捗 (しんちょく) = progres."),
        RenshuQ("r54","Bisnis","「協力」artinya...", listOf("Persaingan","Kerja sama","Keterlambatan","Kesalahan"), 1, "協力 (きょうりょく) = kerja sama."),
        RenshuQ("r55","Bisnis","「遵守」artinya...", listOf("Melanggar","Mematuhi aturan","Mengubah","Menghapus"), 1, "遵守 (じゅんしゅ) = mematuhi aturan."),
        RenshuQ("r56","SSW","Apa arti istilah 「5S」di pabrik Jepang?", listOf("5 aturan keselamatan","Seiri, Seiton, Seisou, Seiketsu, Shitsuke","5 jam lembur","5 hari libur"), 1, "5S = 整理・整頓・清掃・清潔・躾."),
        RenshuQ("r57","SSW","「指差し確認」dilakukan untuk...", listOf("Menunjuk teman","Mencegah human error","Istirahat","Menghitung gaji"), 1, "Shisa kakunin = menunjuk & menyebut untuk mencegah salah."),
        RenshuQ("r58","SSW","「有給休暇」artinya...", listOf("Lembur malam","Cuti berbayar","Sakit tanpa izin","Denda"), 1, "有給休暇 = cuti tahunan berbayar."),
        RenshuQ("r59","SSW","「履歴書」adalah...", listOf("Surat kontrak","CV / riwayat hidup","Kartu asuransi","Resep obat"), 1, "履歴書 (りれきしょ) = CV."),
        RenshuQ("r60","SSW","「合格」artinya...", listOf("Gagal","Lulus ujian","Daftar ulang","Menunggu hasil"), 1, "合格 (ごうかく) = lulus!"),
        RenshuQ("r61","JLPT N2","会議の結果（　）、新しい方針を決定した。", listOf("に基づき","について","に対して","に関して"), 0, "～に基づき = berdasarkan..."),
        RenshuQ("r62","JLPT N2","彼女は忙しい（　）、ボランティア活動を続けている。", listOf("にもかかわらず","からには","をもとに","によって"), 0, "～にもかかわらず = meskipun / walaupun..."),
        RenshuQ("r63","JLPT N2","学生である（　）、勉強を優先すべきだ。", listOf("以上","最中に","おかげで","せいで"), 0, "～以上 = karena sudah berstatus..."),
        RenshuQ("r64","JLPT N2","台風が近づく（　）、風が強くなってきた。", listOf("につれて","にあたって","をめぐって","に反して"), 0, "～につれて = seiring dengan..."),
        RenshuQ("r65","JLPT N2","雨（　）、試合は予定通り行われた。", listOf("にもかかわらず","に伴って","にかけて","に際して"), 0, "～にもかかわらず menyatakan kontras kuat."),
        RenshuQ("r66","JLPT N2","Bacaan kanji 「柔軟」 adalah...", listOf("じゅうなん","にゅうなん","じゅなん","しゅうなん"), 0, "柔軟 (じゅうなん) = fleksibel."),
        RenshuQ("r67","JLPT N2","Arti kata 「効率」 adalah...", listOf("Risiko","Efisiensi","Modal","Kerugian"), 1, "効率 (こうりつ) = efisiensi."),
        RenshuQ("r68","JLPT N2","Arti kata 「検証」 adalah...", listOf("Promosi","Verifikasi","Pengunduran","Peminjaman"), 1, "検証 (けんしょう) = verifikasi."),
        RenshuQ("r69","JLPT N2","Arti kata 「明確」 adalah...", listOf("Samar","Jelas / tegas","Rumit","Lama"), 1, "明確 (めいかく) = jelas / tegas."),
        RenshuQ("r70","JLPT N2","Bacaan kanji 「調整」 adalah...", listOf("ちょうせい","ちょうぜい","しゅうせい","ととのい"), 0, "調整 (ちょうせい) = penyesuaian / koordinasi."),
        RenshuQ("r71","JLPT N2","「検討する」artinya...", listOf("Mengkaji / mempertimbangkan","Membatalkan","Meninggalkan","Mengabaikan"), 0, "検討 (けんとう) = meninjau/mempertimbangkan."),
        RenshuQ("r72","JLPT N2","「実施する」artinya...", listOf("Menunda","Melaksanakan","Mencetak","Menghitung"), 1, "実施 (じっし) = melaksanakan."),
        RenshuQ("r73","JLPT N2","「確保する」artinya...", listOf("Mengamankan / memastikan ketersediaan","Menghapus","Menyalin","Memotong"), 0, "確保 (かくほ) = mengamankan."),
        RenshuQ("r74","JLPT N2","「維持する」artinya...", listOf("Mempertahankan","Merusak","Mengganti","Membuka"), 0, "維持 (いじ) = mempertahankan."),
        RenshuQ("r75","JLPT N2","新製品の発売（　）、説明会を開く。", listOf("にあたり","のせいで","のくせに","ばかりに"), 0, "～にあたり = pada kesempatan / menjelang..."),
        RenshuQ("r76","JLPT N2","彼は日本語（　）英語も中国語も話せる。", listOf("のみならず","だけで","をはじめ","をめぐって"), 0, "～のみならず = tidak hanya... tetapi juga..."),
        RenshuQ("r77","JLPT N2","Bacaan kanji 「把握」 adalah...", listOf("はあく","ぱあく","はわく","ばあく"), 0, "把握 (はあく) = memahami sepenuhnya."),
        RenshuQ("r78","JLPT N2","Arti kata 「契約」 adalah...", listOf("Kontrak / perjanjian","Bonus","Cuti","Iklan"), 0, "契約 (けいやく) = kontrak."),
        RenshuQ("r79","JLPT N2","Arti kata 「交渉」 adalah...", listOf("Negosiasi","Pengiriman","Laporan","Pencetakan"), 0, "交渉 (こうしょう) = negosiasi."),
        RenshuQ("r80","JLPT N2","Arti kata 「必須」 adalah...", listOf("Opsional","Wajib / esensial","Terbatas","Sementara"), 1, "必須 (ひっす) = wajib / esensial."),
        RenshuQ("r81","JLPT N1","彼はプロである（　）、一切の妥協を許さない。", listOf("がゆえに","といえども","はおろか","を余儀なくされ"), 0, "～がゆえに = oleh karena / karena statusnya..."),
        RenshuQ("r82","JLPT N1","どれほど困難（　）、諦めるわけにはいかない。", listOf("であろうと","とあれば","に即して","ならでは"), 0, "～であろうと = betapapun..."),
        RenshuQ("r83","JLPT N1","その発言は周囲の反発（　）。", listOf("を招きかねない","にとどまらない","をよそに","にほかならない"), 0, "～かねない = berisiko menimbulkan dampak buruk."),
        RenshuQ("r84","JLPT N1","これは長年の努力の賜物（　）。", listOf("にほかならない","にかこつけて","をめぐって","を皮切りに"), 0, "～にほかならない = tidak lain dan tidak bukan adalah..."),
        RenshuQ("r85","JLPT N1","予算不足により、計画の変更（　）。", listOf("を余儀なくされた","をものともせず","とは打って変わり","を禁じ得ない"), 0, "～を余儀なくされる = terpaksa melakukan..."),
        RenshuQ("r86","JLPT N1","Arti kata 「徹底」 adalah...", listOf("Menyeluruh / tuntas","Setengah-setengah","Mendadak","Ringkas"), 0, "徹底 (てってい) = tuntas / menyeluruh."),
        RenshuQ("r87","JLPT N1","Arti kata 「円滑」 adalah...", listOf("Lancar tanpa hambatan","Kaku","Berisiko","Lambat"), 0, "円滑 (えんかつ) = berjalan mulus / lancar."),
        RenshuQ("r88","JLPT N1","Arti kata 「迅速」 adalah...", listOf("Cepat & sigap","Ragu-ragu","Rumit","Mahal"), 0, "迅速 (じんそく) = cepat & tanggap."),
        RenshuQ("r89","JLPT N1","Arti kata 「貢献」 adalah...", listOf("Kontribusi","Kritik","Keluhan","Penolakan"), 0, "貢献 (こうけん) = kontribusi."),
        RenshuQ("r90","JLPT N1","Arti kata 「配慮」 adalah...", listOf("Pertimbangan / kepekaan","Kebingungan","Keterlambatan","Paksaan"), 0, "配慮 (はいりょ) = pertimbangan / perhatian."),
        RenshuQ("r91","JLPT N1","Bacaan kanji 「促進」 adalah...", listOf("そくしん","しょくしん","そくじん","ぞくしん"), 0, "促進 (そくしん) = mendorong / mempercepat."),
        RenshuQ("r92","JLPT N1","Bacaan kanji 「遵守」 adalah...", listOf("じゅんしゅ","しゅんしゅ","じゅんす","そんしゅ"), 0, "遵守 (じゅんしゅ) = mematuhi aturan."),
        RenshuQ("r93","JLPT N1","Arti ungkapan Keigo 「ご臨席賜り」 adalah...", listOf("Atas kesediaan hadir","Atas pembayaran","Atas pengiriman","Atas pembatalan"), 0, "Ungkapan sangat formal untuk kehadiran tamu."),
        RenshuQ("r94","JLPT N1","Arti kata 「邁進」 adalah...", listOf("Melangkah maju penuh tekad","Mundur perlahan","Menunggu diam","Berhenti total"), 0, "邁進 (まいしん) = maju terus dengan tekad kuat."),
        RenshuQ("r95","JLPT N1","Arti kata 「網羅的」 adalah...", listOf("Komprehensif / menyeluruh","Sebagian kecil","Acak","Singkat"), 0, "網羅的 (もうらてき) = mencakup seluruh aspek."),
        RenshuQ("r96","JLPT N1","Arti kata 「完遂」 adalah...", listOf("Menyelesaikan hingga tuntas","Memulai awal","Menunda","Membagi"), 0, "完遂 (かんすい) = menyelesaikan tuntas."),
        RenshuQ("r97","JLPT N1","彼は疲れた（　）、笑顔を絶やさなかった。", listOf("色も見せず","どころか","はおろか","すら"), 0, "～色も見せず = tanpa sedikit pun menunjukkan..."),
        RenshuQ("r98","JLPT N1","この地域（　）の伝統工芸が今も受け継がれている。", listOf("ならでは","をよそに","とあって","なりに"), 0, "～ならでは = khas / hanya dimiliki oleh..."),
        RenshuQ("r99","JLPT N1","Arti kata 「厳格」 adalah...", listOf("Ketat / disiplin tinggi","Santai","Longgar","Ringan"), 0, "厳格 (げんかく) = ketat."),
        RenshuQ("r100","JLPT N1","Arti kata 「懇談」 adalah...", listOf("Bincang hangat / ramah tamah","Debat panas","Sidang hukum","Ujian lisan"), 0, "懇談 (こんだん) = percakapan ramah & akrab.")

    )

    val SAMPLE_LEADERBOARD: List<LeaderboardEntry> = listOf(
        LeaderboardEntry(1, "Ren Sato", "JLPT N3", 1820, 21),
        LeaderboardEntry(2, "Ayu Lestari", "JLPT N4", 1540, 17),
        LeaderboardEntry(3, "Kenji M.", "JLPT N4", 1210, 14),
        LeaderboardEntry(4, "Hana K.", "JLPT N5", 930, 10),
        LeaderboardEntry(5, "Dimas R.", "JLPT N4", 680, 7)
    )
}
