package com.rianda.cleanarchitecture;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

import com.rianda.cleanarchitecture.model.Barang;
import com.rianda.cleanarchitecture.viewmodel.BarangViewModel;

public class TambahBarangActivity extends AppCompatActivity {

    private TextInputEditText etNamaBarang, etHargaBarang, etStokBarang;
    private BarangViewModel barangViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_barang);

        MaterialToolbar toolbar = findViewById(R.id.toolbarForm);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        etNamaBarang = findViewById(R.id.etNamaBarang);
        etHargaBarang = findViewById(R.id.etHargaBarang);
        etStokBarang = findViewById(R.id.etStokBarang);
        Button btnSimpan = findViewById(R.id.btnSubmitBarang);

        barangViewModel = new ViewModelProvider(this).get(BarangViewModel.class);

        if (btnSimpan != null) {
            btnSimpan.setOnClickListener(v -> simpanBarang());
        }
    }

    private void simpanBarang() {
        String nama = etNamaBarang.getText() != null ? etNamaBarang.getText().toString().trim() : "";
        String strHarga = etHargaBarang.getText() != null ? etHargaBarang.getText().toString().trim() : "";
        String strStok = etStokBarang.getText() != null ? etStokBarang.getText().toString().trim() : "";

        if (TextUtils.isEmpty(nama)) {
            etNamaBarang.setError("Nama barang tidak boleh kosong");
            etNamaBarang.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(strHarga)) {
            etHargaBarang.setError("Harga barang tidak boleh kosong");
            etHargaBarang.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(strStok)) {
            etStokBarang.setError("Stok barang tidak boleh kosong");
            etStokBarang.requestFocus();
            return;
        }

        double harga;
        int stok;

        try {
            harga = Double.parseDouble(strHarga);
            stok = Integer.parseInt(strStok);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Format harga atau stok tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        Barang barangBaru = new Barang(nama, harga, stok);
        barangViewModel.insert(barangBaru);

        Toast.makeText(this, "Barang berhasil ditambahkan", Toast.LENGTH_SHORT).show();
        finish();
    }
}