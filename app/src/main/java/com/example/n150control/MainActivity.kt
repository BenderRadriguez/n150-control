package com.example.n150control

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.TextView
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var btnUmbrel: Button
    private lateinit var btnSite: Button

    private val lanUmbrel = "http://192.168.31.138/"
    private val tsUmbrel = "http://100.117.216.3/"
    private val lanSite = "http://192.168.31.138:8090/"
    private val tsSite = "https://n150.tailc642c9.ts.net:8091/"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "N 150"
        setContentView(R.layout.activity_main)
        status = findViewById(R.id.status)
        btnUmbrel = findViewById(R.id.btn_umbrel)
        btnSite = findViewById(R.id.btn_site)
        btnUmbrel.isEnabled = false
        btnSite.isEnabled = false

        checkAndShow()

        btnUmbrel.setOnClickListener { openPage(if (useTailscale) tsUmbrel else lanUmbrel) }
        btnSite.setOnClickListener { openPage(if (useTailscale) tsSite else lanSite) }
    }

    private var useTailscale = false

    private fun checkAndShow() {
        thread {
            val lanOk = reachable(lanSite, 1200)
            val tsOk = reachable(tsSite, 2000)
            useTailscale = !lanOk && tsOk
            val mode = when {
                lanOk -> getString(R.string.mode_lan)
                tsOk -> getString(R.string.mode_ts)
                else -> "Нет связи с сервером"
            }
            val ready = lanOk || tsOk
            Handler(Looper.getMainLooper()).post {
                status.text = mode
                btnUmbrel.isEnabled = ready
                btnSite.isEnabled = ready
            }
        }
    }

    private fun reachable(url: String, timeoutMs: Int): Boolean {
        return try {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = timeoutMs
            conn.readTimeout = timeoutMs
            conn.instanceFollowRedirects = false
            conn.requestMethod = "GET"
            val code = conn.responseCode
            conn.disconnect()
            code in 200..399
        } catch (e: IOException) {
            false
        } catch (e: Exception) {
            false
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun openPage(url: String) {
        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.cacheMode = WebSettings.LOAD_NO_CACHE
        web.settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        var retried = false
        web.webViewClient = object : WebViewClient() {
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame && !retried) {
                    retried = true
                    view.loadUrl(url)
                }
            }
        }
        web.loadUrl(url)
        setContentView(web)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (findViewById<View?>(R.id.btn_umbrel) == null) {
            recreate()
        } else {
            super.onBackPressed()
        }
    }
}
