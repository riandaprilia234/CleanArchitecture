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
import com.rianda.cleanarchitecture.viewmodel.TransaksiStokViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Form Stok Keluar.
 * Menerima objek Barang via Intent extras.
 * Input: No Nota, Tanggal, Keterangan, Jumlah Keluar.
 */
public class StokKeluarActivity extends AppCompatActivity {

    public static final String EXTRA_BARANG = "EXTRA_BARANG_STOK_KELUAR";

    private TextInputEditText etNoNota, etTanggal, etKeterangan, etJumlah;
    private TransaksiStokViewModel viewModel;
    private Barang barang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stok_keluar);

        MaterialToolbar toolbar = findViewById(R.id.toolbarStokKeluar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null)
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        etNoNota     = findViewById(R.id.etNoNotaKeluar);
        etTanggal    = findViewById(R.id.etTanggalKeluar);
        etKeterangan = findViewById(R.id.etKeteranganKeluar);
        etJumlah     = findViewById(R.id.etJumlahKeluar);
        Button btnSimpan = findViewById(R.id.btnSimpanKeluar);

        viewModel = new ViewModelProvider(this).get(TransaksiStokViewModel.class);

        if (getIntent().hasExtra(EXTRA_BARANG)) {
            barang = (Barang) getIntent().getSerializableExtra(EXTRA_BARANG);
        }

        if (barang == null) {
            Toast.makeText(this, "Data barang tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        if (etTanggal != null) etTanggal.setText(today);

        if (btnSimpan != null) btnSimpan.setOnClickListener(v -> simpan());
    }

    private void simpan() {
        String noNota     = getText(etNoNota);
        String tanggal    = getText(etTanggal);
        String keterangan = getText(etKeterangan);
        String strJumlah  = getText(etJumlah);

        if (TextUtils.isEmpty(noNota)) {
            etNoNota.setError("No nota tidak boleh kosong"); etNoNota.requestFocus(); return;
        }
        if (TextUtils.isEmpty(tanggal)) {
            etTanggal.setError("Tanggal tidak boleh kosong"); etTanggal.requestFocus(); return;
        }
        if (TextUtils.isEmpty(strJumlah)) {
            etJumlah.setError("Jumlah tidak boleh kosong"); etJumlah.requestFocus(); return;
        }

        int jumlah;
        try {
            jumlah = Integer.parseInt(strJumlah);
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            etJumlah.setError("Jumlah harus angka positif"); etJumlah.requestFocus(); return;
        }

        viewModel.stokKeluar(barang.getId(), noNota, tanggal,
                TextUtils.isEmpty(keterangan) ? "Stok keluar" : keterangan, jumlah);

        Toast.makeText(this, "Stok keluar berhasil dicatat", Toast.LENGTH_SHORT).show();
        finish();
    }

    private String getText(TextInputEditText et) {
        return (et != null && et.getText() != null) ? et.getText().toString().trim() : "";
    }
}
