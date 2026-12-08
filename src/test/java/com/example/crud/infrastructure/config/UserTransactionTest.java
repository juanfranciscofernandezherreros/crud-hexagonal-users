package com.example.crud.infrastructure.config;

import org.springframework.context.annotation.Import;
import com.example.crud.domain.model.User;
import com.example.crud.domain.port.in.CreateUserUseCase;
import com.example.crud.domain.port.in.GetUserUseCase;
import com.example.crud.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class UserTransactionTest {

    @Autowired CreateUserUseCase create;
    @Autowired GetUserUseCase get;
    @Autowired UserRepositoryPort repository;
    @Autowired PlatformTransactionManager transactionManager;

    @Test
    void useCasesAreProxiedAndCreationJoinsCallerTransaction() {
        assertTrue(AopUtils.isAopProxy(create));
        assertTrue(AopUtils.isAopProxy(get));
        String email = UUID.randomUUID() + "@example.com";

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            User saved = create.create(new User(null, "Ana", email));
            assertEquals(email, get.getById(saved.getId()).getEmail());
            status.setRollbackOnly();
        });

        assertFalse(repository.existsByEmail(email));
    }

    @Test
    void standaloneCreationCommitsBeforeReturning() {
        String email = UUID.randomUUID() + "@example.com";
        User saved = create.create(new User(null, "Luis", email));
        try {
            assertEquals(email, repository.findById(saved.getId()).orElseThrow().getEmail());
        } finally {
            repository.deleteById(saved.getId());
        }
    }
}
