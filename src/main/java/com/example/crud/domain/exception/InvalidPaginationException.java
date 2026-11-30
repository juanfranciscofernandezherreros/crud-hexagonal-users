package com.example.crud.domain.exception;

public class InvalidPaginationException extends DomainException {

    private final String field;

    public InvalidPaginationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
