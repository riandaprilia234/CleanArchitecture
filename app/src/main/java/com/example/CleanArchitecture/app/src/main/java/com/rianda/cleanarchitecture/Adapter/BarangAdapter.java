package com.rianda.cleanarchitecture.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.rianda.cleanarchitecture.R;
import com.rianda.cleanarchitecture.model.Barang;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BarangAdapter extends RecyclerView.Adapter<BarangAdapter.BarangViewHolder> {

    private List<Barang> barangList = new ArrayList<>();
    private final OnItemClickListener listener;
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public interface OnItemClickListener {
        void onItemClick(Barang barang);
    }

    public BarangAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setBarangList(List<Barang> barangList) {
        this.barangList = barangList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BarangViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_barang, parent, false);
        return new BarangViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BarangViewHolder holder, int position) {
        Barang currentBarang = barangList.get(position);
        holder.tvNamaBarang.setText(currentBarang.getNamaBarang());
        holder.tvHargaBarang.setText(rupiahFormat.format(currentBarang.getHarga()));
        holder.tvStokBarang.setText("Stok: " + currentBarang.getStok());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(currentBarang);
            }
        });
    }

    @Override
    public int getItemCount() {
        return barangList.size();
    }

    public static class BarangViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNamaBarang, tvHargaBarang, tvStokBarang;

        public BarangViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaBarang = itemView.findViewById(R.id.tvNamaBarang);
            tvHargaBarang = itemView.findViewById(R.id.tvHargaBarang);
            tvStokBarang = itemView.findViewById(R.id.tvStokBarang);
        }
    }
}