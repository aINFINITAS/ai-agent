---
name: postman-test
description: Automated API testing skill that generates curl commands, executes APIs, reads logs, and traces execution flow. Use when testing APIs, debugging endpoints, or analyzing request/response flows.
---

# Postman Test Skill

Automated API testing with execution flow tracing and error diagnosis.

## 🔴 MUST READ FIRST

**→ `#[[file:references/CRITICAL_INSTRUCTIONS.md]]` ⚠️ MANDATORY when API fails**

**Key requirement:** When API call fails, you MUST show code snippet IMMEDIATELY:
1. Read logs (`type server\logs\application.log`)
2. Extract stack trace (file path + line number)
3. Show code snippet with ❌ marker
4. Show mock data state
5. THEN do analysis

**If you don't show code snippet, your output is INCOMPLETE!**

---

## 🎯 Test Process Overview

1. **Pre-flight Check** - Verify server is running → See `#[[file:references/preflight-check.md]]`
2. **Configuration Discovery** - Auto-detect port, API prefix → See `#[[file:references/config-discovery.md]]`
3. **Generate Curl** - Create curl command → See `#[[file:references/curl-generation.md]]`
4. **Provide Postman Import** - Give user import-ready curl → See `#[[file:references/POSTMAN_IMPORT.md]]`
5. **Execute API Call** - Run curl with fallback options → See `#[[file:references/execution-methods.md]]`
6. **Error Detection** ⭐ - IMMEDIATELY show code snippet when error occurs → See `#[[file:references/error-detection-flow.md]]`
7. **Auto-Retry Loop** - Detect errors, apply fixes, retry up to 3 times → See `#[[file:references/auto-retry-loop.md]]`
8. **Error Analysis** - Intelligent decision: fix request vs mock data → See `#[[file:references/error-analysis.md]]`
9. **Read Logs** - Extract application logs → See `#[[file:references/log-patterns.md]]`
10. **Trace Execution** - Show flow with code snippets → See `#[[file:references/trace-rules.md]]`
11. **Detect Mock System** - Identify mock type and suggest fixes → See `#[[file:references/mock-detection.md]]`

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

### Error Flow with Auto-Retry ⭐ NEW

```
1. Pre-flight check ✓
2. Generate curl command
3. Provide Postman import
4. Execute API call (Attempt 1/3)
   └─ Status: 400 Bad Request
       Error: "404 Not Found on GET request for products/5"

5. ⚠️ CRITICAL: Read Application Logs IMMEDIATELY
   └─ File: server/logs/application.log (last 100 lines)

6. Extract Code Context from Stack Trace
   └─ Parse: at com.ns.server.service.XXX.method(File.java:line)
   └─ Extract code snippet (5 lines before + error line + 5 lines after)

7. Display Complete Error Analysis WITH Code Snippet:

   ❌ Attempt 1/3 Failed
   Status: 400 Bad Request
   Response Time: 3.15s
   
   Error: 404 Not Found on GET request for products/5
   
   📄 Code Context - Where Error Occurred:
   
      File: MockServerClient.java:89
      
      ┌────────────────────────────────────────────────────
      87  │ public ProductDTO fetchProduct(Long productId) {
      88  │     String url = mockServerUrl + "/products/" + productId;
      89 ❌│     ResponseEntity<ProductDTO> response = restTemplate
      90  │         .getForEntity(url, ProductDTO.class);
      91  │     
      92  │     if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
      93  │         throw new ResourceNotFoundException("Product not found");
      94  │     }
      └────────────────────────────────────────────────────
      
      💬 This code calls mock server to fetch product. Mock server
         returned 404 because product ID 5 doesn't exist.
   
   📄 Mock Data - Current State:
   
      File: mock-server/db.json
      
      "products": [
        {"id": 1, "name": "iPhone 15 Pro Max", ...},
        {"id": 2, "name": "MacBook Pro M3", ...},
        {"id": 3, "name": "AirPods Pro", ...}
    ❌ // Missing: Product ID 5
      ]

8. Error Analysis & Decision
   
   🔍 Error Type: MISSING_DATA (404)
   
   📊 Context Analysis:
      Existing products: IDs 1, 2, 3
      Requested product: ID 5
      Pattern: Non-sequential (gaps exist)
   
   💡 Decision: FIX MOCK DATA
      
      Reasoning:
      ✓ ID 5 is reasonable (not negative, not huge)
      ✓ Request is valid (userId=1, quantity=2)
      ✓ Code logic is correct
      ✗ Mock data is incomplete

9. Proposed Fix
   
   🔧 Target: mock-server/db.json
   Action: Add product ID 5
   
   Data to add:
   {
     "id": 5,
     "name": "Samsung Galaxy S24",
     "price": 22000000,
     "category": "electronics",
     "stock": 50
   }
   
   💡 Apply this fix and retry? (yes/no)

10. If approved → Apply fix → Retry (Attempt 2/3)
```

