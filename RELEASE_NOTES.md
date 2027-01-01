## v5.67.0-immersion-hub (versionCode 103)
- **Halaman Baru: Pojok Hiburan (`#view-media` via `media_hub_v567.js`)**:
  - **Anime & J-Drama**: Katalog live via **AniList GraphQL API** (tanpa API key) + rekomendasi siap tonton (`Shirokuma Cafe`, `Yuru Camp`, `Sora yori mo Tooi Basho`, `Midnight Diner`, `Kodoku no Gourmet`), lengkap pemutar video YouTube `youtube-nocookie` langsung di dalam aplikasi dan tombol platform resmi.
  - **Komik Jepang**: Pembaca **4-Koma Jepang Interaktif offline** (4 judul original dengan toggle **Furigana** & **Arti Indonesia** + daftar kosakata kunci) serta pencarian katalog manga live via AniList + tautan resmi **MANGA Plus**.
  - **Tersimpan (Watchlist)**: Simpan judul anime, J-Drama, dan komik favorit secara permanen di perangkat (`localStorage`).
- **Akses Cepat**: Kartu **Pojok Hiburan** ditambahkan di Beranda (`#view-home`) tanpa memadati navigasi bawah. `sw.js` diperbarui ke `wj-ios-v5.67.0`.

## v5.66.0-global-polish (versionCode 102)
- **Pemilihan Font & Ukuran Teks Global Diperbaiki & Diupgrade**:
  - Hapus kunci `font-family ... !important` yang sebelumnya menghalangi pergantian font.
  - Tambah **4 pilihan gaya font** di Pengaturan (`Modern (Sans)`, `Klasik (Novel)`, `Ramah (Belajar)`, `Presisi (CBT)`) + **3 tingkat ukuran teks** (`Normal`, `Besar`, `Ekstra`), tersimpan otomatis di perangkat dan berlaku menyeluruh ke teks Latin maupun Jepang.
- **Standarisasi Tampilan & Panel di Semua 14 Halaman**:
  - Seluruh view (`home`, `levels`, `trace`, `game`, `study`, `exam`, `story`, `speak`, `renshu`, `friends`, `leaderboard`, `profile`, `profile-edit`, `settings`) diseragamkan pada kontainer `max-width: 680px` yang rapi, bebas overflow horizontal, dan berjarak aman dari navigasi bawah.
  - Tingkatkan keterbacaan teks mikro (`9px` → `10.5px`), spasi baca Story/Novel (`line-height: 1.92`), tampilan Flashcard, tombol jawaban CBT (`min-height: 48px`), Chat/Komunitas (`overflow-wrap: anywhere` + sticky tab blur), `tabular-nums` pada angka skor/XP/peringkat, serta input Profil & Pengaturan (`min-height: 44px`).

## v5.65.0-stories-cbt-expand (versionCode 101)
- **Cerita Novel Diperbanyak (+20 cerita baru via `stories_extra_v565.js`)**:
  - Total cerita berjenjang **50 → 70 cerita** (`N5: 16`, `N4: 14`, `N3: 14`, `N2: 13`, `N1: 13`), lengkap dengan bacaan/furigana, terjemahan Indonesia, dan daftar kosakata.
- **Bank Soal Ujian CBT Diperluas (+80 soal baru via `extra_cbt_v565.js`)**:
  - **Dokkai (Membaca)**: +30 wacana baru (JFT +10, JLPT N5–N1 +15, SSW +5), terhubung ke Ujian CBT & `WJ_DOKKAI_LEVELED` (**34 → 64**).
  - **Choukai (Mendengarkan ber-`audioJp`)**: +30 soal audio baru (JFT +10, JLPT N5–N1 +10, SSW +10) dengan tombol putar audio otomatis.
  - **Kaiwa / Bunpou / SSW SOP & K3**: +20 soal baru (JFT +5, JLPT +5, SSW +10).
  - Total bank CBT kini: **JFT 385**, **JLPT 400**, **SSW 385** (opsi benar diacak merata A–D).
- **Offline Cache**: `sw.js` diperbarui ke `wj-ios-v5.65.0` dan memprecache kedua file baru.

