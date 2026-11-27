package com.rianda.teh_kota.ui.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.rianda.teh_kota.R;
import com.rianda.teh_kota.data.entity.TransaksiEntity;
import com.rianda.teh_kota.util.FormatHelper;

import java.util.ArrayList;
import java.util.List;

public class TransaksiHistoryAdapter extends RecyclerView.Adapter<TransaksiHistoryAdapter.TransaksiViewHolder> {

    public interface OnTransaksiClickListener {
        void onTransaksiClick(TransaksiEntity transaksi);
    }

    private List<TransaksiEntity> transaksiList = new ArrayList<>();
    private final OnTransaksiClickListener listener;

    public TransaksiHistoryAdapter(OnTransaksiClickListener listener) {
        this.listener = listener;
    }

    public void setTransaksiList(List<TransaksiEntity> list) {
        this.transaksiList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransaksiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaksi_history, parent, false);
        return new TransaksiViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransaksiViewHolder holder, int position) {
        TransaksiEntity item = transaksiList.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return transaksiList.size();
    }

    static class TransaksiViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvIdTransaksi;
        private final TextView tvWaktu;
        private final TextView tvMetodeBayar;
        private final TextView tvTotal;

        public TransaksiViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIdTransaksi = itemView.findViewById(R.id.tvIdTransaksi);
            tvWaktu = itemView.findViewById(R.id.tvWaktu);
            tvMetodeBayar = itemView.findViewById(R.id.tvMetodeBayar);
            tvTotal = itemView.findViewById(R.id.tvTotal);
        }

        public void bind(TransaksiEntity item, OnTransaksiClickListener listener) {
            tvIdTransaksi.setText("Transaksi #" + item.getId_transaksi());
            tvWaktu.setText(FormatHelper.formatDateTime(item.getWaktu_transaksi()));
            tvTotal.setText(FormatHelper.formatRupiah(item.getTotal_tagihan()));

            String metode = item.getMetode_bayar();
            tvMetodeBayar.setText(metode);

            if ("QRIS".equalsIgnoreCase(metode)) {
                tvMetodeBayar.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1565C0"))); // Blue
            } else {
                tvMetodeBayar.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32"))); // Green
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTransaksiClick(item);
            });
        }
    }
}
