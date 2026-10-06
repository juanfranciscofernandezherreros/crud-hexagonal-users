package com.example.crud.domain.port.out;

import com.example.crud.domain.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(Long id);

    List<User> findAll();

    User update(User user);

    void deleteById(Long id);

    boolean existsById(Long id);

    boolean existsByEmail(String email);
}
