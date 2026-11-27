package com.rianda.teh_kota.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.rianda.teh_kota.R;
import com.rianda.teh_kota.data.database.AppDatabase;
import com.rianda.teh_kota.data.entity.UserEntity;
import com.rianda.teh_kota.util.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY_MS = 1800; // 1.8 detik

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Pre-initialize Database
        AppDatabase.getInstance(getApplicationContext());

        // Navigasi setelah delay
        new Handler(Looper.getMainLooper()).postDelayed(this::checkSessionAndNavigate, SPLASH_DELAY_MS);
    }

    private void checkSessionAndNavigate() {
        if (isFinishing() || isDestroyed()) return;

        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            UserEntity user = sessionManager.getCurrentUser();
            if (user != null && "Owner".equalsIgnoreCase(user.getRole())) {
                startActivity(new Intent(SplashActivity.this, OwnerActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, KasirActivity.class));
            }
        } else {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
        }

        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
