package com.rianda.mtani;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Objects;

public class RegistrasiPetaniActivity extends AppCompatActivity {

    private TextInputLayout tilNik;
    private TextInputEditText etNik, etNama, etTempatLahir, etTglLahir, etAlamat, etNomorHp, etLuasLahan;
    private AutoCompleteTextView acSatuan, acKomoditas;
    private TextView tvStatusData;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrasi_petani);

        db = AppDatabase.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize Views
        tilNik = findViewById(R.id.til_nik);
        etNik = findViewById(R.id.et_nik);
        etNama = findViewById(R.id.et_nama_petani);
        etTempatLahir = findViewById(R.id.et_tempat_lahir);
        etTglLahir = findViewById(R.id.et_tgl_lahir);
        etAlamat = findViewById(R.id.et_alamat);
        etNomorHp = findViewById(R.id.et_nomor_hp);
        etLuasLahan = findViewById(R.id.et_luas_lahan);
        acSatuan = findViewById(R.id.ac_satuan);
        acKomoditas = findViewById(R.id.ac_komoditas);
        tvStatusData = findViewById(R.id.tv_status_data);

        updateFarmerListStatus();

        // Mocking Auto-fill for NIK
        tilNik.setEndIconOnClickListener(v -> {
            String nik = Objects.requireNonNull(etNik.getText()).toString();
            if (nik.length() == 16) {
                // Check if already in local database
                Petani existing = db.petaniDao().getPetaniByNik(nik);
                if (existing != null) {
                    fillForm(existing);
                    Toast.makeText(this, "Data ditemukan di database lokal", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Mencari data NIK: " + nik, Toast.LENGTH_SHORT).show();
                    if (nik.startsWith("123")) {
                        etNama.setText("Budi Santoso");
                    } else {
                        Toast.makeText(this, "Data NIK tidak ditemukan", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                etNik.setError("NIK harus 16 digit");
            }
        });

        // Setup Dropdowns
        String[] komoditas = {"Padi", "Jagung", "Kedelai", "Tebu", "Kopi"};
        acKomoditas.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, komoditas));
        
        String[] satuan = {"Hektar", "Are"};
        acSatuan.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, satuan));

        findViewById(R.id.btn_submit).setOnClickListener(v -> {
            saveDataToLocal();
            Toast.makeText(this, "Data berhasil disubmit & disimpan lokal", Toast.LENGTH_LONG).show();
            finish();
        });

        findViewById(R.id.btn_draft).setOnClickListener(v -> {
            saveDataToLocal();
            Toast.makeText(this, "Draft berhasil disimpan di database lokal", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateFarmerListStatus() {
        int count = db.petaniDao().getAllPetani().size();
        if (count > 0) {
            tvStatusData.setText("Terdapat " + count + " data petani di database lokal.");
            tvStatusData.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        }
    }

    private void saveDataToLocal() {
        String nik = Objects.requireNonNull(etNik.getText()).toString();
        String nama = Objects.requireNonNull(etNama.getText()).toString();
        
        if (nik.isEmpty() || nama.isEmpty()) {
            Toast.makeText(this, "NIK dan Nama wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        Petani petani = new Petani(
                nik,
                nama,
                Objects.requireNonNull(etTempatLahir.getText()).toString(),
                Objects.requireNonNull(etTglLahir.getText()).toString(),
                Objects.requireNonNull(etAlamat.getText()).toString(),
                Objects.requireNonNull(etNomorHp.getText()).toString(),
                Objects.requireNonNull(etLuasLahan.getText()).toString(),
                acSatuan.getText().toString(),
                acKomoditas.getText().toString()
        );

        // Save to Room
        db.petaniDao().insert(petani);
        updateFarmerListStatus();
    }

    private void fillForm(Petani p) {
        etNik.setText(p.nik);
        etNama.setText(p.nama);
        etTempatLahir.setText(p.tempatLahir);
        etTglLahir.setText(p.tglLahir);
        etAlamat.setText(p.alamat);
        etNomorHp.setText(p.nomorHp);
        etLuasLahan.setText(p.luasLahan);
        acSatuan.setText(p.satuan, false);
        acKomoditas.setText(p.komoditas, false);
    }
}
