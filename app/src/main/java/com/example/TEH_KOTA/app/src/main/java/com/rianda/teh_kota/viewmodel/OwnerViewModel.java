package com.rianda.teh_kota.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.rianda.teh_kota.data.entity.DetailTransaksiEntity;
import com.rianda.teh_kota.data.entity.MenuEntity;
import com.rianda.teh_kota.data.entity.TransaksiEntity;
import com.rianda.teh_kota.data.repository.MenuRepository;
import com.rianda.teh_kota.data.repository.TransaksiRepository;
import com.rianda.teh_kota.util.FormatHelper;

import java.util.List;

public class OwnerViewModel extends AndroidViewModel {

    private final MenuRepository menuRepository;
    private final TransaksiRepository transaksiRepository;

    private final MutableLiveData<DateRange> dateRange = new MutableLiveData<>();

    public static class DateRange {
        public final long start;
        public final long end;

        public DateRange(long start, long end) {
            this.start = start;
            this.end = end;
        }
    }

    public OwnerViewModel(@NonNull Application application) {
        super(application);
        menuRepository = new MenuRepository(application);
        transaksiRepository = new TransaksiRepository(application);

        // Default to Today
        dateRange.setValue(new DateRange(FormatHelper.getStartOfToday(), FormatHelper.getEndOfToday()));
    }

    public void setDateRange(long start, long end) {
        dateRange.setValue(new DateRange(start, end));
    }

    public void resetToToday() {
        dateRange.setValue(new DateRange(FormatHelper.getStartOfToday(), FormatHelper.getEndOfToday()));
    }

    // ==========================================
    // REKAPITULASI & CLOSING HARIAN (DENGAN SQL AGREGASI)
    // ==========================================

    public LiveData<Double> getTotalOmzet() {
        return Transformations.switchMap(dateRange, range ->
                transaksiRepository.getTotalOmzet(range.start, range.end));
    }

    public LiveData<Double> getOmzetTunai() {
        return Transformations.switchMap(dateRange, range ->
                transaksiRepository.getOmzetTunai(range.start, range.end));
    }

    public LiveData<Double> getOmzetQRIS() {
        return Transformations.switchMap(dateRange, range ->
                transaksiRepository.getOmzetQRIS(range.start, range.end));
    }

    public LiveData<Integer> getTransaksiCount() {
        return Transformations.switchMap(dateRange, range ->
                transaksiRepository.getTransaksiCount(range.start, range.end));
    }

    public LiveData<List<TransaksiEntity>> getTransaksiList() {
        return Transformations.switchMap(dateRange, range ->
                transaksiRepository.getTransaksiByDateRange(range.start, range.end));
    }

    public LiveData<List<DetailTransaksiEntity>> getDetailTransaksi(long idTransaksi) {
        return transaksiRepository.getDetailByTransaksiId(idTransaksi);
    }

    // ==========================================
    // MANAJEMEN KATALOG MENU (CRUD)
    // ==========================================

    public LiveData<List<MenuEntity>> getAllMenu() {
        return menuRepository.getAllMenu();
    }

    public void addMenu(MenuEntity menu) {
        menuRepository.insert(menu);
    }

    public void updateMenu(MenuEntity menu) {
        menuRepository.update(menu);
    }

    public void deleteMenu(MenuEntity menu) {
        menuRepository.delete(menu);
    }

    public void deleteMenuById(Long id) {
        menuRepository.deleteById(id);
    }
}
