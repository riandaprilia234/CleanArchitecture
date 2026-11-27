package com.rianda.tehkota.ui.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rianda.tehkota.data.local.entity.MenuEntity
import com.rianda.tehkota.data.local.entity.TransaksiWithDetail
import com.rianda.tehkota.data.local.entity.UserEntity
import com.rianda.tehkota.data.repository.OrderFlowRepository
import com.rianda.tehkota.utils.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OwnerViewModel(
    private val repository: OrderFlowRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Selected Date for Closing Report (Default: Today)
    private val _selectedDateTimestamp = MutableStateFlow(System.currentTimeMillis())
    val selectedDateTimestamp: StateFlow<Long> = _selectedDateTimestamp.asStateFlow()

    // =========================================================================
    // FITUR OWNER 1: DASBOR REKAPITULASI HARIAN & SPLITTING OMZET (SQL AGGREGATE)
    // =========================================================================

    val totalOmzet: StateFlow<Double> = _selectedDateTimestamp.flatMapLatest { timestamp ->
        val start = DateUtils.getStartOfDay(timestamp)
        val end = DateUtils.getEndOfDay(timestamp)
        repository.getDailyOmzetTotal(start, end)
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val omzetTunai: StateFlow<Double> = _selectedDateTimestamp.flatMapLatest { timestamp ->
        val start = DateUtils.getStartOfDay(timestamp)
        val end = DateUtils.getEndOfDay(timestamp)
        repository.getDailyOmzetTunai(start, end)
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val omzetQris: StateFlow<Double> = _selectedDateTimestamp.flatMapLatest { timestamp ->
        val start = DateUtils.getStartOfDay(timestamp)
        val end = DateUtils.getEndOfDay(timestamp)
        repository.getDailyOmzetQris(start, end)
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val totalTransaksi: StateFlow<Int> = _selectedDateTimestamp.flatMapLatest { timestamp ->
        val start = DateUtils.getStartOfDay(timestamp)
        val end = DateUtils.getEndOfDay(timestamp)
        repository.getDailyTransactionCount(start, end)
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val dailyTransactions: StateFlow<List<TransaksiWithDetail>> = _selectedDateTimestamp.flatMapLatest { timestamp ->
        val start = DateUtils.getStartOfDay(timestamp)
        val end = DateUtils.getEndOfDay(timestamp)
        repository.getDailyTransactions(start, end)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // =========================================================================
    // FITUR OWNER 2: MANAJEMEN MASTER KATALOG MENU (CRUD)
    // =========================================================================

    val allMenus: StateFlow<List<MenuEntity>> = repository.getAllMenus()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setCurrentUser(user: UserEntity) {
        _currentUser.value = user
    }

    fun setSelectedDate(timestamp: Long) {
        _selectedDateTimestamp.value = timestamp
    }

    fun addMenu(nama: String, kategori: String, harga: Double, onResult: (Boolean, String?) -> Unit) {
        if (nama.isBlank()) {
            onResult(false, "Nama menu tidak boleh kosong!")
            return
        }
        if (harga <= 0) {
            onResult(false, "Harga harus lebih dari 0!")
            return
        }

        viewModelScope.launch {
            try {
                repository.insertMenu(
                    MenuEntity(
                        nama_menu = nama.trim(),
                        kategori = kategori.trim(),
                        harga = harga
                    )
                )
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }

    fun updateMenu(menu: MenuEntity, onResult: (Boolean, String?) -> Unit) {
        if (menu.nama_menu.isBlank()) {
            onResult(false, "Nama menu tidak boleh kosong!")
            return
        }
        if (menu.harga <= 0) {
            onResult(false, "Harga harus lebih dari 0!")
            return
        }

        viewModelScope.launch {
            try {
                repository.updateMenu(menu)
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }

    fun deleteMenu(menu: MenuEntity, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteMenu(menu)
                onResult(true, null)
            } catch (e: Exception) {
                onResult(false, e.message)
            }
        }
    }
}
