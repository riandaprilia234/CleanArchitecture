package com.rianda.mtani;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Petani.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract PetaniDao petaniDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "mtani_database")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // Hanya untuk contoh sederhana, sebaiknya gunakan Background Thread
                    .build();
        }
        return instance;
    }
}