## v5.64.0-banks-renshu-fix (versionCode 100)
- **Bank Soal & Kosakata Diperluas (+240 item baru via `extra_banks_v564.js`)**:
  - JFT-Basic (A2): +40 soal → **360 soal**
  - JLPT (N5–N1): +50 soal → **370 soal**
  - SSW / Tokutei Ginou: +40 soal → **360 soal**
  - Kotoba: +60 kosakata → **615 kosakata**
  - Renshu (Dasar, N5–N1): +50 soal latihan baru
  - Jawaban benar diacak merata pada opsi A–D dan seluruh aset didaftarkan di `sw.js` (`wj-ios-v5.64.0`).
- **Perbaikan Definitif Halaman Renshu**:
  - Satukan handler tombol Kembali (`#btn-renshu-back`) sehingga 1 ketuk langsung kembali secara konsisten tanpa konflik listener ganda.
  - Pindahkan bar bawah `#wj-renshu-footer-actions` (`Acak Soal Baru` & `Kembali ke Atas`) ke dalam `#renshu-active-stage` dan tambahkan guard CSS/JS ketat agar tidak pernah nyangkut di Hub atau saat kembali.
  - Reset filter (`renshuLevelFilter`, `renshuCat`, `renshuSub`) dan posisi scroll ke atas saat kembali ke Mode Renshu.

## v5.63.1-clean-story-labels (vc 99)
- **Hapus label SD / SMP / SMA:** Mengganti seluruh label tingkat sekolah (*Kelas 1–2 SD Jepang*, *Kelas 3–4 SD Jepang*, *Kelas 5–6 SD / SMP Jepang*, *SMP–SMA Jepang*, *SMA / Sastra Jepang*) di halaman **Story** (`index.html` & `stories_graded_v543.js`) menjadi label bersih **Dasar / Pemula / Menengah / Lanjutan / Mahir** (arti kosakata `高校` = SMA & isi dialog cerita tetap utuh).

## v5.63.0-ui-upgrade (vc 98)
- **Upgrade visual Beranda & kategori:** Radius kartu seragam `22px`, bayangan halus, jarak grid konsisten `10px`, dan tipografi judul lebih rapi.
- **Upgrade Teman, Obrolan & Komunitas:** Padding item daftar kontak lebih lega, kartu postingan feed terpisah rapi, batas tinggi gambar feed `max-height: 320px` agar tidak memenuhi layar, dan ruang aman bawah `96px` untuk tombol mengambang `+`.
- **Upgrade Kotoba & Profil:** Target ketuk minimal `44px` pada tombol kategori Kotoba, metrik `tabular-nums` simetris di Profil, tampilan ID monospace bersih, dan input Edit Profil lebih lapang (`min-height: 42px`).

## v5.62.0-full-audit-clean (vc 97)
- **Audit penuh seluruh halaman (503 ID unik, 51 script inline, 10 file JS, 13 asset `sw.js`, 3 file Kotlin):**
  - `0` syntax error di seluruh script inline maupun file JS eksternal.
  - `0` file precache `sw.js` yang hilang.
  - `0` ketidakcocokan tag HTML (`section 15/15`, `script 59/59`, `style 36/36`) dan brace Kotlin (`MainActivity 190/190`, `FirebaseSyncManager 219/219`, `AppUpdater 80/80`).
- **Fix ID duplikat di Pengaturan:** Mengubah ID duplikat `toggle-notif-streak` kedua menjadi `toggle-notif-streak-pro` (`0` duplicate ID di seluruh DOM).
- **Bersihkan emoji terakhir di Renshu:** Mengganti `🔀 Urutkan` dengan ikon SVG vektor senada tombol Acak (`0` sisa emoji `🔀` di Renshu).

## v5.61.0-renshu-audit (vc 96)
- **Audit & perbaikan anomali Renshu:**
  - Menghapus override klik `.rlvl-btn` yang bertabrakan sehingga highlight chip level (`Dasar–N1`) 100% mengikuti state asli `updateRenshuLevelBar()`.
  - Memperbaiki deteksi container soal ke ID asli `#renshu-list` (sebelumnya ikut memeriksa selector fiktif) sehingga tombol **Acak Soal Baru / Kembali ke Atas** benar-benar tersembunyi saat soal belum tampil.
  - Menyelaraskan label tombol kembali (`← Beranda`, `← Mode Renshu`, `← Kategori`) dengan tujuan sebenarnya dalam 1 ketukan.
  - Mempertahankan ikon **SVG vektor** pada tombol Acak dan kartu **Kategori Selesai** otomatis saat seluruh soal dalam satu kategori selesai.
