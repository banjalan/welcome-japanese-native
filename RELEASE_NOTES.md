# Catatan Pembaruan Welcome Japanese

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
