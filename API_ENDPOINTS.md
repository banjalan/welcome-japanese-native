# Kontrak REST API — Welcome Japanese Native v2.0

Atur URL backend di `app/build.gradle.kts` (`API_BASE_URL`) atau langsung di tab **Profil** aplikasi.

## 1. `POST /auth/login`
Request: `{ "identifier": "email/hp/nick", "password": "****" }`
Response `200`: `{ "token": "<JWT>", "user": { "id": "u1", "name": "Yuki", "nickname": "yuki", "xp": 120, "streak": 4, "targetJlpt": "JLPT N4" } }`

## 2. `POST /auth/register`
Request: `{ "name": "Yuki", "identifier": "email/hp/nick", "password": "****" }`
Response `201`: sama seperti `/auth/login`.

## 3. `POST /progress/sync` (Bearer Token)
Request: `{ "xp": 150, "streak": 5, "targetJlpt": "JLPT N3", "masteredKotoba": ["k1","k2"], "doneStories": ["s1"], "doneRenshu": ["r1"], "bestCbt": 88 }`

## 4. `GET /leaderboard?period=weekly|monthly|season` (Bearer Token optional)
Response `200`: `{ "entries": [ { "rank": 1, "name": "Ren", "targetJlpt": "JLPT N3", "xp": 1820, "streak": 21, "isMe": false } ] }`
Jadwal reset dihitung otomatis oleh **Rust Core (`secondsUntilReset`)**: mingguan (Senin 00:00 UTC), bulanan (30 hari), musim (90 hari).
