package com.example.n150control;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ToggleButton;

public class MainActivity extends Activity {
    private ToggleButton mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("N 150");
        setContentView(R.layout.activity_main);
        mode = findViewById(R.id.toggle_mode);
        mode.setChecked(true);

        findViewById(R.id.btn_umbrel).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl(isLan() ? "http://192.168.31.138/" : "http://100.117.216.3/");
            }
        });
        findViewById(R.id.btn_site).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl(isLan() ? "http://192.168.31.138:8090/" : "https://n150.tailc642c9.ts.net:8091/");
            }
        });
        findViewById(R.id.btn_printer).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl(isLan() ? "http://192.168.31.138:8090/printer.html"
                                : "https://n150.tailc642c9.ts.net:8091/printer.html");
            }
        });
    }

    private boolean isLan() {
        return mode != null && mode.isChecked();
    }

    private void openUrl(String url) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }
}
