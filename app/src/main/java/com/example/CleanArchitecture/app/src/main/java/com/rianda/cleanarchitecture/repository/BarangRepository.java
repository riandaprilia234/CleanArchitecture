package com.rianda.cleanarchitecture.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.rianda.cleanarchitecture.database.AppDataBase;
import com.rianda.cleanarchitecture.database.BarangDao;
import com.rianda.cleanarchitecture.database.TransaksiStokDao;
import com.rianda.cleanarchitecture.model.Barang;
import com.rianda.cleanarchitecture.model.TransaksiStok;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BarangRepository {

    private final BarangDao barangDao;
    private final TransaksiStokDao transaksiStokDao;
    private final LiveData<List<Barang>> allBarang;

    public BarangRepository(Application application) {
        AppDataBase db = AppDataBase.getDatabase(application);
        barangDao = db.barangDao();
        transaksiStokDao = db.transaksiStokDao();
        allBarang = barangDao.getAllBarang();
    }

    public LiveData<List<Barang>> getAllBarang() {
        return allBarang;
    }

    /**
     * Insert barang baru dan otomatis mencatat STOK AWAL ke kartu stok.
     */
    public void insert(Barang barang) {
        AppDataBase.databaseWriteExecutor.execute(() -> {
            barangDao.insert(barang);

            // Ambil barang yang baru saja di-insert (pakai nama untuk lookup)
            Barang inserted = barangDao.getBarangByNama(barang.getNamaBarang());
            if (inserted != null && inserted.getStok() > 0) {
                String tanggalHariIni = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        .format(new Date());

                TransaksiStok awal = new TransaksiStok();
                awal.setBarangId(inserted.getId());
                awal.setNoNota("-");
                awal.setTanggal(tanggalHariIni);
                awal.setKeterangan("Stok awal produk");
                awal.setJenis(TransaksiStok.JENIS_AWAL);
                awal.setJumlahMasuk(inserted.getStok());
                awal.setJumlahKeluar(0);
                awal.setSisaStok(inserted.getStok());
                transaksiStokDao.insert(awal);
            }
        });
    }

    public void update(Barang barang) {
        AppDataBase.databaseWriteExecutor.execute(() -> barangDao.update(barang));
    }

    public void delete(Barang barang) {
        AppDataBase.databaseWriteExecutor.execute(() -> barangDao.delete(barang));
    }
}
