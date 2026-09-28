package com.example.crud.domain.port.in;

import com.example.crud.domain.model.User;

public interface UpdateUserUseCase {

    User update(Long id, User user);
}
