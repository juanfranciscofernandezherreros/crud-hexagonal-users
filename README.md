# CRUD Hexagonal Users

A REST API example for managing users (create, read, update and delete), built with **Java 21**, **Spring Boot 3.5.6** and **Hexagonal Architecture (Ports and Adapters)**.

The project focuses on separating business use cases from HTTP and database concerns. It also demonstrates request validation, domain-specific exceptions and unit testing.

## Tech stack

- Java 21
- Spring Boot 3.5.6 (Spring Web, Bean Validation and Spring Data JPA)
- H2 in-memory database
- Maven
- JUnit 5, Mockito and Spring Boot Test (unit and persistence integration tests)

## Architecture

The dependency direction is **infrastructure → application/domain**, not the other way around:

```text
HTTP client
    |
    v
UserController (REST input adapter)
    |
    v
Input ports (use cases) --> UserService (application)
                                |
                                v
                       UserRepositoryPort (output port)
                                ^
                                |
                    UserPersistenceAdapter (JPA output adapter)
                                |
                                v
                      JpaUserRepository + H2
```

Key source files under `src/main/java/com/example/crud`:

```text
com/example/crud/
├── domain/
│   ├── model/User.java
│   ├── exception/
│   │   ├── DomainException.java
│   │   ├── UserNotFoundException.java
│   │   └── EmailAlreadyExistsException.java
│   └── port/
│       ├── in/
│       │   ├── CreateUserUseCase.java
│       │   ├── GetUserUseCase.java
│       │   ├── GetAllUsersUseCase.java
│       │   ├── UpdateUserUseCase.java
│       │   └── DeleteUserUseCase.java
│       └── out/UserRepositoryPort.java
├── application/service/UserService.java
├── infrastructure/
│   ├── adapter/
│   │   ├── in/rest/
│   │   │   ├── UserController.java
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── ApiError.java
│   │   │   ├── dto/
│   │   │   │   ├── CreateUserRequest.java
│   │   │   │   ├── UpdateUserRequest.java
│   │   │   │   └── UserResponse.java
│   │   │   └── mapper/UserRestMapper.java
│   │   └── out/persistence/
│   │       ├── UserPersistenceAdapter.java
│   │       ├── entity/UserEntity.java
│   │       ├── repository/JpaUserRepository.java
│   │       └── mapper/UserPersistenceMapper.java
│   └── config/BeanConfiguration.java
└── CrudApplication.java
```

- **Domain:** user model, business exceptions and input/output port interfaces. No dependency on Spring or JPA.
- **Application:** `UserService` implements the five input ports and applies user-related rules.
- **REST input adapter:** exposes HTTP endpoints and validates request DTOs.
- **Persistence output adapter:** implements `UserRepositoryPort` using Spring Data JPA and converts between domain objects and JPA entities.
- **Configuration:** `BeanConfiguration` wires `UserService` to the repository port.

