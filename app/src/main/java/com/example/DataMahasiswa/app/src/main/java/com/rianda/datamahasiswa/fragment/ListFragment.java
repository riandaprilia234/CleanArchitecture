package com.rianda.datamahasiswa.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.rianda.datamahasiswa.R;
import com.rianda.datamahasiswa.adapter.MahasiswaAdapter;
import com.rianda.datamahasiswa.database.AppDatabase;
import com.rianda.datamahasiswa.model.Mahasiswa;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class ListFragment extends Fragment {

    private RecyclerView rvMahasiswa;
    private MahasiswaAdapter adapter;
    private List<Mahasiswa> daftarMahasiswa = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvMahasiswa = view.findViewById(R.id.rvMahasiswa);
        rvMahasiswa.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new MahasiswaAdapter(daftarMahasiswa, this::tampilkanDetail);
        adapter.setOnEditClickListener(this::tampilkanDialogEdit);
        adapter.setOnHapusClickListener(this::konfirmasiHapus);
        rvMahasiswa.setAdapter(adapter);

        muatData();
    }

    @Override
    public void onResume() {
        super.onResume();
        muatData(); // refresh setiap kali kembali ke layar ini (Tugas poin 3 & 7)
    }

    // Tugas poin 6: semua operasi DB di luar main thread
    private void muatData() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Mahasiswa> hasil = AppDatabase.getInstance(requireContext())
                    .mahasiswaDao().getAll();
            requireActivity().runOnUiThread(() -> adapter.updateData(hasil));
        });
    }

    private void tampilkanDetail(Mahasiswa mahasiswa) {
        DetailFragment detailFragment = DetailFragment.newInstance(
                mahasiswa.getNama(), mahasiswa.getNim(), mahasiswa.getKelas());
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, detailFragment)
                .addToBackStack(null)
                .commit();
    }

    // Tugas poin 4: Update data via dialog
    private void tampilkanDialogEdit(Mahasiswa mahasiswa) {
        EditText etNamaEdit = new EditText(getContext());
        etNamaEdit.setHint("Nama");
        etNamaEdit.setText(mahasiswa.getNama());

        EditText etNimEdit = new EditText(getContext());
        etNimEdit.setHint("NIM");
        etNimEdit.setText(mahasiswa.getNim());

        EditText etKelasEdit = new EditText(getContext());
        etKelasEdit.setHint("Kelas");
        etKelasEdit.setText(mahasiswa.getKelas());

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);
        layout.addView(etNamaEdit);
        layout.addView(etNimEdit);
        layout.addView(etKelasEdit);

        new AlertDialog.Builder(getContext())
                .setTitle("Edit Data Mahasiswa")
                .setView(layout)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    mahasiswa.setNama(etNamaEdit.getText().toString().trim());
                    mahasiswa.setNim(etNimEdit.getText().toString().trim());
                    mahasiswa.setKelas(etKelasEdit.getText().toString().trim());
                    Executors.newSingleThreadExecutor().execute(() -> {
                        AppDatabase.getInstance(requireContext()).mahasiswaDao().update(mahasiswa);
                        requireActivity().runOnUiThread(this::muatData);
                    });
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // Tugas poin 5: Hapus dengan konfirmasi dialog
    private void konfirmasiHapus(Mahasiswa mahasiswa) {
        new AlertDialog.Builder(getContext())
                .setTitle("Hapus Data")
                .setMessage("Yakin ingin menghapus " + mahasiswa.getNama() + "?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        AppDatabase.getInstance(requireContext()).mahasiswaDao().delete(mahasiswa);
                        requireActivity().runOnUiThread(this::muatData);
                    });
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
