---
name: postman-test
description: Automated API testing skill that generates curl commands, executes APIs, reads logs, and traces execution flow. Use when testing APIs, debugging endpoints, or analyzing request/response flows.
---

# Postman Test Skill

Automated API testing with execution flow tracing and error diagnosis.

---

## 🎯 Test Process Overview

1. **Pre-flight Check** - Verify server is running → See `#[[file:references/preflight-check.md]]`
2. **Configuration Discovery** - Auto-detect port, API prefix → See `#[[file:references/config-discovery.md]]`
3. **Generate Curl** - Create curl command → See `#[[file:references/curl-generation.md]]`
4. **Provide Postman Import** - Give user import-ready curl → See `#[[file:references/POSTMAN_IMPORT.md]]`
5. **Execute API Call** - Run curl with fallback options → See `#[[file:references/execution-methods.md]]`
6. **Read Logs** - Extract application logs → See `#[[file:references/log-patterns.md]]`
7. **Trace Execution** - Show flow with code snippets → See `#[[file:references/trace-rules.md]]`
8. **Detect Mock System** - Identify mock type and suggest fixes → See `#[[file:references/mock-detection.md]]`

---

## ⚠️ Critical Platform Rules

→ See `#[[file:references/PLATFORM_RULES.md]]` for detailed Windows-specific guidelines.

**Key principles:**

1. **NEVER use PowerShell commands** (Get-ChildItem, Select-String, Invoke-WebRequest, etc.)
2. **NEVER hard-code tool paths**
3. **ALWAYS try multiple options** and adapt to what works
4. **ALWAYS provide Postman import** as fallback

### Flexible Tool Usage (Try in Order)

1. Direct commands (curl, dir, type)
2. Git Bash (various paths)
3. CMD (always available on Windows)
4. Postman (guide user to import)

---

## 📋 Execution Flow Example

### Success Flow

```
1. Pre-flight check ✓
   └─ curl http://localhost:8082/api/health → 200 OK

2. Generate curl command
   └─ curl -X POST "http://localhost:8082/api/orders" ...

3. Provide Postman import
   └─ User can test immediately

4. Execute API call
   └─ Status: 201 Created

5. Read logs
   └─ Found: server/logs/application.log

6. Trace execution (minimal format)
   └─ Show flow without code snippets

7. Result: ✅ Test Passed
```

### Error Flow

```
1. Pre-flight check ✓
2. Generate curl command
3. Provide Postman import
4. Execute API call
   └─ Status: 400 Bad Request

5. Read logs
   └─ Found ERROR entries

6. Trace execution (detailed format)
   ├─ Show code snippets for error lines
   ├─ Mark exact error location with ❌
   └─ Explain error propagation

7. Detect mock system
   └─ File-based mock (db.json)

8. Provide fix
   └─ Add missing data to mock-server/db.json

9. Result: ❌ Test Failed (with actionable fix)
```

---

## 🔍 Trace Output Format

### Success (Minimal Format)

```
📋 Execution Trace:

✅ [1] OrderController.placeOrder():45
    Received order placement request for user: 1

✅ [2] OrderValidationService.validateUser():23-28
    User validated successfully
    
✅ [3] InventoryService.validateProduct():55-65
    Product: ID=1, Price=$29.99, Stock=100 ✓

✅ [4] OrderService.createOrder():78
    Order placed successfully: ORDER-1234567890

✅ Success: Request completed in 523ms
```

### Error (Detailed Format with Code)

