# School Library API and Endpoint Review

## Part 1: School Library API (paper design)

Base path: /api/v1. JSON only. Errors use problem details (status, title, detail).

Resources: books, copies, members, loans, reservations, fines.

| Method | URL | Purpose | Success | Errors |
|--------|-----|---------|---------|--------|
| GET | /books | List books, filters title, author, category, page, size | 200 | 400 |
| POST | /books | Add a book | 201 + Location | 400, 401, 403, 409 (duplicate ISBN), 422 |
| GET | /books/{id} | One book | 200 | 404 |
| PUT | /books/{id} | Replace a book | 200 | 400, 401, 403, 404, 422 |
| PATCH | /books/{id} | Change some fields | 200 | 400, 401, 403, 404, 422 |
| DELETE | /books/{id} | Remove a book | 204 | 401, 403, 404, 409 (copies on loan) |
| GET | /books/{id}/copies | Copies of a book | 200 | 404 |
| POST | /books/{id}/copies | Add a copy | 201 | 401, 403, 404, 422 |
| GET | /members | List members | 200 | 401, 403 |
| POST | /members | Register a member | 201 | 400, 401, 403, 409, 422 |
| GET | /members/{id} | One member | 200 | 401, 403, 404 |
| PATCH | /members/{id} | Update member details | 200 | 400, 401, 403, 404, 422 |
| GET | /members/{id}/loans | Loans of a member | 200 | 401, 403, 404 |
| GET | /members/{id}/fines | Fines of a member | 200 | 401, 403, 404 |
| POST | /loans | Issue a copy (memberId, copyId) | 201 + Location | 400, 401, 403, 404, 409 (copy already out), 422 (loan limit, unpaid fines) |
| GET | /loans/{id} | One loan | 200 | 401, 403, 404 |
| GET | /loans?status=overdue | Loans by status | 200 | 400, 401 |
| PATCH | /loans/{id} | Return or renew (status, dueDate) | 200 | 400, 401, 403, 404, 409 (already returned), 422 |
| POST | /reservations | Reserve a book | 201 | 400, 401, 404, 409, 422 |
| DELETE | /reservations/{id} | Cancel a reservation | 204 | 401, 403, 404 |
| POST | /fines/{id}/payment | Pay a fine | 201 | 401, 404, 409 (already paid), 422 |

Notes
- Returning a book changes a loan, so it is a PATCH on the loan, not a /returnBook action.
- The payment is a noun (payment) created under the fine, so POST is used for an action that has no natural resource.
- Fines are created by the system when a loan is returned late, so there is no POST /fines.

## Part 2: Ten Bad Endpoints and the Fixes

| No | Bad endpoint | What is wrong | Fix | Status |
|----|--------------|---------------|-----|--------|
| 1 | GET /deleteBook?id=5 | Verb in URL, GET changes data (not safe), crawlers and prefetch can delete books | DELETE /api/v1/books/5 | 204, 404 if missing |
| 2 | POST /getAllBooks | Verb in URL, POST used for a read | GET /api/v1/books | 200 |
| 3 | GET /book/add?title=Dune | GET creates data, singular noun, verb in URL, data in query string | POST /api/v1/books with JSON body | 201 + Location |
| 4 | POST /books/update | Verb in URL, id missing from the path, POST for an update | PUT /api/v1/books/5 (full) or PATCH /api/v1/books/5 (partial) | 200 |
| 5 | GET /member/5/borrow?bookId=9 | State change through GET, verb in URL | POST /api/v1/loans with memberId and copyId | 201, 409 if copy is out |
| 6 | POST /books answers 200 with the text "success" | Wrong code and no resource returned | Return the created book and Location: /api/v1/books/12 | 201 |
| 7 | GET /books/99 answers 200 with {"error":"not found"} | Failure hidden behind a success code, clients must parse the body | Same URL, problem details body | 404 |
| 8 | GET /books/search/by/author/rowling | Search expressed as a path with verbs | GET /api/v1/books?author=rowling | 200 |
| 9 | GET /api/Books/GetBookByID/5 | Mixed case, verb in URL, no version | GET /api/v1/books/5 | 200, 404 |
| 10 | PUT /loans/12 with no body flips returned and not returned | Repeating the call changes the result, so PUT is not idempotent | PATCH /api/v1/loans/12 with {"status":"RETURNED"}, repeat gives the same state or 409 | 200, 409 |
