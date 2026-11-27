package com.rianda.sqlite;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText k, n, s_view, h; // s_view untuk satuan, h untuk harga
    private Button s, t; // s untuk simpan, t untuk tampil
    private TextView tvHasil;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi View
        k = findViewById(R.id.et_kode);
        n = findViewById(R.id.et_nama);
        s_view = findViewById(R.id.et_satuan);
        h = findViewById(R.id.et_harga);
        s = findViewById(R.id.btn_simpan);
        t = findViewById(R.id.btn_tampil);
        tvHasil = findViewById(R.id.tv_hasil);

        dbHelper = new DatabaseHelper(this);

        // Button Save (Kiri)
        s.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String kode = k.getText().toString();
                String nama = n.getText().toString();
                String satuan = s_view.getText().toString();
                String harga = h.getText().toString();

                if (kode.isEmpty() || nama.isEmpty() || satuan.isEmpty() || harga.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Harap isi semua data", Toast.LENGTH_SHORT).show();
                } else {
                    Karyawan kry = new Karyawan(kode, nama, satuan, harga);
                    dbHelper.tambahKaryawan(kry);
                    Log.d("Hasil", "Simpan: " + nama + " (" + satuan + ") - " + harga);
                    Toast.makeText(MainActivity.this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show();
                    
                    // Kosongkan input setelah simpan
                    k.setText("");
                    n.setText("");
                    s_view.setText("");
                    h.setText("");
                }
            }
        });

        // Button Tampil (Kanan)
        t.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<Karyawan> y = dbHelper.tampilKaryawan();
                for (Karyawan x : y) {
                    Log.d("Hasil", "Kode: " + x.getKode());
                    Log.d("Hasil", "Nama: " + x.getNama());
                    Log.d("Hasil", "Satuan: " + x.getSatuan());
                    Log.d("Hasil", "Harga: " + x.getHarga());
                }
                tampilkanData();
            }
        });
    }

    private void tampilkanData() {
        List<Karyawan> list = dbHelper.tampilKaryawan();
        StringBuilder sb = new StringBuilder();
        if (list.isEmpty()) {
            tvHasil.setText("Data Kosong");
        } else {
            for (Karyawan item : list) {
                sb.append(item.getKode())
                  .append(" - ")
                  .append(item.getNama())
                  .append(" (")
                  .append(item.getSatuan())
                  .append(") @")
                  .append(item.getHarga())
                  .append("\n");
            }
            tvHasil.setText(sb.toString());
        }
    }
}
