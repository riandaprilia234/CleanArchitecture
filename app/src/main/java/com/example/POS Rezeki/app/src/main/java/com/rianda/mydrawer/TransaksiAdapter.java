package com.rianda.mydrawer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.ViewHolder> {
    private List<TransaksiModel> list;
    private OnTransaksiClickListener listener;

    public interface OnTransaksiClickListener {
        void onTransaksiClick(TransaksiModel transaksi);
    }

    public TransaksiAdapter(List<TransaksiModel> list, OnTransaksiClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaksi_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransaksiModel trx = list.get(position);
        holder.tvKodeTr.setText(trx.getKodeTr());
        holder.tvTanggal.setText(trx.getTanggal());
        holder.tvTotal.setText(String.format(java.util.Locale.US, "%.1f", trx.getGrandTotal()));

        // Klik pada seluruh baris ungu untuk membuka detail
        holder.mainLayout.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTransaksiClick(trx);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKodeTr, tvTanggal, tvTotal;
        View mainLayout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKodeTr = itemView.findViewById(R.id.tv_row_kodetr);
            tvTanggal = itemView.findViewById(R.id.tv_row_tanggal);
            tvTotal = itemView.findViewById(R.id.tv_row_total);
            mainLayout = itemView.findViewById(R.id.layout_row_transaksi);
        }
    }
}