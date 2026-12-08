package com.example.crud.infrastructure.adapter.out.persistence;

import org.springframework.context.annotation.Import;
import com.example.crud.infrastructure.config.PostgresTestConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import com.example.crud.domain.exception.EmailAlreadyExistsException;
import com.example.crud.domain.model.PageQuery;
import com.example.crud.domain.model.PageResult;
import com.example.crud.domain.model.User;
import com.example.crud.infrastructure.adapter.out.persistence.mapper.UserPersistenceMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({UserPersistenceAdapter.class, UserPersistenceMapper.class, PostgresTestConfiguration.class})
class UserPersistenceAdapterTest {

    @Autowired
    private UserPersistenceAdapter adapter;

    @Autowired
    private javax.sql.DataSource dataSource;

    @Test
    void shouldUsePostgreSQLInsteadOfH2() throws java.sql.SQLException {
        try (var connection = dataSource.getConnection()) {
            assertEquals("PostgreSQL", connection.getMetaData().getDatabaseProductName());
        }
    }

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
    void shouldReturnRequestedPageInStableIdOrder() {
        adapter.save(new User(null, "Ana", "ana@example.com"));
        adapter.save(new User(null, "Luis", "luis@example.com"));
        User third = adapter.save(new User(null, "Marta", "marta@example.com"));

        PageResult<User> firstPage = adapter.findAll(new PageQuery(0, 2));

        assertEquals(2, firstPage.content().size());
        assertTrue(firstPage.hasNext());
        assertFalse(firstPage.hasPrevious());

        PageResult<User> page = adapter.findAll(new PageQuery(1, 2));

        assertEquals(1, page.content().size());
        assertEquals(third.getId(), page.content().get(0).getId());
        assertEquals(1, page.page());
        assertEquals(2, page.size());
        assertEquals(3, page.totalElements());
        assertEquals(2, page.totalPages());
        assertFalse(page.hasNext());
        assertTrue(page.hasPrevious());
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
