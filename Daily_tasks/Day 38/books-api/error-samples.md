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

## 400 Bad page or sort

GET /api/v1/books?sortBy=password

    {
      "type": "about:blank",
      "title": "Bad Request",
      "status": 400,
      "detail": "page must be 0 or more, size 1 to 50, sortBy one of [id, title, year, author], dir asc or desc",
      "instance": "/api/v1/books"
    }

## 409 Loan limit, transaction rolled back

POST /api/v1/members/1/loans
{"bookId":3}

    {
      "type": "about:blank",
      "title": "Conflict",
      "status": 409,
      "detail": "Member 1 already has 2 books on loan",
      "instance": "/api/v1/members/1/loans"
    }

## 409 No copies left

POST /api/v1/members/2/loans
{"bookId":3}

    {
      "type": "about:blank",
      "title": "Conflict",
      "status": 409,
      "detail": "No copies of book 3 are available",
      "instance": "/api/v1/members/2/loans"
    }

## 409 Lost a race for the last copy

    {
      "type": "about:blank",
      "title": "Conflict",
      "status": 409,
      "detail": "The record was changed by another request, please retry",
      "instance": "/api/v1/members/2/loans"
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

## 401 No or wrong credentials

GET /api/v1/books with no Authorization header, or with a wrong password

    {
      "type": "about:blank",
      "title": "Unauthorized",
      "status": 401,
      "detail": "Valid credentials are required to access this resource",
      "instance": "/api/v1/books"
    }

The response also carries WWW-Authenticate: Basic realm="books-api".

## 403 Role or ownership not allowed

POST /api/v1/books as asha (role USER)

    {
      "type": "about:blank",
      "title": "Forbidden",
      "status": 403,
      "detail": "You do not have permission to perform this action",
      "instance": "/api/v1/books"
    }

GET /api/v1/members/2/loans as asha returns the same body for a member that is not hers.
