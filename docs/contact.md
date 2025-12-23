# Contact API Spec

## Create Contact

Endpoint: POST /api/contacts

### Request
**Header**:
- Authorization: TOKEN

**Body**:
- firstName: *String*. Mandatory.
- lastName: *String*. Optional.
- email: *String*. Optional.
- phoneNumber: *String*. Optional.

```json
{
    "firstName": "Rizki",
    "lastName": "Gunawan",
    "email": "rizkigunawan@mail.com",
    "phoneNumber": "081234567890"
}
```

### Response (Success):
**Header**:
- Status Code: 201 Created

**Body**:
```json
{
    "message": "Contact created successfully.",
    "data": {
        "id": "random-string",
        "firstName": "Rizki",
        "lastName": "Gunawan",
        "email": "rizkigunawan@mail.com",
        "phoneNumber": "081234567890"
    }
}
```

### Response (Failed):
**Case**: Invalid user input.
**Header**:
- Status Code: 400 Bad Request

**Body**:
```json
{
    "message": "Invalid user input, please check the error details.",
    "errors": {
        "firstName": [
            {
                "code": "REQUIRED",
                "details": {
                    "rejected": ""
                }
            }
        ],
        "lastName": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            }
        ],
        "email": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            },
            {
                "code": "INVALID_PATTERN",
                "details": {
                    "flags": [],
                    "regexp": "...",
                    "rejected": ""
                }
            },
        ],
        "phoneNumber": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            },
            {
                "code": "INVALID_PATTERN",
                "details": {
                    "flags": [],
                    "regexp": "^(?:\\+62|62|0)(?:[0-9][ .-]?){7,14}[0-9]$",
                    "rejected": ""
                }
            }
        ]
    }
}
```

### Response (Failed):
**Case**: No Authorization header in request.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "NO_TOKEN"
}
```

### Response (Failed):
**Case**: Invalid token or token is expired.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "INVALID_TOKEN"
}
```

## Update Contact

Endpoint: PUT /api/contacts/{id}

### Request
**Header**:
- Authorization: TOKEN

**Body**:
- firstName: ...
- lastName: ...
- email: ...
- phoneNumber: ...

```json
{
    "firstName": "new firstName", // put if only want to change
    "lastName": "new lastName", // put if only want to change
    "email": "new email", // put if only want to change
    "phoneNumber": "new phoneNumber" // put if only want to change
}
```

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "Contact updated successfully.",
    "data": {
        "id": "random-string",
        "firstName": "new firstName",
        "lastName": "new lastName",
        "email": "new email",
        "phoneNumber": "new phoneNumber"
    }
}
```

### Response (Failed):
**Case**: Invalid user input.
**Header**:
- Status Code: 400 Bad Request

**Body**:
```json
{
    "message": "Invalid user input, please check the error details.",
    "errors": {
        "firstName": [
            {
                "code": "REQUIRED",
                "details": {
                    "rejected": ""
                }
            }
        ],
        "lastName": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            }
        ],
        "email": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            },
            {
                "code": "INVALID_PATTERN",
                "details": {
                    "flags": [],
                    "regexp": "...",
                    "rejected": ""
                }
            },
        ],
        "phoneNumber": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            },
            {
                "code": "INVALID_PATTERN",
                "details": {
                    "flags": [],
                    "regexp": "^(?:\\+62|62|0)(?:[0-9][ .-]?){7,14}[0-9]$",
                    "rejected": ""
                }
            }
        ]
    }
}
```

### Response (Failed):
**Case**: No Authorization header in request.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "NO_TOKEN"
}
```

### Response (Failed):
**Case**: Invalid token or token is expired.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "INVALID_TOKEN"
}
```

### Response (Failed):
**Case**: Contact is not found.
**Header**:
- Status Code: 404 Not Found

**Body**:
```json
{
    "message": "Contact is not found, please use available contacts."
}
```

## Get Contact

Endpoint: GET /api/contacts/{id}

### Request
**Header**:
- Authorization: TOKEN

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "Contact received successfully.",
    "data": {
        "id": "random-string",
        "firstName": "...",
        "lastName": "...",
        "email": "...",
        "phoneNumber": "..."
    }
}
```

### Response (Failed):
**Case**: No Authorization header in request.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "NO_TOKEN"
}
```

### Response (Failed):
**Case**: Invalid token or token is expired.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "INVALID_TOKEN"
}
```

### Response (Failed):
**Case**: Contact is not found.
**Header**:
- Status Code: 404 Not Found

**Body**:
```json
{
    "message": "Contact is not found, please use available contacts."
}
```

## Search Contact

Endpoint: GET /api/contacts

### Request
**Header**:
- Authorization: TOKEN

**Query Parameters**:
- name: *String*. Using like query to first name or last name. Optional.
- email: *String*. Optional.
- phoneNumber: *String*. Optional.
- page: *Integer*. Start from 0. Mandatory.
- size: *Integer*. Must be greather than 0. Mandatory.

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "Contacts received successfully.",
    "data": {
        "elements": [
            {
                "id": "random-string",
                "firstName": "...",
                "lastName": "...",
                "email": "...",
                "phoneNumber": "..."
            },
            {
                "id": "random-string",
                "firstName": "...",
                "lastName": "...",
                "email": "...",
                "phoneNumber": "..."
            },
            ...
        ],
        "totalPages": 10,
        "totalElements": 500,
        "numberOfElements": 50,
        "pageNumber": 2,
        "pageSize": 50,
        "isFirst": false,
        "isLast": false,
        "hasPrevious": true,
        "hasNext": true
    }
}
```

### Response (Failed):
**Case**: No Authorization header in request.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "NO_TOKEN"
}
```

### Response (Failed):
**Case**: Invalid token or token is expired.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "INVALID_TOKEN"
}
```

## Remove Contact

Endpoint: DELETE /api/contacts/{id}

### Request
**Header**:
- Authorization: TOKEN

### Response (Success):
**Header**:
- Status Code: 204 No Content

### Response (Failed):
**Case**: No Authorization header in request.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "NO_TOKEN"
}
```

### Response (Failed):
**Case**: Invalid token or token is expired.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "INVALID_TOKEN"
}
```

### Response (Failed):
**Case**: Contact is not found.
**Header**:
- Status Code: 404 Not Found

**Body**:
```json
{
    "message": "Contact is not found, please use available contacts."
}
```