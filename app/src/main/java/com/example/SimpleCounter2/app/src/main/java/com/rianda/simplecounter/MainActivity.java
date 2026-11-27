package com.rianda.simplecounter;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // 1. Inisialisasi variabel untuk menyimpan nilai angka counter (nilai awal = 0)
    private int counter = 0;

    // Deklarasi variabel komponen UI
    private TextView tvCounter;
    private Button btnTambah, btnKurang, btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Penanganan inset layar agar pas dengan tampilan Edge-to-Edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 2. Inisialisasi/menghubungkan variabel Java dengan elemen UI dari XML
        tvCounter = findViewById(R.id.tvCounter);
        btnTambah = findViewById(R.id.btnTambah);
        btnKurang = findViewById(R.id.btnKurang);
        btnReset = findViewById(R.id.btnReset);

        // Menampilkan nilai awal counter pada TextView saat aplikasi dijalankan
        updateCounterDisplay();

        // 3. Event listener untuk tombol "Tambah"
        // Saat diklik, nilai counter bertambah 1 dan tampilan teks diperbarui
        btnTambah.setOnClickListener(v -> {
            counter++;
            updateCounterDisplay();
        });

        // 4. Event listener untuk tombol "Kurang"
        // Saat diklik, nilai counter berkurang 1 dan tampilan teks diperbarui
        btnKurang.setOnClickListener(v -> {
            counter--;
            updateCounterDisplay();
        });

        // 5. Event listener untuk tombol "Reset"
        // Saat diklik, nilai counter kembali ke 0 dan tampilan teks diperbarui
        btnReset.setOnClickListener(v -> {
            counter = 0;
            updateCounterDisplay();
        });
    }

    /**
     * Method pembantu untuk memperbarui teks angka pada TextView tvCounter
     */
    private void updateCounterDisplay() {
        tvCounter.setText(String.valueOf(counter));
    }
}