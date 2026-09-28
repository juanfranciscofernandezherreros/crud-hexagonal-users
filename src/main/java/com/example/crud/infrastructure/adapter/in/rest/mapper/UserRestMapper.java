package com.example.crud.infrastructure.adapter.in.rest.mapper;

import com.example.crud.domain.model.User;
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

    //TODO Use this mapper from UserController so the HTTP contract does not expose the domain model directly.
}
