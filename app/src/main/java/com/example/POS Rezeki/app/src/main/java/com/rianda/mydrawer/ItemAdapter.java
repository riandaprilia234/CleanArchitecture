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

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ViewHolder> {
    private List<ItemModel> list;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ItemModel item);
    }

    public ItemAdapter(List<ItemModel> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(
                viewType == 1 ? R.layout.item_row : R.layout.item_row_beli, 
                parent, false);
        return new ViewHolder(view);
    }

    @Override
    public int getItemViewType(int position) {
        return list.get(position).getImage() != null ? 1 : 0;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItemModel item = list.get(position);
        holder.tvKode.setText(item.getKode());
        holder.tvNama.setText(item.getNama());
        holder.tvSatuan.setText(item.getSatuan());
        holder.tvHarga.setText(new java.text.DecimalFormat("#.##").format(item.getHarga()));

        if (holder.tvDiskon != null) {
            holder.tvDiskon.setText("Disc: " + item.getDiskon() + "%");
        }
        if (holder.tvGudang != null) {
            holder.tvGudang.setText("Loc: " + item.getGudang());
        }

        if (holder.imgItem != null) {
            if (item.getImage() != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(item.getImage(), 0, item.getImage().length);
                holder.imgItem.setImageBitmap(bitmap);
            } else {
                holder.imgItem.setImageResource(R.drawable.baseline_home_24);
            }
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKode, tvNama, tvSatuan, tvHarga, tvDiskon, tvGudang;
        ImageView imgItem;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKode = itemView.findViewById(R.id.tv_kode);
            tvNama = itemView.findViewById(R.id.tv_nama);
            tvSatuan = itemView.findViewById(R.id.tv_satuan);
            tvHarga = itemView.findViewById(R.id.tv_harga);
            tvDiskon = itemView.findViewById(R.id.tv_diskon);
            tvGudang = itemView.findViewById(R.id.tv_gudang);
            imgItem = itemView.findViewById(R.id.img_item);
        }
    }
}