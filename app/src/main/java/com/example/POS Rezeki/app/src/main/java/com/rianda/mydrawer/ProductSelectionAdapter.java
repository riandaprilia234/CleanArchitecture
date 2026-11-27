package com.rianda.mydrawer;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProductSelectionAdapter extends RecyclerView.Adapter<ProductSelectionAdapter.ViewHolder> {
    private List<ItemModel> list;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(ItemModel item);
    }

    public ProductSelectionAdapter(List<ItemModel> list, OnProductClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_grid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItemModel item = list.get(position);
        holder.tvNama.setText(item.getNama());
        holder.tvHarga.setText(new java.text.DecimalFormat("#.##").format(item.getHarga()));

        if (item.getImage() != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(item.getImage(), 0, item.getImage().length);
            holder.imgItem.setImageBitmap(bitmap);
        } else {
            holder.imgItem.setImageResource(R.drawable.logo);
        }

        holder.itemView.setOnClickListener(v -> listener.onProductClick(item));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvHarga;
        ImageView imgItem;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tv_p_nama);
            tvHarga = itemView.findViewById(R.id.tv_p_harga);
            imgItem = itemView.findViewById(R.id.img_p_image);
        }
    }
}