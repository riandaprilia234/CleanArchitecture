package com.rianda.model_mvvm.repo;

import com.rianda.model_mvvm.models.User;

public class UserRepository {

    public User getUserFromDataSouce() {
        return new User("1", "Rianda", "rianda@example.com");
    }
}