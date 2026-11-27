package com.rianda.tehkota.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rianda.tehkota.data.local.entity.MenuEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {
    @Query("SELECT * FROM menus ORDER BY kategori ASC, nama_menu ASC")
    fun getAllMenus(): Flow<List<MenuEntity>>

    @Query("SELECT * FROM menus WHERE kategori = :kategori ORDER BY nama_menu ASC")
    fun getMenusByKategori(kategori: String): Flow<List<MenuEntity>>

    @Query("SELECT * FROM menus WHERE id_produk = :id LIMIT 1")
    suspend fun getMenuById(id: Long): MenuEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenu(menu: MenuEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(menus: List<MenuEntity>)

    @Update
    suspend fun updateMenu(menu: MenuEntity)

    @Delete
    suspend fun deleteMenu(menu: MenuEntity)

    @Query("SELECT COUNT(*) FROM menus")
    suspend fun getMenuCount(): Int
}
