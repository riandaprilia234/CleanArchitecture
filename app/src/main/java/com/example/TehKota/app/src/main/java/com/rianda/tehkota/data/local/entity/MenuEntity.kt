package com.rianda.tehkota.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menus")
data class MenuEntity(
    @PrimaryKey(autoGenerate = true)
    val id_produk: Long = 0,
    val nama_menu: String,
    val kategori: String, // "Tea Series", "Yakult Series", "Blend Series", "Coffee Series"
    val harga: Double
)
