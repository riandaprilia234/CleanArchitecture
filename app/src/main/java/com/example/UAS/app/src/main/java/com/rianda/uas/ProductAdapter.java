package com.rianda.uas;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> products;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Product product);
    }

    public ProductAdapter(List<Product> products, OnItemClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvKode.setText(product.getKode());
        holder.tvNama.setText(product.getNama());
        holder.tvSatuan.setText(product.getSatuan());
        holder.tvHarga.setText(String.valueOf(product.getHarga()));
        holder.tvGudang.setText(product.getGudang());
        holder.tvDiskon.setText(String.valueOf(product.getDiskon()));
        
        if (product.getGambar() != null && !product.getGambar().isEmpty()) {
            holder.ivProduct.setImageURI(Uri.parse(product.getGambar()));
        } else {
            holder.ivProduct.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        
        holder.itemView.setOnClickListener(v -> listener.onItemClick(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvKode, tvNama, tvSatuan, tvHarga, tvGudang, tvDiskon;
        ImageView ivProduct;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKode = itemView.findViewById(R.id.tv_kode);
            tvNama = itemView.findViewById(R.id.tv_nama);
            tvSatuan = itemView.findViewById(R.id.tv_satuan);
            tvHarga = itemView.findViewById(R.id.tv_harga);
            tvGudang = itemView.findViewById(R.id.tv_gudang);
            tvDiskon = itemView.findViewById(R.id.tv_diskon);
            ivProduct = itemView.findViewById(R.id.iv_product);
        }
    }
}
