package com.example.voltcalc;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    // 1. Declare navigation View objects at class level
    TextView navHome, navHistory, navAbout;

    protected void setupNav(final int selected) {
        // 2. Assign View objects using findViewById
        navHome = findViewById(R.id.nav_home);
        navHistory = findViewById(R.id.nav_history);
        navAbout = findViewById(R.id.nav_about);

        // 3. Attach standard OnClickListeners
        navHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openPage(MainActivity.class, selected, R.id.nav_home);
            }
        });

        navHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openPage(HistoryActivity.class, selected, R.id.nav_history);
            }
        });

        navAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openPage(AboutActivity.class, selected, R.id.nav_about);
            }
        });
    }

    private void openPage(Class<?> target, int selected, int clicked) {
        if (selected == clicked) {
            return;
        }

        Intent intent = new Intent(BaseActivity.this, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
        finish();
    }
}