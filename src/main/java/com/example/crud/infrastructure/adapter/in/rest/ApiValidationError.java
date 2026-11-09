package com.example.crud.infrastructure.adapter.in.rest;

import java.util.Map;

public record ApiValidationError(
        String code,
        Map<String, String> errors
) {
}
