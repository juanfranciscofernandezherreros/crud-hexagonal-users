package com.example.crud.domain.port.in;

import com.example.crud.domain.model.User;

import java.util.List;

public interface GetAllUsersUseCase {

    List<User> getAll();
}
