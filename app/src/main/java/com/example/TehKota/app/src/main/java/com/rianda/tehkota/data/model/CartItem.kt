package com.rianda.tehkota.data.model

import com.rianda.tehkota.data.local.entity.MenuEntity

data class CartItem(
    val menu: MenuEntity,
    var qty: Int,
    var catatanTopping: String = "Normal Sugar",
    var subtotal: Double = menu.harga * qty
) {
    fun recalculateSubtotal() {
        subtotal = menu.harga * qty
    }
}
