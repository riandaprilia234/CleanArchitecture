package com.rianda.teh_kota.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.rianda.teh_kota.data.entity.UserEntity;

import java.util.List;

@Dao
public interface UserDao {

    @Query("SELECT * FROM tbl_user WHERE pin = :pin LIMIT 1")
    UserEntity login(String pin);

    @Query("SELECT * FROM tbl_user WHERE id_user = :idUser LIMIT 1")
    UserEntity getUserById(Long idUser);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(UserEntity user);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UserEntity> users);

    @Query("SELECT COUNT(*) FROM tbl_user")
    int getUserCount();

    @Query("SELECT * FROM tbl_user ORDER BY nama ASC")
    LiveData<List<UserEntity>> getAllUsers();
}
