package com.example.crud.infrastructure.adapter.out.persistence;

import org.springframework.context.annotation.Import;
import com.example.crud.infrastructure.config.PostgresTestConfiguration;
import com.example.crud.application.service.UserService;
import com.example.crud.domain.exception.EmailAlreadyExistsException;
import com.example.crud.domain.model.User;
import com.example.crud.infrastructure.adapter.out.persistence.mapper.UserPersistenceMapper;
import com.example.crud.infrastructure.adapter.out.persistence.repository.JpaUserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.spy;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class UserPersistenceConcurrencyTest {

    private static final String EMAIL = "shared@example.com";

    @Autowired
    private JpaUserRepository jpaUserRepository;

    @Autowired
    private UserPersistenceMapper mapper;

    @BeforeEach
    void cleanDatabase() {
        jpaUserRepository.deleteAll();
    }

    @AfterEach
    void cleanDatabaseAfterTest() {
        jpaUserRepository.deleteAll();
    }

    @Test
    void shouldAllowOnlyOneConcurrentCreationForTheSameEmail() throws Exception {
        CyclicBarrier bothRequestsPassedThePreCheck = new CyclicBarrier(2);
        UserPersistenceAdapter adapter = spy(
                new UserPersistenceAdapter(jpaUserRepository, mapper)
        );

        doAnswer(invocation -> {
            boolean alreadyExists = (boolean) invocation.callRealMethod();
            bothRequestsPassedThePreCheck.await(5, TimeUnit.SECONDS);
            return alreadyExists;
        }).when(adapter).existsByEmail(EMAIL);

        UserService service = new UserService(adapter);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<CreationOutcome> first = executor.submit(
                    () -> create(service, "Ana")
            );
            Future<CreationOutcome> second = executor.submit(
                    () -> create(service, "Luis")
            );

            List<CreationOutcome> outcomes = List.of(
                    first.get(10, TimeUnit.SECONDS),
                    second.get(10, TimeUnit.SECONDS)
            );

            assertEquals(
                    1L,
                    outcomes.stream()
                            .filter(outcome -> outcome == CreationOutcome.CREATED)
                            .count()
            );
            assertEquals(
                    1L,
                    outcomes.stream()
                            .filter(outcome -> outcome == CreationOutcome.DUPLICATE)
                            .count()
            );
            assertEquals(1L, jpaUserRepository.count());
        } finally {
            executor.shutdownNow();
        }
    }

    private CreationOutcome create(UserService service, String name) {
        try {
            service.create(new User(null, name, EMAIL));
            return CreationOutcome.CREATED;
        } catch (EmailAlreadyExistsException exception) {
            return CreationOutcome.DUPLICATE;
        }
    }

    private enum CreationOutcome {
        CREATED,
        DUPLICATE
    }
}
