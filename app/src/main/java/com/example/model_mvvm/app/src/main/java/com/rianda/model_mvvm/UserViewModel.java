package com.rianda.model_mvvm.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.rianda.model_mvvm.models.User;
import com.rianda.model_mvvm.repo.UserRepository;
import com.rianda.model_mvvm.usecase.GetUserDataUseCase;

public class UserViewModel extends ViewModel {
    private GetUserDataUseCase getUserDataUseCase;
    private MutableLiveData<User> userLiveData = new MutableLiveData<>();

    public UserViewModel() {
        UserRepository repository = new UserRepository();
        this.getUserDataUseCase = new GetUserDataUseCase(repository);
    }

    public LiveData<User> getUser() {
        return userLiveData;
    }

    public void fetchUser() {
        User user = getUserDataUseCase.execute();
        userLiveData.setValue(user);
    }
}