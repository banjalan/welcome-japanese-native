# Welcome Japanese Native v2.3 — Backend & Google API Spec

100% Native Android (**Kotlin Jetpack Compose + Rust JNI via `cargo-ndk`**). **Zero WebView.**

## 1. Google Sign-In & Keamanan (OAuth 2.0 / Credential Manager API)
- `POST /api/v1/auth/google` — Verify Google ID Token (`CredentialManager`) on backend → return signed **JWT** + refresh token over **HTTPS**.
- `POST /api/v1/auth/register` — Account registration (bcrypt/Argon2 password hash server-side; never stored locally).
- `GET /api/v1/sync/pull` & `POST /api/v1/sync/push` — **Automatic Cloud Sync** (NO manual JSON export/import).

## 2. Profil, Bendera & Cooldown
- `PATCH /api/v1/profile` — Update name, nickname, avatar, banner, bio, country flag (`max 2 changes, 7-day cooldown enforced server-side`).
- `GET /api/v1/achievements` — Graded stamps (`Common`, `Rare`, `Epic`, `Legend`) + Charisma score.

## 3. Teman, Streak Chat & Komunitas Global (Threads/IG)
- `POST /api/v1/friends/add` — Add friend by unique `WJ-XXXXXX` ID or hashed contact phone match.
- `POST /api/v1/chat/send` — 1-on-1 message + auto-increment **Shared Friend Streak (`🔥`) & Poin Belajar Bareng**.
- `GET /api/v1/community/posts` / `POST /api/v1/community/posts` — Global feed (text, image, video, pin/unpin).
- `POST /api/v1/community/posts/{id}/comments` — Nested collapsible comments & replies.
- `POST /api/v1/users/{id}/follow` — Follow / unfollow creators.

## 4. Peringkat Real-Time & Reset Otomatis
- `GET /api/v1/leaderboard?period=week|month|all` — Starts clean (0 mock players); resets automatically via server cron.


## Cara Mengaktifkan Google Credential Manager (OAuth 2.0 ID Token)
1. Buka Google Cloud Console → APIs & Services → Credentials → Create OAuth Client ID (tipe **Web application**).
2. Buat juga OAuth Client ID tipe **Android** dengan package `com.welcomejapanese.app` dan SHA-1 keystore APK kamu.
3. Salin **Web Client ID** (akhiran `.apps.googleusercontent.com`) lalu tempel di `app/build.gradle.kts` baris:
   ```kotlin
   buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"TEMPEL_CLIENT_ID_KAMU.apps.googleusercontent.com\"")
   ```
4. Sebelum diisi, tombol **Google** tetap berfungsi memakai dialog pemilih akun Google bawaan Android (`AccountManager.newChooseAccountIntent`) yang langsung menampilkan daftar akun Google di HP.


## Arsitektur Chat Real-Time, Validasi ID Server, Presence & Notifikasi (FCM)
Project Google Cloud `welcome-japanese` milikmu bisa langsung diaktifkan menjadi **Firebase** (gratis paket Spark):
1. **Cloud Firestore** collections:
   - `users/{uid}`: `{ wjId: "WJ-123456", name, email, online: true/false, lastSeen, fcmToken }`
   - `official_events/{eventId}`: pesan/event broadcast dari **`WJ-OFFICIAL`** yang otomatis dibaca semua akun.
   - `chats/{pairId}/messages/{msgId}`: `{ fromUid, toUid, text, stickerId, gifId, createdAt }`
2. **Validasi Contact ID**: `users` di-query dengan `where("wjId", "==", inputId)`. Jika dokumen tidak ada, kontak **ditolak**.
3. **Notifikasi Berbunyi Saat Aplikasi Ditutup**: **Firebase Cloud Messaging (FCM)** + Cloud Function trigger `onCreate` pada `chats/{pairId}/messages` dan `official_events/{eventId}` mengirim push ke `fcmToken` tujuan (channel `wj_chat_messages`, `IMPORTANCE_HIGH`, suara default).
