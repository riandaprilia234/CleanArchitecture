package com.rianda.mydrawer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FragmentTransaksiDetail extends Fragment {

    private String kodetr;
    private String tanggal;
    private double total;
    
    private DbHelper dbHelper;

    public static FragmentTransaksiDetail newInstance(TransaksiModel trx) {
        FragmentTransaksiDetail fragment = new FragmentTransaksiDetail();
        Bundle args = new Bundle();
        args.putString("kodetr", trx.getKodeTr());
        args.putString("tanggal", trx.getTanggal());
        args.putDouble("total", trx.getGrandTotal());
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            kodetr = getArguments().getString("kodetr");
            tanggal = getArguments().getString("tanggal");
            total = getArguments().getDouble("total");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transaksi_detail, container, false);

        dbHelper = new DbHelper(getContext());
        
        TextView tvKode = view.findViewById(R.id.tv_detail_kode);
        TextView tvTanggal = view.findViewById(R.id.tv_detail_tanggal);
        TextView tvTotal = view.findViewById(R.id.tv_detail_total);
        RecyclerView rvItems = view.findViewById(R.id.rv_detail_items);
        Button btnBack = view.findViewById(R.id.btn_back_detail);

        tvKode.setText("kode: " + kodetr);
        tvTanggal.setText("tanggal: " + tanggal);
        tvTotal.setText(String.format(java.util.Locale.US, "%.1f", total));

        // Memuat ulang data detail untuk memastikan sinkronisasi
        List<DetailTransaksiModel> items = dbHelper.getDetailTransaksi(kodetr);

        CartAdapter adapter = new CartAdapter(items, item -> {});
        rvItems.setLayoutManager(new LinearLayoutManager(getContext()));
        rvItems.setAdapter(adapter);
        
        adapter.notifyDataSetChanged();

        btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        return view;
    }
}