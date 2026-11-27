package com.rianda.datamahasiswa;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private static final String TAG = "DetailActivity";
    private TextView tvNamaResult, tvNimResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        tvNamaResult = findViewById(R.id.tvNamaResult);
        tvNimResult = findViewById(R.id.tvNimResult);

        if (getIntent() != null) {
            String nama = getIntent().getStringExtra("NAMA_EXTRA");
            String nim = getIntent().getStringExtra("NIM_EXTRA");
            String kelas = getIntent().getStringExtra("KELAS_EXTRA");

            tvNamaResult.setText(getString(R.string.result_nama, nama));
            tvNimResult.setText("NIM: " + nim + "  |  Kelas: " + kelas);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: DetailActivity started");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: DetailActivity resumed");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: DetailActivity paused");
    }
}
