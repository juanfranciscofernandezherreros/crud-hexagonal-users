package com.example.crud.infrastructure.adapter.in.rest.dto;

public record CreateUserRequest(
        String name,
        String email
) {
    //TODO Add Bean Validation annotations such as @NotBlank and @Email.
}