```
📋 Execution Trace:

✅ [1] OrderController.placeOrder():45
    Received order placement request for user: 1

❌ [2] MockServerClient.fetchProduct():89-95
    ERROR: Mock server returned 404
    
    📄 Code Context (MockServerClient.java:89-95):
    ┌────────────────────────────────────────────────────────
    89  │ Response<ProductDTO> response = restTemplate
    90  │     .getForEntity(url, ProductDTO.class);
    91  │ 
    92  │ if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
    93 ❌│     throw new ResourceNotFoundException("Product not found");
    94  │ }
    95  │ return response.getBody();
    └────────────────────────────────────────────────────────
    
    💬 Mock server doesn't have product ID 5

──────────────────────────────────────────────────────────────

❌ Error Summary:
   
   ⚠️  Root Cause: MockServerClient.fetchProduct():93
       Mock server returned 404 for GET /products/5
   
💡 Diagnosis: Product ID 5 doesn't exist in mock system
🔧 Fix: Add product to mock-server/db.json
```

→ See `#[[file:references/trace-rules.md]]` for complete formatting rules.

→ See `#[[file:references/TRACE_FORMAT_EXAMPLE.md]]` for more examples.

---

## 📮 Postman Import

**ALWAYS provide Postman-ready curl immediately after generation:**

```
📮 Postman Import:

Copy this curl command to import into Postman:

curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":2}]}'

To import:
1. Copy the curl above
2. Postman → Import → Raw text → Paste → Import

---
```

→ See `#[[file:references/POSTMAN_IMPORT.md]]` for complete guide.

---

## 🔧 Mock System Detection

Automatically detect and suggest fixes for mock data issues:

- **File-based Mock** (json-server, db.json) → Update JSON file
- **Mock API Server** (WireMock) → Call admin API
- **In-Memory DB** (H2) → Update SQL script or H2 console
- **Docker DB** (PostgreSQL/MySQL) → Run SQL migration

→ See `#[[file:references/mock-detection.md]]` for detection logic and fix templates.

---

## 📖 Common API Patterns

→ See `#[[file:references/api-patterns.md]]` for common endpoints and patterns.

---

## 🐛 Troubleshooting

### Server Not Running

```
⚠️ Cannot connect to server at localhost:{PORT}

Is the server currently running?
```

→ See `#[[file:references/preflight-check.md]]` for health check patterns.

### Curl Not Available

```
⚠️ I couldn't execute curl directly.

Please use Postman import (provided above) to run the test.
```

→ See `#[[file:references/execution-methods.md]]` for execution fallback options.

### Configuration Not Found

```
I couldn't auto-detect your configuration. Please provide:
- Server port: ?
- API prefix: ?
```

→ See `#[[file:references/config-discovery.md]]` for configuration discovery methods.

---

## 📝 Response Format

### Success Response

```
✅ API Test Results

Status: 201 Created
Response Time: 523ms

Response Body:
{...}

📋 Execution Trace:
[Minimal format - see above]

✅ Test Passed: Order created successfully
```

### Error Response

```
❌ API Test Failed

Status: 400 Bad Request
Response Time: 234ms

Error Response:
{...}

📋 Execution Trace:
[Detailed format with code snippets - see above]

❌ Error Summary:
[Root cause, diagnosis, fix]
```

---

## 🎓 Usage Example

**User:** "Test tạo order với userId=1, productId=1, quantity=2"

**Agent:**

1. ✅ Pre-flight check → Server running
2. ✅ Config found → Port: 8082, Prefix: /api
3. ✅ Generated curl command
4. ✅ Provided Postman import
5. ✅ Executed API call → 201 Created
6. ✅ Read logs → Traced execution flow
7. ✅ Result → Order created successfully

---

## 📚 Reference Files

All detailed guides are in the `references/` directory:

- `PLATFORM_RULES.md` - Windows-specific command rules
- `preflight-check.md` - Health check patterns
- `config-discovery.md` - Auto-detect configuration
- `curl-generation.md` - Generate curl commands
- `POSTMAN_IMPORT.md` - Postman import guide
- `execution-methods.md` - Execute curl with fallbacks
- `log-patterns.md` - Read and parse logs
- `trace-rules.md` - Trace format rules
- `TRACE_FORMAT_EXAMPLE.md` - Trace examples
- `mock-detection.md` - Mock system detection
- `api-patterns.md` - Common API patterns

**To see any reference:** Use `#[[file:references/<filename>.md]]` in prompts.
