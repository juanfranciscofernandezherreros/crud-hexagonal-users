package com.example.crud.infrastructure.adapter.out.persistence.repository;

import com.example.crud.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaUserRepository extends JpaRepository<UserEntity, Long> {

    //TODO Add existsByEmail when the email uniqueness rule is implemented.
}
