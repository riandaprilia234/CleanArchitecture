package com.rianda.teh_kota;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.rianda.teh_kota.data.database.AppDatabase;
import com.rianda.teh_kota.data.entity.UserEntity;
import com.rianda.teh_kota.ui.KasirActivity;
import com.rianda.teh_kota.ui.LoginActivity;
import com.rianda.teh_kota.ui.OwnerActivity;
import com.rianda.teh_kota.util.SessionManager;

public class MainActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY_MS = 1500; // 1.5 detik splash screen

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Pre-initialize Room Database di thread terpisah saat Splash Screen
        AppDatabase.getInstance(getApplicationContext());

        // Delay singkat untuk memberikan efek Splash Screen intuitif
        new Handler(Looper.getMainLooper()).postDelayed(this::checkSessionAndNavigate, SPLASH_DELAY_MS);
    }

    private void checkSessionAndNavigate() {
        if (isFinishing() || isDestroyed()) return;

        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            UserEntity user = sessionManager.getCurrentUser();
            if (user != null && "Owner".equalsIgnoreCase(user.getRole())) {
                startActivity(new Intent(MainActivity.this, OwnerActivity.class));
            } else {
                startActivity(new Intent(MainActivity.this, KasirActivity.class));
            }
        } else {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
        }

        // Pindah activity dengan transisi halus
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
