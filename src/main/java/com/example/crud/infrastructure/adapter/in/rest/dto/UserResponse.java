package com.example.crud.infrastructure.adapter.in.rest.dto;

public record UserResponse(
        Long id,
        String name,
        String email
) {
}
