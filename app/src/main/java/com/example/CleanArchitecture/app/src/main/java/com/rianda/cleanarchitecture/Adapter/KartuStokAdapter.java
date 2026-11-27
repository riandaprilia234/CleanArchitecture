package com.rianda.cleanarchitecture.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.rianda.cleanarchitecture.R;
import com.rianda.cleanarchitecture.model.TransaksiStok;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter untuk menampilkan Kartu Stok (riwayat transaksi) per barang.
 * Kolom: No Nota | Tanggal | Keterangan | Masuk | Keluar | Sisa
 * Klik baris → callback onItemClick untuk menampilkan dialog detail
 */
public class KartuStokAdapter extends RecyclerView.Adapter<KartuStokAdapter.KartuViewHolder> {

    private List<TransaksiStok> list = new ArrayList<>();

    // Callback klik baris
    public interface OnItemClickListener {
        void onItemClick(TransaksiStok transaksi);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setList(List<TransaksiStok> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public KartuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_kartu_stok, parent, false);
        return new KartuViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull KartuViewHolder h, int position) {
        TransaksiStok t = list.get(position);

        h.tvNoNota.setText(t.getNoNota() != null ? t.getNoNota() : "-");
        h.tvTanggal.setText(t.getTanggal() != null ? t.getTanggal() : "-");
        h.tvKeterangan.setText(t.getKeterangan() != null ? t.getKeterangan() : "-");
        h.tvMasuk.setText(t.getJumlahMasuk() > 0 ? String.valueOf(t.getJumlahMasuk()) : "");
        h.tvKeluar.setText(t.getJumlahKeluar() > 0 ? String.valueOf(t.getJumlahKeluar()) : "");
        h.tvSisa.setText(String.valueOf(t.getSisaStok()));

        // Warna baris berdasarkan jenis transaksi
        switch (t.getJenis()) {
            case TransaksiStok.JENIS_MASUK:
                h.itemView.setBackgroundColor(Color.parseColor("#E8F5E9")); // hijau muda
                break;
            case TransaksiStok.JENIS_KELUAR:
                h.itemView.setBackgroundColor(Color.parseColor("#FFEBEE")); // merah muda
                break;
            default:
                h.itemView.setBackgroundColor(Color.parseColor("#E3F2FD")); // biru muda (awal)
                break;
        }

        // Klik baris → tampilkan dialog detail
        h.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(t);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class KartuViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoNota, tvTanggal, tvKeterangan, tvMasuk, tvKeluar, tvSisa;

        public KartuViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoNota     = itemView.findViewById(R.id.tvNoNota);
            tvTanggal    = itemView.findViewById(R.id.tvTanggal);
            tvKeterangan = itemView.findViewById(R.id.tvKeterangan);
            tvMasuk      = itemView.findViewById(R.id.tvMasuk);
            tvKeluar     = itemView.findViewById(R.id.tvKeluar);
            tvSisa       = itemView.findViewById(R.id.tvSisa);
        }
    }
}
