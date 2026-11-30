package com.example.crud.domain.model;

import com.example.crud.domain.exception.InvalidPaginationException;

public record PageQuery(int page, int size) {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public PageQuery {
        if (page < 0) {
            throw new InvalidPaginationException(
                    "page",
                    "page must be greater than or equal to 0"
            );
        }

        if (size < 1 || size > MAX_SIZE) {
            throw new InvalidPaginationException(
                    "size",
                    "size must be between 1 and " + MAX_SIZE
            );
        }
    }
}