**CRITICAL:** Steps 5-7 MUST happen immediately after error detection, NOT after analysis!

### Error Flow without Auto-Fix (Non-fixable)

```
1. Pre-flight check ✓
2. Generate curl command
3. Provide Postman import
4. Execute API call
   └─ Status: 500 Internal Server Error

5. Error Analysis
   └─ Non-fixable error (server logic issue)

6. Read logs
   └─ Found ERROR entries

7. Trace execution (detailed format)
   ├─ Show code snippets for error lines
   ├─ Mark exact error location with ❌
   └─ Explain error propagation

8. Detect mock system
   └─ File-based mock (db.json)

9. Provide diagnosis
   └─ Server logic error requires code fix

10. Result: ❌ Test Failed (manual intervention needed)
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

## 🔄 Auto-Retry Configuration ⭐ NEW

### Default Behavior

**Auto-Retry is ENABLED by default** with **user approval required**:

```javascript
MAX_RETRIES: 3              // Maximum 3 retry attempts
RETRY_DELAY: 1 second       // Wait 1s between retries
AUTO_FIX: Enabled           // Detect and propose fixes
USER_APPROVAL: Required ⚠️  // MUST ask before applying fix
```

### Approval Modes

**Mode 1: Ask for Each Fix (Default - Recommended)**
```
User: (No special command needed - this is default)
```
Agent asks for approval before each fix.

**Mode 2: Auto-Approve All Fixes (Use with caution)**
```
User: "Auto-approve all fixes"
User: "Yes to all fixes"
```
Agent applies fixes without asking (local dev only!).

**Mode 3: Dry-Run (Preview Only)**
```
User: "Dry-run mode"
User: "Preview fixes only"
```
Agent shows proposed fixes but doesn't apply them.

### Fixable Error Types

The system automatically fixes these error types:

1. **MISSING_DATA** (404) - Add missing entities to mock data
2. **VALIDATION_ERROR** (400) - Fix request body/parameters
3. **INSUFFICIENT_STOCK** - Update product stock levels
4. **MOCK_SERVER_DOWN** - Attempt to restart mock server

### Non-Fixable Errors

These errors will NOT trigger auto-retry:

- 500 Internal Server Error (requires code fix)
- 401/403 Unauthorized (authentication issue)
- Network timeout (infrastructure issue)
- Malformed requests (syntax error)

### Disable Auto-Retry

User can disable for specific tests:

```
User: "Test API này nhưng đừng retry"
User: "Disable auto-retry for this test"
User: "Just run once, no retry"
```

### Safety Rules ⚠️

**Agent WILL ask for approval** before:
- Modifying any files (mock data, configs)
- Restarting servers
- Changing request parameters (if significant)

**Agent WILL NOT auto-fix** (manual instructions only):
- Production data or APIs
- Authentication/credentials
- Source code files
- Database schemas
- Infrastructure configs

→ See `#[[file:references/auto-retry-loop.md]]` for complete safety guidelines.

→ See `#[[file:references/auto-retry-loop.md]]` for complete auto-retry documentation.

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

