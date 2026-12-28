package com.welcomejapanese.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private lateinit var tts: TtsManager
    private lateinit var store: SessionStore

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge midnight-sakura bars matching #060D1C
        window.statusBarColor = Color.parseColor("#060D1C")
        window.navigationBarColor = Color.parseColor("#060D1C")
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        // Request Android 13+ notification permission for daily study reminders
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
            webChromeClient = WebChromeClient()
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
        fun appVersion(): String = "2.5.0-hybrid"
    }
}
