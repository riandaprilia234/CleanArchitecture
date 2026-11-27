package com.rianda.tehkota.ui.kasir

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.rianda.tehkota.R
import com.rianda.tehkota.data.local.entity.MenuEntity
import com.rianda.tehkota.data.local.entity.TransaksiWithDetail
import com.rianda.tehkota.data.local.entity.UserEntity
import com.rianda.tehkota.databinding.ActivityKasirBinding
import com.rianda.tehkota.databinding.DialogAddToCartBinding
import com.rianda.tehkota.databinding.DialogPaymentCashBinding
import com.rianda.tehkota.databinding.DialogPaymentQrisBinding
import com.rianda.tehkota.databinding.DialogTransactionSuccessBinding
import com.rianda.tehkota.ui.auth.LoginActivity
import com.rianda.tehkota.utils.CurrencyUtils
import com.rianda.tehkota.utils.PdfReceiptGenerator
import com.rianda.tehkota.utils.ViewModelFactory
import kotlinx.coroutines.launch

class KasirActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKasirBinding
    private val kasirViewModel: KasirViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    private lateinit var menuAdapter: MenuAdapter
    private lateinit var cartAdapter: CartAdapter

    private var cashierName: String = "Kasir 1"
    private var outletId: String = "TK-01"
    private var userId: Long = 1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKasirBinding.inflate(layoutInflater)
        setContentView(binding.root)

        extractUserSession()
        setupViews()
        setupAdapters()
        setupCategoryChips()
        setupCheckoutButtons()
        observeViewModel()
    }

    private fun extractUserSession() {
        userId = intent.getLongExtra("EXTRA_USER_ID", 1L)
        cashierName = intent.getStringExtra("EXTRA_USER_NAME") ?: "Kasir 1"
        outletId = intent.getStringExtra("EXTRA_OUTLET_ID") ?: "TK-01"

        binding.tvCashierName.text = "Kasir: $cashierName"
        binding.tvOutletId.text = "Outlet: $outletId (OrderFlow POS)"

        kasirViewModel.setCurrentUser(
            UserEntity(
                id_user = userId,
                nama = cashierName,
                pin = "",
                role = "Kasir",
                id_outlet = outletId
            )
        )
    }

    private fun setupViews() {
        binding.btnLogoutKasir.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keluar dari Sesi Kasir?")
                .setMessage("Apakah Anda yakin ingin logout dari akun kasir?")
                .setPositiveButton("Logout") { _, _ ->
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        binding.btnClearCart.setOnClickListener {
            if (kasirViewModel.cartItems.value.isNotEmpty()) {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Hapus Keranjang?")
                    .setMessage("Apakah Anda yakin ingin mengosongkan seluruh pesanan di keranjang?")
                    .setPositiveButton("Hapus") { _, _ ->
                        kasirViewModel.clearCart()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    private fun setupAdapters() {
        // Menu Catalog Grid (2 columns)
        menuAdapter = MenuAdapter { menu ->
            showAddToCartDialog(menu)
        }
        binding.rvMenuCatalog.layoutManager = GridLayoutManager(this, 2)
        binding.rvMenuCatalog.adapter = menuAdapter

        // Cart Items List
        cartAdapter = CartAdapter(
            onIncreaseQty = { item -> kasirViewModel.increaseQty(item) },
            onDecreaseQty = { item -> kasirViewModel.decreaseQty(item) },
            onRemoveItem = { item -> kasirViewModel.removeFromCart(item) }
        )
        binding.rvCartItems.layoutManager = LinearLayoutManager(this)
        binding.rvCartItems.adapter = cartAdapter
    }

    private fun setupCategoryChips() {
        binding.chipGroupMenuCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) {
                binding.chipSemua.isChecked = true
                kasirViewModel.selectCategory("Semua")
                return@setOnCheckedStateChangeListener
            }

            when (checkedIds.first()) {
                R.id.chipSemua -> kasirViewModel.selectCategory("Semua")
                R.id.chipTea -> kasirViewModel.selectCategory("Tea Series")
                R.id.chipYakult -> kasirViewModel.selectCategory("Yakult Series")
                R.id.chipBlend -> kasirViewModel.selectCategory("Blend Series")
                R.id.chipCoffee -> kasirViewModel.selectCategory("Coffee Series")
            }
        }
    }

    private fun setupCheckoutButtons() {
        // TOMBOL BAYAR TUNAI (Vibrant Green)
        binding.btnBayarTunai.setOnClickListener {
            val total = kasirViewModel.totalTagihan.value
            if (total <= 0) {
                Toast.makeText(this, "Silakan pilih menu terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            showCashPaymentDialog(total)
        }

        // TOMBOL BAYAR QRIS (Vibrant Blue)
        binding.btnBayarQris.setOnClickListener {
            val total = kasirViewModel.totalTagihan.value
            if (total <= 0) {
                Toast.makeText(this, "Silakan pilih menu terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            showQrisPaymentDialog(total)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Menu List
                launch {
                    kasirViewModel.menuList.collect { menus ->
                        menuAdapter.submitList(menus)
                    }
                }

                // Cart Items
                launch {
                    kasirViewModel.cartItems.collect { items ->
                        cartAdapter.submitList(items)
                        if (items.isEmpty()) {
                            binding.tvCartEmptyPlaceholder.visibility = View.VISIBLE
                            binding.rvCartItems.visibility = View.GONE
                        } else {
                            binding.tvCartEmptyPlaceholder.visibility = View.GONE
                            binding.rvCartItems.visibility = View.VISIBLE
                        }
                    }
                }

                // Total Item Count
                launch {
                    kasirViewModel.totalItemCount.collect { count ->
                        binding.tvCartTitle.text = "Keranjang ($count cup)"
                    }
                }

                // Total Tagihan (Auto-Calculate)
                launch {
                    kasirViewModel.totalTagihan.collect { total ->
                        binding.tvTotalTagihan.text = CurrencyUtils.formatRupiah(total)
                    }
                }

                // Checkout Status
                launch {
                    kasirViewModel.checkoutState.collect { state ->
                        when (state) {
                            is CheckoutUiState.Idle -> {}
                            is CheckoutUiState.Loading -> {}
                            is CheckoutUiState.Success -> {
                                showTransactionSuccessDialog(state.transaction)
                                kasirViewModel.resetCheckoutState()
                            }
                            is CheckoutUiState.Error -> {
                                Toast.makeText(this@KasirActivity, state.message, Toast.LENGTH_LONG).show()
                                kasirViewModel.resetCheckoutState()
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // DIALOG 1: ADD TO CART (TOPPING & QUANTITY)
    // =========================================================================

    private fun showAddToCartDialog(menu: MenuEntity) {
        val dialog = Dialog(this)
        val dialogBinding = DialogAddToCartBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.tvDialogMenuName.text = menu.nama_menu
        dialogBinding.tvDialogMenuPrice.text = CurrencyUtils.formatRupiah(menu.harga)

        var qty = 1
        dialogBinding.tvDialogQty.text = qty.toString()

        dialogBinding.btnDialogPlus.setOnClickListener {
            qty++
            dialogBinding.tvDialogQty.text = qty.toString()
            dialogBinding.btnConfirmAddToCart.text = "TAMBAH KE PESANAN • ${CurrencyUtils.formatRupiah(menu.harga * qty)}"
        }

        dialogBinding.btnDialogMinus.setOnClickListener {
            if (qty > 1) {
                qty--
                dialogBinding.tvDialogQty.text = qty.toString()
                dialogBinding.btnConfirmAddToCart.text = "TAMBAH KE PESANAN • ${CurrencyUtils.formatRupiah(menu.harga * qty)}"
            }
        }

        dialogBinding.btnConfirmAddToCart.text = "TAMBAH KE PESANAN • ${CurrencyUtils.formatRupiah(menu.harga * qty)}"

        dialogBinding.btnConfirmAddToCart.setOnClickListener {
            val selectedTopping = when (dialogBinding.chipGroupTopping.checkedChipId) {
                R.id.chipLessSugar -> "Less Sugar"
                R.id.chipExtraBoba -> "Extra Boba"
                R.id.chipExtraJelly -> "Extra Jelly"
                R.id.chipLessIce -> "Less Ice"
                else -> "Normal Sugar"
            }

            val customNote = dialogBinding.etCustomNote.text?.toString()?.trim() ?: ""
            val fullToppingNote = if (customNote.isNotEmpty()) {
                "$selectedTopping ($customNote)"
            } else {
                selectedTopping
            }

            kasirViewModel.addToCart(menu, qty, fullToppingNote)
            Toast.makeText(this, "${menu.nama_menu} ($qty) ditambahkan ke pesanan", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    // =========================================================================
    // DIALOG 2: PEMBAYARAN TUNAI (CASH) & AUTO KEMBALIAN
    // =========================================================================

    private fun showCashPaymentDialog(totalTagihan: Double) {
        val dialog = Dialog(this)
        val dialogBinding = DialogPaymentCashBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.tvCashTotalTagihan.text = CurrencyUtils.formatRupiah(totalTagihan)

        fun updateChange(received: Double) {
            val change = received - totalTagihan
            if (change >= 0) {
                dialogBinding.tvCashChange.text = CurrencyUtils.formatRupiah(change)
                dialogBinding.btnProcessCash.isEnabled = true
                dialogBinding.btnProcessCash.alpha = 1.0f
            } else {
                dialogBinding.tvCashChange.text = "Kurang ${CurrencyUtils.formatRupiah(-change)}"
                dialogBinding.btnProcessCash.isEnabled = false
                dialogBinding.btnProcessCash.alpha = 0.5f
            }
        }

        // Quick amount buttons
        dialogBinding.btnQuickExact.setOnClickListener {
            dialogBinding.etCashReceived.setText(totalTagihan.toLong().toString())
        }

        dialogBinding.btnQuick10k.setOnClickListener {
            dialogBinding.etCashReceived.setText("10000")
        }

        dialogBinding.btnQuick20k.setOnClickListener {
            dialogBinding.etCashReceived.setText("20000")
        }

        dialogBinding.btnQuick50k.setOnClickListener {
            dialogBinding.etCashReceived.setText("50000")
        }

        dialogBinding.btnQuick100k.setOnClickListener {
            dialogBinding.etCashReceived.setText("100000")
        }

        dialogBinding.etCashReceived.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val inputStr = s?.toString() ?: ""
                val received = CurrencyUtils.parseRupiah(inputStr)
                updateChange(received)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Default: Uang Pas
        dialogBinding.etCashReceived.setText(totalTagihan.toLong().toString())
        updateChange(totalTagihan)

        dialogBinding.btnCloseCashDialog.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnProcessCash.setOnClickListener {
            val inputStr = dialogBinding.etCashReceived.text?.toString() ?: ""
            val received = CurrencyUtils.parseRupiah(inputStr)
            if (received < totalTagihan) {
                Toast.makeText(this, "Nominal uang diterima kurang!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            dialog.dismiss()
            kasirViewModel.processCashCheckout(received)
        }

        dialog.show()
    }

    // =========================================================================
    // DIALOG 3: PEMBAYARAN QRIS (FULL SCREEN STATIS/DINAMIS)
    // =========================================================================

    private fun showQrisPaymentDialog(totalTagihan: Double) {
        val dialog = Dialog(this)
        val dialogBinding = DialogPaymentQrisBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.tvQrisTotalTagihan.text = CurrencyUtils.formatRupiah(totalTagihan)

        dialogBinding.btnCloseQrisDialog.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnConfirmQris.setOnClickListener {
            dialog.dismiss()
            kasirViewModel.processQrisCheckout()
        }

        dialog.show()
    }

    // =========================================================================
    // DIALOG 4: TRANSAKSI SUKSES & CETAK PDF STRUK / WHATSAPP
    // =========================================================================

    private fun showTransactionSuccessDialog(transaction: TransaksiWithDetail) {
        val dialog = Dialog(this)
        val dialogBinding = DialogTransactionSuccessBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.setCancelable(false)
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val t = transaction.transaksi
        dialogBinding.tvSuccessTransactionId.text = "No. Transaksi: #TK-${t.id_transaksi}"
        dialogBinding.tvSuccessPaymentMethod.text = t.metode_bayar
        dialogBinding.tvSuccessTotal.text = CurrencyUtils.formatRupiah(t.total_tagihan)

        if (t.metode_bayar.equals("Tunai", ignoreCase = true)) {
            dialogBinding.layoutSuccessChange.visibility = View.VISIBLE
            dialogBinding.tvSuccessChange.text = CurrencyUtils.formatRupiah(t.kembalian)
        } else {
            dialogBinding.layoutSuccessChange.visibility = View.GONE
        }

        // FITUR: DIGITAL INVOICING (PDF) & WHATSAPP SHARE
        dialogBinding.btnShareReceiptPdf.setOnClickListener {
            PdfReceiptGenerator.generateAndShareReceipt(
                context = this,
                transaksiWithDetail = transaction,
                cashierName = cashierName,
                outletId = outletId
            )
        }

        dialogBinding.btnNewTransaction.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
