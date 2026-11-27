package com.rianda.teh_kota.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.rianda.teh_kota.data.entity.MenuEntity;

import java.util.List;

@Dao
public interface MenuDao {

    @Query("SELECT * FROM tbl_menu ORDER BY kategori ASC, nama_menu ASC")
    LiveData<List<MenuEntity>> getAllMenu();

    @Query("SELECT * FROM tbl_menu WHERE kategori = :kategori ORDER BY nama_menu ASC")
    LiveData<List<MenuEntity>> getMenuByKategori(String kategori);

    @Query("SELECT * FROM tbl_menu WHERE id_produk = :id LIMIT 1")
    MenuEntity getMenuById(Long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(MenuEntity menu);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MenuEntity> menus);

    @Update
    int update(MenuEntity menu);

    @Delete
    int delete(MenuEntity menu);

    @Query("DELETE FROM tbl_menu WHERE id_produk = :id")
    int deleteById(Long id);

    @Query("SELECT COUNT(*) FROM tbl_menu")
    int getMenuCount();
}
