package com.rianda.mtani;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MonitoringBudidayaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monitoring_budidaya);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        findViewById(R.id.btn_laporan_harian).setOnClickListener(v -> 
            Toast.makeText(this, "Membuka Form Laporan Harian RMU", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btn_agenda_tanam).setOnClickListener(v -> 
            Toast.makeText(this, "Membuka Kalender Agenda Tanam", Toast.LENGTH_SHORT).show()
        );

        // Alert Action
        findViewById(R.id.layout_monitoring_root).postDelayed(() -> {
            // Logic for risky farmer click could go here
        }, 100);
    }
}
