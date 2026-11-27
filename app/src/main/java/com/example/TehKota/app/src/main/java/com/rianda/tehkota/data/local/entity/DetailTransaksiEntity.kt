package com.rianda.tehkota.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "detail_transaksi",
    foreignKeys = [
        ForeignKey(
            entity = TransaksiEntity::class,
            parentColumns = ["id_transaksi"],
            childColumns = ["id_transaksi"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["id_transaksi"]),
        Index(value = ["id_produk"])
    ]
)
data class DetailTransaksiEntity(
    @PrimaryKey(autoGenerate = true)
    val id_detail: Long = 0,
    val id_transaksi: Long,
    val id_produk: Long,
    val catatan_topping: String, // Contoh: Less Sugar, Extra Boba/Jelly
    val qty: Int,
    val subtotal: Double
)
