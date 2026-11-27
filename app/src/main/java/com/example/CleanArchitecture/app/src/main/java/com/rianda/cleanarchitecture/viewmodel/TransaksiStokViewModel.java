package com.rianda.cleanarchitecture.viewmodel;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.rianda.cleanarchitecture.repository.TransaksiStokRepository;
import com.rianda.cleanarchitecture.model.TransaksiStok;

import java.util.List;

/**
 * ViewModel untuk fitur stok masuk / keluar.
 * Menjadi jembatan antara UI (Activity/Fragment) dengan Repository.
 */

//munculkan pesan error ke layar
public class TransaksiStokViewModel extends AndroidViewModel {

    private final TransaksiStokRepository repository;

    public TransaksiStokViewModel(@NonNull Application application) {
        super(application);
        repository = new TransaksiStokRepository(application);
    }

    // ---------- Use Case: Stok Masuk ----------
    public void stokMasuk(int barangId, String noNota, String tanggal,
                          String keterangan, int jumlah) {
        repository.stokMasuk(barangId, noNota, tanggal, keterangan, jumlah);
    }

    // ---------- Use Case: Stok Keluar ----------
    /**
     * Memanggil stokKeluar dan menampilkan toast jika stok tidak cukup.
     */
    public void stokKeluar(int barangId, String noNota, String tanggal,
                           String keterangan, int jumlah) {
        // Jalankan di thread background agar tidak blocking UI
        new Thread(() -> {
            boolean berhasil = repository.stokKeluar(barangId, noNota, tanggal, keterangan, jumlah);
            if (!berhasil) {
                new Handler(Looper.getMainLooper()).post(() ->
                    Toast.makeText(getApplication(),
                            "Stok tidak cukup untuk transaksi keluar!",
                            Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    // ---------- Use Case: Stok Awal ----------
    public void stokAwal(int barangId, String tanggal, int stokAwal) {
        repository.stokAwal(barangId, tanggal, stokAwal);
    }

    // ---------- Query Kartu Stok ----------
    public LiveData<List<TransaksiStok>> getKartuStok(int barangId) {
        return repository.getKartuStok(barangId);
    }
}
