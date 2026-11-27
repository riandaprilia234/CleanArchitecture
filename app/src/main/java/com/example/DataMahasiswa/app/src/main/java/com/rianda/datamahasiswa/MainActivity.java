package com.rianda.datamahasiswa;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import com.rianda.datamahasiswa.database.AppDatabase;
import com.rianda.datamahasiswa.model.Mahasiswa;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText etNama, etNim, etKelas;
    private Button btnLihatDaftar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNama = findViewById(R.id.etNama);
        etNim = findViewById(R.id.etNim);
        etKelas = findViewById(R.id.etKelas);
        Button btnKirim = findViewById(R.id.btnKirim);
        btnLihatDaftar = findViewById(R.id.btnLihatDaftar);

        btnKirim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nama = etNama.getText().toString().trim();
                String nim = etNim.getText().toString().trim();
                String kelas = etKelas.getText().toString().trim();

                if (nama.isEmpty() || nim.isEmpty() || kelas.isEmpty()) return;

                Mahasiswa mahasiswa = new Mahasiswa(nama, nim, kelas);

                // Simpan ke Room di background thread (Tugas poin 6)
                Executors.newSingleThreadExecutor().execute(() -> {
                    AppDatabase.getInstance(getApplicationContext())
                            .mahasiswaDao().insert(mahasiswa);
                });

                Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                intent.putExtra("NAMA_EXTRA", nama);
                intent.putExtra("NIM_EXTRA", nim);
                intent.putExtra("KELAS_EXTRA", kelas);
                startActivity(intent);
            }
        });

        btnLihatDaftar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ListActivity.class));
            }
        });
    }
}
