package com.example.n150control

import android.annotation.SuppressLint
import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var useTailscale = false

    private val lanUmbrel = "http://192.168.31.138/"
    private val tsUmbrel = "http://100.117.216.3/"
    private val lanSite = "http://192.168.31.138:8090/"
    private val tsSite = "https://n150.tailc642c9.ts.net:8091/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "N 150"
        setContentView(R.layout.activity_main)
        status = findViewById(R.id.status)
        val btnUmbrel = findViewById<Button>(R.id.btn_umbrel)
        val btnSite = findViewById<Button>(R.id.btn_site)
        btnUmbrel.isEnabled = false
        btnSite.isEnabled = false

        btnUmbrel.setOnClickListener {
            openExternal(if (useTailscale) tsUmbrel else lanUmbrel)
        }
        btnSite.setOnClickListener {
            openExternal(if (useTailscale) tsSite else lanSite)
        }

        thread {
            val lanOk = reachable(lanSite, 1200)
            val tsOk = reachable(tsSite, 2000)
            useTailscale = !lanOk && tsOk
            val mode = when {
                lanOk -> getString(R.string.mode_lan)
                tsOk -> getString(R.string.mode_ts)
                else -> getString(R.string.mode_none)
            }
            val ready = lanOk || tsOk
            Handler(Looper.getMainLooper()).post {
                status.text = mode
                btnUmbrel.isEnabled = ready
                btnSite.isEnabled = ready
            }
        }
    }

    private fun openExternal(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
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
        } catch (e: Exception) {
            false
        }
    }
}
