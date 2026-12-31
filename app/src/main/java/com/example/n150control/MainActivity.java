package com.example.n150control;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;

public class MainActivity extends Activity {
    private Button btnLan, btnTs;
    private boolean lan = true;
    private boolean camLan = true;
    private WebView web;
    private boolean inCam = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("N 150");
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        CookieManager.getInstance().setAcceptCookie(true);
        showHome();
    }

    private void showHome() {
        web = null;
        inCam = false;
        setContentView(R.layout.activity_main);
        btnLan = findViewById(R.id.btn_lan);
        btnTs = findViewById(R.id.btn_ts);
        updateMode(btnLan, btnTs, lan);

        btnLan.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { lan = true; updateMode(btnLan, btnTs, lan); }
        });
        btnTs.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { lan = false; updateMode(btnLan, btnTs, lan); }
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
        findViewById(R.id.btn_cameras).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showCameras(); }
        });
    }

    private void showCameras() {
        web = null;
        inCam = true;
        setContentView(R.layout.activity_cameras);
        final Button cLan = findViewById(R.id.cam_lan);
        final Button cTs = findViewById(R.id.cam_ts);
        camLan = lan;
        updateMode(cLan, cTs, camLan);

        cLan.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { camLan = true; updateMode(cLan, cTs, camLan); }
        });
        cTs.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { camLan = false; updateMode(cLan, cTs, camLan); }
        });
        findViewById(R.id.btn_cam_back).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showHome(); }
        });
        View.OnClickListener cam = new View.OnClickListener() {
            @Override public void onClick(View v) {
                openInApp(camLan ? "http://192.168.31.138:8554/view"
                                : "https://n150.tailc642c9.ts.net:8444/");
            }
        };
        findViewById(R.id.btn_cam_home).setOnClickListener(cam);
        findViewById(R.id.btn_cam_street).setOnClickListener(cam);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void openInApp(String url) {
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadsImagesAutomatically(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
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
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsConfirm(WebView view, String url, String message, final JsResult result) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("N 150")
                        .setMessage(message)
                        .setPositiveButton("OK", (dialog, which) -> result.confirm())
                        .setNegativeButton("Отмена", (dialog, which) -> result.cancel())
                        .setOnCancelListener(dialog -> result.cancel())
                        .show();
                return true;
            }
            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("N 150")
                        .setMessage(message)
                        .setPositiveButton("OK", (dialog, which) -> result.confirm())
                        .setOnCancelListener(dialog -> result.confirm())
                        .show();
                return true;
            }
        });
        web.loadUrl(url);
        setContentView(web);
    }

    private void updateMode(Button a, Button b, boolean first) {
        a.setBackgroundResource(first ? R.drawable.tile_active : R.drawable.tile);
        b.setBackgroundResource(!first ? R.drawable.tile_active : R.drawable.tile);
    }

    @Override
    public void onBackPressed() {
        if (web != null) {
            if (inCam) showCameras(); else showHome();
        } else {
            super.onBackPressed();
        }
    }
}
