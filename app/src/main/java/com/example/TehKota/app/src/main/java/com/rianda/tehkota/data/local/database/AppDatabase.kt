package com.rianda.tehkota.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rianda.tehkota.data.local.dao.MenuDao
import com.rianda.tehkota.data.local.dao.TransaksiDao
import com.rianda.tehkota.data.local.dao.UserDao
import com.rianda.tehkota.data.local.entity.DetailTransaksiEntity
import com.rianda.tehkota.data.local.entity.MenuEntity
import com.rianda.tehkota.data.local.entity.TransaksiEntity
import com.rianda.tehkota.data.local.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        MenuEntity::class,
        TransaksiEntity::class,
        DetailTransaksiEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun menuDao(): MenuDao
    abstract fun transaksiDao(): TransaksiDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tehkota_orderflow_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(AppDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database)
                    }
                }
            }
        }

        /**
         * Pre-populate default users and Teh Kota menu catalog
         */
        suspend fun populateInitialData(database: AppDatabase) {
            val userDao = database.userDao()
            val menuDao = database.menuDao()

            if (userDao.getUserCount() == 0) {
                val defaultUsers = listOf(
                    UserEntity(
                        nama = "Kasir 1",
                        pin = "1234",
                        role = "Kasir",
                        id_outlet = "TK-01"
                    ),
                    UserEntity(
                        nama = "Owner Utama",
                        pin = "9999",
                        role = "Owner",
                        id_outlet = "TK-01"
                    )
                )
                userDao.insertAll(defaultUsers)
            }

            if (menuDao.getMenuCount() == 0) {
                val defaultMenus = listOf(
                    // Tea Series
                    MenuEntity(nama_menu = "Jasmine Tea", kategori = "Tea Series", harga = 5000.0),
                    MenuEntity(nama_menu = "Lemon Tea", kategori = "Tea Series", harga = 7000.0),
                    MenuEntity(nama_menu = "Leci Tea", kategori = "Tea Series", harga = 8000.0),
                    MenuEntity(nama_menu = "Green Tea Original", kategori = "Tea Series", harga = 6000.0),
                    MenuEntity(nama_menu = "Teh Manis Original", kategori = "Tea Series", harga = 4000.0),

                    // Yakult Series
                    MenuEntity(nama_menu = "Mango Yakult", kategori = "Yakult Series", harga = 10000.0),
                    MenuEntity(nama_menu = "Leci Yakult", kategori = "Yakult Series", harga = 10000.0),
                    MenuEntity(nama_menu = "Strawberry Yakult", kategori = "Yakult Series", harga = 10000.0),
                    MenuEntity(nama_menu = "Orange Yakult", kategori = "Yakult Series", harga = 10000.0),

                    // Blend Series
                    MenuEntity(nama_menu = "Choco Blend", kategori = "Blend Series", harga = 12000.0),
                    MenuEntity(nama_menu = "Taro Blend", kategori = "Blend Series", harga = 12000.0),
                    MenuEntity(nama_menu = "Red Velvet Blend", kategori = "Blend Series", harga = 12000.0),
                    MenuEntity(nama_menu = "Matcha Blend", kategori = "Blend Series", harga = 13000.0),

                    // Coffee Series
                    MenuEntity(nama_menu = "Kopi Susu Gula Aren", kategori = "Coffee Series", harga = 10000.0),
                    MenuEntity(nama_menu = "Americano", kategori = "Coffee Series", harga = 8000.0),
                    MenuEntity(nama_menu = "Caramel Macchiato", kategori = "Coffee Series", harga = 13000.0)
                )
                menuDao.insertAll(defaultMenus)
            }
        }
    }
}
