# Curl Command Generation

Guide for generating curl commands from user requests.

---

## Template Structure

```bash
curl -X {METHOD} "http://localhost:{PORT}{PREFIX}{ENDPOINT}" \
  -H "Content-Type: application/json" \
  --data-raw '{BODY}'
```

### Variables

- `{METHOD}` - HTTP method (GET, POST, PUT, DELETE, PATCH)
- `{PORT}` - Server port (from config, default: 8080)
- `{PREFIX}` - API prefix (from config, e.g., /api)
- `{ENDPOINT}` - API endpoint (e.g., /orders, /users/1)
- `{BODY}` - Request body in JSON format (for POST/PUT/PATCH)

---

## Example Generation

### Input

- Endpoint: `/orders`
- Method: `POST`
- Port: `8082` (from config)
- Prefix: `/api` (from config)
- Body: `{"userId":1,"items":[{"productId":1,"quantity":2}]}`

### Output

```bash
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":2}],"shippingAddress":"123 Main St","billingAddress":"123 Main St","paymentMethod":"credit_card"}'
```

---

## HTTP Methods

### GET (Read)

```bash
# Simple GET
curl -X GET "http://localhost:8082/api/orders"

# GET with path parameter
curl -X GET "http://localhost:8082/api/orders/123"

# GET with query parameters
curl -X GET "http://localhost:8082/api/orders?userId=1&status=PENDING"
```

### POST (Create)

```bash
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":2}]}'
```

### PUT (Update/Replace)

```bash
curl -X PUT "http://localhost:8082/api/orders/123" \
  -H "Content-Type: application/json" \
  --data-raw '{"status":"SHIPPED","trackingNumber":"TRACK123"}'
```

### PATCH (Partial Update)

```bash
curl -X PATCH "http://localhost:8082/api/orders/123" \
  -H "Content-Type: application/json" \
  --data-raw '{"status":"DELIVERED"}'
```

### DELETE (Remove)

```bash
curl -X DELETE "http://localhost:8082/api/orders/123"
```

---

## Request Headers

### Common Headers

```bash
# Content-Type (for JSON)
-H "Content-Type: application/json"

# Authorization (Bearer token)
-H "Authorization: Bearer {token}"

# Custom header
-H "X-API-Key: {api_key}"

# Accept (response format)
-H "Accept: application/json"
```

### Multiple Headers

```bash
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer abc123" \
  -H "X-Request-ID: req-001" \
  --data-raw '{"userId":1}'
```

---

## Request Body Formatting

### Simple JSON

```bash
--data-raw '{"userId":1,"status":"ACTIVE"}'
```

### Nested Objects

```bash
--data-raw '{
  "userId": 1,
  "items": [
    {"productId": 1, "quantity": 2},
    {"productId": 2, "quantity": 1}
  ],
  "address": {
    "street": "123 Main St",
    "city": "Boston",
    "zip": "02101"
  }
}'
```

### Arrays

```bash
--data-raw '[
  {"id": 1, "name": "Item 1"},
  {"id": 2, "name": "Item 2"}
]'
```

---

## Response Capture Flags

### Basic Response

```bash
curl -s -X GET "http://localhost:8082/api/orders"
```

- `-s` - Silent mode (no progress bar)

### With HTTP Status

```bash
curl -s -w '\nHTTP_STATUS:%{http_code}\n' \
  -X GET "http://localhost:8082/api/orders"
```

- `-w` - Write output format
- `%{http_code}` - HTTP status code

### With Timing

```bash
curl -s -w '\nHTTP_STATUS:%{http_code}\nTIME_TOTAL:%{time_total}s\n' \
  -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1}'
```

- `%{time_total}` - Total time taken

### Capture stderr

```bash
curl -s -X GET "http://localhost:8082/api/orders" 2>&1
```

- `2>&1` - Redirect stderr to stdout

---

## Common Patterns

### Orders API

```bash
# Create order
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":2}]}'

# Get order
curl -X GET "http://localhost:8082/api/orders/ORDER-123"

# Get all orders
curl -X GET "http://localhost:8082/api/orders"

# Get orders by user
curl -X GET "http://localhost:8082/api/orders?userId=1"

# Cancel order
curl -X DELETE "http://localhost:8082/api/orders/ORDER-123"
```

### Users API

```bash
# Get user
curl -X GET "http://localhost:8082/api/users/1"

# Create user
curl -X POST "http://localhost:8082/api/users" \
  -H "Content-Type: application/json" \
  --data-raw '{"name":"John Doe","email":"john@example.com"}'

# Update user
curl -X PUT "http://localhost:8082/api/users/1" \
  -H "Content-Type: application/json" \
  --data-raw '{"name":"Jane Doe","email":"jane@example.com"}'
```

### Products API

```bash
# Get product
curl -X GET "http://localhost:8082/api/products/1"

# List products
curl -X GET "http://localhost:8082/api/products?category=electronics"
```

---

## Postman Import Format

**ALWAYS provide this immediately after generating curl:**

```
📮 Postman Import:

Copy this curl command to import into Postman:

{GENERATED_CURL_COMMAND}

To import:
1. Copy the curl above
2. Postman → Import → Raw text → Paste → Import

---
```

**Why provide early:**
- User can import immediately without waiting
- User can modify and test manually in Postman
- Useful even if server is not running
