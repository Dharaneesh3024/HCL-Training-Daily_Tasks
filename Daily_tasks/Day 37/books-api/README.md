# Books API

Books API built with Spring Boot 3.3.5 and Java 17. Data is stored in MySQL through Spring Data JPA and the schema is created by Flyway migrations.

## Project Structure

    com.dharan.booksapi
        BooksApiApplication
        controller   BookController, AuthorController, LoanController
        exception    GlobalExceptionHandler
        validation   ValidIsbn, IsbnValidator
        config       OpenApiConfig
        security     SecurityConfig, JsonSecurityHandlers, DbUserDetailsService,
                     LoanAccess, AppUser, AppUserRepository, Role
        service      BookService, AuthorService, LoanService
        repository   BookRepository, AuthorRepository, MemberRepository, LoanRepository
        mapper       BookMapper
        dto          BookRequest, BookPatch, BookResponse, AuthorResponse,
                     LoanRequest, LoanResponse, PageResponse
        model        Book, Author, Member, Loan (JPA entities)

    src/main/resources
        application.yml
        db/migration
            V1__create_schema.sql
            V2__seed_books.sql
            V3__add_loans.sql
            V4__seed_members.sql
            V5__add_users.sql
            V6__seed_users.sql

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
- V3__add_loans.sql: copies_available and version columns on books (copies cannot go below 0), members and loans tables with foreign keys and a date check.
- V4__seed_members.sql: two members, each allowed 2 open loans.

- V5__add_users.sql: app_users (unique username, BCrypt password_hash, optional member_id) and user_roles.
- V6__seed_users.sql: admin, asha (member 1) and ravi (member 2).

Flyway records applied migrations in flyway_schema_history, so they run once and data stays in MySQL across restarts.

## Repositories

- AuthorRepository: findByNameIgnoreCase
- BookRepository (JpaRepository):
  - findByAuthorNameContainingIgnoreCase
  - findByAuthorIdOrderById
  - existsByIsbn and existsByIsbnAndIdNot
  - search(title, author, year), a JPQL @Query with join fetch and optional parameters, used by GET /api/v1/books

Services run in transactions, entities stay internal and controllers return DTOs through BookMapper.

## Relationships

- Author 1 - n Book: Book owns the foreign key (@ManyToOne, LAZY), Author.books is the inverse side (mappedBy) with no cascade.
- Member 1 - n Loan n - 1 Book: Loan owns both foreign keys, both LAZY. Members and books are many-to-many through Loan, which carries its own dates.

## Pagination and Sorting

GET /api/v1/books takes page (from 0), size (1 to 50, default 10), sortBy (id, title, year, author) and dir (asc, desc). The response holds content, page, size, totalElements and totalPages. Anything else in sortBy or dir, or a bad page or size, returns 400. Ties are broken by id so pages stay stable.

## N+1

- GET /api/v1/authors shows bookCount per author. A plain findAll plus author.getBooks().size() runs one query per author, so AuthorRepository.findAllWithBooks uses left join fetch and loads everything in one query.
- The book page uses join fetch on the author with a separate count query: two statements per page.
- NPlusOneTest counts statements with Hibernate statistics: the lazy loop runs more than one query per author, the fetch join runs exactly one, a book page runs exactly two.

## Transactions and Locking

- LoanService.borrow runs in one transaction: take a copy, save the loan, then check the member limit. When the member is over the limit it throws, and the copy and the loan are both rolled back (409).
- Book has a @Version column. Two borrowers racing for the last copy cannot both succeed: the loser fails the version check, is rolled back and gets 409 (ObjectOptimisticLockingFailureException handled in GlobalExceptionHandler). A check constraint keeps copies_available at 0 or more as a second guard.

Rollback and version demos run against booksdb_test:

| Test | Proves |
|------|--------|
| LoanTransactionTest.overTheLimitRollsBackTheCopyAndTheLoan | third loan fails, book 3 keeps its 3 copies, member keeps 2 loans |
| BookConcurrencyTest.staleVersionIsRejected | saving a stale Book throws the optimistic lock exception, stored copies and version are untouched |
| BookConcurrencyTest.onlyOneOfManyBorrowersGetsTheLastCopy | four threads, one copy, exactly one loan |
| NPlusOneTest | the statement counts above |

The rollback is also visible in Postman: borrow books 1 and 2 for member 1, borrow book 3 (409), then GET /api/v1/books/3 still shows 3 copies.

## Endpoints

| Method | URL | Description | Status codes |
|--------|-----|-------------|--------------|
| GET | /api/v1/books | List books, optional query title, author, year | 200, 406 |
| GET | /api/v1/books/{id} | One book | 200, 404, 406 |
| POST | /api/v1/books | Create a book, Location header returned | 201, 400, 409, 415 |
| PUT | /api/v1/books/{id} | Replace a book | 200, 400, 404, 409, 415 |
| PATCH | /api/v1/books/{id} | Change only the fields sent | 200, 400, 404, 409, 415 |
| DELETE | /api/v1/books/{id} | Delete a book | 204, 404 |
| GET | /api/v1/authors | Authors with book counts | 200 |
| GET | /api/v1/authors/{id} | One author | 200, 404 |
| GET | /api/v1/authors/{id}/books | Books of one author | 200, 404 |
| GET | /api/v1/members/{id}/loans | Loans of a member | 200, 404 |
| POST | /api/v1/members/{id}/loans | Borrow a book, body {"bookId": n} | 201, 400, 404, 409 |
| GET | /api/v1/loans/{id} | One loan | 200, 404 |
| POST | /api/v1/loans/{id}/return | Return a book | 200, 404, 409 |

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

## Security

Spring Security with HTTP Basic, stateless, users and roles stored in MySQL. Passwords are stored as BCrypt hashes and checked by BCryptPasswordEncoder. DbUserDetailsService loads the user and roles for the SecurityFilterChain.

| User | Password | Role | Member |
|------|----------|------|--------|
| admin | Admin@123 | ADMIN | none |
| asha | Asha@123 | USER | 1 |
| ravi | Ravi@123 | USER | 2 |

These are test credentials only.

| Endpoint | USER | ADMIN |
|----------|------|-------|
| GET /api/v1/books and /api/v1/authors | yes | yes |
| POST, PUT, PATCH, DELETE /api/v1/books | 403 | yes |
| Loans of a member (list, borrow) | own member only | any |
| Get or return a loan | own loans only | any |
| Swagger UI and /v3/api-docs | public | public |
| Any other path | 403 | 403 |

- Book rules are URL based in SecurityConfig. Loan rules use @PreAuthorize on LoanController with an ownership check in the LoanAccess bean (@EnableMethodSecurity).
- Missing or wrong credentials return a 401 and a missing role or ownership returns a 403. Both are application/problem+json, written by JsonSecurityHandlers. AccessDeniedException thrown from @PreAuthorize is mapped in GlobalExceptionHandler so it is not turned into a 500.
- CSRF is disabled because the API is stateless, uses no cookies and sends credentials in the Authorization header. CORS allows http://localhost:3000 for the methods and headers the API uses.
- SecurityTest checks the BCrypt hashes, 401 and 403 bodies and the role and ownership matrix. BookControllerTest runs as a mock ADMIN.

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

postman/books-api.postman_collection.json holds 70 requests. Basic auth as admin is set on the collection, the 18 requests whose names start with Auth: override it per request (asha, ravi or no auth) to check 401 and 403 cases. Each one has a test that checks its status code, the XML requests also check the content type, and the create request stores the new id from the Location header for the update and delete requests. The baseUrl variable is http://localhost:8080.

## Git

Branch: day-37-authentication-authorization
Commit: day-37: authentication-authorization
