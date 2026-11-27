package com.rianda.cleanarchitecture;

import android.content.Intent;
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

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.rianda.cleanarchitecture.adapter.BarangAdapter;
import com.rianda.cleanarchitecture.model.Barang;
import com.rianda.cleanarchitecture.viewmodel.BarangViewModel;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private BarangViewModel barangViewModel;
    private BarangAdapter adapter;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.rvBarang);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        FloatingActionButton fabTambah = findViewById(R.id.fabTambahBarang);

        if (fabTambah != null) {
            fabTambah.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, TambahBarangActivity.class);
                startActivity(intent);
            });
        }

        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setHasFixedSize(true);

            adapter = new BarangAdapter(this::showDetailDialog);
            recyclerView.setAdapter(adapter);

            barangViewModel = new ViewModelProvider(this).get(BarangViewModel.class);
            barangViewModel.getAllBarang().observe(this, barangs -> {
                adapter.setBarangList(barangs);
                if (barangs == null || barangs.isEmpty()) {
                    if (tvEmptyState != null) tvEmptyState.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    if (tvEmptyState != null) tvEmptyState.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
            });
        }
    }

    private void showDetailDialog(Barang barang) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_detail_barang, null);
        builder.setView(view);

        TextView tvDetailNama = view.findViewById(R.id.tvDetailNama);
        TextView tvDetailHarga = view.findViewById(R.id.tvDetailHarga);
        TextView tvDetailStok = view.findViewById(R.id.tvDetailStok);
        Button btnDelete = view.findViewById(R.id.btnDetailDelete);
        Button btnEdit = view.findViewById(R.id.btnDetailEdit);
        Button btnKartuStok = view.findViewById(R.id.btnDetailKartuStok);

        NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        if (tvDetailNama != null) {
            tvDetailNama.setText("Nama Barang: " + barang.getNamaBarang());
        }
        if (tvDetailHarga != null) {
            tvDetailHarga.setText("Harga: " + rupiahFormat.format(barang.getHarga()));
        }
        if (tvDetailStok != null) {
            tvDetailStok.setText("Stok Tersedia: " + barang.getStok() + " unit");
        }

        AlertDialog dialog = builder.create();

        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> {
                barangViewModel.delete(barang);
                Toast.makeText(MainActivity.this, "Barang berhasil dihapus", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }

        if (btnEdit != null) {
            btnEdit.setOnClickListener(v -> {
                dialog.dismiss();
                Intent intent = new Intent(MainActivity.this, UpdateBarangActivity.class);
                intent.putExtra(UpdateBarangActivity.EXTRA_BARANG, barang);
                startActivity(intent);
            });
        }

        if (btnKartuStok != null) {
            btnKartuStok.setOnClickListener(v -> {
                dialog.dismiss();
                Intent intent = new Intent(MainActivity.this, KartuStokActivity.class);
                intent.putExtra(KartuStokActivity.EXTRA_BARANG, barang);
                startActivity(intent);
            });
        }

        dialog.show();
    }
}