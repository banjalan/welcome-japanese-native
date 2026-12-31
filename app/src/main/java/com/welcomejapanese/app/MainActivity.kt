package com.welcomejapanese.app

import android.Manifest
import android.accounts.AccountManager
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import androidx.core.app.NotificationCompat
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView
import android.webkit.ConsoleMessage
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private lateinit var tts: TtsManager
    private lateinit var store: SessionStore
    private lateinit var fb: FirebaseSyncManager
    private lateinit var updater: AppUpdater
    private var bootPill: TextView? = null

    private val statePrefs by lazy {
        getSharedPreferences("wj_persistent_state", Context.MODE_PRIVATE)
    }

    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val callback = fileUploadCallback
        fileUploadCallback = null
        if (callback == null) return@registerForActivityResult
        val results: Array<Uri>? = try {
            WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
                ?: if (result.resultCode == Activity.RESULT_OK && result.data?.data != null) {
                    result.data?.data?.let { arrayOf(it) }
                } else null
        } catch (_: Exception) {
            null
        }
        callback.onReceiveValue(results)
    }

    // Native Android System Google Account Picker (works immediately even before OAuth Web Client ID is configured!)
    private val googleAccountPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val email = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME) ?: ""
            if (email.isNotEmpty()) {
                val displayName = email.substringBefore("@")
                    .replace(".", " ")
                    .replace("_", " ")
                    .split(" ")
                    .filter { it.isNotEmpty() }
                    .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
                deliverGoogleSignIn(email, displayName, "")
            } else {
                notifyGoogleCancelled("Akun Google tidak terbaca.")
            }
        } else {
            notifyGoogleCancelled("Login Google dibatalkan.")
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // === Built-in Crash Logger (saves exact stacktrace & shows on next launch) ===
        val crashFile = java.io.File(filesDir, "last_crash.txt")
        val prevHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val info = "Thread: ${thread.name}\nTime: ${java.util.Date()}\nVersion: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n\n" +
                    throwable.stackTraceToString().take(4000)
                crashFile.writeText(info)
            }
            prevHandler?.uncaughtException(thread, throwable)
        }
        if (false && crashFile.exists()) { // v5.26: non-intrusive production mode (log saved to last_crash.txt)
            val crashLog = runCatching { crashFile.readText() }.getOrDefault("")
            if (crashLog.isNotBlank()) {
                window.decorView.post {
                    if (!isFinishing && !isDestroyed) {
                        android.app.AlertDialog.Builder(this@MainActivity)
                            .setTitle("Log Crash Terakhir")
                            .setMessage(crashLog.take(1800))
                            .setPositiveButton("Salin Log") { _, _ ->
                                val cb = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                cb.setPrimaryClip(android.content.ClipData.newPlainText("wj_crash", crashLog))
                                android.widget.Toast.makeText(this@MainActivity, "Log crash disalin!", android.widget.Toast.LENGTH_SHORT).show()
                                runCatching { crashFile.delete() }
                            }
                            .setNegativeButton("Tutup") { _, _ -> runCatching { crashFile.delete() } }
                            .setCancelable(false)
                            .show()
                    }
                }
            }
        }

        window.statusBarColor = Color.parseColor("#060D1C")
        window.navigationBarColor = Color.parseColor("#060D1C")
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        tts = TtsManager(this)
        store = SessionStore(this)
        fb = FirebaseSyncManager(this) { js ->
            runOnUiThread {
                if (!isFinishing && !isDestroyed && ::webView.isInitialized) webView.evaluateJavascript(js, null)
            }
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#060D1C"))
        }
        val statusPill = TextView(this).apply {
            text = "Memulai..."
            setBackgroundColor(Color.parseColor("#CC0F172A"))
            setTextColor(Color.parseColor("#7DD3FC"))
            textSize = 10f
            setPadding(20, 10, 20, 10)
            visibility = View.VISIBLE
        }
        val errLines = mutableListOf<String>()
        val debugOverlay = TextView(this).apply {
            visibility = View.GONE
            setBackgroundColor(Color.parseColor("#E62A0B14"))
            setTextColor(Color.parseColor("#FECDD3"))
            textSize = 11f
            setPadding(28, 84, 28, 28)
            setOnClickListener { visibility = View.GONE }
        }
        fun reportErr(msg: String) {
            runOnUiThread {
                if (errLines.size < 8) errLines.add(msg.take(260))
                debugOverlay.text = "WJ Debug (tap untuk tutup):\n" + errLines.joinToString("\n• ")
                debugOverlay.visibility = View.VISIBLE
            }
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#060D1C"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            overScrollMode = View.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            isLongClickable = false
            setOnLongClickListener { true }

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mediaPlaybackRequiresUserGesture = false
                loadWithOverviewMode = true
                useWideViewPort = true
                cacheMode = WebSettings.LOAD_DEFAULT
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    offscreenPreRaster = true
                }
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                textZoom = 100
            }

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    runOnUiThread { if (statusPill.visibility == View.VISIBLE) statusPill.text = "v5.5 • Memuat halaman..." }
                }
                override fun onPageFinished(view: WebView?, url: String?) {
                    runOnUiThread { if (statusPill.visibility == View.VISIBLE) statusPill.text = "v5.5 • Halaman selesai, menunggu UI..." }
                }
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        reportErr("MainFrame: ${error?.description ?: "error"} (${request.url})")
                    }
                }
                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: android.webkit.RenderProcessGoneDetail?
                ): Boolean {
                    android.util.Log.e("WJ-WV", "WebView render process gone, reloading...")
                    return try {
                        view?.reload()
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(cm: ConsoleMessage?): Boolean {
                    if (cm != null && cm.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                        val msg = cm.message() ?: ""
                        // Log cleanly to Logcat; never cover user UI with red debug banner for AudioContext/WebAudio warnings
                        android.util.Log.w("WJ-JS", "JS: $msg [L${cm.lineNumber()}]")
                    }
                    return super.onConsoleMessage(cm)
                }
                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    fileUploadCallback?.onReceiveValue(null)
                    fileUploadCallback = filePathCallback
                    return try {
                        val accept = fileChooserParams?.acceptTypes?.filter { it.isNotBlank() } ?: emptyList()
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            when {
                                accept.any { it.contains("video") } && accept.none { it.contains("image") } -> {
                                    type = "video/*"
                                }
                                accept.any { it.contains("image") } && accept.none { it.contains("video") } -> {
                                    type = "image/*"
                                }
                                else -> {
                                    type = "*/*"
                                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*", "application/pdf", "*/*"))
                                }
                            }
                        }
                        filePickerLauncher.launch(Intent.createChooser(intent, "Pilih Foto atau Video"))
                        true
                    } catch (_: Exception) {
                        fileUploadCallback?.onReceiveValue(null)
                        fileUploadCallback = null
                        false
                    }
                }
            }
            addJavascriptInterface(AndroidBridge(), "AndroidBridge")
        }

        root.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        root.addView(
            debugOverlay,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        )
        root.addView(
            statusPill,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.BOTTOM or android.view.Gravity.START
            ).apply { setMargins(24, 0, 0, 48) }
        )
        bootPill = statusPill
        setContentView(root)

        updater = AppUpdater(this) { fnName, json ->
            webView.post {
                if (!isFinishing && !isDestroyed && ::webView.isInitialized) {
                    val safe = json.replace("\\", "\\\\").replace("'", "\\'")
                    webView.evaluateJavascript("if(window.$fnName){try{window.$fnName(JSON.parse('$safe'));}catch(e){}}", null)
                }
            }
        }
        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl("file:///android_asset/www/index.html")
        }
        webView.postDelayed({
            if (!isFinishing && !isDestroyed && ::updater.isInitialized) {
                updater.checkForUpdates(false)
            }
        }, 3500L)

        if (Build.VERSION.SDK_INT >= 33) {
            runCatching {
                val perm = android.Manifest.permission.POST_NOTIFICATIONS
                if (checkSelfPermission(perm) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(arrayOf(perm), 2050)
                }
            }
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                webView.evaluateJavascript(
                    "(function(){ return window.__wjHandleBack ? window.__wjHandleBack() : 'home'; })()"
                ) { raw ->
                    val state = raw?.trim('"') ?: "home"
                    if (state == "home") {
                        runOnUiThread {
                            if (!isFinishing && !isDestroyed) android.app.AlertDialog.Builder(this@MainActivity)
                                .setTitle("Keluar dari Welcome Japanese?")
                                .setMessage("Yakin ingin keluar dari aplikasi?")
                                .setNegativeButton("Batal", null)
                                .setPositiveButton("Keluar") { _, _ -> finish() }
                                .show()
                        }
                    }
                }
            }
        })
    }

    private fun startGoogleSignIn() {
        val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        val hasRealClientId = clientId.isNotEmpty() &&
            !clientId.startsWith("YOUR_") &&
            clientId.endsWith(".apps.googleusercontent.com")

        if (hasRealClientId) {
            // Full Google Credential Manager OAuth flow when user has pasted their Web Client ID
            val credentialManager = CredentialManager.create(this)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            lifecycleScope.launch {
                try {
                    val response = credentialManager.getCredential(this@MainActivity, request)
                    val cred = response.credential
                    if (cred is CustomCredential &&
                        cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                    ) {
                        val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                        val email = googleCred.id
                        val name = googleCred.displayName ?: email.substringBefore("@")
                        deliverGoogleSignIn(email, name, googleCred.idToken)
                    } else {
                        launchSystemGooglePicker()
                    }
                } catch (_: GetCredentialCancellationException) {
                    notifyGoogleCancelled("Login Google dibatalkan.")
                } catch (_: Exception) {
                    // Fallback to system Google account chooser so login still works smoothly
                    launchSystemGooglePicker()
                }
            }
        } else {
            // Immediate real OS account chooser listing Google accounts linked on the phone
            launchSystemGooglePicker()
        }
    }

    private fun launchSystemGooglePicker() {
        runCatching {
            val intent = AccountManager.newChooseAccountIntent(
                null,
                null,
                arrayOf("com.google"),
                null,
                null,
                null,
                null
            )
            googleAccountPickerLauncher.launch(intent)
        }.onFailure {
            notifyGoogleCancelled("Pemilih akun Google tidak tersedia di perangkat ini.")
        }
    }

    private fun deliverGoogleSignIn(email: String, name: String, idToken: String) {
        val safeEmail = JSONObject.quote(email)
        val safeName = JSONObject.quote(name)
        val safeToken = JSONObject.quote(idToken)
        runOnUiThread {
            if (::webView.isInitialized) {
                webView.evaluateJavascript(
                    "if(window.__onNativeGoogleSignIn){window.__onNativeGoogleSignIn($safeEmail,$safeName,$safeToken);}",
                    null
                )
            }
        }
    }

    private fun notifyGoogleCancelled(msg: String) {
        val safeMsg = JSONObject.quote(msg)
        runOnUiThread {
            if (::webView.isInitialized) {
                webView.evaluateJavascript(
                    "if(window.__onNativeGoogleSignInCancelled){window.__onNativeGoogleSignInCancelled($safeMsg);}",
                    null
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onResume() {
        super.onResume()
        if (::fb.isInitialized) runCatching { fb.setOnline(true) }
    }

    override fun onPause() {
        if (::fb.isInitialized) runCatching { fb.setOnline(false) }
        super.onPause()
    }

    override fun onDestroy() {
        if (::fb.isInitialized) runCatching { fb.setOnline(false); fb.release() }
        runCatching { tts.shutdown() }
        runCatching { webView.destroy() }
        super.onDestroy()
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun saveStateJson(json: String) {
            statePrefs.edit().putString("app_state_json", json).apply()
        }

        @JavascriptInterface
        fun loadStateJson(): String {
            return statePrefs.getString("app_state_json", "") ?: ""
        }

        @JavascriptInterface
        fun clearStateJson() {
            statePrefs.edit().remove("app_state_json").apply()
        }

        @JavascriptInterface
        fun signInWithGoogle() {
            runOnUiThread { startGoogleSignIn() }
        }

        @JavascriptInterface
        fun speakJp(text: String, rate: Double) {
            runOnUiThread {
                runCatching { tts.speak(text, rate.toFloat().coerceIn(0.6f, 1.4f)) }
            }
        }

        @JavascriptInterface
        fun scheduleReminder(hhmm: String): Boolean {
            return runCatching {
                val parts = hhmm.split(":")
                ReminderReceiver.scheduleDaily(
                    this@MainActivity,
                    parts[0].toInt().coerceIn(0, 23),
                    parts[1].toInt().coerceIn(0, 59)
                )
                true
            }.getOrDefault(false)
        }

        @JavascriptInterface
        fun rustCalcLevel(xp: Int): Int {
            return runCatching { RustCore.calcLevel(xp) }.getOrDefault(1 + xp / 100)
        }

        @JavascriptInterface
        fun rustRankTier(xp: Int): String {
            return runCatching { RustCore.rankTier(xp) }.getOrDefault("RANK D")
        }

        @JavascriptInterface
        fun rustStatus(): String {
            return runCatching { RustCore.engineStatus() }.getOrDefault("ready")
        }

        @JavascriptInterface
        fun appVersion(): String = "5.5.0-ux"

        @JavascriptInterface
        fun notifyReady() {
            runOnUiThread { bootPill?.visibility = View.GONE }
        }

        @JavascriptInterface
        fun fbSyncUser(wjId: String, name: String, email: String, xp: Int, streak: Int, country: String) {
            runCatching { fb.syncUser(wjId, name, email, xp, streak, country) }
        }

        @JavascriptInterface
        fun fbLookupUserById(targetWjId: String) {
            runCatching { fb.lookupUserById(targetWjId) }
        }

        @JavascriptInterface
        fun fbSendChat(peerWjId: String, text: String, senderName: String) {
            runCatching { fb.sendChat(peerWjId, text, senderName) }
        }

        @JavascriptInterface
        fun fbListenChat(peerWjId: String) {
            runCatching { fb.listenChat(peerWjId) }
        }

        @JavascriptInterface
        fun fbLoadLeaderboard() {
            runCatching { fb.loadLeaderboard() }
        }

        @JavascriptInterface
        fun fbDeleteUserDoc(targetWjId: String) {
            runCatching { fb.deleteUserDoc(targetWjId) }
        }

        @JavascriptInterface
        fun fbListenCommunity() {
            runCatching { fb.listenCommunityPosts() }
        }

        @JavascriptInterface
        fun fbAddCommunityPost(postId: String, author: String, handle: String, authorId: String, text: String) {
            runCatching { fb.addCommunityPost(postId, author, handle, authorId, text) }
        }

        @JavascriptInterface
        fun fbToggleCommunityLike(postId: String, userId: String, currentlyLiked: Boolean) {
            runCatching { fb.toggleCommunityLike(postId, userId, currentlyLiked) }
        }

        @JavascriptInterface
        fun fbAddCommunityReply(postId: String, replyId: String, author: String, handle: String, authorId: String, text: String) {
            runCatching { fb.addCommunityReply(postId, replyId, author, handle, authorId, text) }
        }

        @JavascriptInterface
        fun fbListenPublicNotifications() {
            runCatching { fb.listenPublicNotifications() }
        }

        @JavascriptInterface
        fun fbSendRoomSignal(roomId: String, payloadJson: String) {
            runCatching { fb.sendRoomSignal(roomId, payloadJson) }
        }

        @JavascriptInterface
        fun fbListenRoom(roomId: String) {
            runCatching { fb.listenRoom(roomId) }
        }

        @JavascriptInterface
        fun fbStopRoom() {
            runCatching { fb.stopRoom() }
        }

        @JavascriptInterface
        fun showMessageNotification(sender: String, body: String): Boolean {
            return runCatching {
                val chId = "wj_chat_messages"
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val ch = NotificationChannel(chId, "Pesan & Event Welcome Japanese", NotificationManager.IMPORTANCE_HIGH).apply {
                        enableVibration(true)
                        description = "Notifikasi berbunyi untuk pesan masuk dan pengumuman resmi."
                    }
                    nm.createNotificationChannel(ch)
                }
                val openIntent = Intent(this@MainActivity, MainActivity::class.java)
                val pi = PendingIntent.getActivity(this@MainActivity, 202, openIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                val n = NotificationCompat.Builder(this@MainActivity, chId)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(sender.take(40))
                    .setContentText(body.take(160))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                    .setDefaults(NotificationCompat.DEFAULT_SOUND or NotificationCompat.DEFAULT_VIBRATE)
                    .setAutoCancel(true)
                    .setContentIntent(pi)
                    .build()
                val canNotify = Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                if (canNotify) nm.notify((System.currentTimeMillis() % 100000).toInt(), n)
                true
            }.getOrDefault(false)
        }

        @JavascriptInterface
        fun saveImageBase64(dataUrl: String, fileName: String): Boolean {
            return runCatching {
                val b64 = if (dataUrl.contains(",")) dataUrl.substringAfter(",") else dataUrl
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, safeName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/WelcomeJapanese")
                    }
                }
                val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return false
                true
            }.getOrDefault(false)
        }

        @JavascriptInterface
        fun checkForUpdates(manual: Boolean) {
            if (::updater.isInitialized) updater.checkForUpdates(manual)
        }

        @JavascriptInterface
        fun downloadAndInstallUpdate(apkUrl: String, fileName: String) {
            if (::updater.isInitialized) updater.downloadAndInstall(apkUrl, fileName)
        }

        @JavascriptInterface
        fun getAppVersionInfo(): String {
            return if (::updater.isInitialized) updater.getCurrentVersionJson() else "{}"
        }

        @JavascriptInterface
        fun fbAuthRegister(email: String, password: String, displayName: String) {
            fb.registerWithEmail(email, password, displayName)
        }

        @JavascriptInterface
        fun fbAuthLogin(email: String, password: String) {
            fb.loginWithEmail(email, password)
        }

        @JavascriptInterface
        fun fbAuthResendVerify() {
            fb.resendVerificationEmail()
        }

        @JavascriptInterface
        fun fbAuthSignOut() {
            fb.signOutAuth()
        }

        @JavascriptInterface
        fun fbBackupState(stateJson: String) {
            fb.backupFullState(stateJson)
        }
    }
}
