# Rental Service Error Response Samples

All errors use the application/problem+json media type (ProblemDetail, RFC 7807).

## 400 Validation failed, invalid plate

POST /api/v1/vehicles
{"plate":"tn01ab","model":"Tata Nexon","category":"SUV","branch":"Chennai Central","dailyRate":2800,"active":true}

    {
      "type": "about:blank",
      "title": "Validation failed",
      "status": 400,
      "detail": "Request has 1 invalid field(s)",
      "instance": "/api/v1/vehicles",
      "errors": [
        { "field": "plate", "message": "must look like TN01AB1234" }
      ]
    }

## 400 Validation failed, several fields

POST /api/v1/vehicles
{"plate":"","model":"","category":"SUV","branch":"Chennai Central","dailyRate":0,"active":true}

    {
      "type": "about:blank",
      "title": "Validation failed",
      "status": 400,
      "detail": "Request has 3 invalid field(s)",
      "instance": "/api/v1/vehicles",
      "errors": [
        { "field": "plate", "message": "must not be blank" },
        { "field": "model", "message": "must not be blank" },
        { "field": "dailyRate", "message": "must be greater than or equal to 1" }
      ]
    }

## 400 Validation failed on a maintenance block

POST /api/v1/vehicles/1/maintenance-blocks
{"startDate":"2026-12-30","endDate":"2026-12-31","reason":""}

    {
      "type": "about:blank",
      "title": "Validation failed",
      "status": 400,
      "detail": "Request has 1 invalid field(s)",
      "instance": "/api/v1/vehicles/1/maintenance-blocks",
      "errors": [
        { "field": "reason", "message": "must not be blank" }
      ]
    }

## 400 Bad date format

POST /api/v1/vehicles/1/maintenance-blocks
{"startDate":"30-12-2026","endDate":"31-12-2026","reason":"Paint"}

    {
      "type": "about:blank",
      "title": "Bad Request",
      "status": 400,
      "detail": "Failed to read request",
      "instance": "/api/v1/vehicles/1/maintenance-blocks"
    }

## 400 Missing query parameter

GET /api/v1/vehicles/1/quote

    {
      "type": "about:blank",
      "title": "Bad Request",
      "status": 400,
      "detail": "Required parameter 'days' is not present.",
      "instance": "/api/v1/vehicles/1/quote"
    }

## 400 Booking length over the profile limit

GET /api/v1/vehicles/1/quote?days=8 in the dev profile

    {
      "type": "about:blank",
      "title": "Bad Request",
      "status": 400,
      "detail": "Choose 1 to 7 days or contact dev-support@localhost",
      "instance": "/api/v1/vehicles/1/quote"
    }

## 404 Vehicle not found

GET /api/v1/vehicles/99

    {
      "type": "about:blank",
      "title": "Not Found",
      "status": 404,
      "detail": "No vehicle with id 99",
      "instance": "/api/v1/vehicles/99"
    }

## 409 Duplicate plate

POST /api/v1/vehicles with plate TN01AA1000

    {
      "type": "about:blank",
      "title": "Conflict",
      "status": 409,
      "detail": "Plate TN01AA1000 already exists",
      "instance": "/api/v1/vehicles"
    }

## 409 Overlapping maintenance block

POST /api/v1/vehicles/1/maintenance-blocks with dates that overlap an existing block

    {
      "type": "about:blank",
      "title": "Conflict",
      "status": 409,
      "detail": "Dates overlap an existing maintenance block",
      "instance": "/api/v1/vehicles/1/maintenance-blocks"
    }

## 422 Unknown branch

POST /api/v1/vehicles
{"plate":"TN09ZZ0002","model":"Tata Nexon","category":"SUV","branch":"Nowhere","dailyRate":2800,"active":true}

    {
      "type": "about:blank",
      "title": "Unprocessable Entity",
      "status": 422,
      "detail": "No branch named Nowhere",
      "instance": "/api/v1/vehicles"
    }

## 422 End date not after start date

POST /api/v1/vehicles/1/maintenance-blocks
{"startDate":"2026-12-30","endDate":"2026-12-28","reason":"Paint"}

    {
      "type": "about:blank",
      "title": "Unprocessable Entity",
      "status": 422,
      "detail": "End date must be after start date",
      "instance": "/api/v1/vehicles/1/maintenance-blocks"
    }

## 409 Vehicle already booked

POST /api/v1/vehicles/1/bookings
{"customerId":2,"startDate":"2027-03-03","endDate":"2027-03-05"}

    {
      "type": "about:blank",
      "title": "Conflict",
      "status": 409,
      "detail": "Vehicle is already booked on those dates",
      "instance": "/api/v1/vehicles/1/bookings"
    }

## 409 Lost a race for the same vehicle

    {
      "type": "about:blank",
      "title": "Conflict",
      "status": 409,
      "detail": "The vehicle was changed by another request, please retry",
      "instance": "/api/v1/vehicles/1/bookings"
    }

## 422 Unknown customer

POST /api/v1/vehicles/1/bookings
{"customerId":99,"startDate":"2027-03-01","endDate":"2027-03-04"}

    {
      "type": "about:blank",
      "title": "Unprocessable Entity",
      "status": 422,
      "detail": "No customer with id 99",
      "instance": "/api/v1/vehicles/1/bookings"
    }

## 500 Unexpected failure

Any exception that is not mapped above. The message never contains internal details.

    {
      "type": "about:blank",
      "title": "Internal server error",
      "status": 500,
      "detail": "Something went wrong on the server",
      "instance": "/api/v1/vehicles"
    }

## 401 Missing, invalid or expired token

GET /api/v1/vehicles with no Authorization header, a garbage token, a token signed with another secret or an expired token

    {
      "type": "about:blank",
      "title": "Unauthorized",
      "status": 401,
      "detail": "A valid access token is required to access this resource",
      "instance": "/api/v1/vehicles"
    }

The response also carries WWW-Authenticate: Bearer.

## 403 Role or ownership not allowed

POST /api/v1/vehicles with a CUSTOMER token

    {
      "type": "about:blank",
      "title": "Forbidden",
      "status": 403,
      "detail": "You do not have permission to perform this action",
      "instance": "/api/v1/vehicles"
    }

POST /api/v1/vehicles/1/bookings with a CUSTOMER token whose customerId claim is 1 and a body for customerId 2 returns the same body.
