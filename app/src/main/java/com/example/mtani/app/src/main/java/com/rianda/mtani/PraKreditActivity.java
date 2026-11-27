package com.rianda.mtani;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.tabs.TabLayout;

public class PraKreditActivity extends AppCompatActivity {

    private TextView badgeStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pra_kredit);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        badgeStatus = findViewById(R.id.badge_status);
        TabLayout tabLayout = findViewById(R.id.tab_layout);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Toast.makeText(PraKreditActivity.this, "Pindah ke Tab: " + tab.getText(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        findViewById(R.id.btn_kirim_verifikasi).setOnClickListener(v -> 
            Toast.makeText(this, "Dokumen dikirim ke Head Office", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btn_approve).setOnClickListener(v -> {
            badgeStatus.setText("APPROVED");
            badgeStatus.setTextColor(getResources().getColor(android.R.color.white));
            badgeStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.holo_green_dark)));
            Toast.makeText(this, "Keputusan: APPROVED. RMU akan menerima notifikasi.", Toast.LENGTH_LONG).show();
        });

        findViewById(R.id.btn_reject).setOnClickListener(v -> showRejectDialog());
    }

    private void showRejectDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Alasan Penolakan");

        View viewInflated = LayoutInflater.from(this).inflate(android.R.layout.select_dialog_item, null);
        final EditText input = new EditText(this);
        input.setHint("Masukkan alasan penolakan...");
        builder.setView(input);

        builder.setPositiveButton("Kirim", (dialog, which) -> {
            String reason = input.getText().toString();
            if (reason.isEmpty()) {
                Toast.makeText(this, "Alasan wajib diisi!", Toast.LENGTH_SHORT).show();
            } else {
                badgeStatus.setText("REJECTED");
                badgeStatus.setTextColor(getResources().getColor(android.R.color.white));
                badgeStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.holo_red_dark)));
                Toast.makeText(this, "Keputusan: REJECTED. Alasan: " + reason, Toast.LENGTH_LONG).show();
            }
        });
        builder.setNegativeButton("Batal", (dialog, which) -> dialog.cancel());

        builder.show();
    }
}
