# User API Spec

## Register User

Endpoint: POST /api/auth/register

### Request
**Body**:
- Username: *String*. Must be 8-100 characters, at least 1 lower case, 1 upper case, and 1 numeric character.
- Password: *String*. Must be 8-100 characters, at least 1 lower case, 1 upper case, 1 numeric character, and 1 special character.
- name: *String*. Must be 1-100 characters.

```json
{
    "username": "Rizki123",
    "password": "!Rahasia123",
    "name": "Rizki Gunawan"
}
```

### Response (Success):
**Header**:
- Status Code: 201 Created

**Body**:
```json
{
    "message": "User registered successfully."
}
```

### Response (Failed):
**Case**: Invalid user input.
**Header**:
- Status Code: 400 Bad Request

**Body**:
```json
{
    "message": "INVALID_INPUT",
    "errors": {
        "name": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "min": 1,
                    "rejected": "..."
                }
            },
            {
                "code": "REQUIRED",
                "detail": {
                    "rejected": "..."
                }
            }
        ],
        "username": [
            {
                "code": "INVALID_PATTERN",
                "details": {
                    "flags": [],
                    "regexp": "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d@$!%*?&]{8,100}$",
                    "rejected": ""
                }
            },
            {
                "code": "REQUIRED",
                "details": {
                    "rejected": ""
                }
            }
        ],
        "password": [
            ...
        ]
    }
}
```

### Response (Failed):
**Case**: Duplicate username.
**Header**:
- Status Code: 409 Conflict

**Body**:
```json
{
    "message": "Username already registered."
}
```

## Login User

Endpoint: POST /api/auth/login

### Request
**Body**:
- Username: *String*. Must be minimum 1 character.
- Password: *String*. Must be minimum 1 character.

```json
{
    "username": "Rizki123",
    "password": "!Rahasia123"
}
```

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "User logged in successfully.",
    "data": {
        "token": "TOKEN",
        "expiredAt": "234081235235124" // milliseconds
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
    "message": "INVALID_INPUT",
    "errors": {
        "username": [
            {
                "code": "REQUIRED",
                "details": {
                    "rejected": ""
                }
            }
        ],
        "password": [
            {
                "code": "REQUIRED",
                "details": {
                    "rejected": ""
                }
            }
        ]
    }
}
```

### Response (Failed):
**Case**: Incorrect username or password.
**Header**:
- Status Code: 401 Unauthorized

**Body**:
```json
{
    "message": "Incorrect username or password."
}
```

## Get User

Endpoint: GET /api/users/current

### Request
**Header**:
- Authorization: TOKEN

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "Current user information received successfully.",
    "data": {
        "username": "...",
        "name": "..."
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

## Update User

Endpoint: PATCH /api/users/current

### Request
**Header**:
- Authorization: TOKEN

**Body**:
- Password: *String*. Must be minimum 8 characters, at least 1 lower case, 1 upper case, 1 numeric character, and 1 special character. Optional.
- name: *String*. Must be minimum 1 character. Optional.

```json
{
    "name": "new name", // put if only want to change name.
    "password": "new password" // put if only want to change password.
}
```

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "Current user information updated successfully.",
    "data": {
        "username": "username",
        "name": "new name"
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
    "message": "INVALID_INPUT",
    "errors": {
        "name": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            },
        ],
        "password": [
            {
                "code": "INVALID_PATTERN",
                "details": {
                    "flags": [],
                    "regexp": "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,100}$",
                    "rejected": ""
                }
            },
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

## Logout User

Endpoint: POST /api/auth/logout

### Request
**Header**:
- Authorization: TOKEN

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "User logged out successfully."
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