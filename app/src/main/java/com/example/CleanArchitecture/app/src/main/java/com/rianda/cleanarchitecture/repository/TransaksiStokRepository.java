package com.rianda.cleanarchitecture.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.rianda.cleanarchitecture.database.AppDataBase;
import com.rianda.cleanarchitecture.database.BarangDao;
import com.rianda.cleanarchitecture.database.TransaksiStokDao;
import com.rianda.cleanarchitecture.model.Barang;
import com.rianda.cleanarchitecture.model.TransaksiStok;

import java.util.List;

/**
 * Repository — Use Case:
 *   - stokMasuk()  : mencatat penerimaan stok beserta nota
 *   - stokKeluar() : mencatat pengeluaran stok beserta nota
 * Proses bisnis:
 *   1. Ambil sisa stok terkini dari tabel transaksi (bukan dari kolom stok di Barang,
 *      agar sumber kebenaran hanya satu tempat).
 *   2. Hitung sisa baru.
 *   3. Insert baris TransaksiStok.
 *   4. Update kolom stok di Barang agar sinkron (untuk tampilan list).
 */
public class TransaksiStokRepository {

    private final TransaksiStokDao transaksiStokDao;
    private final BarangDao barangDao;

    public TransaksiStokRepository(Application application) {
        AppDataBase db = AppDataBase.getDatabase(application);
        transaksiStokDao = db.transaksiStokDao();
        barangDao = db.barangDao();
    }

    // ------------------------------------------------------------------ //
    //  USE CASE: Stok Masuk
    // ------------------------------------------------------------------ //
    /**
     * @param barangId     id barang yang menerima stok
     * @param noNota       nomor nota / referensi (mis. "NOT-20241101-001")
     * @param tanggal      tanggal transaksi "yyyy-MM-dd"
     * @param keterangan   keterangan bebas
     * @param jumlahMasuk  unit yang masuk (> 0)
     */

    public void stokMasuk(int barangId, String noNota, String tanggal,
                          String keterangan, int jumlahMasuk) {
        AppDataBase.databaseWriteExecutor.execute(() -> {
            int sisaSebelum = transaksiStokDao.getSisaStokTerkini(barangId);
            int sisaBaru    = sisaSebelum + jumlahMasuk;
// menyimpan baris nota transaksi masul
            TransaksiStok t = new TransaksiStok();
            t.setBarangId(barangId);
            t.setNoNota(noNota);
            t.setTanggal(tanggal);
            t.setKeterangan(keterangan);
            t.setJenis(TransaksiStok.JENIS_MASUK);
            t.setJumlahMasuk(jumlahMasuk);
            t.setJumlahKeluar(0);
            t.setSisaStok(sisaBaru);

            transaksiStokDao.insert(t);

            // update  kolom stok di tabel barang
            Barang barang = barangDao.getBarangById(barangId);
            if (barang != null) {
                barang.setStok(sisaBaru);
                barangDao.update(barang);
            }
        });
    }

    // ------------------------------------------------------------------ //
    //  USE CASE: Stok Keluar
    // ------------------------------------------------------------------ //
    /**
     * @param barangId      id barang yang mengeluarkan stok
     * @param noNota        nomor nota / referensi
     * @param tanggal       tanggal transaksi "yyyy-MM-dd"
     * @param keterangan    keterangan bebas
     * @param jumlahKeluar  unit yang keluar (> 0)
     * @return true jika berhasil, false jika stok tidak cukup
     */
    //Ambil sisa stok terakhir dari database
    //→ tambahkan dengan jumlah barang masuk
    //→ buat nota baru di tabel transaksi_stok
    //→ perbarui kolom stok di tabel barang

    public boolean stokKeluar(int barangId, String noNota, String tanggal,
                               String keterangan, int jumlahKeluar) {
        // Karena Room tidak boleh diakses di main thread, kita gunakan Future
        final boolean[] result = {false};
        try {
            java.util.concurrent.Future<?> future =
                AppDataBase.databaseWriteExecutor.submit(() -> {
                    // stok keluar
                    //ambil sisa sebelum
                    int sisaSebelum = transaksiStokDao.getSisaStokTerkini(barangId);

                    //kode jika tidak berhasil
                    if (sisaSebelum < jumlahKeluar) {
                        result[0] = false;
                        return;// lamgsung keluar , tidak ada yg disimpan
                    }
                    //hitung sisa baru
                    //stok berhasil
                    int sisaBaru = sisaSebelum - jumlahKeluar;
                    // simpan baris nota transaksi masuk
                    TransaksiStok t = new TransaksiStok();
                    t.setBarangId(barangId);
                    t.setNoNota(noNota);
                    t.setTanggal(tanggal);
                    t.setKeterangan(keterangan);
                    t.setJenis(TransaksiStok.JENIS_KELUAR);
                    t.setJumlahMasuk(0);
                    t.setJumlahKeluar(jumlahKeluar);
                    t.setSisaStok(sisaBaru);
                    transaksiStokDao.insert(t);

                    // update stok  di tabel barang
                    Barang barang = barangDao.getBarangById(barangId);
                    if (barang != null) {
                        barang.setStok(sisaBaru);
                        barangDao.update(barang);
                    }
                    result[0] = true; // berhasil
                });
            future.get(); // tunggu selesai supaya bisa kembalikan hasil
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result[0];
    }

    // ------------------------------------------------------------------ //
    //  USE CASE: Inisialisasi stok awal saat barang pertama dibuat
    // ------------------------------------------------------------------ //
    public void stokAwal(int barangId, String tanggal, int stokAwal) {
        AppDataBase.databaseWriteExecutor.execute(() -> {
            TransaksiStok t = new TransaksiStok();
            t.setBarangId(barangId);
            t.setNoNota("-");
            t.setTanggal(tanggal);
            t.setKeterangan("Stok awal produk");
            t.setJenis(TransaksiStok.JENIS_AWAL);
            t.setJumlahMasuk(stokAwal);
            t.setJumlahKeluar(0);
            t.setSisaStok(stokAwal);
            transaksiStokDao.insert(t);
        });
    }

    // ------------------------------------------------------------------ //
    //  Query untuk Kartu Stok (LiveData)
    // ------------------------------------------------------------------ //
    public LiveData<List<TransaksiStok>> getKartuStok(int barangId) {
        return transaksiStokDao.getTransaksiByBarang(barangId);
    }
}
