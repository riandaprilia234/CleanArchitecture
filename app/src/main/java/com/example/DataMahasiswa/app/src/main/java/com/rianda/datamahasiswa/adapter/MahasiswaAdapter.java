package com.rianda.datamahasiswa.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.rianda.datamahasiswa.R;
import com.rianda.datamahasiswa.model.Mahasiswa;
import java.util.List;

public class MahasiswaAdapter extends RecyclerView.Adapter<MahasiswaAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Mahasiswa mahasiswa);
    }

    public interface OnEditClickListener {
        void onEditClick(Mahasiswa mahasiswa);
    }

    public interface OnHapusClickListener {
        void onHapusClick(Mahasiswa mahasiswa);
    }

    private final List<Mahasiswa> daftarMahasiswa;
    private final OnItemClickListener listener;
    private OnEditClickListener editListener;
    private OnHapusClickListener hapusListener;

    public MahasiswaAdapter(List<Mahasiswa> daftarMahasiswa, OnItemClickListener listener) {
        this.daftarMahasiswa = daftarMahasiswa;
        this.listener = listener;
    }

    public void setOnEditClickListener(OnEditClickListener editListener) {
        this.editListener = editListener;
    }

    public void setOnHapusClickListener(OnHapusClickListener hapusListener) {
        this.hapusListener = hapusListener;
    }

    public void updateData(List<Mahasiswa> data) {
        daftarMahasiswa.clear();
        daftarMahasiswa.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mahasiswa, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Mahasiswa m = daftarMahasiswa.get(position);
        holder.tvNama.setText(m.getNama());
        holder.tvNim.setText("NIM: " + m.getNim());
        holder.tvKelas.setText("Kelas: " + m.getKelas());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(m);
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (editListener != null) editListener.onEditClick(m);
        });

        holder.btnHapus.setOnClickListener(v -> {
            if (hapusListener != null) hapusListener.onHapusClick(m);
        });
    }

    @Override
    public int getItemCount() {
        return daftarMahasiswa.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvNim, tvKelas;
        Button btnEdit, btnHapus;

        ViewHolder(View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvNim = itemView.findViewById(R.id.tvNim);
            tvKelas = itemView.findViewById(R.id.tvKelas);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }
}
