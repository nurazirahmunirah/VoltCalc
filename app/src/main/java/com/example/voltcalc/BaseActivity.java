package com.example.voltcalc;

import android.content.Intent;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    TextView navHome;
    TextView navHistory;
    TextView navAbout;

    protected void setupNav(int selected) {

        navHome = findViewById(R.id.nav_home);
        navHistory = findViewById(R.id.nav_history);
        navAbout = findViewById(R.id.nav_about);

        if (navHome == null || navHistory == null || navAbout == null) {
            return;
        }

        navHome.setOnClickListener(v -> {
            if (selected != R.id.nav_home) {
                openPage(MainActivity.class);
            }
        });

        navHistory.setOnClickListener(v -> {
            if (selected != R.id.nav_history) {
                openPage(HistoryActivity.class);
            }
        });

        navAbout.setOnClickListener(v -> {
            if (selected != R.id.nav_about) {
                openPage(AboutActivity.class);
            }
        });
    }

    private void openPage(Class<?> target) {

        Intent intent = new Intent(this, target);
        startActivity(intent);
        finish();
        overridePendingTransition(0, 0);
    }
}
