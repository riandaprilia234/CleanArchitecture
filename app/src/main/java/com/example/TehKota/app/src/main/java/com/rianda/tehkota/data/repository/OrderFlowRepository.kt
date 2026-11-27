package com.rianda.tehkota.data.repository

import com.rianda.tehkota.data.local.dao.MenuDao
import com.rianda.tehkota.data.local.dao.TransaksiDao
import com.rianda.tehkota.data.local.dao.UserDao
import com.rianda.tehkota.data.local.database.AppDatabase
import com.rianda.tehkota.data.local.entity.DetailTransaksiEntity
import com.rianda.tehkota.data.local.entity.MenuEntity
import com.rianda.tehkota.data.local.entity.TransaksiEntity
import com.rianda.tehkota.data.local.entity.TransaksiWithDetail
import com.rianda.tehkota.data.local.entity.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class OrderFlowRepository(
    private val database: AppDatabase
) {
    private val userDao: UserDao = database.userDao()
    private val menuDao: MenuDao = database.menuDao()
    private val transaksiDao: TransaksiDao = database.transaksiDao()

    suspend fun ensureSeedData() = withContext(Dispatchers.IO) {
        AppDatabase.populateInitialData(database)
    }

    // ==========================================
    // 1. AUTHENTICATION (USER)
    // ==========================================

    suspend fun validatePin(pin: String): UserEntity? = withContext(Dispatchers.IO) {
        userDao.getUserByPin(pin)
    }

    suspend fun getUserById(userId: Long): UserEntity? = withContext(Dispatchers.IO) {
        userDao.getUserById(userId)
    }

    fun getAllUsers(): Flow<List<UserEntity>> = userDao.getAllUsers()

    suspend fun insertUser(user: UserEntity): Long = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }

    // ==========================================
    // 2. MASTER MENU (CRUD)
    // ==========================================

    fun getAllMenus(): Flow<List<MenuEntity>> = menuDao.getAllMenus()

    fun getMenusByKategori(kategori: String): Flow<List<MenuEntity>> =
        menuDao.getMenusByKategori(kategori)

    suspend fun insertMenu(menu: MenuEntity): Long = withContext(Dispatchers.IO) {
        menuDao.insertMenu(menu)
    }

    suspend fun updateMenu(menu: MenuEntity) = withContext(Dispatchers.IO) {
        menuDao.updateMenu(menu)
    }

    suspend fun deleteMenu(menu: MenuEntity) = withContext(Dispatchers.IO) {
        menuDao.deleteMenu(menu)
    }

    // ==========================================
    // 3. TRANSAKSI & CHECKOUT (KASIR)
    // ==========================================

    suspend fun processCheckout(
        transaksi: TransaksiEntity,
        details: List<DetailTransaksiEntity>
    ): Long = withContext(Dispatchers.IO) {
        transaksiDao.insertTransaksiWithDetail(transaksi, details)
    }

    suspend fun getTransaksiWithDetailById(id: Long): TransaksiWithDetail? = withContext(Dispatchers.IO) {
        transaksiDao.getTransaksiWithDetailById(id)
    }

    // ==========================================
    // 4. CLOSING & REKAPITULASI (OWNER)
    // ==========================================

    fun getDailyOmzetTotal(startTime: Long, endTime: Long): Flow<Double> =
        transaksiDao.getDailyOmzetTotal(startTime, endTime)

    fun getDailyOmzetTunai(startTime: Long, endTime: Long): Flow<Double> =
        transaksiDao.getDailyOmzetTunai(startTime, endTime)

    fun getDailyOmzetQris(startTime: Long, endTime: Long): Flow<Double> =
        transaksiDao.getDailyOmzetQris(startTime, endTime)

    fun getDailyTransactionCount(startTime: Long, endTime: Long): Flow<Int> =
        transaksiDao.getDailyTransactionCount(startTime, endTime)

    fun getDailyTransactions(startTime: Long, endTime: Long): Flow<List<TransaksiWithDetail>> =
        transaksiDao.getDailyTransactions(startTime, endTime)
}