> **REST boundary:** `UserController` converts request DTOs to domain users and domain results to `UserResponse` using `UserRestMapper`. The public HTTP contract is independent of the domain model. [Follow the step-by-step tutorial](https://juanfranciscofernandezherreros.github.io/java-spring/dtos-mappers-arquitectura-hexagonal/es/).

## Prerequisites

- **JDK 21**
- **Maven 3.9+** installed and available on your PATH

## Run locally

Clone the repository:

```bash
git clone https://github.com/juanfranciscofernandezherreros/crud-hexagonal-users.git
cd crud-hexagonal-users
```

Start the API:

```bash
mvn spring-boot:run
```

The API is available at **http://localhost:8080** (default Spring Boot port). You can also build and run the JAR:

```bash
mvn clean package
java -jar target/crud-hexagonal-users-0.0.1-SNAPSHOT.jar
```

## Database configuration

The default configuration is in [`src/main/resources/application.properties`](src/main/resources/application.properties):

| Setting | Value |
| --- | --- |
| JDBC URL | `jdbc:h2:mem:usersdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` |
| Username | `sa` |
| Password | Empty |
| Hibernate schema mode | `create-drop` |
| H2 console | `http://localhost:8080/h2-console` |

To inspect the database while the app is running, open the H2 console and use the JDBC URL and credentials above. The `users` table is mapped by `UserEntity`; the `email` column has a unique constraint.

**Data is temporary:** the database is in memory, and the schema is recreated for each application run. The H2 console and `create-drop` configuration are intended for local development, not production.

## REST API

Base URL: `http://localhost:8080/users`

| Method | Endpoint | Purpose | Success response |
| --- | --- | --- | --- |
| `POST` | `/users` | Create a user | `200 OK` + user JSON |
| `GET` | `/users` | List all users | `200 OK` + JSON array |
| `GET` | `/users/{id}` | Get a user by ID | `200 OK` + user JSON |
| `PUT` | `/users/{id}` | Replace name and email | `200 OK` + user JSON |
| `DELETE` | `/users/{id}` | Delete a user | `200 OK` + empty body |

The status codes above reflect the **current controller implementation**: there is no explicit `201 Created` for POST or `204 No Content` for DELETE.

### Request and response format

`POST` and `PUT` accept a JSON object with the following fields:

| Field | Type | Validation |
| --- | --- | --- |
| `name` | string | Required and must not be blank (`@NotBlank`) |
| `email` | string | Required, not blank and a valid email format (`@NotBlank`, `@Email`) |

Example request:

```json
{
  "name": "Ana",
  "email": "ana@example.com"
}
```

Successful create, get and update responses serialize `UserResponse` DTOs, not domain `User` objects:

```json
{
  "id": 1,
  "name": "Ana",
  "email": "ana@example.com"
}
```

### cURL examples

Create a user:

```bash
curl -i -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Ana","email":"ana@example.com"}'
```

List users:

```bash
curl -i http://localhost:8080/users
```

Get user with ID 1:

```bash
curl -i http://localhost:8080/users/1
```

Update user with ID 1 (send both fields):

```bash
curl -i -X PUT http://localhost:8080/users/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Ana García","email":"ana.garcia@example.com"}'
```

Delete user with ID 1:

```bash
curl -i -X DELETE http://localhost:8080/users/1
```

IDs in these examples are illustrative; use an ID returned by your running application.

## Validation and error handling

Business exceptions are defined in the domain and translated to HTTP by `GlobalExceptionHandler` in the REST adapter:

| Scenario | HTTP status | Response body |
| --- | --- | --- |
| User does not exist | `404 Not Found` | `ApiError` JSON |
| Email already belongs to a user | `409 Conflict` | `ApiError` JSON |
| Invalid `POST`/`PUT` request fields | `400 Bad Request` | JSON object mapping field names to validation messages |
| Unhandled exception | `500 Internal Server Error` | `ApiError` JSON with generic message |

Example `404` body (timestamp shown for illustration):

```json
{
  "timestamp": "2026-01-01T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "User with id 99 was not found",
  "path": "/users/99"
}
```

Validation errors use a stable code plus field-level messages. Clients can branch on `code` without depending on the wording:

```json
{
  "code": "VALIDATION_ERROR",
  "errors": {
    "name": "name is required",
    "email": "email must be valid"
  }
}
```

The constraints live on `CreateUserRequest` and `UpdateUserRequest`, both inside the REST input adapter. `User` and the application service do not import Jakarta Validation. The REST adapter rejects malformed input before invoking a use case.

The application checks email uniqueness before creation or an email change to return a quick, readable domain error. That check alone is not concurrency-safe: two requests can both observe that an email is free. The database therefore owns a named unique constraint, `uk_users_email`, and `UserPersistenceAdapter` translates only a violation of that constraint into `EmailAlreadyExistsException`. The REST adapter maps that domain exception to `409 Conflict`. Other integrity failures are rethrown instead of being misreported as duplicate emails.

## Tests

Run the unit tests with:

```bash
mvn test
```

The test suite includes [`UserServiceTest.java`](src/test/java/com/example/crud/application/service/UserServiceTest.java), [`UserRestBoundaryTest.java`](src/test/java/com/example/crud/infrastructure/adapter/in/rest/UserRestBoundaryTest.java), [`UserValidationHttpTest.java`](src/test/java/com/example/crud/infrastructure/adapter/in/rest/UserValidationHttpTest.java), [`UserPersistenceAdapterTest.java`](src/test/java/com/example/crud/infrastructure/adapter/out/persistence/UserPersistenceAdapterTest.java) and [`UserPersistenceConcurrencyTest.java`](src/test/java/com/example/crud/infrastructure/adapter/out/persistence/UserPersistenceConcurrencyTest.java). It uses **JUnit 5**, **Mockito**, **MockMvc**, `@DataJpaTest` and a full H2-backed Spring context to test application rules, controller/DTO boundaries, HTTP validation, JPA mapping and persistence constraints, and concurrent writes. The test layers are deliberately different: the application tests instantiate `UserService` with a mock output port; REST tests exercise the controller boundary with isolated collaborators and MockMvc; the JPA slice loads the real entity mapping, Spring Data repository and persistence adapter without starting the complete application; the concurrency test uses `@SpringBootTest` because it verifies the assembled persistence path. The suite covers:

- Creating a user
- Rejecting a duplicate email on creation
- Retrieving a user by ID and listing users
- Handling a missing user
- Updating an existing user and rejecting updates for missing users
- Rejecting a duplicate email on update
- Deleting an existing user and handling deletion of a missing user
- Converting create/update DTOs into domain objects
- Returning response DTOs for create, get, list and update
- Delegating DELETE without changing its behavior
- Returning a structured `400 Bad Request` for invalid POST and PUT payloads
- Verifying invalid requests never reach the application use cases
- Passing valid requests through to the use case
- Forcing two requests past the email pre-check before either insert, then verifying that exactly one insert succeeds and the other becomes `EmailAlreadyExistsException`
- Verifying persistence adapter save/read/list/update operations and domain/entity mapping with a JPA test slice
- Confirming the unique-constraint failure is translated at the persistence adapter rather than leaking a database exception

## Current scope and possible improvements

This is a learning example, not a production-ready user-management service. The REST adapter now validates request syntax before calling the use cases and returns a structured validation error. The next planned improvement is pagination for `GET /users`.

Other possible extensions include a case-insensitive email policy, migration-managed schema evolution with Flyway or Liquibase, and a production database configuration. The current example compares email values exactly; it does not silently lowercase or otherwise normalize addresses.

## Related articles

- [CRUD with Hexagonal Architecture](https://juanfranciscofernandezherreros.github.io/java-spring/crud-arquitectura-hexagonal/es/)
- [Exception handling in Hexagonal Architecture](https://juanfranciscofernandezherreros.github.io/java-spring/excepciones-arquitectura-hexagonal/es/)
