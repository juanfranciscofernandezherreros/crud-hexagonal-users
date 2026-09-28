package com.example.crud.infrastructure.adapter.in.rest;

import com.example.crud.domain.model.User;
import com.example.crud.domain.port.in.CreateUserUseCase;
import com.example.crud.domain.port.in.DeleteUserUseCase;
import com.example.crud.domain.port.in.GetAllUsersUseCase;
import com.example.crud.domain.port.in.GetUserUseCase;
import com.example.crud.domain.port.in.UpdateUserUseCase;
import com.example.crud.infrastructure.adapter.in.rest.dto.CreateUserRequest;
import com.example.crud.infrastructure.adapter.in.rest.dto.UpdateUserRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final CreateUserUseCase createUser;
    private final GetUserUseCase getUser;
    private final GetAllUsersUseCase getAllUsers;
    private final UpdateUserUseCase updateUser;
    private final DeleteUserUseCase deleteUser;

    public UserController(
            CreateUserUseCase createUser,
            GetUserUseCase getUser,
            GetAllUsersUseCase getAllUsers,
            UpdateUserUseCase updateUser,
            DeleteUserUseCase deleteUser) {
        this.createUser = createUser;
        this.getUser = getUser;
        this.getAllUsers = getAllUsers;
        this.updateUser = updateUser;
        this.deleteUser = deleteUser;
    }

    @PostMapping
    public User create(@RequestBody CreateUserRequest request) {
        //TODO Return UserResponse through UserRestMapper instead of exposing the domain model.
        return createUser.create(
                new User(null, request.name(), request.email())
        );
    }

    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) {
        //TODO Return UserResponse through UserRestMapper instead of exposing the domain model.
        return getUser.getById(id);
    }

    @GetMapping
    public List<User> getAll() {
        //TODO Return List<UserResponse> through UserRestMapper instead of exposing domain models.
        return getAllUsers.getAll();
    }

    @PutMapping("/{id}")
    public User update(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {
        //TODO Return UserResponse through UserRestMapper instead of exposing the domain model.
        return updateUser.update(
                id,
                new User(id, request.name(), request.email())
        );
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        deleteUser.delete(id);
    }

    //TODO Add @ControllerAdvice to translate domain exceptions into consistent HTTP responses.
}