- **Tetap menjaga fix v5.60:** Guard `#wj-lb-sticky-me` anti-bocor ke Beranda & header `sticky` Komunitas/Chat.

## v5.60.0-video-fixes (vc 95)
- **Fix bocor sticky footer Peringkat (`#wj-lb-sticky-me`):** Bar `#2 Admin (Kamu)` kini otomatis disembunyikan penuh (`MutationObserver` + CSS guard) begitu pengguna keluar dari tab **Peringkat**, tidak lagi muncul di **Beranda**.
- **Perbaikan menyeluruh Renshu:**
  - Mengganti ikon emoji `🔀` pada tombol **Acak** (Renshu & Kotoba) dengan **ikon SVG vektor** senada desain aplikasi.
  - Menyembunyikan bar **Acak Soal Baru / Kembali ke Atas** saat soal belum tampil (hanya muncul ketika isi daftar soal terbuka).
  - Menyinkronkan highlight chip level (`Dasar–N1`), label tombol kembali, serta menyembunyikan bar mode/level ketika sedang berada di dalam soal kategori agar area baca lebih lega.
  - Menambahkan kartu **Kategori Selesai (X/X • 100%)** otomatis ketika seluruh soal dalam satu kategori sudah berstatus selesai.
- **Kunci header Komunitas & ruang chat:** Memastikan `#wa-top-tabs` tetap `sticky` di atas saat digulir dan merapikan lebar panel komposer.

## v5.59.0-polished-all (vc 94)
- **Komunitas & Chat lebih stabil:** Bar tab atas **Obrolan | Komunitas Feed** kini `sticky` di posisi atas saat digulir, dan seluruh panel/komposer dikunci agar tidak ikut bergeser ke samping.
- **Status Online/Offline asli:** Mengganti teks statis *Offline • Sync Server* dengan pembacaan koneksi real-time (`navigator.onLine`) yang otomatis berubah saat internet terhubung/terputus.
- **Renshu lebih rapi & kartu selesai otomatis:** Memindahkan tombol **Acak Soal Baru** ke bar bawah agar tidak mengganggu soal di atas, menambahkan tombol **Kembali ke Atas**, serta menampilkan kartu **Sesi Selesai** otomatis saat progres mencapai 100%.
- **Notifikasi Update Sistem Android:** `AppUpdater.kt` kini memunculkan notifikasi di bar sistem Android (dengan cek izin Android 13+ dan anti-spam sekali per versi) saat rilis GitHub baru terdeteksi.

## v5.58.0-unified-polish (vc 93)
- **Fix ID Akun `WJ-GUEST` di Profil, Pengaturan & Game:** Menyelaraskan `syncTopAccountCard()` dan `multiplayer_v555.js` ke ID akun persisten asli (`state.uid` / `WJ-XXXXXX`) agar tidak lagi menampilkan `WJ-GUEST`.
- **Sinkronisasi Profil Global (`__wjSyncIdentityEverywhere`):** Perubahan nama & avatar kini langsung diterapkan otomatis ke **Beranda, Profil, Pengaturan, Peringkat, Komunitas**, serta **Duel 1v1 / Kelas Kuis**.
- **Perapihan Bahasa & Tata Letak:** Menghapus kata *"online"* pada label QR menjadi **QR** saja, mengganti badge *"Guest"* menjadi **Tamu**, dan memperkuat `overflow-x: hidden` di seluruh halaman utama.

## v5.57.0-wayground-rooms (vc 92)
- **Redesign Kelas Kuis & Duel 1v1 ala Wayground:** 4 kartu jawaban berwarna tegas (biru, toska, oranye, merah), bar timer progresif, umpan balik instan benar/salah, bonus kecepatan + **Streak**, dan **Podium Juara 1–2–3**.
- **Live Dashboard Host 2 Tab:** **Peringkat** (skor, akurasi `%`, streak) & **Progres Soal** (batang status hijau/merah/abu per soal) dengan statistik **Akurasi Kelas** dan tombol **Akhiri Sesi**.
- **QR Code Online (GitHub Pages):** Mengganti QR offline lokal menjadi QR online (`api.qrserver.com`) yang mengarah ke `https://banjalan.github.io/welcome-japanese-native/?join=<KODE>`, lengkap dengan tombol **Salin Kode** & **Salin Tautan**.
- **Mode Tempo & Copywriting Natural:** Pilihan tempo **Mandiri** atau **Dipimpin Host**, serta penyelarasan bahasa produk yang ringkas dan profesional di seluruh halaman.

