package com.example.voltcalc;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public abstract class BaseActivity extends AppCompatActivity {

    TextView navHome;
    TextView navHistory;
    TextView navAbout;

    protected void setupNav(int selected) {
        applySystemBarPadding();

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

    private void applySystemBarPadding() {
        View rootView = findViewById(android.R.id.content);
        if (rootView == null) {
            return;
        }

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void openPage(Class<?> target) {

        Intent intent = new Intent(this, target);
        startActivity(intent);
        finish();
        overridePendingTransition(0, 0);
    }
}
