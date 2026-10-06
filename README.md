# CRUD Hexagonal Users

Example CRUD built with Java, Spring Boot, JPA and Hexagonal Architecture (Ports and Adapters).

## Related articles

- CRUD with Hexagonal Architecture:
  https://juanfranciscofernandezherreros.github.io/java-spring/crud-arquitectura-hexagonal/es/
- Exception handling in Hexagonal Architecture:
  https://juanfranciscofernandezherreros.github.io/java-spring/excepciones-arquitectura-hexagonal/es/

## Architecture

```
src/main/java/com/example/crud
├── domain
│   ├── exception
│   │   ├── DomainException.java
│   │   ├── UserNotFoundException.java
│   │   └── EmailAlreadyExistsException.java
│   ├── model
│   │   └── User.java
│   └── port
│       ├── in
│       │   ├── CreateUserUseCase.java
│       │   ├── GetUserUseCase.java
│       │   ├── GetAllUsersUseCase.java
│       │   ├── UpdateUserUseCase.java
│       │   └── DeleteUserUseCase.java
│       └── out
│           └── UserRepositoryPort.java
├── application
│   └── service
│       └── UserService.java
├── infrastructure
│   ├── adapter
│   │   ├── in
│   │   │   └── rest
│   │   │       ├── ApiError.java
│   │   │       ├── GlobalExceptionHandler.java
│   │   │       ├── UserController.java
│   │   │       ├── dto
│   │   │       │   ├── CreateUserRequest.java
│   │   │       │   ├── UpdateUserRequest.java
│   │   │       │   └── UserResponse.java
│   │   │       └── mapper
│   │   │           └── UserRestMapper.java
│   │   └── out
│   │       └── persistence
│   │           ├── UserPersistenceAdapter.java
│   │           ├── entity
│   │           │   └── UserEntity.java
│   │           ├── repository
│   │           │   └── JpaUserRepository.java
│   │           └── mapper
│   │               └── UserPersistenceMapper.java
│   └── config
│       └── BeanConfiguration.java
└── CrudApplication.java
```

## Exception handling

Business errors are expressed by domain exceptions and translated to HTTP only in the REST adapter:

- missing user -> `404 Not Found`
- duplicated email -> `409 Conflict`
- invalid request DTO -> `400 Bad Request`
- unexpected error -> `500 Internal Server Error`

Email uniqueness is checked by the application and also enforced by a unique database constraint.

## Requirements

- Java 21
- Maven 3.9+

## Run

```bash
mvn spring-boot:run
```

The application uses an in-memory H2 database for the example.

## Endpoints

| Method | Route | Description |
|---|---|---|
| POST | `/users` | Create a user |
| GET | `/users` | List users |
| GET | `/users/{id}` | Get a user |
| PUT | `/users/{id}` | Update a user |
| DELETE | `/users/{id}` | Delete a user |

Example:

```bash
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Carlos","email":"carlos@email.com"}'
```

The remaining `//TODO` comments mark improvements outside the exception-handling scope.
