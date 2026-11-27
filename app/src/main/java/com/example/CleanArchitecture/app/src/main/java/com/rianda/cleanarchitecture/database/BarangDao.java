package com.rianda.cleanarchitecture.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.rianda.cleanarchitecture.model.Barang;

import java.util.List;

@Dao
public interface BarangDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Barang barang);

    @Update
    void update(Barang barang);

    @Delete
    void delete(Barang barang);

    @Query("SELECT * FROM barang ORDER BY id DESC")
    LiveData<List<Barang>> getAllBarang();

    @Query("SELECT * FROM barang WHERE id = :barangId LIMIT 1")
    Barang getBarangById(int barangId);

    @Query("SELECT * FROM barang WHERE nama_barang = :nama ORDER BY id DESC LIMIT 1")
    Barang getBarangByNama(String nama);
}