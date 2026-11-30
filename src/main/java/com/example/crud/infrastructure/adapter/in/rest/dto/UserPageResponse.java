package com.example.crud.infrastructure.adapter.in.rest.dto;

import java.util.List;

public record UserPageResponse(
        List<UserResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious
) {

    public UserPageResponse {
        content = List.copyOf(content);
    }
}
