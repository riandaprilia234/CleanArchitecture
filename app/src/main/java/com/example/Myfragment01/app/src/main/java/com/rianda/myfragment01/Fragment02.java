package com.rianda.myfragment01;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class Fragment02 extends Fragment {

    TextView hasil;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_02, container, false);
        hasil = view.findViewById(R.id.hasil);
        if (getArguments() != null) {
            String kode = getArguments().getString("kode");
            String nama = getArguments().getString("nama");
            String satuan = getArguments().getString("satuan");
            String harga = getArguments().getString("harga");
            hasil.setText(kode + " " + nama + " " + satuan + " " + harga);
        }
        return view;
    }
}