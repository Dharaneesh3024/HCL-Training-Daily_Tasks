# Books API Error Response Samples

All errors use the application/problem+json media type (ProblemDetail, RFC 7807).

## 400 Validation failed, one field

POST /api/v1/books
{"title":"X","author":"Y","isbn":"9780451524936","year":2010}

    {
      "type": "about:blank",
      "title": "Validation failed",
      "status": 400,
      "detail": "Request has 1 invalid field(s)",
      "instance": "/api/v1/books",
      "errors": [
        { "field": "isbn", "message": "must be a valid ISBN-10 or ISBN-13" }
      ]
    }

## 400 Validation failed, several fields

POST /api/v1/books
{"title":"","author":"","isbn":"123","year":1000}

    {
      "type": "about:blank",
      "title": "Validation failed",
      "status": 400,
      "detail": "Request has 4 invalid field(s)",
      "instance": "/api/v1/books",
      "errors": [
        { "field": "title", "message": "must not be blank" },
        { "field": "author", "message": "must not be blank" },
        { "field": "isbn", "message": "must be a valid ISBN-10 or ISBN-13" },
        { "field": "year", "message": "must be greater than or equal to 1450" }
      ]
    }

## 400 Validation failed on PATCH

PATCH /api/v1/books/4
{"title":" "}

    {
      "type": "about:blank",
      "title": "Validation failed",
      "status": 400,
      "detail": "Request has 1 invalid field(s)",
      "instance": "/api/v1/books/4",
      "errors": [
        { "field": "title", "message": "must match \".*\\S.*\"" }
      ]
    }

## 400 Malformed JSON

POST /api/v1/books
{ not json

    {
      "type": "about:blank",
      "title": "Bad Request",
      "status": 400,
      "detail": "Failed to read request",
      "instance": "/api/v1/books"
    }

## 400 Wrong type in the path

GET /api/v1/books/abc

    {
      "type": "about:blank",
      "title": "Bad Request",
      "status": 400,
      "detail": "Failed to convert 'id' with value: 'abc'",
      "instance": "/api/v1/books/abc"
    }

## 404 Book not found

GET /api/v1/books/999

    {
      "type": "about:blank",
      "title": "Not Found",
      "status": 404,
      "detail": "No book with id 999",
      "instance": "/api/v1/books/999"
    }

## 409 Duplicate ISBN

POST /api/v1/books
{"title":"Copy","author":"Someone","isbn":"9780132350884","year":2010}

    {
      "type": "about:blank",
      "title": "Conflict",
      "status": 409,
      "detail": "ISBN 9780132350884 already exists",
      "instance": "/api/v1/books"
    }

## 415 Unsupported content type

POST /api/v1/books with Content-Type: text/plain

    {
      "type": "about:blank",
      "title": "Unsupported Media Type",
      "status": 415,
      "detail": "Content-Type 'text/plain' is not supported.",
      "instance": "/api/v1/books"
    }

## 500 Unexpected failure

Any exception that is not mapped above. The message never contains internal details.

    {
      "type": "about:blank",
      "title": "Internal server error",
      "status": 500,
      "detail": "Something went wrong on the server",
      "instance": "/api/v1/books"
    }
