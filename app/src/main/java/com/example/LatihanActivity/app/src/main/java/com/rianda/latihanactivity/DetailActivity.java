package com.rianda.latihanactivity;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity  extends AppCompatActivity {
    private static final String TAG = "DetailActivity";
    private TextView tvDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        tvDetail = findViewById(R.id.tvDetail);
        
        String nama = getIntent().getStringExtra("nama");
        tvDetail.setText("Halo, " + nama + "! Data berhasil diterima.");
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() dipanggil");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() dipanggil");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() dipanggil");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() dipanggil");
    }
}
