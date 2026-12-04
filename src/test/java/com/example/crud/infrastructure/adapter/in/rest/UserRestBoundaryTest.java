package com.example.crud.infrastructure.adapter.in.rest;

import com.example.crud.domain.model.PageQuery;
import com.example.crud.domain.model.PageResult;
import com.example.crud.domain.model.User;
import com.example.crud.domain.port.in.CreateUserUseCase;
import com.example.crud.domain.port.in.DeleteUserUseCase;
import com.example.crud.domain.port.in.GetAllUsersUseCase;
import com.example.crud.domain.port.in.GetUserUseCase;
import com.example.crud.domain.port.in.UpdateUserUseCase;
import com.example.crud.infrastructure.adapter.in.rest.dto.CreateUserRequest;
import com.example.crud.infrastructure.adapter.in.rest.dto.UpdateUserRequest;
import com.example.crud.infrastructure.adapter.in.rest.dto.UserPageResponse;
import com.example.crud.infrastructure.adapter.in.rest.dto.UserResponse;
import com.example.crud.infrastructure.adapter.in.rest.mapper.UserRestMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserRestBoundaryTest {

    private final UserRestMapper mapper = new UserRestMapper();
    private final CreateUserUseCase create = mock(CreateUserUseCase.class);
    private final GetUserUseCase get = mock(GetUserUseCase.class);
    private final GetAllUsersUseCase list = mock(GetAllUsersUseCase.class);
    private final UpdateUserUseCase update = mock(UpdateUserUseCase.class);
    private final DeleteUserUseCase delete = mock(DeleteUserUseCase.class);
    private final UserController controller =
            new UserController(create, get, list, update, delete, mapper);

    @Test
    void mapperConvertsDomainToResponse() {
        UserResponse response = mapper.toResponse(new User(7L, "Ana", "ana@example.com"));
        assertEquals(7L, response.id());
        assertEquals("Ana", response.name());
        assertEquals("ana@example.com", response.email());
    }

    @Test
    void mapperCreatesDomainWithNoId() {
        User user = mapper.toDomain(new CreateUserRequest("Ana", "ana@example.com"));
        assertNull(user.getId());
        assertEquals("Ana", user.getName());
    }

    @Test
    void mapperUsesPathIdForUpdate() {
        User user = mapper.toDomain(7L, new UpdateUserRequest("Ana García", "ana.garcia@example.com"));
        assertEquals(7L, user.getId());
        assertEquals("Ana García", user.getName());
    }

    @Test
    void createUsesMapperForRequestAndResponse() {
        when(create.create(argThat(user -> user.getId() == null
                && "Ana".equals(user.getName())
                && "ana@example.com".equals(user.getEmail()))))
                .thenReturn(new User(1L, "Ana", "ana@example.com"));

        UserResponse response = controller.create(new CreateUserRequest("Ana", "ana@example.com")).getBody();

        assertEquals(1L, response.id());
        assertEquals("Ana", response.name());
    }

    @Test
    void getAndListReturnResponseDtos() {
        when(get.getById(1L)).thenReturn(new User(1L, "Ana", "ana@example.com"));

        PageQuery query = new PageQuery(0, 2);
        when(list.getAll(query)).thenReturn(new PageResult<>(
                List.of(
                        new User(1L, "Ana", "ana@example.com"),
                        new User(2L, "Luis", "luis@example.com")
                ),
                0,
                2,
                2,
                1,
                false,
                false
        ));

        assertEquals("ana@example.com", controller.getById(1L).email());
        UserPageResponse page = controller.getAll(0, 2);
        assertEquals(2, page.content().size());
        assertEquals(2, page.totalElements());
        assertEquals(1, page.totalPages());
        assertEquals("Luis", page.content().get(1).name());
    }

    @Test
    void updateUsesPathIdAndMapsResponse() {
        when(update.update(eq(1L), argThat(user -> user.getId().equals(1L)
                && "Ana García".equals(user.getName())
                && "ana.garcia@example.com".equals(user.getEmail()))))
                .thenReturn(new User(1L, "Ana García", "ana.garcia@example.com"));

        UserResponse response = controller.update(1L,
                new UpdateUserRequest("Ana García", "ana.garcia@example.com"));

        assertEquals(1L, response.id());
        assertEquals("Ana García", response.name());
    }

    @Test
    void deleteStillDelegatesToUseCase() {
        controller.delete(1L);
        verify(delete).delete(1L);
    }
}
