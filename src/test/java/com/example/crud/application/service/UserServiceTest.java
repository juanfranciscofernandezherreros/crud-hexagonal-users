package com.example.crud.application.service;

import com.example.crud.domain.exception.EmailAlreadyExistsException;
import com.example.crud.domain.exception.UserNotFoundException;
import com.example.crud.domain.model.PageQuery;
import com.example.crud.domain.model.PageResult;
import com.example.crud.domain.model.User;
import com.example.crud.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private final UserRepositoryPort repository = mock(UserRepositoryPort.class);
    private final UserService service = new UserService(repository);

    @Test
    void shouldCreateUser() {
        User input = new User(null, "Ana", "ana@email.com");
        User saved = new User(1L, "Ana", "ana@email.com");

        when(repository.existsByEmail(input.getEmail())).thenReturn(false);
        when(repository.save(input)).thenReturn(saved);

        User result = service.create(input);

        assertEquals(1L, result.getId());
        assertEquals("Ana", result.getName());
        assertEquals("ana@email.com", result.getEmail());
        verify(repository).save(input);
    }

    @Test
    void shouldRejectDuplicatedEmail() {
        User input = new User(null, "Ana", "ana@email.com");

        when(repository.existsByEmail(input.getEmail())).thenReturn(true);

        EmailAlreadyExistsException exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> service.create(input)
        );

        assertEquals(
                "A user with email ana@email.com already exists",
                exception.getMessage()
        );
        verify(repository, never()).save(any());
    }

    @Test
    void shouldGetUserById() {
        User saved = new User(1L, "Ana", "ana@email.com");
        when(repository.findById(1L)).thenReturn(Optional.of(saved));

        User result = service.getById(1L);

        assertEquals(saved.getId(), result.getId());
        assertEquals(saved.getName(), result.getName());
        assertEquals(saved.getEmail(), result.getEmail());
        verify(repository).findById(1L);
    }

    @Test
    void shouldThrowWhenUserDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> service.getById(99L)
        );

        assertEquals("User with id 99 was not found", exception.getMessage());
    }

    @Test
    void shouldReturnRequestedPage() {
        PageQuery query = new PageQuery(1, 2);
        PageResult<User> expected = new PageResult<>(
                List.of(new User(3L, "Marta", "marta@email.com")),
                1,
                2,
                3,
                2,
                false,
                true
        );
        when(repository.findAll(query)).thenReturn(expected);

        PageResult<User> result = service.getAll(query);

        assertEquals(expected, result);
        verify(repository).findAll(query);
    }

    @Test
    void shouldUpdateExistingUser() {
        User existing = new User(1L, "Ana", "ana@email.com");
        User input = new User(1L, "Ana García", "ana.garcia@email.com");
        User updated = new User(1L, "Ana García", "ana.garcia@email.com");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByEmail("ana.garcia@email.com")).thenReturn(false);
        when(repository.update(any(User.class))).thenReturn(updated);

        User result = service.update(1L, input);

        assertEquals(1L, result.getId());
        assertEquals("Ana García", result.getName());
        assertEquals("ana.garcia@email.com", result.getEmail());
        verify(repository).update(argThat(user ->
                user.getId().equals(1L)
                        && "Ana García".equals(user.getName())
                        && "ana.garcia@email.com".equals(user.getEmail())));
    }

    @Test
    void shouldThrowWhenUpdatingMissingUser() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> service.update(99L, new User(99L, "Ana", "ana@email.com"))
        );

        verify(repository, never()).update(any());
    }

    @Test
    void shouldRejectDuplicatedEmailWhenUpdating() {
        User existing = new User(1L, "Ana", "ana@email.com");
        User update = new User(1L, "Ana", "other@email.com");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByEmail("other@email.com")).thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> service.update(1L, update)
        );

        verify(repository, never()).update(any());
    }

    @Test
    void shouldDeleteExistingUser() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingMissingUser() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(
                UserNotFoundException.class,
                () -> service.delete(99L)
        );

        verify(repository, never()).deleteById(99L);
    }
}
