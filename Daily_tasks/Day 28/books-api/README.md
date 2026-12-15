# Books API

In-memory Books API built with Spring Boot 3.3.5 and Java 17. Three books are loaded at startup.

## Project Structure

    com.dharan.booksapi
        BooksApiApplication
        controller   BookController
        service      BookService
        mapper       BookMapper
        dto          BookRequest, BookResponse
        model        Book

    postman
        books-api.postman_collection.json

## Endpoints

| Method | URL | Description | Status codes |
|--------|-----|-------------|--------------|
| GET | /api/v1/books | List books, optional query title, author, year | 200 |
| GET | /api/v1/books/{id} | One book | 200, 404 |
| POST | /api/v1/books | Create a book, Location header returned | 201, 400, 409 |
| PUT | /api/v1/books/{id} | Replace a book | 200, 400, 404, 409 |
| DELETE | /api/v1/books/{id} | Delete a book | 204, 404 |

## Request Body

    {
      "title": "Refactoring",
      "author": "Martin Fowler",
      "isbn": "9780134757599",
      "year": 2018
    }

Title, author and isbn must not be blank and year must be between 1450 and 2100. A repeated isbn returns 409.

## Postman Collection

postman/books-api.postman_collection.json holds 13 requests. Each one has a test that checks its status code, and the create request stores the new id from the Location header for the update and delete requests. The baseUrl variable is http://localhost:8080.

## Git

Branch: day-28-restful-api-development
Commit: day-28: restful-api-development
