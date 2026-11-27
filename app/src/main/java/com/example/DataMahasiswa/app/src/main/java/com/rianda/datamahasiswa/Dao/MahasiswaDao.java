package com.rianda.datamahasiswa.Dao;

import androidx.room.*;
import com.rianda.datamahasiswa.model.Mahasiswa;
import java.util.List;

@Dao
public interface MahasiswaDao {

    @Insert
    void insert(Mahasiswa mahasiswa);

    @Update
    void update(Mahasiswa mahasiswa);

    @Delete
    void delete(Mahasiswa mahasiswa);

    @Query("SELECT * FROM mahasiswa ORDER BY nama ASC")
    List<Mahasiswa> getAll();
}
