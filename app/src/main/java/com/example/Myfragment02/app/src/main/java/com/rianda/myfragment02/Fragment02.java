package com.rianda.myfragment02;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class Fragment02 extends Fragment {
    private Button buttonsimpan, buttonclose;
    private EditText inputKode, inputNama, inputSatuan, inputHarga;
    DBHelper dbHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_02, container, false);

        inputKode = view.findViewById(R.id.inputKode);
        inputNama = view.findViewById(R.id.inputNama);
        inputSatuan = view.findViewById(R.id.inputSatuan);
        inputHarga = view.findViewById(R.id.inputHarga);

        buttonsimpan = view.findViewById(R.id.button3);
        buttonclose = view.findViewById(R.id.button2);
        dbHelper = new DBHelper(getContext());

        buttonsimpan.setOnClickListener(v -> {
            String kode = inputKode.getText().toString();
            String nama = inputNama.getText().toString();
            String satuan = inputSatuan.getText().toString();
            String hargaStr = inputHarga.getText().toString();

            if (kode.isEmpty() || nama.isEmpty() || satuan.isEmpty() || hargaStr.isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi semua data", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Double harga = Double.parseDouble(hargaStr);
                boolean inserted = dbHelper.insertData(kode, nama, satuan, harga);
                if (inserted) {
                    Toast.makeText(requireContext(), "Data berhasil disimpan", Toast.LENGTH_SHORT).show();
                    navigateToFragment01();
                } else {
                    Toast.makeText(requireContext(), "Gagal menyimpan data", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Harga harus angka", Toast.LENGTH_SHORT).show();
            }
        });

        buttonclose.setOnClickListener(v -> navigateToFragment01());

        return view;
    }

    private void navigateToFragment01() {
        Fragment01 fragment01 = new Fragment01();
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentisi, fragment01)
                .commit();
    }
}
