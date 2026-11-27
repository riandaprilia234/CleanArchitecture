package com.rianda.cleanarchitecture.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.rianda.cleanarchitecture.model.Barang;
import com.rianda.cleanarchitecture.repository.BarangRepository;

import java.util.List;

public class BarangViewModel extends AndroidViewModel {

    private final BarangRepository repository;
    private final LiveData<List<Barang>> allBarang;

    public BarangViewModel(@NonNull Application application) {
        super(application);
        repository = new BarangRepository(application);
        allBarang = repository.getAllBarang();
    }

    public LiveData<List<Barang>> getAllBarang() {
        return allBarang;
    }

    public void insert(Barang barang) {
        repository.insert(barang);
    }

    public void update(Barang barang) {
        repository.update(barang);
    }

    public void delete(Barang barang) {
        repository.delete(barang);
    }
}