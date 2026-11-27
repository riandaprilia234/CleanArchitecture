package com.rianda.teh_kota.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.rianda.teh_kota.data.dao.MenuDao;
import com.rianda.teh_kota.data.dao.TransaksiDao;
import com.rianda.teh_kota.data.dao.UserDao;
import com.rianda.teh_kota.data.entity.DetailTransaksiEntity;
import com.rianda.teh_kota.data.entity.MenuEntity;
import com.rianda.teh_kota.data.entity.TransaksiEntity;
import com.rianda.teh_kota.data.entity.UserEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                UserEntity.class,
                MenuEntity.class,
                TransaksiEntity.class,
                DetailTransaksiEntity.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "orderflow_tehkota.db";
    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract UserDao userDao();
    public abstract MenuDao menuDao();
    public abstract TransaksiDao transaksiDao();

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME
                            )
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                UserDao userDao = INSTANCE.userDao();
                MenuDao menuDao = INSTANCE.menuDao();

                // Seed Default Users
                if (userDao.getUserCount() == 0) {
                    List<UserEntity> defaultUsers = new ArrayList<>();
                    defaultUsers.add(new UserEntity("Kasir 1", "1234", "Kasir", "OUTLET-01"));
                    defaultUsers.add(new UserEntity("Owner Teh Kota", "9999", "Owner", "OUTLET-01"));
                    userDao.insertAll(defaultUsers);
                }

                // Seed Default Menu Teh Kota
                if (menuDao.getMenuCount() == 0) {
                    List<MenuEntity> defaultMenus = new ArrayList<>();
                    // Tea Series
                    defaultMenus.add(new MenuEntity("Jasmine Tea", "Tea Series", 5000));
                    defaultMenus.add(new MenuEntity("Original Tea", "Tea Series", 4000));
                    defaultMenus.add(new MenuEntity("Leci Tea", "Tea Series", 8000));
                    defaultMenus.add(new MenuEntity("Lemon Tea", "Tea Series", 8000));
                    defaultMenus.add(new MenuEntity("Green Tea", "Tea Series", 6000));

                    // Yakult Series
                    defaultMenus.add(new MenuEntity("Mango Yakult", "Yakult Series", 10000));
                    defaultMenus.add(new MenuEntity("Leci Yakult", "Yakult Series", 10000));
                    defaultMenus.add(new MenuEntity("Lemon Yakult", "Yakult Series", 10000));

                    // Blend Series
                    defaultMenus.add(new MenuEntity("Taro Blend", "Blend Series", 12000));
                    defaultMenus.add(new MenuEntity("Chocolate Blend", "Blend Series", 12000));
                    defaultMenus.add(new MenuEntity("Red Velvet Blend", "Blend Series", 12000));

                    // Coffee Series
                    defaultMenus.add(new MenuEntity("Kopi Gula Aren", "Coffee Series", 10000));
                    defaultMenus.add(new MenuEntity("Kopi Susu Creamy", "Coffee Series", 12000));

                    menuDao.insertAll(defaultMenus);
                }
            });
        }
    };
}
