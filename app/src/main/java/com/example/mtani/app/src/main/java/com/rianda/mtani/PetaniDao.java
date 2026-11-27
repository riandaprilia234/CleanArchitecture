package com.rianda.mtani;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PetaniDao {
    @Insert
    void insert(Petani petani);

    @Query("SELECT * FROM petani ORDER BY id DESC")
    List<Petani> getAllPetani();
    
    @Query("SELECT * FROM petani WHERE nik = :nik LIMIT 1")
    Petani getPetaniByNik(String nik);
}
