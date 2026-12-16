# Books API

In-memory Books API built with Spring Boot 3.3.5 and Java 17. Three books are loaded at startup.

## Project Structure

    com.dharan.booksapi
        BooksApiApplication
        controller   BookController, AuthorController
        service      BookService, AuthorService
        mapper       BookMapper
        dto          BookRequest, BookPatch, BookResponse, AuthorResponse
        model        Book, Author

    postman
        books-api.postman_collection.json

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

## Postman Collection

postman/books-api.postman_collection.json holds 27 requests. Each one has a test that checks its status code, the XML requests also check the content type, and the create request stores the new id from the Location header for the update and delete requests. The baseUrl variable is http://localhost:8080.

## Git

Branch: day-29-restful-api-development
Commit: day-29: restful-api-development
