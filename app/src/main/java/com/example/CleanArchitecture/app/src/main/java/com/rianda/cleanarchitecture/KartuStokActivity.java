package com.rianda.cleanarchitecture;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.rianda.cleanarchitecture.adapter.KartuStokAdapter;
import com.rianda.cleanarchitecture.model.Barang;
import com.rianda.cleanarchitecture.model.TransaksiStok;
import com.rianda.cleanarchitecture.viewmodel.TransaksiStokViewModel;

import java.util.List;
import java.util.Locale;

/**
 * Kartu Stok — menampilkan seluruh riwayat transaksi stok satu barang.
 * - Header Card Detail Barang persis seperti referensi (Nama, Kode, Satuan, Lokasi, Sisa Stok)
 * - Tabel mutasi stok (No Nota, Tanggal, Keterangan, Masuk, Keluar, Sisa)
 * - Klik baris di tabel → dialog detail transaksi
 */
public class KartuStokActivity extends AppCompatActivity {

    public static final String EXTRA_BARANG = "EXTRA_BARANG_KARTU";

    private TransaksiStokViewModel viewModel;
    private KartuStokAdapter adapter;
    private Barang barang;

    // View card detail barang di bagian atas
    private TextView tvHeaderNamaBarang;
    private TextView tvDetailNamaBarang;
    private TextView tvDetailKodeBarang;
    private TextView tvDetailSatuan;
    private TextView tvDetailLokasiGudang;
    private TextView tvDetailSisaStok;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kartu_stok);

        MaterialToolbar toolbar = findViewById(R.id.toolbarKartuStok);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null)
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        if (getIntent().hasExtra(EXTRA_BARANG)) {
            barang = (Barang) getIntent().getSerializableExtra(EXTRA_BARANG);
        }

        if (barang == null) {
            Toast.makeText(this, "Data barang tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Inisialisasi View Card Detail Barang
        tvHeaderNamaBarang   = findViewById(R.id.tvHeaderNamaBarang);
        tvDetailNamaBarang   = findViewById(R.id.tvDetailNamaBarang);
        tvDetailKodeBarang   = findViewById(R.id.tvDetailKodeBarang);
        tvDetailSatuan       = findViewById(R.id.tvDetailSatuan);
        tvDetailLokasiGudang = findViewById(R.id.tvDetailLokasiGudang);
        tvDetailSisaStok     = findViewById(R.id.tvDetailSisaStok);

        // Pasang data awal barang ke card
        populateCardDetail(barang);

        // --- RecyclerView kartu stok ---
        RecyclerView rv = findViewById(R.id.rvKartuStok);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(this));
            adapter = new KartuStokAdapter();

            // Klik baris → tampilkan dialog detail transaksi
            adapter.setOnItemClickListener(this::showDetailTransaksiDialog);

            rv.setAdapter(adapter);

            viewModel = new ViewModelProvider(this).get(TransaksiStokViewModel.class);
            viewModel.getKartuStok(barang.getId()).observe(this, list -> {
                if (list != null) {
                    adapter.setList(list);
                    updateSisaStokCard(list);
                }
            });
        }

        // FAB Stok Masuk
        ExtendedFloatingActionButton fabMasuk = findViewById(R.id.fabStokMasuk);
        if (fabMasuk != null) {
            fabMasuk.setOnClickListener(v -> {
                Intent intent = new Intent(this, StokMasukActivity.class);
                intent.putExtra(StokMasukActivity.EXTRA_BARANG, barang);
                startActivity(intent);
            });
        }

        // FAB Stok Keluar
        ExtendedFloatingActionButton fabKeluar = findViewById(R.id.fabStokKeluar);
        if (fabKeluar != null) {
            fabKeluar.setOnClickListener(v -> {
                Intent intent = new Intent(this, StokKeluarActivity.class);
                intent.putExtra(StokKeluarActivity.EXTRA_BARANG, barang);
                startActivity(intent);
            });
        }
    }

    /** Menampilkan info detail barang pada Card sesuai contoh dosen */
    private void populateCardDetail(Barang b) {
        String nama = b.getNamaBarang();
        if (tvHeaderNamaBarang != null) tvHeaderNamaBarang.setText(nama);
        if (tvDetailNamaBarang != null) tvDetailNamaBarang.setText("Nama Barang: " + nama);

        // Buat Kode Barang otomatis dari inisial nama + nomor ID
        String kode = generateKodeBarang(nama, b.getId());
        if (tvDetailKodeBarang != null) tvDetailKodeBarang.setText("Kode Barang: " + kode);

        // Tentukan satuan
        String satuan = detectSatuan(nama);
        if (tvDetailSatuan != null) tvDetailSatuan.setText("Satuan: " + satuan);

        // Lokasi Gudang
        if (tvDetailLokasiGudang != null) tvDetailLokasiGudang.setText("Lokasi Gudang: Sg");

        // Sisa stok awal sebelum live data
        if (tvDetailSisaStok != null) {
            tvDetailSisaStok.setText("Sisa Stok Saat Ini: " + b.getStok() + " unit");
        }
    }

    /** Update Sisa Stok Saat Ini dari transaksi terkini */
    private void updateSisaStokCard(List<TransaksiStok> list) {
        int sisaTerkini = barang.getStok();
        if (!list.isEmpty()) {
            sisaTerkini = list.get(list.size() - 1).getSisaStok();
        }
        if (tvDetailSisaStok != null) {
            tvDetailSisaStok.setText("Sisa Stok Saat Ini: " + sisaTerkini + " unit");
        }
    }

    /** Generate Kode Barang otomatis (contoh: "Minyak Goreng 2L" -> "MG-01") */
    private String generateKodeBarang(String nama, int id) {
        if (nama == null || nama.trim().isEmpty()) {
            return "BRG-" + String.format(Locale.US, "%02d", Math.max(id, 1));
        }

        String[] parts = nama.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!p.isEmpty() && Character.isLetter(p.charAt(0))) {
                sb.append(Character.toUpperCase(p.charAt(0)));
            }
        }

        String prefix;
        if (sb.length() == 0) {
            prefix = "BRG";
        } else if (sb.length() == 1) {
            prefix = sb.toString() + "G";
        } else {
            prefix = sb.substring(0, Math.min(sb.length(), 3));
        }

        return prefix + "-" + String.format(Locale.US, "%02d", Math.max(id, 1));
    }

    /** Deteksi satuan berdasarkan nama barang */
    private String detectSatuan(String nama) {
        if (nama == null) return "Unit";
        String lower = nama.toLowerCase(Locale.ROOT);
        if (lower.contains("minyak") || lower.contains("sirup") || lower.contains("kecap") || lower.contains("botol")) {
            return "Botol";
        } else if (lower.contains("beras") || lower.contains("gula") || lower.contains("tepung") || lower.contains("kg")) {
            return "Kg";
        } else if (lower.contains("buku") || lower.contains("baju") || lower.contains("kaos") || lower.contains("pcs")) {
            return "Pcs";
        }
        return "Unit";
    }

    /** Dialog detail satu baris transaksi yang diklik */
    private void showDetailTransaksiDialog(TransaksiStok t) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_detail_transaksi, null);
        builder.setView(view);

        TextView tvJenis       = view.findViewById(R.id.tvDialogJenis);
        TextView tvNoNota      = view.findViewById(R.id.tvDialogNoNota);
        TextView tvTanggal     = view.findViewById(R.id.tvDialogTanggal);
        TextView tvKeterangan  = view.findViewById(R.id.tvDialogKeterangan);
        TextView tvMasuk       = view.findViewById(R.id.tvDialogMasuk);
        TextView tvKeluar      = view.findViewById(R.id.tvDialogKeluar);
        TextView tvSisa        = view.findViewById(R.id.tvDialogSisa);
        Button   btnTutup      = view.findViewById(R.id.btnDialogTutup);

        // Badge warna jenis
        if (tvJenis != null) {
            switch (t.getJenis()) {
                case TransaksiStok.JENIS_MASUK:
                    tvJenis.setText("STOK MASUK");
                    tvJenis.setBackgroundColor(Color.parseColor("#388E3C"));
                    break;
                case TransaksiStok.JENIS_KELUAR:
                    tvJenis.setText("STOK KELUAR");
                    tvJenis.setBackgroundColor(Color.parseColor("#C62828"));
                    break;
                default:
                    tvJenis.setText("STOK AWAL");
                    tvJenis.setBackgroundColor(Color.parseColor("#1565C0"));
                    break;
            }
        }

        if (tvNoNota     != null) tvNoNota.setText(t.getNoNota() != null ? t.getNoNota() : "-");
        if (tvTanggal    != null) tvTanggal.setText(t.getTanggal() != null ? t.getTanggal() : "-");
        if (tvKeterangan != null) tvKeterangan.setText(t.getKeterangan() != null ? t.getKeterangan() : "-");
        if (tvMasuk      != null) tvMasuk.setText(t.getJumlahMasuk() > 0 ? "+ " + t.getJumlahMasuk() + " unit" : "-");
        if (tvKeluar     != null) tvKeluar.setText(t.getJumlahKeluar() > 0 ? "- " + t.getJumlahKeluar() + " unit" : "-");
        if (tvSisa       != null) tvSisa.setText(t.getSisaStok() + " unit");

        AlertDialog dialog = builder.create();

        if (btnTutup != null) btnTutup.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
