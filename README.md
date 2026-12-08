# CRUD Hexagonal Users

A REST API example for managing users (create, read, update and delete), built with **Java 21**, **Spring Boot 3.5.6** and **Hexagonal Architecture (Ports and Adapters)**.

The project focuses on separating business use cases from HTTP and database concerns. It also demonstrates request validation, domain-specific exceptions, paginated reads and layered testing.

## Tech stack

- Java 21
- Spring Boot 3.5.6 (Spring Web, Bean Validation and Spring Data JPA)
- H2 in-memory database for local development; PostgreSQL 16 via Testcontainers for integration tests
- Maven
- JUnit 5, Mockito and Spring Boot Test (unit and persistence integration tests)

## Architecture

The dependency direction is **infrastructure → application/domain**, not the other way around:

~~~text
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
~~~

Key source files under `src/main/java/com/example/crud`:

~~~text
com/example/crud/
├── domain/
│   ├── model/
│   │   ├── User.java
│   │   ├── PageQuery.java
│   │   └── PageResult.java
│   ├── exception/
│   │   ├── DomainException.java
│   │   ├── UserNotFoundException.java
│   │   ├── EmailAlreadyExistsException.java
│   │   └── InvalidPaginationException.java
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
│   │   │   ├── dto/
│   │   │   │   ├── CreateUserRequest.java
│   │   │   │   ├── UpdateUserRequest.java
│   │   │   │   ├── UserResponse.java
│   │   │   │   └── UserPageResponse.java
│   │   │   └── mapper/UserRestMapper.java
│   │   └── out/persistence/
│   │       ├── UserPersistenceAdapter.java
│   │       ├── entity/UserEntity.java
│   │       ├── repository/JpaUserRepository.java
│   │       └── mapper/UserPersistenceMapper.java
│   └── config/BeanConfiguration.java
└── CrudApplication.java
~~~

- **Domain:** user model, pagination contracts, business exceptions and input/output port interfaces. No dependency on Spring or JPA.
- **Application:** `UserService` implements the five input ports and applies user-related rules.
- **REST input adapter:** exposes HTTP endpoints, validates request DTOs and maps pagination metadata to a response DTO.
- **Persistence output adapter:** implements `UserRepositoryPort` using Spring Data JPA and translates between domain page types and Spring Data types.
- **Configuration:** `BeanConfiguration` wires `UserService` to the repository port.

