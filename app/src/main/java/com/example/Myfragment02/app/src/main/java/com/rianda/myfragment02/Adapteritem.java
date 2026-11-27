package com.rianda.myfragment02;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class Adapteritem extends RecyclerView.Adapter<Adapteritem.ViewHolder> {

    private List<item> itemList;
    private Context context;

    public Adapteritem(List<item> itemList, Context context) {
        this.itemList = itemList;
        this.context = context;
    }

    @NonNull
    @Override
    public Adapteritem.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.layout_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Adapteritem.ViewHolder holder, int position) {
        item item = itemList.get(position);
        holder.kode1.setText(item.getKode());
        holder.nama1.setText(item.getNama());
        holder.satuan1.setText(item.getSatuan());
        
        // Format agar tidak muncul .0 jika angka bulat
        if (item.getHarga() % 1 == 0) {
            holder.harga1.setText(String.format("%.0f", item.getHarga()));
        } else {
            holder.harga1.setText(item.getHarga().toString());
        }

        // Tambahkan click listener untuk navigasi ke Fragment03 (Update)
        holder.itemView.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("kode", item.getKode());
            bundle.putString("nama", item.getNama());
            bundle.putString("satuan", item.getSatuan());
            bundle.putDouble("harga", item.getHarga());

            Fragment03 fragment03 = new Fragment03();
            fragment03.setArguments(bundle);

            if (context instanceof AppCompatActivity) {
                ((AppCompatActivity) context).getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentisi, fragment03)
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView kode1, nama1, satuan1, harga1;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            kode1 = itemView.findViewById(R.id.textView1);
            nama1 = itemView.findViewById(R.id.textView2);
            satuan1 = itemView.findViewById(R.id.textView3);
            harga1 = itemView.findViewById(R.id.textView4);
        }
    }
}
