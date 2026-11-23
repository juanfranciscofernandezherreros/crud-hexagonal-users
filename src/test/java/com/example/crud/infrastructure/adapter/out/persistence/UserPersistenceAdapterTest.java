package com.example.crud.infrastructure.adapter.out.persistence;

import com.example.crud.domain.exception.EmailAlreadyExistsException;
import com.example.crud.domain.model.User;
import com.example.crud.infrastructure.adapter.out.persistence.mapper.UserPersistenceMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Import({UserPersistenceAdapter.class, UserPersistenceMapper.class})
class UserPersistenceAdapterTest {

    @Autowired
    private UserPersistenceAdapter adapter;

    @Test
    void shouldPersistAndReadUserThroughRepositoryPort() {
        User saved = adapter.save(new User(null, "Ana", "ana@example.com"));

        assertNotNull(saved.getId());

        User found = adapter.findById(saved.getId()).orElseThrow();

        assertEquals(saved.getId(), found.getId());
        assertEquals("Ana", found.getName());
        assertEquals("ana@example.com", found.getEmail());
        assertTrue(adapter.existsById(saved.getId()));
        assertTrue(adapter.existsByEmail("ana@example.com"));
    }

    @Test
    void shouldReturnAllUsersAsDomainModels() {
        adapter.save(new User(null, "Ana", "ana@example.com"));
        adapter.save(new User(null, "Luis", "luis@example.com"));

        List<User> users = adapter.findAll();

        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(user ->
                "Ana".equals(user.getName())
                        && "ana@example.com".equals(user.getEmail())));
        assertTrue(users.stream().anyMatch(user ->
                "Luis".equals(user.getName())
                        && "luis@example.com".equals(user.getEmail())));
    }

    @Test
    void shouldUpdateAnExistingUserThroughTheSamePersistenceAdapter() {
        User saved = adapter.save(new User(null, "Ana", "ana@example.com"));

        User updated = adapter.update(
                new User(saved.getId(), "Ana García", "ana.garcia@example.com")
        );

        assertEquals(saved.getId(), updated.getId());
        assertEquals("Ana García", updated.getName());
        assertEquals("ana.garcia@example.com", updated.getEmail());
        assertFalse(adapter.existsByEmail("ana@example.com"));
        assertTrue(adapter.existsByEmail("ana.garcia@example.com"));
    }

    @Test
    void shouldTranslateTheEmailUniqueConstraintIntoADomainException() {
        adapter.save(new User(null, "Ana", "ana@example.com"));

        EmailAlreadyExistsException exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> adapter.save(new User(null, "Luis", "ana@example.com"))
        );

        assertEquals(
                "A user with email ana@example.com already exists",
                exception.getMessage()
        );
    }
}