> **REST boundary:** `UserController` converts request DTOs to domain users and domain results to response DTOs using `UserRestMapper`. The public HTTP contract is independent of the domain model. [Follow the DTO and mapper tutorial](https://juanfranciscofernandezherreros.github.io/java-spring/dtos-mappers-arquitectura-hexagonal/es/).

## Prerequisites

- **JDK 21**
- **Maven 3.9+** installed and available on your PATH
- **Docker** running and accessible for integration tests (`docker info`)

## Run locally

Clone the repository:

~~~bash
git clone https://github.com/juanfranciscofernandezherreros/crud-hexagonal-users.git
cd crud-hexagonal-users
~~~

Start the API:

~~~bash
mvn spring-boot:run
~~~

The API is available at **http://localhost:8080** (default Spring Boot port). You can also build and run the JAR:

~~~bash
mvn clean package
java -jar target/crud-hexagonal-users-0.0.1-SNAPSHOT.jar
~~~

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
| `POST` | `/users` | Create a user | `201 Created` + user JSON + `Location` |
| `GET` | `/users?page=0&size=20` | List a page of users | `200 OK` + paginated JSON |
| `GET` | `/users/{id}` | Get a user by ID | `200 OK` + user JSON |
| `PUT` | `/users/{id}` | Replace name and email | `200 OK` + user JSON |
| `DELETE` | `/users/{id}` | Delete a user | `204 No Content` + empty body |

The page index is zero-based. If omitted, `page=0` and `size=20` are used. The maximum page size is 100. Results have a stable ascending order by user ID so records do not move arbitrarily between page requests. A negative page, a size below 1 or a size above 100 returns a structured `400 Bad Request`.

### Paginated response

The list endpoint returns an envelope instead of a bare JSON array:

~~~json
{
  "content": [
    {
      "id": 1,
      "name": "Ana",
      "email": "ana@example.com"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1,
  "hasNext": false,
  "hasPrevious": false
}
~~~

The metadata allows a client to render navigation without knowing anything about JPA. `content` contains the same `UserResponse` objects returned by the single-user endpoints.

### Request and response format

`POST` and `PUT` accept a JSON object with the following fields:

| Field | Type | Validation |
| --- | --- | --- |
| `name` | string | Required and must not be blank (`@NotBlank`) |
| `email` | string | Required, not blank and a valid email format (`@NotBlank`, `@Email`) |

Example request:

~~~json
{
  "name": "Ana",
  "email": "ana@example.com"
}
~~~

Successful create, get and update responses serialize `UserResponse` DTOs, not domain `User` objects:

~~~json
{
  "id": 1,
  "name": "Ana",
  "email": "ana@example.com"
}
~~~

### cURL examples

Create a user:

~~~bash
curl -i -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Ana","email":"ana@example.com"}'
~~~

List the first page (default values):

~~~bash
curl -i "http://localhost:8080/users"
~~~

Request the second page with 10 users per page:

~~~bash
curl -i "http://localhost:8080/users?page=1&size=10"
~~~

Get user with ID 1:

~~~bash
curl -i http://localhost:8080/users/1
~~~

Update user with ID 1 (send both fields):

~~~bash
curl -i -X PUT http://localhost:8080/users/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Ana García","email":"ana.garcia@example.com"}'
~~~

Delete user with ID 1:

~~~bash
curl -i -X DELETE http://localhost:8080/users/1
~~~

IDs in these examples are illustrative; use an ID returned by your running application.

## Validation and error handling

Business exceptions are defined in the domain and translated to HTTP by `GlobalExceptionHandler` in the REST adapter:

| Scenario | HTTP status | Response body |
| --- | --- | --- |
| User does not exist | `404 Not Found` | `ApiError` JSON |
| Email already belongs to a user | `409 Conflict` | `ApiError` JSON |
| Invalid `POST`/`PUT` request fields | `400 Bad Request` | JSON object mapping field names to validation messages |
| Invalid pagination parameters | `400 Bad Request` | `ApiValidationError` with `page` or `size` |
| Unhandled exception | `500 Internal Server Error` | `ApiError` JSON with generic message |

Example validation response:

~~~json
{
  "code": "VALIDATION_ERROR",
  "errors": {
    "size": "size must be between 1 and 100"
  }
}
~~~

The constraints for create/update requests live on `CreateUserRequest` and `UpdateUserRequest`, both inside the REST input adapter. Pagination has a separate domain value object, `PageQuery`, that protects the application port from invalid ranges without importing Jakarta Validation or Spring MVC.

The application checks email uniqueness before creation or an email change to return a quick, readable domain error. That check alone is not concurrency-safe: two requests can both observe that an email is free. The database therefore owns a named unique constraint, `uk_users_email`, and `UserPersistenceAdapter` translates only a violation of that constraint into `EmailAlreadyExistsException`. The REST adapter maps that domain exception to `409 Conflict`.

## Tests

Integration tests require a running Docker engine. Spring Boot manages a `postgres:16-alpine` Testcontainers bean per test context via `@ServiceConnection`; the JDBC connection details override local H2 settings. The JPA slice disables embedded database replacement, and the persistence, concurrency and transaction tests all import `PostgresTestConfiguration`. Unit and standalone REST tests do not require Docker. A JDBC metadata assertion verifies that the JPA slice actually uses PostgreSQL. H2 remains the default for `spring-boot:run`; this is not a production migration.

Run only the database integration tests with `mvn -Dtest=UserPersistenceAdapterTest,UserPersistenceConcurrencyTest,UserTransactionTest test`.

Run the tests with:

~~~bash
mvn test
~~~

For the same verification lifecycle used by CI:

~~~bash
mvn -B clean verify
~~~

The suite uses **JUnit 5**, **Mockito**, **MockMvc**, `@DataJpaTest` and PostgreSQL-backed Spring contexts. It covers application rules, REST DTO mapping, HTTP validation and pagination errors, JPA persistence and page metadata, the email unique constraint, and concurrent writes. The persistence pagination test requests a later page and checks the stable ID order, content and total-page metadata.

### Architecture checks

`ArchitectureTest` uses ArchUnit with JUnit 5 to check production bytecode: domain independence, application isolation from infrastructure and web/persistence APIs, REST isolation from concrete services and output adapters, and placement of JPA entities and REST controllers.

Run only these rules with `mvn -Dtest=ArchitectureTest test`, or include them in the existing `mvn -B clean verify` lifecycle. The rules protect static dependencies; they do not prove transaction or runtime behavior.

### Transaction boundaries

Spring-managed `UserService` defines read-only transactions by default and overrides creation, update and deletion with read-write `@Transactional` methods. The domain and ports remain framework-free. The application intentionally depends on Spring transaction annotations, not web or JPA APIs. Calls must pass through the Spring proxy; direct `new UserService(...)` calls do not start transactions. The database unique constraint and `saveAndFlush` remain necessary for concurrent email conflicts. `UserTransactionTest` checks proxying, rollback participation and standalone commit. Read-only is a hint, not a security guarantee.

## Current scope and possible improvements

The list endpoint now supports offset pagination with a fixed ascending ID order and a maximum size of 100. It uses a total count to report `totalElements` and `totalPages`; on very large tables, that count can become expensive. A future read-heavy endpoint may prefer a `Slice`-style contract or cursor pagination if exact totals are not required.

Sorting and filtering are intentionally not included in this change. Adding them should start with explicit application-level query criteria and a bounded set of supported fields, not by exposing Spring Data's `Sort` or `Pageable` in the domain.

The API response for `GET /users` has changed from a bare array to a paginated envelope. Existing clients must read the `content` property and should use the metadata for navigation.

## Related articles

- [CRUD with Hexagonal Architecture](https://juanfranciscofernandezherreros.github.io/java-spring/crud-arquitectura-hexagonal/es/)
- [DTOs and REST mappers](https://juanfranciscofernandezherreros.github.io/java-spring/dtos-mappers-arquitectura-hexagonal/es/)
- [Testing each boundary in Hexagonal Architecture](https://juanfranciscofernandezherreros.github.io/java-spring/testing-arquitectura-hexagonal-spring-boot/es/)
