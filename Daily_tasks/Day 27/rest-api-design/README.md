# REST Design Principles

API design work for day 27.

## Contents

| File | What it covers |
|------|----------------|
| school-library-and-review.md | Paper design of a school library API, then ten badly designed endpoints with fixes |
| project-api-design.md | Full API design table for the car rental project, covering FR1 to FR8 |

## Design Rules Used

- Plural nouns for resources, no verbs in URLs, lowercase with hyphens
- Version prefix /api/v1
- GET is safe, PUT, PATCH and DELETE are idempotent, POST creates
- Status codes used: 200, 201, 204, 400, 401, 403, 404, 409, 422, 500
- Stateless requests with a bearer token
- Actions that are not plain CRUD are modelled as nouns (cancellation, pickup, return)

## Git

Branch: day-27-rest-design-principles
Commit: day-27: rest-design-principles
