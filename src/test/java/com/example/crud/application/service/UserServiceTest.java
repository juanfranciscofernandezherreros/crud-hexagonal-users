package com.example.crud.application.service;

import com.example.crud.domain.model.User;
import com.example.crud.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private final UserRepositoryPort repository = mock(UserRepositoryPort.class);
    private final UserService service = new UserService(repository);

    @Test
    void shouldCreateUser() {
        User input = new User(null, "Ana", "ana@email.com");
        User saved = new User(1L, "Ana", "ana@email.com");

        when(repository.save(input)).thenReturn(saved);

        User result = service.create(input);

        assertEquals(1L, result.getId());
        assertEquals("Ana", result.getName());
        assertEquals("ana@email.com", result.getEmail());
        verify(repository).save(input);
    }

    @Test
    void shouldGetUserById() {
        User saved = new User(1L, "Ana", "ana@email.com");
        when(repository.findById(1L)).thenReturn(Optional.of(saved));

        User result = service.getById(1L);

        assertEquals(saved, result);
        verify(repository).findById(1L);
    }

    @Test
    void shouldThrowWhenUserDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.getById(99L)
        );

        assertEquals("User not found", exception.getMessage());
    }

    //TODO Add integration tests for the persistence and REST adapters.
}
