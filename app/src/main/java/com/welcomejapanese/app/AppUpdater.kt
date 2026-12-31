package com.welcomejapanese.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat

class AppUpdater(
    private val context: Context,
    private val onEvent: (String, String) -> Unit
) {
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile private var downloading = false
    @Volatile private var pendingApkFile: File? = null

    private val repoApiUrl =
        "https://api.github.com/repos/banjalan/welcome-japanese-native/releases/latest"

    fun getCurrentVersionJson(): String {
        val obj = JSONObject()
        obj.put("versionCode", BuildConfig.VERSION_CODE)
        obj.put("versionName", BuildConfig.VERSION_NAME)
        return obj.toString()
    }

    fun checkForUpdates(manual: Boolean = false) {
        executor.execute {
            runCatching {
                val releaseJson = httpGetText(repoApiUrl)
                    ?: throw IllegalStateException("Tidak bisa terhubung ke server GitHub.")
                val rel = JSONObject(releaseJson)
                val tag = rel.optString("tag_name", "").trim()
                val body = rel.optString("body", "").trim()
                val assets = rel.optJSONArray("assets")

                var versionJsonUrl = ""
                var apkUrl = ""
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.getJSONObject(i)
                        val name = a.optString("name", "")
                        val url = a.optString("browser_download_url", "")
                        if (name.equals("version.json", ignoreCase = true) && url.isNotEmpty()) {
                            versionJsonUrl = url
                        } else if (name.endsWith(".apk", ignoreCase = true) && url.isNotEmpty()) {
                            if (apkUrl.isEmpty() || name.contains("latest", ignoreCase = true)) {
                                apkUrl = url
                            }
                        }
                    }
                }

                var remoteCode = 0
                var remoteName = tag.removePrefix("v")
                var changelog = body
                var force = false

                if (versionJsonUrl.isNotEmpty()) {
                    val vText = httpGetText(versionJsonUrl)
                    if (!vText.isNullOrBlank()) {
                        val vj = JSONObject(vText)
                        remoteCode = vj.optInt("versionCode", 0)
                        remoteName = vj.optString("versionName", remoteName)
                        val vApk = vj.optString("apkUrl", "")
                        if (vApk.isNotEmpty()) apkUrl = vApk
                        val vLog = vj.optString("changelog", "")
                        if (vLog.isNotEmpty()) changelog = vLog
                        force = vj.optBoolean("force", false)
                    }
                }

                val curCode = BuildConfig.VERSION_CODE
                val curName = BuildConfig.VERSION_NAME
                val hasUpdate = if (remoteCode > 0) {
                    remoteCode > curCode && apkUrl.isNotEmpty()
                } else {
                    apkUrl.isNotEmpty() && compareSemver(remoteName, curName) > 0
                }

                val payload = JSONObject().apply {
                    put("hasUpdate", hasUpdate)
                    put("currentCode", curCode)
                    put("currentName", curName)
                    put("latestCode", if (remoteCode > 0) remoteCode else curCode)
                    put("latestName", remoteName)
                    put("apkUrl", apkUrl)
                    put("changelog", if (changelog.isNotEmpty()) changelog else "Pembaruan performa dan konten terbaru.")
                    put("force", force)
                    put("manual", manual)
                }

                if (hasUpdate) {
                    emit("__onUpdateAvailable", payload.toString())
                    notifySystemUpdate(
                        if (remoteCode > 0) remoteCode else curCode + 1,
                        remoteName,
                        if (changelog.isNotEmpty()) changelog else "Versi baru siap dipasang."
                    )
                } else if (manual) {
                    emit("__onUpdateUpToDate", payload.toString())
                }
            }.onFailure { err ->
                if (manual) {
                    val payload = JSONObject().apply {
                        put("status", "error")
                        put("message", err.message ?: "Gagal memeriksa pembaruan.")
                    }
                    emit("__onUpdateState", payload.toString())
                }
            }
        }
    }

    fun downloadAndInstall(apkUrl: String, fileName: String) {
        if (downloading) return
        if (!apkUrl.startsWith("https://")) {
            emitState("error", "URL unduhan tidak valid.")
            return
        }
        downloading = true
        emitState("downloading", "Menghubungkan ke server...")

        executor.execute {
            runCatching {
                val updatesDir = File(context.cacheDir, "updates")
                if (!updatesDir.exists()) updatesDir.mkdirs()
                // Clean old APKs in cache
                updatesDir.listFiles()?.forEach { old ->
                    if (old.name.endsWith(".apk")) runCatching { old.delete() }
                }

                val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .let { if (it.endsWith(".apk")) it else "$it.apk" }
                val outFile = File(updatesDir, safeName)

                val conn = openFollowRedirects(apkUrl, 6)
                val total = conn.contentLengthLong
                var downloaded = 0L
                var lastEmitTime = 0L

                conn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            output.write(buf, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmitTime >= 150L || (total > 0 && downloaded >= total)) {
                                lastEmitTime = now
                                val pct = if (total > 0) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else -1
                                val p = JSONObject().apply {
                                    put("pct", pct)
                                    put("downloadedMb", String.format("%.1f", downloaded / 1048576.0))
                                    put("totalMb", if (total > 0) String.format("%.1f", total / 1048576.0) else "?")
                                }
                                emit("__onUpdateProgress", p.toString())
                            }
                        }
                        output.flush()
                    }
                }
                conn.disconnect()

                if (outFile.length() < 100_000L) {
                    throw IllegalStateException("File APK yang diunduh tidak lengkap.")
                }

                downloading = false
                pendingApkFile = outFile
                emitState("ready", "Unduhan selesai. Membuka installer...")
                mainHandler.post { triggerInstall(outFile) }
            }.onFailure { err ->
                downloading = false
                emitState("error", err.message ?: "Gagal mengunduh pembaruan.")
            }
        }
    }

    fun tryResumePendingInstall() {
        val f = pendingApkFile ?: return
        if (f.exists() && canInstallUnknownApps()) {
            pendingApkFile = null
            triggerInstall(f)
        }
    }

    private fun canInstallUnknownApps(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    private fun triggerInstall(apkFile: File) {
        if (!canInstallUnknownApps()) {
            emitState("permission", "Izinkan instalasi dari sumber ini sekali saja, lalu kembali ke aplikasi.")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching {
                    val permIntent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(permIntent)
                }
            }
            return
        }

        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            pendingApkFile = null
        }.onFailure { err ->
            emitState("error", "Tidak bisa membuka installer: ${err.message}")
        }
    }

    private fun openFollowRedirects(urlStr: String, maxRedirects: Int): HttpURLConnection {
        var cur = urlStr
        repeat(maxRedirects + 1) {
            val conn = URL(cur).openConnection() as HttpURLConnection
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.setRequestProperty("User-Agent", "WelcomeJapanese-Android/${BuildConfig.VERSION_NAME}")
            conn.setRequestProperty("Accept", "*/*")
            val code = conn.responseCode
            if (code in 300..399) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) throw IllegalStateException("Redirect kosong dari server.")
                cur = if (loc.startsWith("http")) loc else URL(URL(cur), loc).toString()
            } else if (code in 200..299) {
                return conn
            } else {
                conn.disconnect()
                throw IllegalStateException("Server mengembalikan kode HTTP $code.")
            }
        }
        throw IllegalStateException("Terlalu banyak redirect dari server.")
    }

    private fun httpGetText(urlStr: String): String? {
        val conn = URL(urlStr).openConnection() as HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        conn.setRequestProperty("User-Agent", "WelcomeJapanese-Android/${BuildConfig.VERSION_NAME}")
        conn.setRequestProperty("Accept", "application/vnd.github+json, application/json")
        return try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun compareSemver(a: String, b: String): Int {
        val pa = Regex("\\d+").findAll(a).map { it.value.toIntOrNull() ?: 0 }.toList()
        val pb = Regex("\\d+").findAll(b).map { it.value.toIntOrNull() ?: 0 }.toList()
        val n = maxOf(pa.size, pb.size)
        for (i in 0 until n) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    private fun emitState(status: String, message: String) {
        val obj = JSONObject().apply {
            put("status", status)
            put("message", message)
        }
        emit("__onUpdateState", obj.toString())
    }

    private fun emit(fnName: String, json: String) {
        mainHandler.post { onEvent(fnName, json) }
    }

    private fun notifySystemUpdate(latestCode: Int, latestName: String, changelog: String) {
        try {
            val prefs = context.getSharedPreferences("wj_updater", Context.MODE_PRIVATE)
            if (prefs.getInt("last_notified_code", 0) >= latestCode) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val perm = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                if (perm != PackageManager.PERMISSION_GRANTED) return
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channelId = "wj_updates"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val ch = NotificationChannel(channelId, "Pembaruan Aplikasi", NotificationManager.IMPORTANCE_DEFAULT)
                ch.description = "Notifikasi saat versi baru Welcome Japanese tersedia"
                nm.createNotificationChannel(ch)
            }
            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            val pi = if (launch != null) {
                PendingIntent.getActivity(
                    context,
                    9901,
                    launch,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            } else null
            val shortText = changelog.lines().firstOrNull { it.isNotBlank() }?.take(120) ?: "Ketuk untuk memperbarui."
            val n = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("Update Welcome Japanese $latestName")
                .setContentText(shortText)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            nm.notify(9901, n)
            prefs.edit().putInt("last_notified_code", latestCode).apply()
        } catch (_: Throwable) {
        }
    }
}
