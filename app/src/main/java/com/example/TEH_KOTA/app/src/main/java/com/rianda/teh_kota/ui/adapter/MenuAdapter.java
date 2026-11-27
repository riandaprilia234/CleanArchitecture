package com.rianda.teh_kota.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.rianda.teh_kota.R;
import com.rianda.teh_kota.data.entity.MenuEntity;
import com.rianda.teh_kota.util.FormatHelper;

import java.util.ArrayList;
import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    public interface OnMenuClickListener {
        void onAddToCart(MenuEntity menu);
    }

    private List<MenuEntity> menuList = new ArrayList<>();
    private final OnMenuClickListener listener;

    public MenuAdapter(OnMenuClickListener listener) {
        this.listener = listener;
    }

    public void setMenuList(List<MenuEntity> list) {
        this.menuList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_menu_kasir, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuEntity item = menuList.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return menuList.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNamaMenu;
        private final TextView tvKategori;
        private final TextView tvHarga;
        private final MaterialButton btnAdd;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaMenu = itemView.findViewById(R.id.tvNamaMenu);
            tvKategori = itemView.findViewById(R.id.tvKategori);
            tvHarga = itemView.findViewById(R.id.tvHarga);
            btnAdd = itemView.findViewById(R.id.btnTambah);
        }

        public void bind(MenuEntity item, OnMenuClickListener listener) {
            tvNamaMenu.setText(item.getNama_menu());
            tvKategori.setText(item.getKategori());
            tvHarga.setText(FormatHelper.formatRupiah(item.getHarga()));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onAddToCart(item);
            });

            btnAdd.setOnClickListener(v -> {
                if (listener != null) listener.onAddToCart(item);
            });
        }
    }
}
