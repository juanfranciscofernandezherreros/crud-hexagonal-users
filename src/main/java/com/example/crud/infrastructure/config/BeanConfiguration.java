package com.example.crud.infrastructure.config;

import com.example.crud.application.service.UserService;
import com.example.crud.domain.port.out.UserRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public UserService userService(UserRepositoryPort repository) {
        return new UserService(repository);
    }
}