### Example 1: Success on First Try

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

### Example 2: Success After Auto-Retry ⭐ NEW

**User:** "Test tạo order với userId=1, productId=5, quantity=2"

**Agent:**

1. ✅ Pre-flight check → Server running
2. ✅ Config found → Port: 8082, Prefix: /api
3. ✅ Generated curl command
4. ✅ Provided Postman import
5. ❌ Executed API call (Attempt 1/3) → 404 Not Found
   ```
   Error: Product with id 5 not found
   ```
6. 🔄 **Auto-Retry Loop Activated**
   - 🔍 Detected: MISSING_DATA error
   - 🔧 Proposed fix: Add product ID 5 to mock-server/db.json
   - 💡 **Agent asks:** "Do you want me to apply this fix and retry?"

**User:** "yes"

7. ✅ Fix applied with user approval
8. ✅ Retry (Attempt 2/3) → 201 Created
9. ✅ Read logs → Traced execution flow
10. ✅ Result → Order created successfully (after 1 retry)

**Output:**
```
🔄 Retry Loop Active

Attempt 1/3:
❌ Error: Product with id 5 not found (404)

🔍 Analysis: Fixable error detected (MISSING_DATA)

🔧 Proposed Fix:
   Add product ID 5 to mock-server/db.json
   
   Data to add:
   {
     "id": 5,
     "name": "Auto-Generated Product 5",
     "price": 29.99,
     "stock": 100,
     "category": "Test"
   }

💡 Do you want me to apply this fix and retry? (yes/no)
```

**User:** yes

```
✅ Applying fix...
✅ Added product ID 5 to mock-server/db.json
🔄 Retrying API call...

Attempt 2/3:
✅ Success: 201 Created

───────────────────────────────────────────────────────

✅ API Test Results (after 1 retry)

Status: 201 Created
Response Time: 523ms

🔄 Auto-Fix Applied (with user approval):
   - Added Product ID 5 to mock data
   - Retry successful on attempt 2/3

Response Body:
{
  "orderId": "ORDER-1718234567890",
  "status": "PENDING",
  "total": 59.98
}

✅ Test Passed: Order created successfully
💡 Note: Fix was applied with user approval
```

---

### Example 3: Failed After Max Retries

**User:** "Test tạo order với userId=999, productId=1, quantity=2"

**Agent:**

1. ✅ Pre-flight check → Server running
2. ✅ Config found → Port: 8082, Prefix: /api
3. ✅ Generated curl command
4. ✅ Provided Postman import
5. ❌ Executed API call (Attempt 1/3) → 404 Not Found
6. 🔄 Auto-Retry Loop (Attempt 1)
   - Fixed: Added user ID 999
   - Retry → Still 404 (different issue)
7. 🔄 Auto-Retry Loop (Attempt 2)
   - Analyzed logs
   - Retry → Still 404
8. 🔄 Auto-Retry Loop (Attempt 3)
   - Max retries reached
9. ❌ Result → Test failed with detailed diagnosis

---

## 📚 Reference Files

All detailed guides are in the `references/` directory:

- `PLATFORM_RULES.md` - Windows-specific command rules
- `preflight-check.md` - Health check patterns
- `config-discovery.md` - Auto-detect configuration
- `curl-generation.md` - Generate curl commands
- `POSTMAN_IMPORT.md` - Postman import guide
- `execution-methods.md` - Execute curl with fallbacks
- **`error-detection-flow.md`** ⭐ **NEW** - Show code snippet IMMEDIATELY when error detected
- **`auto-retry-loop.md`** - Automatic error detection, fix, and retry logic
- **`error-analysis.md`** - Intelligent decision: fix request vs mock data
- `log-patterns.md` - Read and parse logs
- `trace-rules.md` - Trace format rules
- `TRACE_FORMAT_EXAMPLE.md` - Trace examples
- `mock-detection.md` - Mock system detection
- `api-patterns.md` - Common API patterns

**To see any reference:** Use `#[[file:references/<filename>.md]]` in prompts.
