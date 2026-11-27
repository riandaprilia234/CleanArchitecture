package com.rianda.tehkota.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class DetailTransaksiWithMenu(
    @Embedded
    val detail: DetailTransaksiEntity,
    @Relation(
        parentColumn = "id_produk",
        entityColumn = "id_produk"
    )
    val menu: MenuEntity?
)

data class TransaksiWithDetail(
    @Embedded
    val transaksi: TransaksiEntity,
    @Relation(
        entity = DetailTransaksiEntity::class,
        parentColumn = "id_transaksi",
        entityColumn = "id_transaksi"
    )
    val details: List<DetailTransaksiWithMenu>
)