## v5.56.0-pro-rooms (vc 91)
- **Copywriting profesional siap rilis:** Memperbarui seluruh teks, tombol, label status, notifikasi toast, dan pesan undangan chat pada **Arena Duel 1v1** serta **Ruang Kuis Interaktif**.
- **QR Code asli (ISO/IEC 18004):** Mengganti pola SVG placeholder menjadi encoder QR Version 1-L offline murni yang terverifikasi terbaca pemindai kamera/QR (`WJ-QUIZ:<kode>`).
- **Penyempurnaan UI seluruh layar Room:** Menambahkan avatar inisial pemain, lencana peringkat 1–3, label pilihan `A–D`, navigasi kembali kontekstual, indikator status live, dan kartu hasil pertandingan/sesi yang rapi.

## v5.55.1-prepush-clean (vc 90)
- **Fix konfirmasi keluar ujian CBT:** Menyelaraskan selector interceptor `#modal-exam-exit` ke `#btn-eexit-leave` (*Keluar*) agar timer `exInt` pasti berhenti dan selalu kembali rapi ke lobi CBT `#exam-start`.
- **Bersihkan kode mati PvP lama:** Menghapus `#wj-v553-pvp-js` (~13 KB) yang menyimpan panggilan `fbSendChat` 4-argumen lama; seluruh alur PvP 1v1 Global & Quiz Room Live kini ditangani penuh oleh `multiplayer_v555.js`.

## v5.55.0-live-pvp-quiz (vc 89)
- **Duel PvP 1v1 Global (Real Players Only — Tanpa Bot Palsu):** Menghapus lawan bot simulasi. Matchmaking kini menggunakan server publik Firestore (`PVP_LOBBY__GLOBAL`) sehingga hanya memasangkan **pemain asli** beda akun / beda HP. Jika belum ada pemain lain di antrean, aplikasi menampilkan status menunggu secara jujur. Duel teman kini terhubung real-time lewat kode room + undangan chat (`fbSendChat` diperbaiki ke 3 argumen).
- **Quiz Room Live (Mode Guru / Host ala Wayground):** Mode ke-8 di Arcade Jepang. Guru/Host bisa **Buat Room**, memilih **Level (`Semua | Dasar | N5–N1`)**, **Jumlah Soal (acak)**, dan **Waktu/Soal**, menampilkan **ID Room 6 digit + QR Code SVG offline**, memantau siswa yang masuk secara live beserta skornya, **Edit Soal** langsung di lobi, menekan **Mulai Quiz**, serta **Hentikan Manual** kapan saja untuk menampilkan podium peringkat akhir.

## v5.54.0-polish-fix (vc 88)
- **Peringatan Keluar Ujian CBT:** Tombol `← Kembali` (dan tombol Back HP) saat ujian sedang berjalan sekarang selalu menampilkan modal konfirmasi peringatan keluar. Jika dikonfirmasi, timer dihentikan dan tampilan kembali rapi ke lobi awal ujian CBT (`#exam-start`), bukan lompat ke Beranda dengan ujian masih berjalan di latar belakang.
- **Kunci Layar Komunitas Anti-Geser:** Mengunci `overflow-x: hidden` dan `touch-action: pan-y` di panel Komunitas, daftar feed, composer bawah, serta seluruh halaman utama supaya tidak ada kolom yang ikut bergeser ke samping saat di-scroll.
- **Perapihan Pengaturan & Sub-Halaman:** Memindahkan panel `Kontrol Studio & Sistem` ke dalam `#set-page-main` saja sehingga tidak lagi menempel/muncul di dalam sub-halaman (`Tentang Kami`, `Umpan Balik`, `Pusat Bantuan`, `Notifikasi`, `Audio`, `Tampilan`, `Jadwal`).
- **Runner iOS Pindah ke `macos-15-intel`:** Menghindari antrean kapasitas `arm64` GitHub Actions.

