package com.rianda.praktikum05;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;

import java.util.List;

/**
 * Adapter RecyclerView untuk menampilkan daftar catatan milik user yang sedang login.
 * Mendukung operasi Update dan Delete per item langsung dari list.
 */
public class CatatanAdapter extends RecyclerView.Adapter<CatatanAdapter.ViewHolder> {

    private final List<Catatan> daftarCatatan;
    private final Context context;
    private final DatabaseReference ref; // ref sudah mengarah ke catatan/{uid}

    public CatatanAdapter(List<Catatan> daftarCatatan, Context context, DatabaseReference ref) {
        this.daftarCatatan = daftarCatatan;
        this.context = context;
        this.ref = ref;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_catatan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Catatan catatan = daftarCatatan.get(position);

        holder.tvJudul.setText(catatan.getJudul());
        holder.tvIsi.setText(catatan.getIsi());

        // Tombol Hapus: removeValue() pada node catatan/{uid}/{id_catatan}
        holder.btnHapus.setOnClickListener(v -> {
            ref.child(catatan.getId()).removeValue()
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(context, "Catatan dihapus", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(context, "Gagal menghapus: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        // Tombol Edit: tampilkan dialog edit lalu update nilai di Firebase
        holder.btnEdit.setOnClickListener(v -> tampilkanDialogEdit(catatan));
    }

    @Override
    public int getItemCount() {
        return daftarCatatan.size();
    }

    /**
     * Menampilkan AlertDialog untuk mengedit judul dan isi catatan.
     * Setelah disimpan, nilai diperbarui langsung di Firebase.
     */
    private void tampilkanDialogEdit(Catatan catatan) {
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_edit_catatan, null);

        EditText etJudulEdit = dialogView.findViewById(R.id.etJudulEdit);
        EditText etIsiEdit   = dialogView.findViewById(R.id.etIsiEdit);

        etJudulEdit.setText(catatan.getJudul());
        etIsiEdit.setText(catatan.getIsi());

        new AlertDialog.Builder(context)
                .setTitle("Edit Catatan")
                .setView(dialogView)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String judulBaru = etJudulEdit.getText().toString().trim();
                    String isiBaru   = etIsiEdit.getText().toString().trim();

                    if (judulBaru.isEmpty() || isiBaru.isEmpty()) {
                        Toast.makeText(context, "Judul dan isi tidak boleh kosong", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Update nilai di node catatan/{uid}/{id_catatan}
                    ref.child(catatan.getId()).child("judul").setValue(judulBaru);
                    ref.child(catatan.getId()).child("isi").setValue(isiBaru)
                            .addOnSuccessListener(aVoid ->
                                    Toast.makeText(context, "Catatan diperbarui", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(context, "Gagal memperbarui: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // ─── ViewHolder ───────────────────────────────────────────────────────────
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvJudul, tvIsi;
        Button   btnHapus, btnEdit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJudul  = itemView.findViewById(R.id.tvJudul);
            tvIsi    = itemView.findViewById(R.id.tvIsi);
            btnHapus = itemView.findViewById(R.id.btnHapus);
            btnEdit  = itemView.findViewById(R.id.btnEdit);
        }
    }
}
