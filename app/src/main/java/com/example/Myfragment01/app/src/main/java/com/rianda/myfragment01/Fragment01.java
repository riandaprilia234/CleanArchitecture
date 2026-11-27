package com.rianda.myfragment01;
import android.annotation.SuppressLint;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
public class Fragment01 extends Fragment {
    private EditText kode1, nama1, satuan1, harga1;
    private Button buttonkirim1;
    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_01, container, false);
        kode1 = view.findViewById(R.id.kode);
        nama1 = view.findViewById(R.id.nama);
        satuan1 = view.findViewById(R.id.satuan);
        harga1 = view.findViewById(R.id.harga);
        buttonkirim1 = view.findViewById(R.id.buttonkirim);
        buttonkirim1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String kode = kode1.getText().toString();
                String nama = nama1.getText().toString();
                String satuan = satuan1.getText().toString();
                String harga = harga1.getText().toString();

                Bundle budle = new Bundle();
                budle.putString("kode", kode);
                budle.putString("nama", nama);
                budle.putString("satuan", satuan);
                budle.putString("harga", harga);
                Fragment02 fragmanet02 = new Fragment02();
                fragmanet02.setArguments(budle);
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmnetisi, fragmanet02)
                        .addToBackStack(null)
                        .commit();
            }
        });

        return view;
    }
}