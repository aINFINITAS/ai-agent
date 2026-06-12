# Log Analysis Patterns

Common log patterns and how to interpret them for API testing.

---

## Log Levels

### Standard Log Levels (Most to Least Severe)
- **ERROR** - Something failed, requires attention
- **WARN** - Potential issue, but operation continued
- **INFO** - Important business events
- **DEBUG** - Detailed diagnostic information
- **TRACE** - Very detailed, low-level information

---

## Common Log Patterns

### 1. Successful Request Flow

#### Spring Boot Pattern
```
2024-06-13 10:30:45 [INFO] OrderController - Received order placement request for user: 1
2024-06-13 10:30:45 [DEBUG] OrderValidationService - Validating user: 1
2024-06-13 10:30:45 [DEBUG] MockServerClient - Fetching user data: http://localhost:18083/users/1
2024-06-13 10:30:46 [DEBUG] OrderValidationService - User validated successfully
2024-06-13 10:30:46 [DEBUG] InventoryService - Checking stock for product: 1, quantity: 2
2024-06-13 10:30:46 [DEBUG] MockServerClient - Fetching product: http://localhost:18083/products/1
2024-06-13 10:30:46 [DEBUG] InventoryService - Stock available: 100, required: 2
2024-06-13 10:30:46 [DEBUG] PricingService - Calculating total: 59.98
2024-06-13 10:30:46 [INFO] OrderService - Order placed successfully: ORDER-1234567890
```

**What to look for:**
- INFO at start and end (request received, operation complete)
- DEBUG entries show execution flow
- No ERROR or WARN entries
- Timestamps show reasonable duration

#### Node.js/Express Pattern
```
[2024-06-13 10:30:45] INFO: POST /api/orders - User: 1
[2024-06-13 10:30:45] DEBUG: Validating request body
[2024-06-13 10:30:45] DEBUG: Calling external API: http://localhost:18083/users/1
[2024-06-13 10:30:46] DEBUG: External API response: 200 OK
[2024-06-13 10:30:46] INFO: Order created: ORDER-1234567890
[2024-06-13 10:30:46] INFO: Response sent: 201 Created (1.2s)
```

---

### 2. Validation Error Pattern

```
2024-06-13 10:35:20 [INFO] OrderController - Received order placement request for user: null
2024-06-13 10:35:20 [ERROR] OrderValidationService - Validation failed: userId is required
2024-06-13 10:35:20 [ERROR] OrderController - OrderException: Invalid request - userId is required
2024-06-13 10:35:20 [INFO] OrderController - Response: 400 BAD_REQUEST
```

**What to look for:**
- ERROR entries indicating validation failure
- Specific field mentioned in error message
- 400 status code in response
- No processing after validation error

---

### 3. Resource Not Found Pattern

```
2024-06-13 10:40:15 [INFO] OrderController - Received order placement request for user: 1
2024-06-13 10:40:15 [DEBUG] OrderValidationService - Validating product: 5, quantity: 1
2024-06-13 10:40:15 [DEBUG] MockServerClient - Fetching product: http://localhost:18083/products/5
2024-06-13 10:40:15 [ERROR] MockServerClient - Mock server returned 404: Product not found
2024-06-13 10:40:15 [ERROR] InventoryService - Product with id 5 not found
2024-06-13 10:40:15 [ERROR] OrderController - OrderException: Product with id 5 not found
2024-06-13 10:40:15 [INFO] OrderController - Response: 400 BAD_REQUEST
```

**What to look for:**
- Mock server call shows 404 status
- Clear indication of which resource is missing (Product id 5)
- Processing stops after resource lookup fails
- This indicates **mock data needs to be added**

---

### 4. Insufficient Stock Pattern

```
2024-06-13 10:45:30 [INFO] OrderController - Received order placement request for user: 1
2024-06-13 10:45:30 [DEBUG] InventoryService - Checking stock for product: 1, quantity: 100
2024-06-13 10:45:30 [DEBUG] MockServerClient - Fetching product: http://localhost:18083/products/1
2024-06-13 10:45:31 [WARN] InventoryService - Insufficient stock: available=50, required=100
2024-06-13 10:45:31 [ERROR] OrderController - OrderException: Insufficient stock for product 1
2024-06-13 10:45:31 [INFO] OrderController - Response: 400 BAD_REQUEST
```

