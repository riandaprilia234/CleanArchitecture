package com.rianda.tehkota.ui.kasir

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rianda.tehkota.data.model.CartItem
import com.rianda.tehkota.databinding.ItemCartBinding
import com.rianda.tehkota.utils.CurrencyUtils

class CartAdapter(
    private val onIncreaseQty: (CartItem) -> Unit,
    private val onDecreaseQty: (CartItem) -> Unit,
    private val onRemoveItem: (CartItem) -> Unit
) : ListAdapter<CartItem, CartAdapter.CartViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CartViewHolder(
        private val binding: ItemCartBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem) {
            binding.tvCartItemName.text = item.menu.nama_menu
            binding.tvCartItemTopping.text = item.catatanTopping
            binding.tvCartItemPrice.text = "${CurrencyUtils.formatRupiah(item.subtotal)} (${CurrencyUtils.formatRupiah(item.menu.harga)}/cup)"
            binding.tvQty.text = item.qty.toString()

            binding.btnPlus.setOnClickListener {
                onIncreaseQty(item)
            }

            binding.btnMinus.setOnClickListener {
                onDecreaseQty(item)
            }

            binding.btnDelete.setOnClickListener {
                onRemoveItem(item)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CartItem>() {
            override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
                return oldItem.menu.id_produk == newItem.menu.id_produk &&
                        oldItem.catatanTopping == newItem.catatanTopping
            }

            override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
                return oldItem.qty == newItem.qty && oldItem.subtotal == newItem.subtotal
            }
        }
    }
}
