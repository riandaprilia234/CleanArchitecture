package com.rianda.tehkota.ui.kasir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rianda.tehkota.data.local.entity.DetailTransaksiEntity
import com.rianda.tehkota.data.local.entity.MenuEntity
import com.rianda.tehkota.data.local.entity.TransaksiEntity
import com.rianda.tehkota.data.local.entity.TransaksiWithDetail
import com.rianda.tehkota.data.local.entity.UserEntity
import com.rianda.tehkota.data.model.CartItem
import com.rianda.tehkota.data.repository.OrderFlowRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class CheckoutUiState {
    object Idle : CheckoutUiState()
    object Loading : CheckoutUiState()
    data class Success(val transaction: TransaksiWithDetail) : CheckoutUiState()
    data class Error(val message: String) : CheckoutUiState()
}

class KasirViewModel(
    private val repository: OrderFlowRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val menuList: StateFlow<List<MenuEntity>> = _selectedCategory.flatMapLatest { category ->
        if (category == "Semua") {
            repository.getAllMenus()
        } else {
            repository.getMenusByKategori(category)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Cart Management
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    // Real-time calculated totals
    val totalItemCount: StateFlow<Int> = _cartItems.combine(_cartItems) { items, _ ->
        items.sumOf { it.qty }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val totalTagihan: StateFlow<Double> = _cartItems.combine(_cartItems) { items, _ ->
        items.sumOf { it.subtotal }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    private val _checkoutState = MutableStateFlow<CheckoutUiState>(CheckoutUiState.Idle)
    val checkoutState: StateFlow<CheckoutUiState> = _checkoutState.asStateFlow()

    fun setCurrentUser(user: UserEntity) {
        _currentUser.value = user
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun addToCart(menu: MenuEntity, qty: Int = 1, topping: String = "Normal Sugar") {
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst {
            it.menu.id_produk == menu.id_produk && it.catatanTopping.equals(topping, ignoreCase = true)
        }

        if (existingIndex >= 0) {
            val existingItem = currentList[existingIndex]
            val updatedQty = existingItem.qty + qty
            currentList[existingIndex] = existingItem.copy(
                qty = updatedQty,
                subtotal = menu.harga * updatedQty
            )
        } else {
            currentList.add(
                CartItem(
                    menu = menu,
                    qty = qty,
                    catatanTopping = topping,
                    subtotal = menu.harga * qty
                )
            )
        }
        _cartItems.value = currentList
    }

    fun increaseQty(item: CartItem) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOf(item)
        if (index >= 0) {
            val newQty = item.qty + 1
            currentList[index] = item.copy(qty = newQty, subtotal = item.menu.harga * newQty)
            _cartItems.value = currentList
        }
    }

    fun decreaseQty(item: CartItem) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOf(item)
        if (index >= 0) {
            if (item.qty > 1) {
                val newQty = item.qty - 1
                currentList[index] = item.copy(qty = newQty, subtotal = item.menu.harga * newQty)
                _cartItems.value = currentList
            } else {
                currentList.removeAt(index)
                _cartItems.value = currentList
            }
        }
    }

    fun removeFromCart(item: CartItem) {
        val currentList = _cartItems.value.toMutableList()
        currentList.remove(item)
        _cartItems.value = currentList
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    // ==========================================
    // CHECKOUT PROCESS (TUNAI & QRIS)
    // ==========================================

    fun processCashCheckout(uangDiterima: Double) {
        val total = totalTagihan.value
        if (total <= 0) {
            _checkoutState.value = CheckoutUiState.Error("Keranjang pesanan masih kosong!")
            return
        }

        if (uangDiterima < total) {
            _checkoutState.value = CheckoutUiState.Error("Uang yang diterima kurang dari total tagihan!")
            return
        }

        val kembalian = uangDiterima - total
        val userId = _currentUser.value?.id_user ?: 1L

        executeCheckout(
            metodeBayar = "Tunai",
            totalTagihan = total,
            uangDiterima = uangDiterima,
            kembalian = kembalian,
            userId = userId
        )
    }

    fun processQrisCheckout() {
        val total = totalTagihan.value
        if (total <= 0) {
            _checkoutState.value = CheckoutUiState.Error("Keranjang pesanan masih kosong!")
            return
        }

        val userId = _currentUser.value?.id_user ?: 1L

        executeCheckout(
            metodeBayar = "QRIS",
            totalTagihan = total,
            uangDiterima = total,
            kembalian = 0.0,
            userId = userId
        )
    }

    private fun executeCheckout(
        metodeBayar: String,
        totalTagihan: Double,
        uangDiterima: Double,
        kembalian: Double,
        userId: Long
    ) {
        _checkoutState.value = CheckoutUiState.Loading
        viewModelScope.launch {
            try {
                val transaksi = TransaksiEntity(
                    id_user = userId,
                    waktu_transaksi = System.currentTimeMillis(),
                    metode_bayar = metodeBayar,
                    total_tagihan = totalTagihan,
                    uang_diterima = uangDiterima,
                    kembalian = kembalian
                )

                val details = _cartItems.value.map { item ->
                    DetailTransaksiEntity(
                        id_transaksi = 0, // Assigned inside DAO transaction
                        id_produk = item.menu.id_produk,
                        catatan_topping = item.catatanTopping,
                        qty = item.qty,
                        subtotal = item.subtotal
                    )
                }

                val transactionId = repository.processCheckout(transaksi, details)
                val fullTransaction = repository.getTransaksiWithDetailById(transactionId)

                if (fullTransaction != null) {
                    clearCart()
                    _checkoutState.value = CheckoutUiState.Success(fullTransaction)
                } else {
                    _checkoutState.value = CheckoutUiState.Error("Gagal memuat rincian transaksi!")
                }
            } catch (e: Exception) {
                _checkoutState.value = CheckoutUiState.Error("Gagal menyimpan transaksi: ${e.message}")
            }
        }
    }

    fun resetCheckoutState() {
        _checkoutState.value = CheckoutUiState.Idle
    }
}
