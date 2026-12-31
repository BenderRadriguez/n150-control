package com.example.n150control;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncTask;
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
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String PREFS = "n150";
    private static final String VER = "v20";
    private Button btnLan, btnTs;
    private boolean lan = true, camLan = true, inCam = false;
    private WebView web;
    private String cookie = "";
    private TextView statusVpn, statusSys;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("N 150");
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        SharedPreferences p = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        lan = p.getBoolean("lan", true);
        camLan = p.getBoolean("cam_lan", true);
        cookie = p.getString("cookie", "");
        CookieManager.getInstance().setAcceptCookie(true);
        if (!cookie.isEmpty()) CookieManager.getInstance().setCookie("192.168.31.138", cookie);
        showHome();
        if (cookie.isEmpty()) new LoginTask().execute();
        else new StatusTask().execute();
    }

    private void savePref(String key, boolean val) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(key, val).apply();
    }

    private String base() { return lan ? "http://192.168.31.138:8090" : "https://n150.tailc642c9.ts.net:8091"; }

    private HttpURLConnection open(String url, String method, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(5000);
        c.setReadTimeout(8000);
        c.setInstanceFollowRedirects(false);
        if (cookie != null && !cookie.isEmpty()) c.setRequestProperty("Cookie", cookie);
        if (body != null) {
            c.setRequestProperty("Content-Type", "application/json");
            c.setDoOutput(true);
            OutputStream os = c.getOutputStream();
            os.write(body.getBytes(StandardCharsets.UTF_8));
            os.close();
        }
        return c;
    }

    private String read(HttpURLConnection c) throws Exception {
        BufferedReader r = new BufferedReader(new InputStreamReader(
                c.getResponseCode() < 400 ? c.getInputStream() : c.getErrorStream(),
                StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        r.close();
        String set = c.getHeaderField("Set-Cookie");
        if (set != null && set.contains("vpn_guide=")) {
            cookie = set.split(";")[0];
            getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("cookie", cookie).apply();
            CookieManager.getInstance().setCookie("192.168.31.138", cookie);
        }
        c.disconnect();
        return sb.toString();
    }

    private class LoginTask extends AsyncTask<Void, Void, Boolean> {
        protected Boolean doInBackground(Void... v) {
            try { return read(open(base() + "/api/login", "POST", "{\"code\":\"180888\"}")).contains("\"ok\": true"); }
            catch (Exception e) { return false; }
        }
        protected void onPostExecute(Boolean ok) { new StatusTask().execute(); }
    }

    private class StatusTask extends AsyncTask<Void, Void, String[]> {
        protected String[] doInBackground(Void... v) {
            String vpn = "VPN —", sys = "CPU — · RAM — · DISK —";
            try {
                JSONObject j = new JSONObject(read(open(base() + "/api/vpn", "GET", null)));
                if (j.optBoolean("ok")) {
                    String node = j.optString("current", "—");
                    if (node.length() > 34) node = node.substring(0, 34);
                    vpn = j.optString("mode", "?") + " · " + node;
                }
            } catch (Exception e) { vpn = getString(R.string.status_offline); }
            try {
                JSONObject s = new JSONObject(read(open(base() + "/api/system", "GET", null)));
                if (s.optBoolean("ok")) {
                    double cpu = s.optDouble("cpu", 0);
                    JSONObject mem = s.optJSONObject("mem");
                    JSONObject disk = s.optJSONObject("disk");
                    int mp = mem != null ? (int) mem.optDouble("percent", 0) : 0;
                    int dp = disk != null ? (int) disk.optDouble("percent", 0) : 0;
                    sys = "CPU " + (int) cpu + "% · RAM " + mp + "% · DISK " + dp + "%";
                }
            } catch (Exception ignored) {}
            return new String[]{vpn, sys};
        }
        protected void onPostExecute(String[] r) {
            if (statusVpn != null) statusVpn.setText(r[0]);
            if (statusSys != null) statusSys.setText(r[1]);
        }
    }

    private class ActionTask extends AsyncTask<String, Void, String> {
        protected String doInBackground(String... a) {
            try {
                String res = read(open(base() + a[0], a[1].equals("POST") ? "POST" : "GET", a.length > 2 ? a[2] : null));
                if (a[0].equals("/api/exit")) {
                    JSONObject j = new JSONObject(res);
                    return j.optString("country", "?") + " · " + j.optString("ip", "?") + " · " + j.optString("city", "");
                }
                return res.length() > 100 ? res.substring(0, 100) : res;
            } catch (Exception e) { return "error: " + e.getMessage(); }
        }
        protected void onPostExecute(String res) {
            Toast.makeText(MainActivity.this, res, Toast.LENGTH_LONG).show();
            new StatusTask().execute();
            if (findViewById(R.id.nodes_list) != null) new NodesTask().execute();
        }
    }

    private class NodesTask extends AsyncTask<Void, Void, String> {
        protected String doInBackground(Void... v) {
            try { return read(open(base() + "/api/vpn", "GET", null)); }
            catch (Exception e) { return ""; }
        }
        protected void onPostExecute(String raw) {
            final TextView info = findViewById(R.id.nodes_info);
            final LinearLayout list = findViewById(R.id.nodes_list);
            if (info == null || list == null) return;
            try {
                JSONObject j = new JSONObject(raw);
                JSONArray sels = j.getJSONArray("selectors");
                JSONArray all = null;
                for (int i = 0; i < sels.length(); i++) {
                    JSONObject s = sels.getJSONObject(i);
                    if ("VPN".equals(s.optString("name"))) { all = s.getJSONArray("all"); break; }
                }
                if (all == null) { info.setText("Нет списка нод"); return; }
                info.setText("Текущий: " + j.optString("current", "—"));
                list.removeAllViews();
                for (int i = 0; i < all.length(); i++) {
                    final String nm = all.getString(i);
                    Button b = new Button(MainActivity.this);
                    b.setText(nm);
                    b.setAllCaps(false);
                    b.setTextSize(13);
                    b.setBackgroundResource(R.drawable.tile);
                    b.setTextColor(0xFFEDF3FF);
                    b.setOnClickListener(v -> new AlertDialog.Builder(MainActivity.this)
                            .setTitle("N 150").setMessage("Выбрать " + nm + "?")
                            .setPositiveButton("OK", (d, w) -> new ActionTask()
                                    .execute("/api/vpn/node", "POST", "{\"group\":\"VPN\",\"name\":\"" + nm + "\"}"))
                            .setNegativeButton("Отмена", null).show());
                    list.addView(b);
                }
            } catch (Exception e) { info.setText("Нет связи с сервером"); }
        }
    }

    private void showHome() {
        web = null;
        inCam = false;
        setContentView(R.layout.activity_main);
        statusVpn = findViewById(R.id.status_vpn);
        statusSys = findViewById(R.id.status_sys);
        ((TextView) findViewById(R.id.app_ver)).setText("N 150 " + VER);
        btnLan = findViewById(R.id.btn_lan);
        btnTs = findViewById(R.id.btn_ts);
        updateMode(btnLan, btnTs, lan);
        btnLan.setOnClickListener(v -> { lan = true; savePref("lan", true); updateMode(btnLan, btnTs, lan); new StatusTask().execute(); });
        btnTs.setOnClickListener(v -> { lan = false; savePref("lan", false); updateMode(btnLan, btnTs, lan); new StatusTask().execute(); });
        findViewById(R.id.btn_umbrel).setOnClickListener(v -> openInApp(lan ? "http://192.168.31.138/" : "http://100.117.216.3/"));
        findViewById(R.id.btn_site).setOnClickListener(v -> openInApp(base() + "/"));
        findViewById(R.id.btn_printer).setOnClickListener(v -> openInApp(lan ? "http://192.168.31.99/" : "https://n150.tailc642c9.ts.net:7443/"));
        findViewById(R.id.btn_cameras).setOnClickListener(v -> showCameras());
        findViewById(R.id.btn_node).setOnClickListener(v -> showNodes());
        findViewById(R.id.btn_vpn_toggle).setOnClickListener(v ->
            new AlertDialog.Builder(MainActivity.this).setTitle("N 150")
                .setMessage("VPN mode")
                .setPositiveButton("RULE (VPN on)", (d, w) -> new ActionTask().execute("/api/vpn/mode", "POST", "{\"mode\":\"rule\"}"))
                .setNegativeButton("DIRECT (VPN off)", (d, w) -> new ActionTask().execute("/api/vpn/mode", "POST", "{\"mode\":\"direct\"}"))
                .show());
        findViewById(R.id.btn_mihomo).setOnClickListener(v ->
            new AlertDialog.Builder(MainActivity.this).setTitle("N 150")
                .setMessage("Restart Mihomo?")
                .setPositiveButton("OK", (d, w) -> new ActionTask().execute("/api/lan-gw", "POST", "{}"))
                .setNegativeButton("Отмена", null).show());
        findViewById(R.id.btn_ip).setOnClickListener(v -> new ActionTask().execute("/api/exit", "GET"));
    }

    private void showNodes() {
        web = null;
        inCam = false;
        setContentView(R.layout.activity_nodes);
        findViewById(R.id.btn_nodes_back).setOnClickListener(v -> showHome());
        findViewById(R.id.btn_measure).setOnClickListener(v -> new ActionTask().execute("/api/ping-all", "POST", "{}"));
        new NodesTask().execute();
    }

    private void showCameras() {
        web = null;
        inCam = true;
        setContentView(R.layout.activity_cameras);
        final Button cLan = findViewById(R.id.cam_lan), cTs = findViewById(R.id.cam_ts);
        camLan = lan;
        updateMode(cLan, cTs, camLan);
        cLan.setOnClickListener(v -> { camLan = true; savePref("cam_lan", true); updateMode(cLan, cTs, camLan); });
        cTs.setOnClickListener(v -> { camLan = false; savePref("cam_lan", false); updateMode(cLan, cTs, camLan); });
        findViewById(R.id.btn_cam_back).setOnClickListener(v -> showHome());
        View.OnClickListener cam = v -> openInApp(camLan ? "http://192.168.31.138:8554/view" : "https://n150.tailc642c9.ts.net:8444/");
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
                if (request.isForMainFrame() && !retried[0]) { retried[0] = true; view.loadUrl(target); }
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onJsConfirm(WebView view, String url, String message, final JsResult result) {
                new AlertDialog.Builder(MainActivity.this).setTitle("N 150").setMessage(message)
                    .setPositiveButton("OK", (d, w) -> result.confirm())
                    .setNegativeButton("Отмена", (d, w) -> result.cancel())
                    .setOnCancelListener(d -> result.cancel()).show();
                return true;
            }
            @Override public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                new AlertDialog.Builder(MainActivity.this).setTitle("N 150").setMessage(message)
                    .setPositiveButton("OK", (d, w) -> result.confirm())
                    .setOnCancelListener(d -> result.confirm()).show();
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
        if (web != null) { if (inCam) showCameras(); else showHome(); }
        else super.onBackPressed();
    }
}
