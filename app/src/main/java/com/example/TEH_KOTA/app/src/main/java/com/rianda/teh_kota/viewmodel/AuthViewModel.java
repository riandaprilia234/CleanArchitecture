package com.rianda.teh_kota.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.rianda.teh_kota.data.entity.UserEntity;
import com.rianda.teh_kota.data.repository.AuthRepository;

public class AuthViewModel extends AndroidViewModel {

    private final AuthRepository authRepository;
    private final MutableLiveData<UserEntity> authenticatedUser = new MutableLiveData<>();
    private final MutableLiveData<String> loginErrorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public AuthViewModel(@NonNull Application application) {
        super(application);
        authRepository = new AuthRepository(application);
    }

    public LiveData<UserEntity> getAuthenticatedUser() {
        return authenticatedUser;
    }

    public LiveData<String> getLoginErrorMessage() {
        return loginErrorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void loginWithPin(String pin) {
        if (pin == null || pin.trim().isEmpty()) {
            loginErrorMessage.setValue("Masukkan PIN Anda");
            return;
        }

        isLoading.setValue(true);
        loginErrorMessage.setValue(null);

        authRepository.login(pin.trim(), new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(UserEntity user) {
                isLoading.postValue(false);
                authenticatedUser.postValue(user);
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                loginErrorMessage.postValue(message);
            }
        });
    }

    public void logout() {
        authenticatedUser.setValue(null);
        loginErrorMessage.setValue(null);
    }
}