**What to look for:**
- WARN or ERROR with "insufficient stock"
- Shows available vs required quantities
- Business logic error (not a technical error)
- Suggests either reducing order quantity or updating mock stock

---

### 5. External Service Timeout Pattern

```
2024-06-13 10:50:00 [INFO] OrderController - Received order placement request
2024-06-13 10:50:00 [DEBUG] MockServerClient - Calling: http://localhost:18083/users/1
2024-06-13 10:50:05 [ERROR] MockServerClient - Connection timeout after 5000ms
2024-06-13 10:50:05 [ERROR] OrderService - Failed to fetch user data: Read timed out
2024-06-13 10:50:05 [ERROR] OrderController - OrderException: External service unavailable
2024-06-13 10:50:05 [INFO] OrderController - Response: 503 SERVICE_UNAVAILABLE
```

**What to look for:**
- Timeout error message
- Long duration between request and error
- 503 status code
- Indicates mock server is not running or too slow

---

### 6. Connection Refused Pattern

```
2024-06-13 10:55:00 [INFO] OrderController - Received order placement request
2024-06-13 10:55:00 [DEBUG] MockServerClient - Calling: http://localhost:18083/users/1
2024-06-13 10:55:00 [ERROR] MockServerClient - Connection refused: localhost:18083
2024-06-13 10:55:00 [ERROR] OrderService - Mock server is not available
2024-06-13 10:55:00 [INFO] OrderController - Response: 503 SERVICE_UNAVAILABLE
```

**What to look for:**
- "Connection refused" error
- Quick failure (immediate, not after timeout)
- Indicates mock server is not running at all
- **Action:** Start the mock server

---

### 7. JSON Parsing Error Pattern

```
2024-06-13 11:00:00 [INFO] OrderController - Received request
2024-06-13 11:00:00 [ERROR] OrderController - JSON parse error: Unexpected character at position 15
2024-06-13 11:00:00 [ERROR] OrderController - Malformed request body
2024-06-13 11:00:00 [INFO] OrderController - Response: 400 BAD_REQUEST
```

**What to look for:**
- JSON parsing error
- Position or character information
- No processing happened (failed before validation)
- **Action:** Check curl command for proper JSON escaping

---

### 8. Duplicate Entry Pattern

```
2024-06-13 11:05:00 [INFO] OrderController - Received order placement request
2024-06-13 11:05:00 [DEBUG] OrderService - Creating order: ORDER-1234567890
2024-06-13 11:05:00 [ERROR] OrderService - Duplicate order ID: ORDER-1234567890 already exists
2024-06-13 11:05:00 [ERROR] OrderController - OrderException: Order already exists
2024-06-13 11:05:00 [INFO] OrderController - Response: 409 CONFLICT
```

**What to look for:**
- "Duplicate" or "already exists" message
- 409 CONFLICT status code
- Business rule violation (idempotency check)

---

## Log Analysis Checklist

When analyzing logs after API test:

### ✅ Success Indicators
- [ ] Request received (INFO level)
- [ ] All validation passed (DEBUG/INFO)
- [ ] External calls succeeded (DEBUG with 200 status)
- [ ] Business logic completed (INFO)
- [ ] Response sent with 2xx status code
- [ ] No ERROR or WARN entries

### ❌ Failure Indicators
- [ ] ERROR entries present
- [ ] Missing expected DEBUG entries (indicates early exit)
- [ ] External service errors (404, 500, timeout, connection refused)
- [ ] Validation errors
- [ ] Response status 4xx or 5xx

---

## Tracing Request Flow

### Request ID Tracking
If application uses request IDs:
```
2024-06-13 10:30:45 [req-123] [INFO] Request received
2024-06-13 10:30:45 [req-123] [DEBUG] Processing...
2024-06-13 10:30:46 [req-123] [INFO] Response sent
```

**To trace specific request:**
```bash
grep "req-123" application.log
```

### Timestamp-Based Tracking
```bash
# Get logs from specific time range
awk '/2024-06-13 10:30:45/,/2024-06-13 10:30:46/' application.log

# Or using sed
sed -n '/2024-06-13 10:30:45/,/2024-06-13 10:30:46/p' application.log
```

### User ID Tracking
```bash
grep "user: 1" application.log
grep "userId.*1" application.log
```

---

## Mock Server Error Translation

### Error → Mock Data Suggestion

