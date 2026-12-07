package com.example.crud.application.service;

import com.example.crud.domain.exception.EmailAlreadyExistsException;
import com.example.crud.domain.exception.UserNotFoundException;
import com.example.crud.domain.model.PageQuery;
import com.example.crud.domain.model.PageResult;
import com.example.crud.domain.model.User;
import com.example.crud.domain.port.in.CreateUserUseCase;
import com.example.crud.domain.port.in.DeleteUserUseCase;
import com.example.crud.domain.port.in.GetAllUsersUseCase;
import com.example.crud.domain.port.in.GetUserUseCase;
import com.example.crud.domain.port.in.UpdateUserUseCase;
import com.example.crud.domain.port.out.UserRepositoryPort;

import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class UserService implements
        CreateUserUseCase,
        GetUserUseCase,
        GetAllUsersUseCase,
        UpdateUserUseCase,
        DeleteUserUseCase {

    private final UserRepositoryPort repository;

    public UserService(UserRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public User create(User user) {
        if (repository.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }

        return repository.save(user);
    }

    @Override
    public User getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public PageResult<User> getAll(PageQuery query) {
        return repository.findAll(query);
    }

    @Override
    @Transactional
    public User update(Long id, User user) {
        User existing = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (!existing.getEmail().equals(user.getEmail())
                && repository.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }

        User updated = new User(
                existing.getId(),
                user.getName(),
                user.getEmail()
        );

        return repository.update(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new UserNotFoundException(id);
        }

        repository.deleteById(id);
    }
}
