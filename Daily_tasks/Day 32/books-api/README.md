# Books API

Books API built with Spring Boot 3.3.5 and Java 17. Data is stored in MySQL through Spring Data JPA and the schema is created by Flyway migrations.

## Project Structure

    com.dharan.booksapi
        BooksApiApplication
        controller   BookController, AuthorController
        exception    GlobalExceptionHandler
        validation   ValidIsbn, IsbnValidator
        config       OpenApiConfig
        service      BookService, AuthorService
        repository   BookRepository, AuthorRepository
        mapper       BookMapper
        dto          BookRequest, BookPatch, BookResponse, AuthorResponse
        model        Book, Author (JPA entities)

    src/main/resources
        application.yml
        db/migration
            V1__create_schema.sql
            V2__seed_books.sql

    openapi.json
    error-samples.md

    postman
        books-api.postman_collection.json

## Database

| Setting | Value |
|---------|-------|
| Database | MySQL 8, schema booksdb (created if missing) |
| Credentials | DB_USERNAME and DB_PASSWORD environment variables, default root / root |
| Schema management | Flyway, hibernate ddl-auto is validate |
| Tests | schema booksdb_test, each test rolls back |

Migrations:

- V1__create_schema.sql: authors and books tables, unique name and unique isbn, foreign key from books to authors, check on published_year (1450 to 2100), indexes on author_id and published_year.
- V2__seed_books.sql: two authors and three books.

Flyway records applied migrations in flyway_schema_history, so they run once and data stays in MySQL across restarts.

## Repositories

- AuthorRepository: findByNameIgnoreCase
- BookRepository (JpaRepository):
  - findByAuthorNameContainingIgnoreCase
  - findByAuthorIdOrderById
  - existsByIsbn and existsByIsbnAndIdNot
  - search(title, author, year), a JPQL @Query with join fetch and optional parameters, used by GET /api/v1/books

Services run in transactions, entities stay internal and controllers return DTOs through BookMapper.

## Endpoints

| Method | URL | Description | Status codes |
|--------|-----|-------------|--------------|
| GET | /api/v1/books | List books, optional query title, author, year | 200, 406 |
| GET | /api/v1/books/{id} | One book | 200, 404, 406 |
| POST | /api/v1/books | Create a book, Location header returned | 201, 400, 409, 415 |
| PUT | /api/v1/books/{id} | Replace a book | 200, 400, 404, 409, 415 |
| PATCH | /api/v1/books/{id} | Change only the fields sent | 200, 400, 404, 409, 415 |
| DELETE | /api/v1/books/{id} | Delete a book | 204, 404 |
| GET | /api/v1/authors | List authors | 200 |
| GET | /api/v1/authors/{id} | One author | 200, 404 |
| GET | /api/v1/authors/{id}/books | Books of one author | 200, 404 |

## Content Negotiation

Responses are JSON by default and XML when the request has Accept: application/xml. Request bodies can be sent as application/json or application/xml. Any other Accept value returns 406 and any other Content-Type returns 415.

## PATCH

Fields that are left out stay as they are. Title, author and isbn must not be blank when sent, year must be between 1450 and 2100, and an isbn that belongs to another book returns 409.

    { "year": 2020 }

## Request Body for POST and PUT

    {
      "title": "Refactoring",
      "author": "Martin Fowler",
      "isbn": "9780134757599",
      "year": 2018
    }

Authors are created from the author name when a book is saved.

## API Documentation

Documented with springdoc-openapi (OpenAPI 3.0).

| What | Where |
|------|-------|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Spec from the running app | http://localhost:8080/v3/api-docs |
| Spec file | openapi.json |

- Every endpoint has a summary, parameter descriptions and examples, and every response code it can return.
- Request and response fields carry descriptions and examples through @Schema on the DTO records.
- Error responses are shared components in OpenApiConfig (ValidationFailed, BadRequest, NotFound, Conflict and so on). Each has named problem detail examples and is referenced from the endpoints with @ApiResponse.
- openapi.json passes openapi-spec-validator.

## Validation and Errors

- BookRequest: title and author must not be blank (max 150 and 100 characters), isbn must be a valid ISBN-10 or ISBN-13 (checked by the custom @ValidIsbn), year between 1450 and 2100.
- BookPatch: the same rules apply to the fields that are sent.
- GlobalExceptionHandler extends ResponseEntityExceptionHandler, so every error comes back as a ProblemDetail (application/problem+json).
- Field errors are listed in an errors array with field and message.
- Malformed JSON, wrong types in the path or query and failed validation return 400. Unknown ids return 404, duplicate isbn and other constraint violations 409, wrong Content-Type 415, wrong Accept 406. An unexpected exception returns a generic 500 with no internal details.

error-samples.md shows a sample body for each case.

## Postman Collection

postman/books-api.postman_collection.json holds 34 requests. Each one has a test that checks its status code, the XML requests also check the content type, and the create request stores the new id from the Location header for the update and delete requests. The baseUrl variable is http://localhost:8080.

## Git

Branch: day-32-spring-data-jpa
Commit: day-32: spring-data-jpa
