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
 * Form Stok Masuk.
 * Menerima objek Barang via Intent extras.
 * Input: No Nota, Tanggal, Keterangan, Jumlah Masuk.
 */
public class StokMasukActivity extends AppCompatActivity {

    public static final String EXTRA_BARANG = "EXTRA_BARANG_STOK";

    private TextInputEditText etNoNota, etTanggal, etKeterangan, etJumlah;
    private TransaksiStokViewModel viewModel;
    private Barang barang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stok_masuk);

        MaterialToolbar toolbar = findViewById(R.id.toolbarStokMasuk);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null)
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        etNoNota     = findViewById(R.id.etNoNotaMasuk);
        etTanggal    = findViewById(R.id.etTanggalMasuk);
        etKeterangan = findViewById(R.id.etKeteranganMasuk);
        etJumlah     = findViewById(R.id.etJumlahMasuk);
        Button btnSimpan = findViewById(R.id.btnSimpanMasuk);

        viewModel = new ViewModelProvider(this).get(TransaksiStokViewModel.class);

        if (getIntent().hasExtra(EXTRA_BARANG)) {
            barang = (Barang) getIntent().getSerializableExtra(EXTRA_BARANG);
        }

        if (barang == null) {
            Toast.makeText(this, "Data barang tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Isi tanggal hari ini sebagai default
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        if (etTanggal != null) etTanggal.setText(today);

        if (btnSimpan != null) btnSimpan.setOnClickListener(v -> simpan());
    }

    private void simpan() {
        String noNota     = getText(etNoNota);
        String tanggal    = getText(etTanggal);
        String keterangan = getText(etKeterangan);
        String strJumlah  = getText(etJumlah);

        // gagal 1-> form kosong
        if (TextUtils.isEmpty(noNota)) {
            etNoNota.setError("No nota tidak boleh kosong"); etNoNota.requestFocus(); return;
        }
        if (TextUtils.isEmpty(tanggal)) {
            etTanggal.setError("Tanggal tidak boleh kosong"); etTanggal.requestFocus(); return;
        }
        if (TextUtils.isEmpty(strJumlah)) {
            etJumlah.setError("Jumlah tidak boleh kosong"); etJumlah.requestFocus(); return;
        }
// angka negatif/ bukan angka
        int jumlah;
        try {
            jumlah = Integer.parseInt(strJumlah);
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            etJumlah.setError("Jumlah harus angka positif"); etJumlah.requestFocus(); return;
        }

        viewModel.stokMasuk(barang.getId(), noNota, tanggal,
                TextUtils.isEmpty(keterangan) ? "Stok masuk" : keterangan, jumlah);

        Toast.makeText(this, "Stok masuk berhasil dicatat", Toast.LENGTH_SHORT).show();
        finish();
    }

    private String getText(TextInputEditText et) {
        return (et != null && et.getText() != null) ? et.getText().toString().trim() : "";
    }
}
