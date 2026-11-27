package com.rianda.cleanarchitecture.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.rianda.cleanarchitecture.model.Barang;
import com.rianda.cleanarchitecture.model.TransaksiStok;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
    entities = {Barang.class, TransaksiStok.class},
    version = 2,          // <-- naik versi karena ada tabel baru
    exportSchema = false
)
public abstract class AppDataBase extends RoomDatabase {

    public abstract BarangDao barangDao();
    public abstract TransaksiStokDao transaksiStokDao();

    private static volatile AppDataBase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static AppDataBase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDataBase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDataBase.class, "manajemen_produk_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
