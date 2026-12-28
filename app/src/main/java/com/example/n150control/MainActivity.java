package com.example.n150control;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;

public class MainActivity extends Activity {
    private Button btnLan, btnTs;
    private boolean lan = true;
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("N 150");
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(new WebView(this), true);
        showHome();
    }

    private void showHome() {
        setContentView(R.layout.activity_main);
        btnLan = findViewById(R.id.btn_lan);
        btnTs = findViewById(R.id.btn_ts);
        updateMode();

        btnLan.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { lan = true; updateMode(); }
        });
        btnTs.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { lan = false; updateMode(); }
        });
        findViewById(R.id.btn_umbrel).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openInApp(lan ? "http://192.168.31.138/" : "http://100.117.216.3/");
            }
        });
        findViewById(R.id.btn_site).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openInApp(lan ? "http://192.168.31.138:8090/" : "https://n150.tailc642c9.ts.net:8091/");
            }
        });
        findViewById(R.id.btn_printer).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openInApp(lan ? "http://192.168.31.99/" : "https://n150.tailc642c9.ts.net:7443/");
            }
        });
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void openInApp(String url) {
        setContentView(R.layout.activity_browser);
        web = findViewById(R.id.web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadsImagesAutomatically(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        final String target = url;
        final boolean[] retried = {false};
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame() && !retried[0]) {
                    retried[0] = true;
                    view.loadUrl(target);
                }
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false;
            }
        });
        web.loadUrl(url);
        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showHome(); }
        });
    }

    private void updateMode() {
        btnLan.setBackgroundResource(lan ? R.drawable.tile_active : R.drawable.tile);
        btnTs.setBackgroundResource(!lan ? R.drawable.tile_active : R.drawable.tile);
    }

    @Override
    public void onBackPressed() {
        if (web != null && findViewById(R.id.btn_back) != null) {
            showHome();
        } else {
            super.onBackPressed();
        }
    }
}
