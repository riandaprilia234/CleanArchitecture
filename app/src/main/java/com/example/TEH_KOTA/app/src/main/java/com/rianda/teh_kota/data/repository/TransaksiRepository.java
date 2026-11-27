package com.rianda.teh_kota.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.rianda.teh_kota.data.dao.TransaksiDao;
import com.rianda.teh_kota.data.database.AppDatabase;
import com.rianda.teh_kota.data.entity.DetailTransaksiEntity;
import com.rianda.teh_kota.data.entity.TransaksiEntity;

import java.util.List;

public class TransaksiRepository {

    private final TransaksiDao transaksiDao;

    public interface InsertCallback {
        void onSuccess(TransaksiEntity savedTransaksi, List<DetailTransaksiEntity> savedDetails);
        void onError(String message);
    }

    public TransaksiRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        transaksiDao = db.transaksiDao();
    }

    public void checkout(
            TransaksiEntity transaksi,
            List<DetailTransaksiEntity> details,
            InsertCallback callback
    ) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                long transaksiId = transaksiDao.insertTransaksi(transaksi);
                transaksi.setId_transaksi(transaksiId);

                for (DetailTransaksiEntity detail : details) {
                    detail.setId_transaksi(transaksiId);
                }
                transaksiDao.insertAllDetailTransaksi(details);

                callback.onSuccess(transaksi, details);
            } catch (Exception e) {
                callback.onError("Gagal menyimpan transaksi: " + e.getMessage());
            }
        });
    }

    public LiveData<List<TransaksiEntity>> getAllTransaksi() {
        return transaksiDao.getAllTransaksi();
    }

    public LiveData<List<TransaksiEntity>> getTransaksiByDateRange(long startTime, long endTime) {
        return transaksiDao.getTransaksiByDateRange(startTime, endTime);
    }

    public LiveData<List<DetailTransaksiEntity>> getDetailByTransaksiId(long idTransaksi) {
        return transaksiDao.getDetailByTransaksiId(idTransaksi);
    }

    public LiveData<Double> getTotalOmzet(long startTime, long endTime) {
        return transaksiDao.getTotalOmzet(startTime, endTime);
    }

    public LiveData<Double> getOmzetTunai(long startTime, long endTime) {
        return transaksiDao.getOmzetTunai(startTime, endTime);
    }

    public LiveData<Double> getOmzetQRIS(long startTime, long endTime) {
        return transaksiDao.getOmzetQRIS(startTime, endTime);
    }

    public LiveData<Integer> getTransaksiCount(long startTime, long endTime) {
        return transaksiDao.getTransaksiCount(startTime, endTime);
    }
}
