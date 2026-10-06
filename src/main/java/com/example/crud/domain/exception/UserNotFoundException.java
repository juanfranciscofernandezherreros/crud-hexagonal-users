package com.example.crud.domain.exception;

public class UserNotFoundException extends DomainException {

    public UserNotFoundException(Long id) {
        super("User with id " + id + " was not found");
    }
}
