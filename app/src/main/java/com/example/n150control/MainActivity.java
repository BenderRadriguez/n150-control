package com.example.n150control;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class MainActivity extends Activity {
    private Button btnLan, btnTs;
    private boolean lan = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("N 150");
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
                openUrl(lan ? "http://192.168.31.138/" : "http://100.117.216.3/");
            }
        });
        findViewById(R.id.btn_site).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl(lan ? "http://192.168.31.138:8090/" : "https://n150.tailc642c9.ts.net:8091/");
            }
        });
        findViewById(R.id.btn_printer).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl(lan ? "http://192.168.31.99/" : "https://n150.tailc642c9.ts.net:7443/");
            }
        });
    }

    private void updateMode() {
        btnLan.setBackgroundColor(Color.parseColor(lan ? "#3A8FC1" : "#1B2B4A"));
        btnTs.setBackgroundColor(Color.parseColor(!lan ? "#3A8FC1" : "#1B2B4A"));
    }

    private void openUrl(String url) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }
}
