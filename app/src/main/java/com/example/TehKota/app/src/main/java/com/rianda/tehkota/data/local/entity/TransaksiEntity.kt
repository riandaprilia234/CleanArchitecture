package com.rianda.tehkota.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transaksi")
data class TransaksiEntity(
    @PrimaryKey(autoGenerate = true)
    val id_transaksi: Long = 0,
    val id_user: Long,
    val waktu_transaksi: Long,
    val metode_bayar: String, // "Tunai" or "QRIS"
    val total_tagihan: Double,
    val uang_diterima: Double,
    val kembalian: Double
)
