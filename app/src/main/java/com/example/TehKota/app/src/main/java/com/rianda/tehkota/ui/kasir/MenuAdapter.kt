package com.rianda.tehkota.ui.kasir

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rianda.tehkota.R
import com.rianda.tehkota.data.local.entity.MenuEntity
import com.rianda.tehkota.databinding.ItemMenuGridBinding
import com.rianda.tehkota.utils.CurrencyUtils

class MenuAdapter(
    private val onMenuClick: (MenuEntity) -> Unit
) : ListAdapter<MenuEntity, MenuAdapter.MenuViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemMenuGridBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MenuViewHolder(
        private val binding: ItemMenuGridBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(menu: MenuEntity) {
            val context = itemView.context
            binding.tvMenuName.text = menu.nama_menu
            binding.tvMenuPrice.text = CurrencyUtils.formatRupiah(menu.harga)
            binding.tvCategoryBadge.text = menu.kategori

            // Category badge styling & icons
            when (menu.kategori) {
                "Tea Series" -> {
                    binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(context, R.color.cat_tea_text))
                    binding.ivMenuIcon.setImageResource(R.drawable.ic_tea)
                    binding.ivMenuIcon.setColorFilter(ContextCompat.getColor(context, R.color.brand_primary))
                }
                "Yakult Series" -> {
                    binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(context, R.color.cat_yakult_text))
                    binding.ivMenuIcon.setImageResource(R.drawable.ic_tea)
                    binding.ivMenuIcon.setColorFilter(ContextCompat.getColor(context, R.color.brand_accent))
                }
                "Blend Series" -> {
                    binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(context, R.color.cat_blend_text))
                    binding.ivMenuIcon.setImageResource(R.drawable.ic_tea)
                    binding.ivMenuIcon.setColorFilter(ContextCompat.getColor(context, R.color.cat_blend_text))
                }
                "Coffee Series" -> {
                    binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(context, R.color.cat_coffee_text))
                    binding.ivMenuIcon.setImageResource(R.drawable.ic_tea)
                    binding.ivMenuIcon.setColorFilter(ContextCompat.getColor(context, R.color.cat_coffee_text))
                }
                else -> {
                    binding.tvCategoryBadge.setTextColor(ContextCompat.getColor(context, R.color.brand_primary))
                    binding.ivMenuIcon.setImageResource(R.drawable.ic_tea)
                }
            }

            binding.btnAddToCart.setOnClickListener {
                onMenuClick(menu)
            }

            itemView.setOnClickListener {
                onMenuClick(menu)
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
