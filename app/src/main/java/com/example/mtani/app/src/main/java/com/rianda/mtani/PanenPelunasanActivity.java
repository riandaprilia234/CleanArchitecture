package com.rianda.mtani;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.tabs.TabLayout;

public class PanenPelunasanActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panen_pelunasan);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TabLayout tabLayout = findViewById(R.id.tab_layout_panen);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Toast.makeText(PanenPelunasanActivity.this, "Halaman: " + tab.getText(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        findViewById(R.id.btn_submit_panen).setOnClickListener(v -> 
            Toast.makeText(this, "Hasil panen berhasil disimpan dan menunggu validasi", Toast.LENGTH_LONG).show()
        );

        findViewById(R.id.btn_warehouse).setOnClickListener(v -> 
            Toast.makeText(this, "Membuka Form Warehouse & Lot Number", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btn_ajukan_klaim).setOnClickListener(v -> 
            Toast.makeText(this, "Membuka Form Klaim Asuransi (Multi-step)", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btn_export_pelunasan).setOnClickListener(v -> 
            Toast.makeText(this, "Laporan Pelunasan berhasil diekspor ke PDF", Toast.LENGTH_SHORT).show()
        );
    }
}
