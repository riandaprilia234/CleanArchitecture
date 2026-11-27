package com.rianda.teh_kota.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.rianda.teh_kota.R;
import com.rianda.teh_kota.util.FormatHelper;
import com.rianda.teh_kota.viewmodel.OwnerViewModel;

public class DisplayAntreanActivity extends AppCompatActivity {

    private OwnerViewModel ownerViewModel;
    private TextView tvLiveClock;
    private TextView tvEstimasiTunggu;
    private TextView tvSisaAntreanCount;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timeRunnable = new Runnable() {
        @Override
        public void run() {
            if (tvLiveClock != null) {
                tvLiveClock.setText(FormatHelper.formatTimeOnly(System.currentTimeMillis()));
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_display_antrean);

        View mainView = findViewById(android.R.id.content);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(0, systemBars.top, 0, 0);
                return insets;
            });
        }

        ownerViewModel = new ViewModelProvider(this).get(OwnerViewModel.class);

        tvLiveClock = findViewById(R.id.tvLiveClock);
        tvEstimasiTunggu = findViewById(R.id.tvEstimasiTunggu);
        tvSisaAntreanCount = findViewById(R.id.tvSisaAntreanCount);

        handler.post(timeRunnable);

        setupAntreanObserver();
    }

    private void setupAntreanObserver() {
        ownerViewModel.getTransaksiCount().observe(this, count -> {
            int totalTrx = count != null ? count : 0;
            int estimasiMenit = Math.max(2, totalTrx * 2);
            if (tvEstimasiTunggu != null) {
                tvEstimasiTunggu.setText("⏱️ Estimasi Waktu Tunggu: ~" + estimasiMenit + " Menit");
            }
            if (tvSisaAntreanCount != null) {
                tvSisaAntreanCount.setText("Sisa " + totalTrx + " Antrean Aktif");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(timeRunnable);
    }
}
