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

public class UpdateBarangActivity extends AppCompatActivity {

    public static final String EXTRA_BARANG = "EXTRA_BARANG";

    private TextInputEditText etUpdateNama, etUpdateHarga, etUpdateStok;
    private BarangViewModel barangViewModel;
    private Barang selectedBarang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_barang);

        MaterialToolbar toolbar = findViewById(R.id.toolbarForm);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        etUpdateNama = findViewById(R.id.etNamaBarang);
        etUpdateHarga = findViewById(R.id.etHargaBarang);
        etUpdateStok = findViewById(R.id.etStokBarang);
        Button btnUpdate = findViewById(R.id.btnSubmitBarang);

        barangViewModel = new ViewModelProvider(this).get(BarangViewModel.class);

        if (getIntent().hasExtra(EXTRA_BARANG)) {
            selectedBarang = (Barang) getIntent().getSerializableExtra(EXTRA_BARANG);
            if (selectedBarang != null) {
                populateForm(selectedBarang);
            }
        } else {
            Toast.makeText(this, "Data barang tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (btnUpdate != null) {
            btnUpdate.setOnClickListener(v -> updateBarang());
        }
    }

    private void populateForm(Barang barang) {
        if (etUpdateNama != null) etUpdateNama.setText(barang.getNamaBarang());
        if (etUpdateHarga != null) {
            if (barang.getHarga() == (long) barang.getHarga()) {
                etUpdateHarga.setText(String.valueOf((long) barang.getHarga()));
            } else {
                etUpdateHarga.setText(String.valueOf(barang.getHarga()));
            }
        }
        if (etUpdateStok != null) etUpdateStok.setText(String.valueOf(barang.getStok()));
    }

    private void updateBarang() {
        String nama = etUpdateNama.getText() != null ? etUpdateNama.getText().toString().trim() : "";
        String strHarga = etUpdateHarga.getText() != null ? etUpdateHarga.getText().toString().trim() : "";
        String strStok = etUpdateStok.getText() != null ? etUpdateStok.getText().toString().trim() : "";

        if (TextUtils.isEmpty(nama)) {
            etUpdateNama.setError("Nama barang tidak boleh kosong");
            etUpdateNama.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(strHarga)) {
            etUpdateHarga.setError("Harga barang tidak boleh kosong");
            etUpdateHarga.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(strStok)) {
            etUpdateStok.setError("Stok barang tidak boleh kosong");
            etUpdateStok.requestFocus();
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

        selectedBarang.setNamaBarang(nama);
        selectedBarang.setHarga(harga);
        selectedBarang.setStok(stok);

        barangViewModel.update(selectedBarang);

        Toast.makeText(this, "Data barang berhasil diperbarui", Toast.LENGTH_SHORT).show();
        finish();
    }
}