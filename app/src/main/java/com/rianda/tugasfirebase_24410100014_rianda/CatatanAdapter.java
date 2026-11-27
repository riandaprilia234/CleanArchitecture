package com.rianda.tugasfirebase_24410100014_rianda;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CatatanAdapter extends RecyclerView.Adapter<CatatanAdapter.ViewHolder> {

    private List<Catatan> catatanList;
    private OnCatatanClickListener listener;

    public interface OnCatatanClickListener {
        void onEditClick(Catatan catatan);
        void onDeleteClick(Catatan catatan);
    }

    public CatatanAdapter(List<Catatan> catatanList, OnCatatanClickListener listener) {
        this.catatanList = catatanList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_catatan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Catatan catatan = catatanList.get(position);
        holder.tvJudul.setText(catatan.getJudul());
        holder.tvIsi.setText(catatan.getIsi());
        holder.tvMataKuliah.setText(catatan.getMataKuliah());

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
        holder.tvTimestamp.setText(sdf.format(new Date(catatan.getTimestamp())));

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(catatan));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(catatan));
    }

    @Override
    public int getItemCount() {
        return catatanList.size();
    }

    public void updateList(List<Catatan> newList) {
        this.catatanList = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvJudul, tvIsi, tvMataKuliah, tvTimestamp;
        ImageButton btnEdit, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJudul = itemView.findViewById(R.id.tvJudul);
            tvIsi = itemView.findViewById(R.id.tvIsi);
            tvMataKuliah = itemView.findViewById(R.id.tvMataKuliah);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
