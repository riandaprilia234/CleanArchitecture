package com.rianda.cleanarchitecture.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.rianda.cleanarchitecture.model.TransaksiStok;

import java.util.List;

@Dao
public interface TransaksiStokDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(TransaksiStok transaksi);

    @Delete
    void delete(TransaksiStok transaksi);

    /** Semua transaksi milik satu barang, diurutkan dari yang terlama (untuk kartu stok) */
    @Query("SELECT * FROM transaksi_stok WHERE barang_id = :barangId ORDER BY id ASC")
    LiveData<List<TransaksiStok>> getTransaksiByBarang(int barangId);

    /** Sisa stok terkini (baris terakhir) untuk suatu barang */
    @Query("SELECT sisa_stok FROM transaksi_stok WHERE barang_id = :barangId ORDER BY id DESC LIMIT 1")
    int getSisaStokTerkini(int barangId);

    /** Semua transaksi (live), berguna untuk laporan global */
    @Query("SELECT * FROM transaksi_stok ORDER BY id DESC")
    LiveData<List<TransaksiStok>> getAllTransaksi();
}
