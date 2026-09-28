package com.example.crud.domain.port.in;

import com.example.crud.domain.model.User;

public interface CreateUserUseCase {

    User create(User user);
}
