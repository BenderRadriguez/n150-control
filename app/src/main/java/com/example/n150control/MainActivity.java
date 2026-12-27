package com.example.n150control;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    private boolean useTailscale = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("N 150");
        setContentView(R.layout.activity_main);
        final TextView status = findViewById(R.id.status);
        final Button btnUmbrel = findViewById(R.id.btn_umbrel);
        final Button btnSite = findViewById(R.id.btn_site);
        btnUmbrel.setEnabled(false);
        btnSite.setEnabled(false);

        boolean lanOk = reachable("http://192.168.31.138:8090/api/health", 1200);
        boolean tsOk = reachable("https://n150.tailc642c9.ts.net:8091/api/health", 2000);
        useTailscale = !lanOk && tsOk;
        status.setText(lanOk ? "Локальная сеть"
                : (tsOk ? "Tailscale" : "Нет связи с сервером"));
        btnUmbrel.setEnabled(lanOk || tsOk);
        btnSite.setEnabled(lanOk || tsOk);

        btnUmbrel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl(useTailscale ? "http://100.117.216.3/" : "http://192.168.31.138/");
            }
        });
        btnSite.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl(useTailscale ? "https://n150.tailc642c9.ts.net:8091/" : "http://192.168.31.138:8090/");
            }
        });
    }

    private void openUrl(String url) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private boolean reachable(String url, int timeoutMs) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            return code >= 200 && code < 400;
        } catch (Exception e) {
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
