package com.rianda.mydrawer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FragmentTransaksiList extends Fragment {

    private RecyclerView rvTransaksi;
    private TextView tvGrandTotal;
    private DbHelper dbHelper;

    public FragmentTransaksiList() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transaksi_list, container, false);

        dbHelper = new DbHelper(requireContext());
        rvTransaksi = view.findViewById(R.id.rv_transaksi_list);
        tvGrandTotal = view.findViewById(R.id.tv_grand_total_list);
        Button btnTambah = view.findViewById(R.id.btn_tambah_transaksi);

        if (btnTambah != null) {
            btnTambah.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new FragmentTransaksi())
                        .addToBackStack(null)
                        .commit();
            });
        }

        loadData();
        return view;
    }

    private void loadData() {
        List<TransaksiModel> list = dbHelper.getAllTransaksi();
        double grandTotal = 0;
        for (TransaksiModel trx : list) {
            grandTotal += trx.getGrandTotal();
        }

        if (tvGrandTotal != null) {
            tvGrandTotal.setText(String.format(java.util.Locale.US, "%.1f", grandTotal));
        }

        TransaksiAdapter adapter = new TransaksiAdapter(list, trx -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, FragmentTransaksiDetail.newInstance(trx))
                    .addToBackStack(null)
                    .commit();
        });
        if (rvTransaksi != null) {
            rvTransaksi.setAdapter(adapter);
        }
    }
}