package com.example.n150control;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("N 150");
        setContentView(R.layout.activity_main);
        findViewById(R.id.status).setVisibility(View.GONE);

        findViewById(R.id.btn_umbrel).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl("http://192.168.31.138/");
            }
        });
        findViewById(R.id.btn_site).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                openUrl("http://192.168.31.138:8090/");
            }
        });
    }

    private void openUrl(String url) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }
}
