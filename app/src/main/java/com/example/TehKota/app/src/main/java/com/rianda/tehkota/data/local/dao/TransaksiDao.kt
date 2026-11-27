package com.rianda.tehkota.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.rianda.tehkota.data.local.entity.DetailTransaksiEntity
import com.rianda.tehkota.data.local.entity.TransaksiEntity
import com.rianda.tehkota.data.local.entity.TransaksiWithDetail
import kotlinx.coroutines.flow.Flow

@Dao
interface TransaksiDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaksi(transaksi: TransaksiEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetailTransaksiList(details: List<DetailTransaksiEntity>)

    /**
     * Atomically insert transaction header and its detail items
     */
    @Transaction
    suspend fun insertTransaksiWithDetail(
        transaksi: TransaksiEntity,
        details: List<DetailTransaksiEntity>
    ): Long {
        val insertedId = insertTransaksi(transaksi)
        val detailsWithTransactionId = details.map { detail ->
            detail.copy(id_transaksi = insertedId)
        }
        insertDetailTransaksiList(detailsWithTransactionId)
        return insertedId
    }

    @Transaction
    @Query("SELECT * FROM transaksi ORDER BY waktu_transaksi DESC")
    fun getAllTransaksiWithDetail(): Flow<List<TransaksiWithDetail>>

    @Transaction
    @Query("SELECT * FROM transaksi WHERE id_transaksi = :id LIMIT 1")
    suspend fun getTransaksiWithDetailById(id: Long): TransaksiWithDetail?

    // =========================================================================
    // FITUR OWNER: Query Agregasi SQL (SUM & COUNT) untuk Rekapitulasi & Closing
    // =========================================================================

    /**
     * Total Omzet Harian (SUM seluruh total_tagihan dalam rentang timestamp)
     */
    @Query("""
        SELECT COALESCE(SUM(total_tagihan), 0.0) 
        FROM transaksi 
        WHERE waktu_transaksi >= :startTime AND waktu_transaksi <= :endTime
    """)
    fun getDailyOmzetTotal(startTime: Long, endTime: Long): Flow<Double>

    /**
     * Splitting Omzet: Total Omzet Tunai (Uang fisik di laci kasir)
     */
    @Query("""
        SELECT COALESCE(SUM(total_tagihan), 0.0) 
        FROM transaksi 
        WHERE metode_bayar = 'Tunai' 
          AND waktu_transaksi >= :startTime 
          AND waktu_transaksi <= :endTime
    """)
    fun getDailyOmzetTunai(startTime: Long, endTime: Long): Flow<Double>

    /**
     * Splitting Omzet: Total Omzet QRIS (Uang digital yang masuk)
     */
    @Query("""
        SELECT COALESCE(SUM(total_tagihan), 0.0) 
        FROM transaksi 
        WHERE metode_bayar = 'QRIS' 
          AND waktu_transaksi >= :startTime 
          AND waktu_transaksi <= :endTime
    """)
    fun getDailyOmzetQris(startTime: Long, endTime: Long): Flow<Double>

    /**
     * Total Jumlah Transaksi Harian (COUNT)
     */
    @Query("""
        SELECT COUNT(*) 
        FROM transaksi 
        WHERE waktu_transaksi >= :startTime AND waktu_transaksi <= :endTime
    """)
    fun getDailyTransactionCount(startTime: Long, endTime: Long): Flow<Int>

    /**
     * Daftar Transaksi Harian Lengkap beserta Detail Item
     */
    @Transaction
    @Query("""
        SELECT * FROM transaksi 
        WHERE waktu_transaksi >= :startTime AND waktu_transaksi <= :endTime 
        ORDER BY waktu_transaksi DESC
    """)
    fun getDailyTransactions(startTime: Long, endTime: Long): Flow<List<TransaksiWithDetail>>
}