| Log Error | Root Cause | Mock Data Action |
|-----------|------------|------------------|
| `User with id 1 not found` | Missing user in mock DB | Add user with id=1 |
| `Product with id 5 not found` | Missing product in mock DB | Add product with id=5 |
| `GET /users/1 returned 404` | Resource doesn't exist | Create resource in db.json |
| `Insufficient stock: available=5, required=10` | Stock too low | Increase stock value |
| `Connection refused: localhost:18083` | Mock server not running | Start mock server |
| `Connection timeout after 5000ms` | Mock server too slow or crashed | Restart mock server |
| `Field 'price' not found` | Mock data missing field | Add required field to mock data |

---

## Performance Analysis from Logs

### Timing Pattern
```
2024-06-13 10:30:45.123 [INFO] Request received
2024-06-13 10:30:45.456 [DEBUG] Validation complete (333ms)
2024-06-13 10:30:46.789 [DEBUG] External API call complete (1333ms)
2024-06-13 10:30:46.890 [INFO] Response sent (1767ms total)
```

**What to analyze:**
- Total request time
- Time spent in each layer
- External API call duration
- Bottlenecks (longest duration)

### Slow Performance Indicators
```
2024-06-13 10:30:45 [WARN] External API call took 3500ms (threshold: 2000ms)
2024-06-13 10:30:46 [WARN] Total request time: 4200ms (threshold: 1000ms)
```

---

## Log Search Commands

### Find errors in logs
```bash
grep "ERROR" application.log
grep -i "error\|exception" application.log
```

### Find specific request
```bash
grep "ORDER-1234567890" application.log
grep -C 5 "userId.*1" application.log  # 5 lines context
```

### Count error types
```bash
grep "ERROR" application.log | cut -d'-' -f3 | sort | uniq -c
```

### Recent logs only
```bash
tail -n 100 application.log
tail -f application.log  # Follow in real-time
```

### Filter by time range
```bash
sed -n '/10:30:00/,/10:35:00/p' application.log
```

### Extract only ERROR and WARN
```bash
grep -E "ERROR|WARN" application.log
```

---

## Best Practices

### 1. Read Contextual Logs
Don't just look at ERROR lines - read surrounding DEBUG/INFO for full context.

### 2. Follow the Timeline
Track request chronologically from start to finish.

### 3. Identify the Breaking Point
Find the last successful operation before error occurred.

### 4. Check External Dependencies
Look for mock server calls, database queries, third-party APIs.

### 5. Correlate with API Response
Match log status code with actual curl response.

### 6. Use Log Levels Wisely
- ERROR = actual problems
- WARN = potential issues
- INFO = business events
- DEBUG = implementation details

---

## Example: Full Analysis

**API Call:**
```bash
curl -X POST "http://localhost:8082/api/orders" \
  --data-raw '{"userId":1,"items":[{"productId":5,"quantity":2}]}'
```

**Response:**
```
Status: 400 Bad Request
Error: Product with id 5 not found
```

**Logs:**
```
2024-06-13 11:10:00 [INFO] OrderController - Received order placement request for user: 1
2024-06-13 11:10:00 [DEBUG] OrderValidationService - Validating user: 1
2024-06-13 11:10:00 [DEBUG] MockServerClient - GET http://localhost:18083/users/1
2024-06-13 11:10:00 [DEBUG] OrderValidationService - User validated
2024-06-13 11:10:00 [DEBUG] InventoryService - Validating product: 5, quantity: 2
2024-06-13 11:10:00 [DEBUG] MockServerClient - GET http://localhost:18083/products/5
2024-06-13 11:10:00 [ERROR] MockServerClient - Mock server returned 404: Not Found
2024-06-13 11:10:00 [ERROR] InventoryService - Product with id 5 not found
2024-06-13 11:10:00 [INFO] OrderController - Response: 400 BAD_REQUEST
```

**Analysis:**
1. ✅ Request received successfully
2. ✅ User validation passed (user 1 exists)
3. ❌ Product validation failed (product 5 not found in mock server)
4. 🔧 Breaking point: Line 6 - Mock server returned 404

**Diagnosis:**
- Root cause: Product ID 5 doesn't exist in mock-server/db.json
- User data is OK (validation passed)
- Application logic is working correctly (proper error handling)

**Suggestion:**
Add product 5 to mock database:
```json
{
  "products": [
    {
      "id": 5,
      "name": "New Product",
      "price": 39.99,
      "stock": 100,
      "category": "Electronics"
    }
  ]
}
```
