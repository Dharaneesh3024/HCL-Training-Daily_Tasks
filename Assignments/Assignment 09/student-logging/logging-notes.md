# Logging Notes

## Log levels

| Event | Level | Why |
|-------|-------|-----|
| Application startup | INFO | Normal event, seen once per run |
| Validation failure | WARN | Client mistake, expected but worth watching |
| Service failure | ERROR | The system failed and needs attention; logged with the stack trace |
| Student registered, request completed, student not found | INFO | Normal flow |

## Correlation id

`CorrelationIdFilter` takes `X-Correlation-Id` from the request or creates a UUID. It is added to every log line, to the response header and to error responses.

## Sensitive data

Logs contain only ids, field names, request method, path and status. Passwords, tokens, names, emails, marks, request bodies and query strings are never logged.
