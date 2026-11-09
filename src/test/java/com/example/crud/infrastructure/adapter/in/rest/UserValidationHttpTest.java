package com.example.crud.infrastructure.adapter.in.rest;

import com.example.crud.domain.model.User;
import com.example.crud.domain.port.in.CreateUserUseCase;
import com.example.crud.domain.port.in.DeleteUserUseCase;
import com.example.crud.domain.port.in.GetAllUsersUseCase;
import com.example.crud.domain.port.in.GetUserUseCase;
import com.example.crud.domain.port.in.UpdateUserUseCase;
import com.example.crud.infrastructure.adapter.in.rest.mapper.UserRestMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserValidationHttpTest {

    private final CreateUserUseCase createUser = mock(CreateUserUseCase.class);
    private final UpdateUserUseCase updateUser = mock(UpdateUserUseCase.class);
    private final UserController controller = new UserController(
            createUser,
            mock(GetUserUseCase.class),
            mock(GetAllUsersUseCase.class),
            updateUser,
            mock(DeleteUserUseCase.class),
            new UserRestMapper()
    );

    private LocalValidatorFactoryBean validator;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        validator.close();
    }

    @Test
    void createReturnsStructuredBadRequestAndDoesNotCallUseCaseWhenRequestIsInvalid()
            throws Exception {

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.name").value("name is required"))
                .andExpect(jsonPath("$.errors.email").value("email must be valid"));

        verifyNoInteractions(createUser);
    }

    @Test
    void updateRejectsInvalidRequestBeforeCallingUseCase() throws Exception {
        mockMvc.perform(put("/users/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ana",
                                  "email": "invalid"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.email").value("email must be valid"));

        verifyNoInteractions(updateUser);
    }

    @Test
    void createDelegatesToUseCaseWhenRequestIsValid() throws Exception {
        when(createUser.create(any(User.class)))
                .thenReturn(new User(1L, "Ana", "ana@example.com"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ana",
                                  "email": "ana@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ana"))
                .andExpect(jsonPath("$.email").value("ana@example.com"));

        verify(createUser).create(argThat(user ->
                user.getId() == null
                        && "Ana".equals(user.getName())
                        && "ana@example.com".equals(user.getEmail())
        ));
    }
}
