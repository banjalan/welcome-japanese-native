package com.welcomejapanese.app

data class NovelQuiz(val question: String, val options: List<String>, val answerIndex: Int)
data class NovelChapter(val vol: Int, val volTitle: String, val chapterTitle: String, val jpBody: String, val idSummary: String, val quiz: List<NovelQuiz>)
data class AchievementStamp(val id: String, val title: String, val desc: String, val grade: String, val charisma: Int)

object NovelDataV23 {
    val novelChapters: List<NovelChapter> = listOf(
        NovelChapter(
            vol = 1,
            volTitle = "Vol. 1 • Hari Pertama di Jepang",
            chapterTitle = "Bab 1: Tiba di Bandara Narita",
            jpBody = "春のある朝、ケンは大きなスーツケースを持って成田空港に着きました。空は青くて、少し冷たい風が吹いていました。初めて日本へ来たので、少し緊張しましたが、駅までの電車は分かりやすかったです。案内の看板を見ながら、ケンはゆっくり改札を通りました。ホームで待っていると、隣の親切なおばさんが「東京駅ならこの電車ですよ」と笑顔で教えてくれました。",
            idSummary = "Di suatu pagi musim semi, Ken tiba di Bandara Narita sambil membawa koper besar. Meski sempat gugup karena pertama kali datang ke Jepang, ia berhasil menemukan kereta ke Stasiun Tokyo berkat bantuan seorang ibu ramah di peron.",
            quiz = listOf(
                NovelQuiz("Kapan Ken tiba di Bandara Narita?", listOf("Pagi musim semi", "Malam musim dingin", "Siang musim panas", "Sore musim gugur"), 0),
                NovelQuiz("Siapa yang membantu Ken di peron?", listOf("Petugas polisi", "Ibu ramah di sebelahnya", "Teman sekolah", "Sopir taksi"), 1)
            )
        ),
        NovelChapter(
            vol = 2,
            volTitle = "Vol. 2 • Kehidupan Asrama & Kota",
            chapterTitle = "Bab 1: Belanja Pertama di Konbini",
            jpBody = "寮に着いてから、ケンは近所のコンビニへ買い物に行きました。店内にはお弁当やおにぎり、温かいお茶がたくさん並んでいました。レジで店員さんが「いらっしゃいませ。温めますか？」と丁寧に聞きました。ケンは少し驚きましたが、「はい、お願いします」と元気に答えました。会計のあと、レシートを受け取って、「ありがとうございました」と言いながら店を出ました。",
            idSummary = "Setelah sampai di asrama, Ken berbelanja di konbini terdekat. Kasir bertanya dengan sopan apakah makanannya ingin dihangatkan, lalu Ken menjawab dengan percaya diri dan mengambil struknya.",
            quiz = listOf(
                NovelQuiz("Apa maksud pertanyaan 「温めますか？」?", listOf("Mau bayar tunai?", "Mau dihangatkan?", "Mau kantong plastik?", "Mau struk?"), 1),
                NovelQuiz("Apa yang diterima Ken setelah membayar?", listOf("Karcis kereta", "Struk / resi", "Peta kota", "Kartu nama"), 1)
            )
        ),
        NovelChapter(
            vol = 3,
            volTitle = "Vol. 3 • Dunia Kerja SSW & Horenso",
            chapterTitle = "Bab 1: Inspeksi Pagi di Pabrik",
            jpBody = "月曜日の朝、工場では全員でラジオ体操をしてから朝礼が始まります。リーダーは「作業の前に必ずヘルメットと安全靴を確認してください。小さな問題でもすぐに報告しましょう」と話しました。ケンは整理・整頓・清掃・清潔の5Sを意識して、自分の作業台をきれいに整えました。昼休みには先輩と一緒に食堂でカレーライスを食べて、仕事のコツをたくさん教わりました。",
            idSummary = "Pada Senin pagi di pabrik, seluruh tim melakukan senam pagi dan briefing keselamatan. Ken menerapkan 5S di meja kerjanya dan saat makan siang belajar banyak tips kerja dari seniornya.",
            quiz = listOf(
                NovelQuiz("Apa yang wajib diperiksa sebelum mulai kerja?", listOf("Helm dan sepatu safety", "Televisi dan radio", "Jadwal liburan", "Uang tunai"), 0),
                NovelQuiz("Apa arti 報告 (Hokoku) dalam Horenso?", listOf("Beristirahat", "Melapor kepada atasan", "Menolak tugas", "Pulang lebih awal"), 1)
            )
        ),
        NovelChapter(
            vol = 4,
            volTitle = "Vol. 4 • Menembus JFT-Basic & Percakapan",
            chapterTitle = "Bab 1: Reservasi Klinik & Apotek",
            jpBody = "雨が降った翌日、ケンは少し熱がありました。同僚に相談すると、「まず電話で予約したほうがいいよ」とアドバイスをもらいました。ケンは病院へ電話し、「午後三時に診察をお願いできますか」とゆっくり話しました。診察のあと、薬局で薬剤師さんから「食後に一日三回飲んでください」と説明を受けました。翌日にはすっかり元気になりました。",
            idSummary = "Sehari setelah hujan, Ken demam ringan. Atas saran rekan kerjanya, ia menelepon klinik untuk reservasi pukul 3 sore, lalu menebus obat dengan aturan minum 3× sehari sesudah makan.",
            quiz = listOf(
                NovelQuiz("Pukul berapa Ken meminta jadwal periksa?", listOf("10 pagi", "1 siang", "3 sore", "7 malam"), 2),
                NovelQuiz("Kapan obat harus diminum?", listOf("Sebelum tidur saja", "3× sehari sesudah makan", "Saat perut kosong", "Sekali seminggu"), 1)
            )
        ),
        NovelChapter(
            vol = 5,
            volTitle = "Vol. 5 • Budaya & Perjalanan JLPT N3–N2",
            chapterTitle = "Bab 1: Festival Musim Panas di Kyoto",
            jpBody = "夏休みの週末、ケンは友達と京都の伝統的な祭りに参加しました。夕暮れになると、通りには提灯が灯り、浴衣を着た人々がたくさん歩いていました。屋台ではたこ焼きやかき氷が売られていて、とても賑やかでした。夜空に大きな花火が打ち上がったとき、ケンは「日本に来て本当によかった」と心から感じました。",
            idSummary = "Saat akhir pekan liburan musim panas, Ken menghadiri festival tradisional di Kyoto bersama teman-temannya, menikmati lampion, yukata, jajanan pasar malam, dan kembang api yang megah.",
            quiz = listOf(
                NovelQuiz("Apa yang menyala di sepanjang jalan saat senja?", listOf("Lampion (chochin)", "Lampu mobil", "Kembang api saja", "Televisi"), 0),
                NovelQuiz("Bagaimana perasaan Ken melihat kembang api?", listOf("Menyesal", "Sangat bersyukur datang ke Jepang", "Ingin segera pulang", "Bingung"), 1)
            )
        ),
        NovelChapter(
            vol = 6,
            volTitle = "Vol. 6 • Tantangan Profesional JLPT N1",
            chapterTitle = "Bab 1: Merancang Sistem Bersama Tim",
            jpBody = "新しいプロジェクトの会議では、効率的な運用と個人情報保護の両立が大きな課題になりました。メンバー全員が具体的なデータを分析し、リスクを軽減する対策を検討しました。最終的に、迅速かつ柔軟に対応できる設計方針が確立されました。ケンは「信頼と連携があれば、どんな難しい目標も達成できる」と確信しました。",
            idSummary = "Dalam rapat proyek baru, tim menyeimbangkan efisiensi operasional dengan perlindungan data pribadi melalui analisis konkret, menghasilkan arsitektur cepat dan fleksibel berkat kepercayaan dan kolaborasi.",
            quiz = listOf(
                NovelQuiz("Dua hal apa yang menjadi tantangan utama rapat?", listOf("Liburan dan gaji", "Efisiensi operasional & perlindungan data pribadi", "Desain poster & warna", "Makanan siang"), 1),
                NovelQuiz("Apa keyakinan Ken di akhir bab?", listOf("Kerja sendiri lebih cepat", "Dengan kepercayaan & kolaborasi, target sulit bisa tercapai", "Rapat tidak perlu", "Data tidak penting"), 1)
            )
        )
    )

