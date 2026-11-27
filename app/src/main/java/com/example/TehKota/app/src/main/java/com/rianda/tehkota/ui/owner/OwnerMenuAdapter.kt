package com.rianda.tehkota.ui.owner

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rianda.tehkota.R
import com.rianda.tehkota.data.local.entity.MenuEntity
import com.rianda.tehkota.databinding.ItemOwnerMenuBinding
import com.rianda.tehkota.utils.CurrencyUtils

class OwnerMenuAdapter(
    private val onEditClick: (MenuEntity) -> Unit,
    private val onDeleteClick: (MenuEntity) -> Unit
) : ListAdapter<MenuEntity, OwnerMenuAdapter.OwnerMenuViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OwnerMenuViewHolder {
        val binding = ItemOwnerMenuBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OwnerMenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OwnerMenuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class OwnerMenuViewHolder(
        private val binding: ItemOwnerMenuBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(menu: MenuEntity) {
            val context = itemView.context
            binding.tvOwnerMenuName.text = menu.nama_menu
            binding.tvOwnerMenuPrice.text = CurrencyUtils.formatRupiah(menu.harga)
            binding.tvOwnerMenuCategory.text = menu.kategori

            when (menu.kategori) {
                "Tea Series" -> {
                    binding.tvOwnerMenuCategory.setTextColor(ContextCompat.getColor(context, R.color.cat_tea_text))
                    binding.tvOwnerMenuCategory.setBackgroundColor(ContextCompat.getColor(context, R.color.cat_tea))
                }
                "Yakult Series" -> {
                    binding.tvOwnerMenuCategory.setTextColor(ContextCompat.getColor(context, R.color.cat_yakult_text))
                    binding.tvOwnerMenuCategory.setBackgroundColor(ContextCompat.getColor(context, R.color.cat_yakult))
                }
                "Blend Series" -> {
                    binding.tvOwnerMenuCategory.setTextColor(ContextCompat.getColor(context, R.color.cat_blend_text))
                    binding.tvOwnerMenuCategory.setBackgroundColor(ContextCompat.getColor(context, R.color.cat_blend))
                }
                "Coffee Series" -> {
                    binding.tvOwnerMenuCategory.setTextColor(ContextCompat.getColor(context, R.color.cat_coffee_text))
                    binding.tvOwnerMenuCategory.setBackgroundColor(ContextCompat.getColor(context, R.color.cat_coffee))
                }
                else -> {
                    binding.tvOwnerMenuCategory.setTextColor(ContextCompat.getColor(context, R.color.brand_primary))
                    binding.tvOwnerMenuCategory.setBackgroundColor(ContextCompat.getColor(context, R.color.brand_primary_light))
                }
            }

            binding.btnEditMenu.setOnClickListener {
                onEditClick(menu)
            }

            binding.btnDeleteMenu.setOnClickListener {
                onDeleteClick(menu)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<MenuEntity>() {
            override fun areItemsTheSame(oldItem: MenuEntity, newItem: MenuEntity): Boolean {
                return oldItem.id_produk == newItem.id_produk
            }

            override fun areContentsTheSame(oldItem: MenuEntity, newItem: MenuEntity): Boolean {
                return oldItem == newItem
            }
        }
    }
}
