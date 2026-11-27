package com.rianda.myfragment02;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class Fragment03 extends Fragment {
    private EditText updateKode, updateNama, updateSatuan, updateHarga;
    private Button btnUpdate, btnDelete, btnClose;
    private DBHelper dbHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_03, container, false);

        updateKode = view.findViewById(R.id.updateKode);
        updateNama = view.findViewById(R.id.updateNama);
        updateSatuan = view.findViewById(R.id.updateSatuan);
        updateHarga = view.findViewById(R.id.updateHarga);
        btnUpdate = view.findViewById(R.id.btnUpdate);
        btnDelete = view.findViewById(R.id.btnDelete);
        btnClose = view.findViewById(R.id.btnClose);

        dbHelper = new DBHelper(getContext());

        // Ambil data dari Bundle
        if (getArguments() != null) {
            updateKode.setText(getArguments().getString("kode"));
            updateNama.setText(getArguments().getString("nama"));
            updateSatuan.setText(getArguments().getString("satuan"));
            double harga = getArguments().getDouble("harga");
            if (harga % 1 == 0) {
                updateHarga.setText(String.format("%.0f", harga));
            } else {
                updateHarga.setText(String.valueOf(harga));
            }
        }

        btnUpdate.setOnClickListener(v -> {
            String kode = updateKode.getText().toString();
            String nama = updateNama.getText().toString();
            String satuan = updateSatuan.getText().toString();
            String hargaStr = updateHarga.getText().toString();

            if (nama.isEmpty() || satuan.isEmpty() || hargaStr.isEmpty()) {
                Toast.makeText(requireContext(), "Semua data harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double harga = Double.parseDouble(hargaStr);
                boolean updated = dbHelper.updateData(kode, nama, satuan, harga);
                if (updated) {
                    Toast.makeText(requireContext(), "Data berhasil diupdate", Toast.LENGTH_SHORT).show();
                    backToFragment01();
                } else {
                    Toast.makeText(requireContext(), "Gagal update data", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Harga tidak valid", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            String kode = updateKode.getText().toString();
            boolean deleted = dbHelper.deleteData(kode);
            if (deleted) {
                Toast.makeText(requireContext(), "Data berhasil dihapus", Toast.LENGTH_SHORT).show();
                backToFragment01();
            } else {
                Toast.makeText(requireContext(), "Gagal hapus data", Toast.LENGTH_SHORT).show();
            }
        });

        btnClose.setOnClickListener(v -> backToFragment01());

        return view;
    }

    private void backToFragment01() {
        Fragment01 fragment01 = new Fragment01();
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentisi, fragment01)
                .commit();
    }
}