    val achievements: List<AchievementStamp> = listOf(
        AchievementStamp("a1", "Langkah Pertama", "Raih 10 XP pertama", "Common", 20),
        AchievementStamp("a2", "Penulis Kana", "Selesaikan 1 latihan tulis", "Common", 25),
        AchievementStamp("a3", "Kotoba 25", "Hafal 25 kosakata", "Common", 30),
        AchievementStamp("a4", "Aktif Komunitas", "Buat 1 postingan pertama", "Common", 35),
        AchievementStamp("a5", "Api 7 Hari", "Streak 7 hari beruntun", "Rare", 80),
        AchievementStamp("a6", "Kotoba 100", "Hafal 100 kosakata", "Rare", 90),
        AchievementStamp("a7", "Sahabat Belajar", "Tambah 1 teman belajar", "Rare", 70),
        AchievementStamp("a8", "Renshu Tekun", "Selesaikan 10 Renshu", "Rare", 85),
        AchievementStamp("a9", "Api 30 Hari", "Streak 30 hari beruntun", "Epic", 200),
        AchievementStamp("a10", "Kotoba 250", "Hafal 250 kosakata", "Epic", 220),
        AchievementStamp("a11", "Pembaca Novel", "Baca semua 6 Volume Story", "Epic", 210),
        AchievementStamp("a12", "Kreator Populer", "Raih 5 postingan komunitas", "Epic", 190),
        AchievementStamp("a13", "Master Kotoba", "Tuntaskan seluruh kamus Kotoba", "Legend", 500),
        AchievementStamp("a14", "Legenda Welcome JP", "Tembus 1000 XP total", "Legend", 600)
    )
}
