package com.rianda.model_mvvm.usecase;

import com.rianda.model_mvvm.models.User;
import com.rianda.model_mvvm.repo.UserRepository;

public class GetUserDataUseCase {
    private UserRepository repository;

    public GetUserDataUseCase(UserRepository repository) {
        this.repository = repository;
    }

    public User execute() {
        return repository.getUserFromDataSouce();
    }
}