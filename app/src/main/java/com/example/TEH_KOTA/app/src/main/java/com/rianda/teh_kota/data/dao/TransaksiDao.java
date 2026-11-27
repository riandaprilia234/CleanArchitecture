package com.rianda.teh_kota.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.rianda.teh_kota.data.entity.DetailTransaksiEntity;
import com.rianda.teh_kota.data.entity.TransaksiEntity;

import java.util.List;

@Dao
public interface TransaksiDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertTransaksi(TransaksiEntity transaksi);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertDetailTransaksi(DetailTransaksiEntity detail);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAllDetailTransaksi(List<DetailTransaksiEntity> details);

    @Query("SELECT * FROM tbl_transaksi ORDER BY waktu_transaksi DESC")
    LiveData<List<TransaksiEntity>> getAllTransaksi();

    @Query("SELECT * FROM tbl_transaksi WHERE waktu_transaksi >= :startTime AND waktu_transaksi <= :endTime ORDER BY waktu_transaksi DESC")
    LiveData<List<TransaksiEntity>> getTransaksiByDateRange(long startTime, long endTime);

    @Query("SELECT * FROM tbl_transaksi WHERE id_transaksi = :idTransaksi LIMIT 1")
    TransaksiEntity getTransaksiById(long idTransaksi);

    @Query("SELECT * FROM tbl_detail_transaksi WHERE id_transaksi = :idTransaksi ORDER BY id_detail ASC")
    LiveData<List<DetailTransaksiEntity>> getDetailByTransaksiId(long idTransaksi);

    @Query("SELECT * FROM tbl_detail_transaksi WHERE id_transaksi = :idTransaksi ORDER BY id_detail ASC")
    List<DetailTransaksiEntity> getDetailListSync(long idTransaksi);

    // ==========================================
    // SQL AGREGASI UNTUK OWNER CLOSING & REKAPITULASI
    // ==========================================

    @Query("SELECT COALESCE(SUM(total_tagihan), 0.0) FROM tbl_transaksi WHERE waktu_transaksi >= :startTime AND waktu_transaksi <= :endTime")
    LiveData<Double> getTotalOmzet(long startTime, long endTime);

    @Query("SELECT COALESCE(SUM(total_tagihan), 0.0) FROM tbl_transaksi WHERE metode_bayar = 'Tunai' AND waktu_transaksi >= :startTime AND waktu_transaksi <= :endTime")
    LiveData<Double> getOmzetTunai(long startTime, long endTime);

    @Query("SELECT COALESCE(SUM(total_tagihan), 0.0) FROM tbl_transaksi WHERE metode_bayar = 'QRIS' AND waktu_transaksi >= :startTime AND waktu_transaksi <= :endTime")
    LiveData<Double> getOmzetQRIS(long startTime, long endTime);

    @Query("SELECT COUNT(*) FROM tbl_transaksi WHERE waktu_transaksi >= :startTime AND waktu_transaksi <= :endTime")
    LiveData<Integer> getTransaksiCount(long startTime, long endTime);
}
