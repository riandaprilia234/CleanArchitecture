package com.rianda.teh_kota.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.rianda.teh_kota.data.dao.MenuDao;
import com.rianda.teh_kota.data.database.AppDatabase;
import com.rianda.teh_kota.data.entity.MenuEntity;

import java.util.List;

public class MenuRepository {

    private final MenuDao menuDao;
    private final LiveData<List<MenuEntity>> allMenu;

    public MenuRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        menuDao = db.menuDao();
        allMenu = menuDao.getAllMenu();
    }

    public LiveData<List<MenuEntity>> getAllMenu() {
        return allMenu;
    }

    public LiveData<List<MenuEntity>> getMenuByKategori(String kategori) {
        return menuDao.getMenuByKategori(kategori);
    }

    public void insert(MenuEntity menu) {
        AppDatabase.databaseWriteExecutor.execute(() -> menuDao.insert(menu));
    }

    public void update(MenuEntity menu) {
        AppDatabase.databaseWriteExecutor.execute(() -> menuDao.update(menu));
    }

    public void delete(MenuEntity menu) {
        AppDatabase.databaseWriteExecutor.execute(() -> menuDao.delete(menu));
    }

    public void deleteById(Long id) {
        AppDatabase.databaseWriteExecutor.execute(() -> menuDao.deleteById(id));
    }
}
