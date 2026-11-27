package com.rianda.teh_kota.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.rianda.teh_kota.data.dao.UserDao;
import com.rianda.teh_kota.data.database.AppDatabase;
import com.rianda.teh_kota.data.entity.UserEntity;

import java.util.List;

public class AuthRepository {

    private final UserDao userDao;

    public interface AuthCallback {
        void onSuccess(UserEntity user);
        void onError(String message);
    }

    public AuthRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        userDao = db.userDao();
    }

    public void login(String pin, AuthCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                UserEntity user = userDao.login(pin);
                if (user != null) {
                    callback.onSuccess(user);
                } else {
                    callback.onError("PIN tidak valid. Silakan periksa kembali.");
                }
            } catch (Exception e) {
                callback.onError("Terjadi kesalahan: " + e.getMessage());
            }
        });
    }

    public LiveData<List<UserEntity>> getAllUsers() {
        return userDao.getAllUsers();
    }
}