## v5.53.0-pvp-arena (vc 87)
- **Duel PvP 1v1 di Arcade Jepang:** Menambahkan mode **Duel PvP 1v1** (total 7 mode permainan) dengan pilihan **Cari Lawan Otomatis (Matchmaking Cepat)** dan **Main Bareng Teman** (kode room 4 digit, salin kode, serta undang teman tersimpan langsung lewat chat). Dilengkapi 5 ronde cepat, timer 10 detik per soal, bonus kecepatan, bar skor live, rekor kemenangan, dan hadiah +25 XP.
- **Push Otomatis Android + iOS Diaktifkan Kembali:** Workflow `.github/workflows/build-ios-ipa.yml` kembali aktif pada setiap `push` ke `main` dengan optimasi `HOMEBREW_NO_AUTO_UPDATE=1` dan tanpa `clean build`.

## v5.52.1-arcade-cbt (vc 86)
- **Fix Sinkronisasi Nilai Terbaik CBT:** Memperbaiki bug `state.bestCbt` yang sebelumnya hanya tersimpan jika panjang soal persis sama dengan bank lama (`QUESTION_BANK.length`), sehingga terus tampil `—`. Sekarang setiap CBT yang selesai otomatis memperbarui nilai terbaik dan langsung melakukan backfill otomatis dari `state.examHistory` ke Profil, Analitik, Kartu Profil, Beranda, dan Achievement.

## v5.52.0-arcade-hub (vc 85)
- **Arcade Jepang (Game Hub 6 Mini-Game):** Saat membuka menu **Game**, kini tampil halaman pilihan 6 mini-game interaktif dengan filter level (`Semua | Dasar | N5–N1`) dan ikon SVG kustom:
  - **Tebak Kotoba** (klasik 10 soal & combo)
  - **Cocok Pasangan** (Memory Match 6 pasang kata Jepang ↔ arti)
  - **Speed Kana** (blitz 30 detik romaji)
  - **Dengar & Tebak** (kuis pendengaran via audio TTS)
  - **Susun Kata** (acak huruf kana sesuai arti)
  - **Benar / Salah** (refleks cepat 20 detik)
- **Optimasi Workflow iOS (`build-ios-ipa.yml`):** Diubah menjadi pemicu manual (`workflow_dispatch`) dengan `HOMEBREW_NO_AUTO_UPDATE=1` dan tanpa `clean build`, sehingga push Android tidak lagi terganggu antrean atau error kapasitas runner `macos-latest` GitHub Actions.

## v5.51.0-story-clean (vc 84)
- **Halaman Cerita Bersih Total:** Menghapus permanen bar legacy `Mode Tulisan`, kartu kategori genre (`Semua Seri`, `Slice of Life`, `Kerja Jepang`, `Misteri Kampus`, `Budaya & Trip`), tombol `Furigana: ON` duplikat, dan tombol `Koleksi Novel Tambahan`.
- **Toggle Aksara Pintar di Reader:** Pilihan `Kana | Kanji + Furi | Kanji Saja` kini otomatis disembunyikan untuk cerita yang tidak memiliki kanji atau furigana berbeda (seperti semua cerita N5).
- **50 Cerita Bertingkat N5–N1:** Menambahkan 18 cerita baru sehingga total meningkat dari 32 menjadi **50 cerita** (`N5: 12`, `N4: 10`, `N3: 10`, `N2: 9`, `N1: 9`), tanpa label narator dan lengkap dengan daftar *Kotoba Penting*.

# Catatan Pembaruan Welcome Japanese

