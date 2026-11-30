package com.example.crud.domain.port.out;

import com.example.crud.domain.model.PageQuery;
import com.example.crud.domain.model.PageResult;
import com.example.crud.domain.model.User;

import java.util.Optional;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(Long id);

    PageResult<User> findAll(PageQuery query);

    User update(User user);

    void deleteById(Long id);

    boolean existsById(Long id);

    boolean existsByEmail(String email);
}
