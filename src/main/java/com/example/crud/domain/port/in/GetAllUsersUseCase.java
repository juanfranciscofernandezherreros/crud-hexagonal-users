package com.example.crud.domain.port.in;

import com.example.crud.domain.model.PageQuery;
import com.example.crud.domain.model.PageResult;
import com.example.crud.domain.model.User;

public interface GetAllUsersUseCase {

    PageResult<User> getAll(PageQuery query);
}