## v5.50.0-mega-studio (vc 83)
- **Bank Soal Ujian Diperbanyak ke 320+ per Kategori:** Menambahkan **`extra_banks_v550.js`** (+126 soal baru: **JFT 320 soal**, **JLPT N5–N1 320 soal**, **SSW 320 soal**), plus **Kotoba 555+**.
- **32 Cerita Bertingkat N5–N1 (Tanpa Narator):** Menambah 10 cerita baru di `stories_graded_v543.js` (`N5: 8, N4: 7, N3: 6, N2: 6, N1: 5`) lengkap dengan daftar `Kotoba Penting`.
- **Halaman Baru Flashcard Studio (`#wj-fc-studio`):** Kategori **Hiragana, Katakana, Kanji, Kotoba, dan Random**, filter level **Dasar / N5–N1**, **Furigana ON/OFF**, **Auto-Audio ON/OFF**, tombol suara, progress bar, dan penilaian `Hafal ✓` (+2 XP).
- **Perbaikan Notifikasi Pesan Masuk & Pesan Global:** Menambahkan permintaan izin `POST_NOTIFICATIONS` untuk Android 13+ serta listener khusus **`publicNotifListener`** untuk `Ruang Publik Global` (`PUBLIC__ROOM`).
- **Pengaturan Lebih Lengkap & Border Lebih Rapi:** Menambahkan **Ukuran Teks Jepang (Kecil/Normal/Besar)**, **Mode Super Ringan**, **Notifikasi ON/OFF + Tes**, **Pengingat Belajar Harian**, **Salin Backup JSON**, **Sync Cloud Sekarang**, dan border dual-tone halus tanpa lag.

## v5.49.0-threads-ui (vc 82)
- **Komunitas Feed Gaya Threads:**
  - Kolom buat postingan dipindahkan dari atas ke **bawah** tepat di atas navigasi bawah sehingga daftar postingan langsung terlihat penuh dari atas.
  - Tombol **`← Obrolan`** dan judul ganda di dalam Komunitas Feed disembunyikan karena tab **`Obrolan & Publik | Komunitas Feed`** sudah ada di atas.
  - Tombol **`+`** di halaman Obrolan sekarang langsung membuka **Tambah Teman** (opsi `Komunitas (Feed)` duplikat di menu `+` dihapus).
- **Halaman Detail Thread & Balasan Real-Time:** Mengetuk postingan mana saja di Komunitas Feed atau Profil membuka halaman **Thread** layar penuh lengkap dengan tombol **Love**, jumlah **Balasan**, **Salin teks**, serta kolom kirim balasan langsung yang tersinkronisasi real-time di Firestore (`community_posts.replies`).

## v5.48.0-story-clean (vc 81)
- **Halaman Story Jauh Lebih Rapi & Bersih:** Menyembunyikan bar duplikat lama (`Mode Tulisan`, tombol `Furigana: ON` ganda, `breadcrumb` ganda, dan grid 5 tombol `Semua Seri / Slice of Life / Kerja Jepang / Misteri Kampus / Budaya & Trip`) dari tampilan **Bacaan Bertingkat N5–N1** dan saat membaca cerita.
- **Grid Seri Lama Hanya Muncul di Koleksi Novel Tambahan:** Grid 5 kategori seri hanya ditampilkan saat kamu membuka **`Koleksi Novel Tambahan (20 Volume)`**.
- **Spasi Kartu & Reader Lebih Seimbang:** Padding kartu cerita, jarak antar paragraf, area bacaan, dan margin bawah (aman di atas navigasi bawah) dirapikan untuk mode Dark, OLED, dan Light.

## v5.47.0-ui-polish (vc 80)
- **Hapus Banner Merah `WJ Debug` (`AudioContext`):** Error internal WebAudio/JS tidak lagi ditampilkan sebagai overlay merah yang menutupi tampilan atas aplikasi (tetap tercatat bersih di Logcat untuk developer).
- **Perbaikan Total Layar Obrolan & Kolom Pesan:** `#chat-panel` sekarang di-portal langsung ke `<body>` dengan `position: fixed; inset: 0; height: 100dvh; z-index: 90;`, sehingga tidak lagi terjebak di bawah header atau tertimpa navigasi bawah — kolom ketik pesan & tombol kirim selalu tampil penuh.
- **Posisi Tombol `+` (FAB) Rapi:** `#wa-fab-wrap` dipindahkan ke pojok kanan bawah tepat di atas navigasi bawah (`bottom: 78px`) dan otomatis sembunyi saat pindah halaman atau membuka obrolan/komunitas.
- **Tampilan Story Lebih Rapi & Profesional:** Kartu bacaan bertingkat N5–N1, area artikel novel, jarak antar paragraf, dan daftar `Kotoba Penting` (dengan ikon speaker audio) diperhalus agar lebih nyaman dibaca di Dark, OLED, dan Light mode.

