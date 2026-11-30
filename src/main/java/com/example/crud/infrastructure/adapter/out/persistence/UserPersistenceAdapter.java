package com.example.crud.infrastructure.adapter.out.persistence;

import com.example.crud.domain.exception.EmailAlreadyExistsException;
import com.example.crud.domain.model.PageQuery;
import com.example.crud.domain.model.PageResult;
import com.example.crud.domain.model.User;
import com.example.crud.domain.port.out.UserRepositoryPort;
import com.example.crud.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.example.crud.infrastructure.adapter.out.persistence.mapper.UserPersistenceMapper;
import com.example.crud.infrastructure.adapter.out.persistence.repository.JpaUserRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final JpaUserRepository repository;
    private final UserPersistenceMapper mapper;

    public UserPersistenceAdapter(
            JpaUserRepository repository,
            UserPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        return persist(user);
    }

    @Override
    public Optional<User> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public PageResult<User> findAll(PageQuery query) {
        Pageable pageable = PageRequest.of(
                query.page(),
                query.size(),
                Sort.by(Sort.Direction.ASC, "id")
        );

        Page<UserEntity> result = repository.findAll(pageable);

        return new PageResult<>(
                result.getContent()
                        .stream()
                        .map(mapper::toDomain)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.hasNext(),
                result.hasPrevious()
        );
    }

    @Override
    public User update(User user) {
        return persist(user);
    }

    private User persist(User user) {
        try {
            UserEntity saved = repository.saveAndFlush(mapper.toEntity(user));
            return mapper.toDomain(saved);
        } catch (DataIntegrityViolationException exception) {
            if (isEmailUniqueConstraintViolation(exception)) {
                throw new EmailAlreadyExistsException(user.getEmail());
            }
            throw exception;
        }
    }

    private boolean isEmailUniqueConstraintViolation(DataIntegrityViolationException exception) {
        Throwable cause = exception;

        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation) {
                String constraintName = violation.getConstraintName();
                if (constraintName == null) {
                    return false;
                }

                // H2 may expose a generated index name based on the declared constraint.
                String databaseName = constraintName.substring(constraintName.lastIndexOf('.') + 1);
                String generatedIndexPrefix = UserEntity.EMAIL_UNIQUE_CONSTRAINT + "_INDEX_";

                return UserEntity.EMAIL_UNIQUE_CONSTRAINT.equalsIgnoreCase(databaseName)
                        || databaseName.regionMatches(
                                true,
                                0,
                                generatedIndexPrefix,
                                0,
                                generatedIndexPrefix.length()
                        );
            }
            cause = cause.getCause();
        }

        return false;
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }
}
