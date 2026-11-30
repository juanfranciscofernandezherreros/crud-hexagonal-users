package com.example.crud.infrastructure.adapter.in.rest.mapper;

import com.example.crud.domain.model.PageResult;
import com.example.crud.domain.model.User;
import com.example.crud.infrastructure.adapter.in.rest.dto.CreateUserRequest;
import com.example.crud.infrastructure.adapter.in.rest.dto.UpdateUserRequest;
import com.example.crud.infrastructure.adapter.in.rest.dto.UserPageResponse;
import com.example.crud.infrastructure.adapter.in.rest.dto.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserRestMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    public UserPageResponse toPageResponse(PageResult<User> page) {
        return new UserPageResponse(
                page.content().stream()
                        .map(this::toResponse)
                        .toList(),
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }

    public User toDomain(CreateUserRequest request) {
        return new User(null, request.name(), request.email());
    }

    public User toDomain(Long id, UpdateUserRequest request) {
        return new User(id, request.name(), request.email());
    }
}
