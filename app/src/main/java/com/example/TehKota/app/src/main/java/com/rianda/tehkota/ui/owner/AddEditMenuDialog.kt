package com.rianda.tehkota.ui.owner

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import com.rianda.tehkota.R
import com.rianda.tehkota.data.local.entity.MenuEntity
import com.rianda.tehkota.databinding.DialogAddEditMenuBinding

object AddEditMenuDialog {

    fun show(
        context: Context,
        existingMenu: MenuEntity? = null,
        onSave: (nama: String, kategori: String, harga: Double) -> Unit
    ) {
        val dialog = Dialog(context)
        val binding = DialogAddEditMenuBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val isEdit = existingMenu != null
        binding.tvAddEditTitle.text = if (isEdit) "Edit Menu Teh Kota" else "Tambah Menu Baru"
        binding.btnSaveMenu.text = if (isEdit) "Simpan Perubahan" else "Tambah Menu"

        if (isEdit && existingMenu != null) {
            binding.etMenuName.setText(existingMenu.nama_menu)
            binding.etMenuPrice.setText(existingMenu.harga.toLong().toString())

            when (existingMenu.kategori) {
                "Tea Series" -> binding.chipCategoryTea.isChecked = true
                "Yakult Series" -> binding.chipCategoryYakult.isChecked = true
                "Blend Series" -> binding.chipCategoryBlend.isChecked = true
                "Coffee Series" -> binding.chipCategoryCoffee.isChecked = true
                else -> binding.chipCategoryTea.isChecked = true
            }
        }

        binding.btnCancelAddEdit.setOnClickListener {
            dialog.dismiss()
        }

        binding.btnSaveMenu.setOnClickListener {
            val name = binding.etMenuName.text?.toString()?.trim() ?: ""
            val priceStr = binding.etMenuPrice.text?.toString()?.trim() ?: ""
            val price = priceStr.toDoubleOrNull() ?: 0.0

            if (name.isEmpty()) {
                Toast.makeText(context, "Nama menu tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (price <= 0) {
                Toast.makeText(context, "Harga harus lebih dari 0!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val category = when (binding.chipGroupCategory.checkedChipId) {
                R.id.chipCategoryTea -> "Tea Series"
                R.id.chipCategoryYakult -> "Yakult Series"
                R.id.chipCategoryBlend -> "Blend Series"
                R.id.chipCategoryCoffee -> "Coffee Series"
                else -> "Tea Series"
            }

            dialog.dismiss()
            onSave(name, category, price)
        }

        dialog.show()
    }
}
