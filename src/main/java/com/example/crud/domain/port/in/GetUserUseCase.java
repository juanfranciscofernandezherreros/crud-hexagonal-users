package com.example.crud.domain.port.in;

import com.example.crud.domain.model.User;

public interface GetUserUseCase {

    User getById(Long id);
}
