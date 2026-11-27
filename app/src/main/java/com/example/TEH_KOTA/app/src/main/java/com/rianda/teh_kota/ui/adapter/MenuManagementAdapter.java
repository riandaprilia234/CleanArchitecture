package com.rianda.teh_kota.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.rianda.teh_kota.R;
import com.rianda.teh_kota.data.entity.MenuEntity;
import com.rianda.teh_kota.util.FormatHelper;

import java.util.ArrayList;
import java.util.List;

public class MenuManagementAdapter extends RecyclerView.Adapter<MenuManagementAdapter.MenuManagementViewHolder> {

    public interface OnMenuActionListener {
        void onEdit(MenuEntity menu);
        void onDelete(MenuEntity menu);
    }

    private List<MenuEntity> menuList = new ArrayList<>();
    private final OnMenuActionListener listener;

    public MenuManagementAdapter(OnMenuActionListener listener) {
        this.listener = listener;
    }

    public void setMenuList(List<MenuEntity> list) {
        this.menuList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuManagementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_menu_management, parent, false);
        return new MenuManagementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuManagementViewHolder holder, int position) {
        MenuEntity item = menuList.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return menuList.size();
    }

    static class MenuManagementViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNamaMenu;
        private final TextView tvKategori;
        private final TextView tvHarga;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;

        public MenuManagementViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaMenu = itemView.findViewById(R.id.tvMgmtNamaMenu);
            tvKategori = itemView.findViewById(R.id.tvMgmtKategori);
            tvHarga = itemView.findViewById(R.id.tvMgmtHarga);
            btnEdit = itemView.findViewById(R.id.btnMgmtEdit);
            btnDelete = itemView.findViewById(R.id.btnMgmtDelete);
        }

        public void bind(MenuEntity item, OnMenuActionListener listener) {
            tvNamaMenu.setText(item.getNama_menu());
            tvKategori.setText(item.getKategori());
            tvHarga.setText(FormatHelper.formatRupiah(item.getHarga()));

            btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(item);
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(item);
            });
        }
    }
}
