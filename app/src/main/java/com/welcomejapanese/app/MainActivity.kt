package com.welcomejapanese.app

import android.Manifest
import android.accounts.AccountManager
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
                    arrayOf(result.data!!.data!!)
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

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#060D1C"))
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#060D1C"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER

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
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                textZoom = 100
            }

            webViewClient = object : WebViewClient() {}
            webChromeClient = object : WebChromeClient() {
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
                                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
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
        setContentView(root)

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl("file:///android_asset/www/index.html")
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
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

    override fun onDestroy() {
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
        fun appVersion(): String = "3.1.0-hybrid"
    }
}
