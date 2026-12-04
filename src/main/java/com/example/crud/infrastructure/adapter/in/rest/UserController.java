package com.example.crud.infrastructure.adapter.in.rest;

import com.example.crud.domain.model.PageQuery;
import com.example.crud.domain.port.in.CreateUserUseCase;
import com.example.crud.domain.port.in.DeleteUserUseCase;
import com.example.crud.domain.port.in.GetAllUsersUseCase;
import com.example.crud.domain.port.in.GetUserUseCase;
import com.example.crud.domain.port.in.UpdateUserUseCase;
import com.example.crud.infrastructure.adapter.in.rest.dto.CreateUserRequest;
import com.example.crud.infrastructure.adapter.in.rest.dto.UpdateUserRequest;
import com.example.crud.infrastructure.adapter.in.rest.dto.UserPageResponse;
import com.example.crud.infrastructure.adapter.in.rest.dto.UserResponse;
import com.example.crud.infrastructure.adapter.in.rest.mapper.UserRestMapper;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final CreateUserUseCase createUser;
    private final GetUserUseCase getUser;
    private final GetAllUsersUseCase getAllUsers;
    private final UpdateUserUseCase updateUser;
    private final DeleteUserUseCase deleteUser;
    private final UserRestMapper mapper;

    public UserController(
            CreateUserUseCase createUser,
            GetUserUseCase getUser,
            GetAllUsersUseCase getAllUsers,
            UpdateUserUseCase updateUser,
            DeleteUserUseCase deleteUser,
            UserRestMapper mapper) {
        this.createUser = createUser;
        this.getUser = getUser;
        this.getAllUsers = getAllUsers;
        this.updateUser = updateUser;
        this.deleteUser = deleteUser;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = mapper.toResponse(createUser.create(mapper.toDomain(request)));
        return ResponseEntity.created(URI.create("/users/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id) {
        return mapper.toResponse(getUser.getById(id));
    }

    @GetMapping
    public UserPageResponse getAll(
            @RequestParam(defaultValue = "" + PageQuery.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageQuery.DEFAULT_SIZE) int size) {
        return mapper.toPageResponse(
                getAllUsers.getAll(new PageQuery(page, size))
        );
    }

    @PutMapping("/{id}")
    public UserResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        return mapper.toResponse(updateUser.update(id, mapper.toDomain(id, request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        deleteUser.delete(id);
    }
}
