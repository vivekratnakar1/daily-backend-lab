# Day 02: Global Exception Handling & Validation (Spring Boot)

## Problem Statement
By default, Spring Boot exposes verbose error responses that can leak internal class names and stack traces while forcing controllers to duplicate `try-catch` blocks.

## Solution & Architecture
Implemented a centralized exception interceptor using `@RestControllerAdvice` to decouple error handling from business logic and enforce a uniform JSON error contract (`ApiErrorResponse`).

* **`@RestControllerAdvice`**: Intercepts exceptions across all controllers globally.
* **Domain Exceptions (`ResourceNotFoundException`)**: Maps missing entities to `404 Not Found` with custom internal error codes.
* **Bean Validation (`@Valid`)**: Captures `MethodArgumentNotValidException` and aggregates all field-level errors into a single `400 Bad Request` map.
* **Clean Payloads (`@JsonInclude(NON_NULL)`)**: Automatically strips `null` fields from serialized JSON responses.
* **Slice Testing (`@WebMvcTest`)**: Verifies HTTP status codes and JSON contracts using `MockMvc`.

## Sample Error Outputs

### 1. Resource Not Found (`GET /api/products/0` -> `404 Not Found`)
```json
{
  "timestamp": "2027-01-01T11:23:00",
  "status": 404,
  "errorCode": "PRODUCT_NOT_FOUND",
  "message": "Product with ID 0 does not exist"
}
```

### 2. Validation Failure (`POST /api/products` -> `400 Bad Request`)
```json
{
  "timestamp": "2027-01-01T11:23:15",
  "status": 400,
  "errorCode": "VALIDATION_FAILED",
  "message": "One or more input fields failed validation",
  "validationErrors": {
    "name": "Product name must not be blank",
    "price": "Product price must be at least 1"
  }
}
```
Rea