## v5.46.0-unified-ios (vc 79)
- **Android & iOS Digabung dalam Satu Repository:** Proyek SwiftUI `WKWebView` (`ios/WelcomeJapanese/`), metadata PWA iOS (`manifest.webmanifest`, `sw.js`, `apple-touch-icon.png`), dan workflow **`.github/workflows/build-ios-ipa.yml`** sekarang ada langsung di `banjalan/welcome-japanese-native`.
- **Satu Sumber UI & Materi:** Workflow iOS otomatis menyalin `app/src/main/assets/www/` (tampilan & materi 100% sama dengan Android) lalu membangun `WelcomeJapanese-iOS-unsigned.ipa` dan melampirkannya ke **GitHub Release** versi yang sama bersama APK Android.

## v5.45.0-release-notes (vc 78)
- **Catatan Update Otomatis di GitHub Releases:** Setiap kali APK selesai di-build, GitHub Releases dan `version.json` (untuk auto-update di dalam aplikasi) sekarang menampilkan penjelasan lengkap fitur dan perbaikan dari `RELEASE_NOTES.md`.

## v5.44.0-turbo-perf (vc 77)
- **Optimasi Anti-Lag Menyeluruh (HP Spek Menengah/Kentang):**
  - Menghentikan pemindaian furigana DOM berulang di setiap klik tombol (hanya berjalan saat pindah halaman utama).
  - Menjadikan penyimpanan `saveState()` asinkron (*debounce* `180ms`) sehingga HUD responsif seketika tanpa *stutter* saat mengetuk jawaban.
  - Kanvas menulis Kanji/Kana lebih ringan (`DPR` dibatasi `1.6x`) dan posisi kanvas di-cache agar tidak memicu *layout reflow* di setiap goresan jari.
  - Mengaktifkan akselerasi GPU penuh di Android WebView (`hardwareAccelerated`, `LAYER_TYPE_HARDWARE`, `offscreenPreRaster`).
  - Memuat `stories_graded_v543.js` dengan `defer`, mematikan `box-shadow`/`filter` berat, dan menambahkan `content-visibility: auto` pada daftar panjang.

## v5.43.0-graded-story (vc 76)
- **22 Cerita Bertingkat Asli N5–N1:** Bukan sekadar mengganti kanji/kana, tetapi alur cerita, tata bahasa, dan kosakata benar-benar disesuaikan seperti bacaan anak dan sastra Jepang (N5: 6, N4: 5, N3: 4, N2: 4, N1: 3).
- **Tanpa Label Narator:** Seluruh cerita baru mengalir bersih seperti buku, dan label `Narator`/`Narrator`/`ナレーター` di koleksi novel klasik otomatis disembunyikan.
- **Mode Baca & Kotoba Penting:** Pilihan `Kana` / `Kanji + Furi` / `Kanji Saja`, `Arti: ON/OFF`, audio `0.75x / 1.0x`, dan daftar kosakata penting interaktif di akhir setiap cerita.

## v5.42.0-text-posts (vc 75)
- **Tampilan Postingan Teks Bersih:** Kartu postingan di **Komunitas Feed** dan **Profil** disatukan dengan gaya Threads/X khusus teks (avatar inisial, nama, `@handle`, waktu relatif, ikon hati SVG bersih).
- **Profil Feed Vertikal:** Daftar postingan profil diubah dari grid 3 kolom sempit menjadi daftar vertikal 1 kolom tanpa pemotongan teks, dan modal `+ Buat Post` difokuskan ke mode teks saja.

## v5.41.0-community-fix (vc 74)
- **Perbaikan Kolom Pesan (Chat):** Layout ruang obrolan layar penuh (`100dvh` flex-column) sehingga kolom ketik pesan dan tombol kirim selalu tampil rapi di bawah.
- **Komunitas Publik & Ruang Obrolan Global:** Komunitas Feed terhubung real-time ke Firestore (`community_posts`), dan ditambahkan `Ruang Publik Global` (`WJ-PUBLIC`) di daftar Obrolan.
- **Hapus Duplikat Leaderboard Permanen:** Menyimpan `firebaseUid` saat sync dan menghapus dokumen akun ganda langsung dari Firestore saat memakai fitur `🧹 Hapus Duplikat`.
