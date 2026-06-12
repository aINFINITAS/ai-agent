# API Testing Patterns

Common API patterns and testing strategies.

---

## REST API Patterns

### 1. Resource-Based APIs

```bash
# GET collection
GET /api/resources

# GET single resource
GET /api/resources/{id}

# POST create resource
POST /api/resources
Body: {resource data}

# PUT update resource (full)
PUT /api/resources/{id}
Body: {complete resource data}

# PATCH update resource (partial)
PATCH /api/resources/{id}
Body: {partial update data}

# DELETE resource
DELETE /api/resources/{id}
```

---

## Common HTTP Status Codes

### Success (2xx)
- **200 OK** - Request succeeded (GET, PUT, PATCH)
- **201 Created** - Resource created (POST)
- **204 No Content** - Success with no body (DELETE)

### Client Errors (4xx)
- **400 Bad Request** - Invalid request data
- **401 Unauthorized** - Authentication required
- **403 Forbidden** - Authenticated but no permission
- **404 Not Found** - Resource doesn't exist
- **409 Conflict** - Resource conflict (duplicate, constraint violation)
- **422 Unprocessable Entity** - Validation failed

### Server Errors (5xx)
- **500 Internal Server Error** - Generic server error
- **502 Bad Gateway** - Upstream service error
- **503 Service Unavailable** - Server overloaded/maintenance
- **504 Gateway Timeout** - Upstream timeout

---

## Request Body Patterns

### Order/Cart Pattern
```json
{
  "userId": 1,
  "items": [
    {"productId": 1, "quantity": 2},
    {"productId": 2, "quantity": 1}
  ],
  "shippingAddress": "123 Main St",
  "billingAddress": "123 Main St",
  "paymentMethod": "credit_card"
}
```

### User Registration Pattern
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "firstName": "John",
  "lastName": "Doe"
}
```

### Search/Filter Pattern
```json
{
  "query": "search term",
  "filters": {
    "category": "electronics",
    "priceMin": 10,
    "priceMax": 100
  },
  "sort": "price_asc",
  "page": 1,
  "pageSize": 20
}
```

### Pagination Pattern
```
GET /api/resources?page=1&pageSize=20&sort=createdAt_desc
```

---

## Testing Sequences

### 1. Smoke Test Sequence
```
1. Health check
2. GET collection (should return array, even if empty)
3. GET single resource (404 or 200)
```

### 2. CRUD Test Sequence
```
1. POST - Create resource
2. GET - Verify created resource
3. PUT/PATCH - Update resource
4. GET - Verify updated resource
5. DELETE - Remove resource
6. GET - Verify deletion (404)
```

### 3. Business Flow Test Sequence
```
Example: Order Flow
1. GET /products - List available products
2. POST /orders - Create order
3. GET /orders/{id} - Verify order created
4. GET /orders/user/{userId} - List user's orders
5. DELETE /orders/{id} - Cancel order
```

---

## Mock Data Strategies

### Minimal Mock Data
```json
{
  "users": [
    {"id": 1, "name": "Test User", "email": "test@example.com"}
  ],
  "products": [
    {"id": 1, "name": "Product A", "price": 29.99, "stock": 100}
  ]
}
```

### Realistic Mock Data
```json
{
  "users": [
    {"id": 1, "name": "John Doe", "email": "john@example.com", "role": "customer"},
    {"id": 2, "name": "Jane Admin", "email": "jane@example.com", "role": "admin"}
  ],
  "products": [
    {"id": 1, "name": "Laptop", "price": 999.99, "stock": 50, "category": "electronics"},
    {"id": 2, "name": "Mouse", "price": 29.99, "stock": 200, "category": "accessories"},
    {"id": 3, "name": "Keyboard", "price": 79.99, "stock": 0, "category": "accessories"}
  ]
}
```

### Edge Cases Mock Data
```json
{
  "users": [
    {"id": 1, "name": "Normal User", "email": "normal@example.com"},
    {"id": 999, "name": "Edge Case User", "email": "edge@example.com", "status": "inactive"}
  ],
  "products": [
    {"id": 1, "stock": 1},      // Low stock
    {"id": 2, "stock": 0},      // Out of stock
    {"id": 3, "stock": 9999},   // High stock
    {"id": 4, "price": 0.01}    // Minimal price
  ]
}
```

---

## Error Testing Scenarios

### 1. Validation Errors
```bash
# Missing required field
curl -X POST "http://localhost:8080/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId": 1}'
# Expected: 400 Bad Request - "items is required"

# Invalid data type
curl -X POST "http://localhost:8080/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId": "invalid"}'
# Expected: 400 Bad Request - "userId must be a number"
```

### 2. Not Found Errors
```bash
# Non-existent resource
curl -X GET "http://localhost:8080/api/orders/99999"
# Expected: 404 Not Found
```

### 3. Business Logic Errors
```bash
# Insufficient stock
curl -X POST "http://localhost:8080/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":9999}]}'
# Expected: 400 Bad Request - "Insufficient stock"
```

---

## Authentication Patterns

### Bearer Token
```bash
curl -X GET "http://localhost:8080/api/orders" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### Basic Auth
```bash
curl -X GET "http://localhost:8080/api/orders" \
  -u username:password
```

### API Key
```bash
curl -X GET "http://localhost:8080/api/orders" \
  -H "X-API-Key: your-api-key-here"
```

---

## Performance Testing

### Response Time Benchmarks
- Health check: < 50ms
- Simple GET: < 200ms
- Complex POST with validation: < 500ms
- External API call: < 2000ms

### Load Testing Pattern
```bash
# Sequential requests
for i in {1..100}; do
  curl -X GET "http://localhost:8080/api/orders"
done

# Parallel requests (use with caution)
seq 1 10 | xargs -n1 -P10 -I{} curl -X GET "http://localhost:8080/api/orders"
```

---

## Curl Best Practices

### Verbose Output
```bash
curl -v -X GET "http://localhost:8080/api/orders"
# Shows request headers, response headers, and timing
```

### Silent Mode with Status
```bash
curl -w "Status: %{http_code}\nTime: %{time_total}s\n" \
  -o response.json \
  -X GET "http://localhost:8080/api/orders"
```

### Save Response
```bash
curl -X GET "http://localhost:8080/api/orders" -o orders.json
```

### Follow Redirects
```bash
curl -L -X GET "http://localhost:8080/api/orders"
```

---

## Common Issues and Solutions

### Issue: Connection Refused
```
Solution: Check if server is running on the specified port
curl http://localhost:8080/health
```

### Issue: 401 Unauthorized
```
Solution: Add authentication header
curl -H "Authorization: Bearer {token}" ...
```

### Issue: 400 Bad Request
```
Solution: Validate request body matches expected schema
Check logs for specific validation error
```

### Issue: 500 Internal Server Error
```
Solution: Check server logs for stack trace
Usually indicates application error, not request error
```

### Issue: Timeout
```
Solution: Increase timeout or check server performance
curl --max-time 30 ...
```
