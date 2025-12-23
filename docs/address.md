# Address API Spec

## Create Address

Endpoint: POST /api/contacts/{contactId}/addresses

### Request
**Header**:
- Authorization: TOKEN

**Body**:
- street: *String*. Optional.
- subdistrict: *String*. Optional.
- district: *String*. Optional.
- city: *String*. Optional.
- province: *String*. Mandatory.
- postalCode: *String*. Optional.

```json
{
    "street": "...",
    "subdistrict": "...",
    "district": "...",
    "city": "...",
    "province": "...",
    "postalCode": "..."
}
```

### Response (Success):
**Header**:
- Status Code: 201 Created

**Body**:
```json
{
    "message": "Address created successfully.",
    "data": {
        "id": "random-string",
        "street": "...",
        "subdistrict": "...",
        "district": "...",
        "city": "...",
        "province": "...",
        "postalCode": "..."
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
        "street": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 200,
                    "rejected": "..."
                }
            }
        ],
        "subdistrict": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            }
        ],
        "district": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            }
        ],
        "city": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            }
        ],
        "province": [
            {
                "code": "REQUIRED",
                "details": {
                    "rejected": ""
                }
            },
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 100,
                    "rejected": "..."
                }
            }
        ],
        "postalCode": [
            {
                "code": "INVALID_SIZE",
                "detail": {
                    "max": 10,
                    "rejected": "..."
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

## Update Address

Endpoint: PUT /api/contacts/{contactId}/addresses/{addressId}

### Request
**Header**:
- Authorization: TOKEN

**Body**:
- street: *String*. Optional.
- subdistrict: *String*. Optional.
- district: *String*. Optional.
- city: *String*. Optional.
- province: *String*. Optional.
- postalCode: *String*. Optional.

```json
{
    "street": "new street", // put if only want to change
    "subdistrict": "new subdistrict", // put if only want to change
    "district": "new district", // put if only want to change
    "city": "new city", // put if only want to change
    "province": "new province", // put if only want to change
    "postalCode": "new postalCode" // put if only want to change
}
```

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "Address edited successfully.",
    "data": {
        "id": "random-string",
        "street": "new street",
        "subdistrict": "new subdistrict",
        "district": "new district",
        "city": "new city",
        "province": "new province",
        "postalCode": "new postalCode"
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
        "street": [
            "...",
            "..."
        ],
        "subdistrict": [
            "...",
            "..."
        ],
        "district": [
            "...",
            "..."
        ],
        "city": [
            "...",
            "..."
        ],
        "province": [
            "...",
            "..."
        ],
        "postalCode": [
            "...",
            "..."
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

### Response (Failed):
**Case**: Address is not found.
**Header**:
- Status Code: 404 Not Found

**Body**:
```json
{
    "message": "Address is not found, please use available addresses."
}
```

## Get Contact

Endpoint: GET /api/contacts/{contactId}/addresses/{addressId}

### Request
**Header**:
- Authorization: TOKEN

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "Address received successfully.",
    "data": {
        "id": "random-string",
        "street": "...",
        "subdistrict": "...",
        "district": "...",
        "city": "...",
        "province": "...",
        "postalCode": "..."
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

### Response (Failed):
**Case**: Address is not found.
**Header**:
- Status Code: 404 Not Found

**Body**:
```json
{
    "message": "Address is not found, please use available addresses."
}
```

## List Address

Endpoint: GET /api/contacts/{contactId}/addresses

### Request
**Header**:
- Authorization: TOKEN

**Query Parameters**:
- page: *Integer*. Start from 0. Optional. Default 0.

### Response (Success):
**Header**:
- Status Code: 200 OK

**Body**:
```json
{
    "message": "Addresses received successfully.",
    "data": {
        "elements": [
            {
                "id": "random-string",
                "street": "...",
                "subdistrict": "...",
                "district": "...",
                "city": "...",
                "province": "...",
                "postalCode": "..."
            },
            {
                "id": "random-string",
                "street": "...",
                "subdistrict": "...",
                "district": "...",
                "city": "...",
                "province": "...",
                "postalCode": "..."
            },
            ...
        ],
        "totalPages": 1,
        "totalElements": 4,
        "numberOfElements": 4,
        "pageNumber": 0,
        "pageSize": 10, // fixed set to 10.
        "isFirst": true,
        "isLast": true,
        "hasPrevious": false,
        "hasNext": false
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

## Remove Contact

Endpoint: DELETE /api/contacts/{contactId}/addresses/{addressId}

### Request
**Header**:
- Authorization: TOKEN

### Response (Success):
**Header**:
- Status Code: 204 No Content

**Body**:
```json
{
    "message": "Address removed successfully."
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

### Response (Failed):
**Case**: Address is not found.
**Header**:
- Status Code: 404 Not Found

**Body**:
```json
{
    "message": "Address is not found, please use available addresses."
}
```