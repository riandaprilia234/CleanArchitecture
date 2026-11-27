package com.rianda.mtani;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.tabs.TabLayout;

public class PembayaranActivity extends AppCompatActivity {

    private TextView badgeApiStatus;
    private EditText etPenerima, etNominal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pembayaran);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        badgeApiStatus = findViewById(R.id.badge_api_status);
        etPenerima = findViewById(R.id.et_penerima);
        etNominal = findViewById(R.id.et_nominal);
        TabLayout tabLayout = findViewById(R.id.tab_layout_pembayaran);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Toast.makeText(PembayaranActivity.this, "Mode: " + tab.getText(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        findViewById(R.id.btn_submit_si).setOnClickListener(v -> showConfirmationDialog());

        findViewById(R.id.btn_retry_failed).setOnClickListener(v -> 
            Toast.makeText(this, "Mencoba ulang transaksi gagal via API BNI...", Toast.LENGTH_LONG).show()
        );

        findViewById(R.id.btn_export_laporan).setOnClickListener(v -> 
            Toast.makeText(this, "Laporan Transaksi dieksport ke PDF", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btn_upload_bukti).setOnClickListener(v -> 
            Toast.makeText(this, "Membuka kamera/galeri untuk Bukti Transfer", Toast.LENGTH_SHORT).show()
        );

        // Simulation of real-time API check
        badgeApiStatus.setOnClickListener(v -> {
            if (badgeApiStatus.getText().toString().contains("CONNECTED")) {
                badgeApiStatus.setText("API DISCONNECTED");
                badgeApiStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.holo_red_light)));
                badgeApiStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                badgeApiStatus.setText("API CONNECTED");
                badgeApiStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.holo_green_light)));
                badgeApiStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            }
        });
    }

    private void showConfirmationDialog() {
        String penerima = etPenerima.getText().toString();
        String nominal = etNominal.getText().toString();

        if (penerima.isEmpty() || nominal.isEmpty()) {
            Toast.makeText(this, "Harap lengkapi data SI", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Konfirmasi Pembayaran");
        builder.setMessage("Kirim dana ke: " + penerima + "\nNominal: Rp " + nominal + "\n\nApakah data sudah benar?");

        builder.setPositiveButton("Ya, Kirim", (dialog, which) -> {
            Toast.makeText(this, "Instruksi terkirim ke One Gate Payment BNI", Toast.LENGTH_LONG).show();
            finish();
        });
        builder.setNegativeButton("Cek Kembali", (dialog, which) -> dialog.dismiss());

        builder.show();
    }
}
