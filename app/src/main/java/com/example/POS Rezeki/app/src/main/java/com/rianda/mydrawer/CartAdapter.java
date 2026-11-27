package com.rianda.mydrawer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {
    private List<DetailTransaksiModel> list;
    private OnCartClickListener listener;

    public interface OnCartClickListener {
        void onCartItemClick(DetailTransaksiModel item);
    }

    public CartAdapter(List<DetailTransaksiModel> list, OnCartClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_purple, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DetailTransaksiModel item = list.get(position);
        holder.tvKode.setText(item.getKodeItem());
        holder.tvNama.setText(item.getNamaItem());
        holder.tvSatuan.setText(item.getSatuan());
        holder.tvHarga.setText(String.valueOf((int)item.getHarga()));
        holder.tvQty.setText(String.valueOf(item.getQty()));
        holder.tvSubtotal.setText(String.valueOf((int)item.getSubtotal()));

        holder.itemView.setOnClickListener(v -> listener.onCartItemClick(item));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKode, tvNama, tvSatuan, tvHarga, tvQty, tvSubtotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKode = itemView.findViewById(R.id.tv_cart_kode);
            tvNama = itemView.findViewById(R.id.tv_cart_nama);
            tvSatuan = itemView.findViewById(R.id.tv_cart_satuan);
            tvHarga = itemView.findViewById(R.id.tv_cart_harga);
            tvQty = itemView.findViewById(R.id.tv_cart_qty);
            tvSubtotal = itemView.findViewById(R.id.tv_cart_subtotal);
        }
    }
}