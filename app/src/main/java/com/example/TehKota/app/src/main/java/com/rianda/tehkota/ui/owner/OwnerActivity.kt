package com.rianda.tehkota.ui.owner

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.rianda.tehkota.data.local.entity.UserEntity
import com.rianda.tehkota.databinding.ActivityOwnerBinding
import com.rianda.tehkota.ui.auth.LoginActivity
import com.rianda.tehkota.utils.CurrencyUtils
import com.rianda.tehkota.utils.DateUtils
import com.rianda.tehkota.utils.PdfReceiptGenerator
import com.rianda.tehkota.utils.ViewModelFactory
import kotlinx.coroutines.launch
import java.util.Calendar

class OwnerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOwnerBinding
    private val ownerViewModel: OwnerViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    private lateinit var transactionAdapter: OwnerTransactionAdapter
    private lateinit var menuAdapter: OwnerMenuAdapter

    private var ownerName: String = "Owner Utama"
    private var outletId: String = "TK-01"
    private var userId: Long = 2L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOwnerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        extractUserSession()
        setupViews()
        setupTabs()
        setupAdapters()
        observeViewModel()
    }

    private fun extractUserSession() {
        userId = intent.getLongExtra("EXTRA_USER_ID", 2L)
        ownerName = intent.getStringExtra("EXTRA_USER_NAME") ?: "Owner Utama"
        outletId = intent.getStringExtra("EXTRA_OUTLET_ID") ?: "TK-01"

        binding.tvOwnerName.text = "Owner: $ownerName"
        binding.tvOwnerOutlet.text = "Outlet: $outletId • Mode Pemilik & Laporan"

        ownerViewModel.setCurrentUser(
            UserEntity(
                id_user = userId,
                nama = ownerName,
                pin = "",
                role = "Owner",
                id_outlet = outletId
            )
        )
    }

    private fun setupViews() {
        // Logout
        binding.btnLogoutOwner.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keluar dari Sesi Owner?")
                .setMessage("Apakah Anda yakin ingin keluar dari dashboard owner?")
                .setPositiveButton("Logout") { _, _ ->
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // Date Picker for Closing Report
        binding.btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        // Add Menu Button (CRUD)
        binding.btnAddNewMenu.setOnClickListener {
            AddEditMenuDialog.show(this) { name, category, price ->
                ownerViewModel.addMenu(name, category, price) { success, error ->
                    if (success) {
                        Toast.makeText(this, "Menu $name berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Gagal: $error", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = ownerViewModel.selectedDateTimestamp.value

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val newCalendar = Calendar.getInstance().apply {
                    set(Calendar.YEAR, selectedYear)
                    set(Calendar.MONTH, selectedMonth)
                    set(Calendar.DAY_OF_MONTH, selectedDay)
                }
                ownerViewModel.setSelectedDate(newCalendar.timeInMillis)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    private fun setupTabs() {
        binding.tabLayoutOwner.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        binding.layoutTabRekapitulasi.visibility = View.VISIBLE
                        binding.layoutTabMenuManagement.visibility = View.GONE
                    }
                    1 -> {
                        binding.layoutTabRekapitulasi.visibility = View.GONE
                        binding.layoutTabMenuManagement.visibility = View.VISIBLE
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupAdapters() {
        // 1. Transaction Adapter
        transactionAdapter = OwnerTransactionAdapter { item ->
            // Detail dialog with PDF share option
            MaterialAlertDialogBuilder(this)
                .setTitle("Rincian Transaksi #TK-${item.transaksi.id_transaksi}")
                .setMessage(
                    "Waktu: ${DateUtils.formatDateTime(item.transaksi.waktu_transaksi)}\n" +
                    "Metode: ${item.transaksi.metode_bayar}\n" +
                    "Total: ${CurrencyUtils.formatRupiah(item.transaksi.total_tagihan)}\n\n" +
                    "Item Pesanan:\n" +
                    item.details.joinToString("\n") { detail ->
                        "• ${detail.detail.qty}x ${detail.menu?.nama_menu ?: "Item"} (${detail.detail.catatan_topping}) = ${CurrencyUtils.formatRupiah(detail.detail.subtotal)}"
                    }
                )
                .setPositiveButton("Cetak / Bagikan Struk") { _, _ ->
                    PdfReceiptGenerator.generateAndShareReceipt(
                        context = this,
                        transaksiWithDetail = item,
                        cashierName = ownerName,
                        outletId = outletId
                    )
                }
                .setNegativeButton("Tutup", null)
                .show()
        }
        binding.rvOwnerTransactions.layoutManager = LinearLayoutManager(this)
        binding.rvOwnerTransactions.adapter = transactionAdapter

        // 2. Menu Catalog Adapter (CRUD)
        menuAdapter = OwnerMenuAdapter(
            onEditClick = { menu ->
                AddEditMenuDialog.show(this, existingMenu = menu) { name, category, price ->
                    val updatedMenu = menu.copy(
                        nama_menu = name,
                        kategori = category,
                        harga = price
                    )
                    ownerViewModel.updateMenu(updatedMenu) { success, error ->
                        if (success) {
                            Toast.makeText(this, "Menu diperbarui!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Gagal: $error", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onDeleteClick = { menu ->
                MaterialAlertDialogBuilder(this)
                    .setTitle("Hapus Menu?")
                    .setMessage("Apakah Anda yakin ingin menghapus '${menu.nama_menu}' dari katalog?")
                    .setPositiveButton("Hapus") { _, _ ->
                        ownerViewModel.deleteMenu(menu) { success, error ->
                            if (success) {
                                Toast.makeText(this, "Menu dihapus", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this, "Gagal: $error", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )
        binding.rvOwnerMenuList.layoutManager = LinearLayoutManager(this)
        binding.rvOwnerMenuList.adapter = menuAdapter
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Selected Date Label
                launch {
                    ownerViewModel.selectedDateTimestamp.collect { timestamp ->
                        binding.tvSelectedDateLabel.text = "Laporan Tanggal: ${DateUtils.formatDateOnly(timestamp)}"
                    }
                }

                // Total Omzet Harian
                launch {
                    ownerViewModel.totalOmzet.collect { total ->
                        binding.tvTotalOmzet.text = CurrencyUtils.formatRupiah(total)
                    }
                }

                // Splitting 1: Omzet Tunai (Laci)
                launch {
                    ownerViewModel.omzetTunai.collect { tunai ->
                        binding.tvOmzetTunai.text = CurrencyUtils.formatRupiah(tunai)
                    }
                }

                // Splitting 2: Omzet QRIS (Digital)
                launch {
                    ownerViewModel.omzetQris.collect { qris ->
                        binding.tvOmzetQris.text = CurrencyUtils.formatRupiah(qris)
                    }
                }

                // Total Transaksi Count
                launch {
                    ownerViewModel.totalTransaksi.collect { count ->
                        binding.tvTotalTransaksiCount.text = "Dari total $count transaksi berhasil"
                    }
                }

                // Transactions List
                launch {
                    ownerViewModel.dailyTransactions.collect { transactions ->
                        transactionAdapter.submitList(transactions)
                        if (transactions.isEmpty()) {
                            binding.tvEmptyTransactions.visibility = View.VISIBLE
                        } else {
                            binding.tvEmptyTransactions.visibility = View.GONE
                        }
                    }
                }

                // All Menus List (CRUD)
                launch {
                    ownerViewModel.allMenus.collect { menus ->
                        menuAdapter.submitList(menus)
                        binding.tvMenuCountLabel.text = "Katalog Menu Teh Kota (${menus.size} Item)"
                    }
                }
            }
        }
    }
}
