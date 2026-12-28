package com.welcomejapanese.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class AuthResult(
    val ok: Boolean,
    val token: String = "",
    val userId: String = "",
    val name: String = "",
    val nickname: String = "",
    val xp: Int = 0,
    val streak: Int = 0,
    val targetJlpt: String = "JLPT N4",
    val error: String = ""
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val targetJlpt: String,
    val xp: Int,
    val streak: Int,
    val isMe: Boolean = false
)

object ApiClient {
    var baseUrl: String = BuildConfig.API_BASE_URL

    private fun postJson(path: String, body: JSONObject, token: String? = null): Pair<Int, String> {
        val conn = (URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 5000
            readTimeout = 7000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            if (!token.isNullOrBlank()) setRequestProperty("Authorization", "Bearer $token")
        }
        OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText() } } ?: ""
        conn.disconnect()
        return code to text
    }

    private fun getJson(path: String, token: String? = null): Pair<Int, String> {
        val conn = (URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5000
            readTimeout = 7000
            setRequestProperty("Accept", "application/json")
            if (!token.isNullOrBlank()) setRequestProperty("Authorization", "Bearer $token")
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText() } } ?: ""
        conn.disconnect()
        return code to text
    }

    suspend fun login(identifier: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().put("identifier", identifier).put("password", password)
            val (code, raw) = postJson("/auth/login", payload)
            if (code in 200..299) {
                val j = JSONObject(raw)
                val u = j.optJSONObject("user") ?: JSONObject()
                AuthResult(
                    ok = true,
                    token = j.optString("token"),
                    userId = u.optString("id"),
                    name = u.optString("name", identifier.substringBefore("@")),
                    nickname = u.optString("nickname", identifier.substringBefore("@")),
                    xp = u.optInt("xp", 0),
                    streak = u.optInt("streak", 1),
                    targetJlpt = u.optString("targetJlpt", "JLPT N4")
                )
            } else {
                AuthResult(ok = false, error = "Login ditolak server ($code). Cek akun/API.")
            }
        } catch (e: Exception) {
            AuthResult(ok = false, error = "API belum terhubung — mode lokal sementara aktif.")
        }
    }

    suspend fun register(name: String, identifier: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().put("name", name).put("identifier", identifier).put("password", password)
            val (code, raw) = postJson("/auth/register", payload)
            if (code in 200..299) {
                val j = JSONObject(raw)
                val u = j.optJSONObject("user") ?: JSONObject()
                AuthResult(
                    ok = true,
                    token = j.optString("token"),
                    userId = u.optString("id"),
                    name = u.optString("name", name),
                    nickname = u.optString("nickname", identifier.substringBefore("@")),
                    xp = u.optInt("xp", 0),
                    streak = u.optInt("streak", 1),
                    targetJlpt = u.optString("targetJlpt", "JLPT N4")
                )
            } else {
                AuthResult(ok = false, error = "Registrasi gagal ($code).")
            }
        } catch (e: Exception) {
            AuthResult(ok = false, error = "API belum terhubung — akun disimpan lokal sementara.")
        }
    }

    suspend fun syncProgress(
        token: String,
        xp: Int,
        streak: Int,
        targetJlpt: String,
        masteredKotoba: Set<String>,
        doneStories: Set<String>,
        doneRenshu: Set<String>,
        bestCbt: Int
    ): Boolean = withContext(Dispatchers.IO) {
        if (token.isBlank()) return@withContext false
        try {
            val payload = JSONObject()
                .put("xp", xp)
                .put("streak", streak)
                .put("targetJlpt", targetJlpt)
                .put("masteredKotoba", JSONArray(masteredKotoba.toList()))
                .put("doneStories", JSONArray(doneStories.toList()))
                .put("doneRenshu", JSONArray(doneRenshu.toList()))
                .put("bestCbt", bestCbt)
            val (code, _) = postJson("/progress/sync", payload, token)
            code in 200..299
        } catch (_: Exception) {
            false
        }
    }

    suspend fun fetchLeaderboard(periodKey: String, token: String?): List<LeaderboardEntry>? = withContext(Dispatchers.IO) {
        try {
            val (code, raw) = getJson("/leaderboard?period=$periodKey", token)
            if (code !in 200..299) return@withContext null
            val arr = JSONObject(raw).optJSONArray("entries") ?: return@withContext null
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        LeaderboardEntry(
                            rank = o.optInt("rank", i + 1),
                            name = o.optString("name", "User"),
                            targetJlpt = o.optString("targetJlpt", "JLPT N4"),
                            xp = o.optInt("xp", 0),
                            streak = o.optInt("streak", 1),
                            isMe = o.optBoolean("isMe", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}
