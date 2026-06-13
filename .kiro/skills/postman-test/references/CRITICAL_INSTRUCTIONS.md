# 🔴 CRITICAL INSTRUCTIONS - MUST FOLLOW

## ⚠️ When API Call Fails - MANDATORY Steps

### YOU MUST DO THIS IMMEDIATELY:

When API returns error status (4xx, 5xx), follow these steps **IN THIS EXACT ORDER**:

---

## Step 1: Read Application Logs (IMMEDIATELY)

```bash
# Windows CMD command
type server\logs\application.log

# Get last 100 lines
```

**Why:** Stack trace contains file path and line number where error occurred.

**Example log entry:**
```
2026-06-13 10:30:15 ERROR [http-nio-8082-exec-1] OrderException: Product ID 5 not found
    at com.ns.server.client.MockServerClient.fetchProduct(MockServerClient.java:89)
    at com.ns.server.service.InventoryService.validateProduct(InventoryService.java:58)
    at com.ns.server.service.OrderService.createOrder(OrderService.java:78)
```

---

## Step 2: Parse Stack Trace

**Extract from log:**
- Class: `com.ns.server.client.MockServerClient`
- Method: `fetchProduct`
- File: `MockServerClient.java`
- Line: `89`

**Build file path:**
```
server/src/main/java/com/ns/server/client/MockServerClient.java
```

---

## Step 3: Read Source File

**Read the Java file at extracted path:**
```
Read file: server/src/main/java/com/ns/server/client/MockServerClient.java
Lines: 84-94 (line 89 ± 5 lines context)
```

---

## Step 4: Format Code Snippet

**Display format:**
```
📄 Code Context - Where Error Occurred:

   File: MockServerClient.java:89
   
   ┌────────────────────────────────────────────────────────
   85  │ public ProductDTO fetchProduct(Long productId) {
   86  │     String url = mockServerUrl + "/products/" + productId;
   87  │     log.info("Fetching product: {}", url);
   88  │     
   89 ❌│     ResponseEntity<ProductDTO> response = restTemplate
   90  │         .getForEntity(url, ProductDTO.class);
   91  │     
   92  │     if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
   93  │         throw new ResourceNotFoundException("Product not found");
   94  │     }
   └────────────────────────────────────────────────────────
   
   💬 This code calls the mock server to fetch product data.
      The mock server returned 404 because product ID 5 doesn't exist.
```

---

## Step 5: Read Mock Data (If Relevant)

**If error is about missing data (404), show mock data state:**
```
📄 Mock Data - Current State:

   File: mock-server/db.json
   
   ┌────────────────────────────────────────────────────────
   "products": [
     {"id": 1, "name": "iPhone 15 Pro Max", ...},
     {"id": 2, "name": "MacBook Pro M3", ...},
     {"id": 3, "name": "AirPods Pro", ...}
 ❌ // Missing: Product ID 5
   ]
   └────────────────────────────────────────────────────────
```

---

## Step 6: THEN Show Analysis

**Only after showing code + data:**
```
🔍 Error Analysis:

   Error Type: MISSING_DATA (404)
   
   📊 Context:
      Existing products: IDs 1, 2, 3
      Requested: ID 5
      Pattern: Non-sequential
   
   💡 Decision: FIX MOCK DATA
      
      Reasoning:
      ✓ Code logic is correct
      ✓ Request is valid
      ✗ Mock data is incomplete
```

---

## 🔴 COMPLETE OUTPUT FORMAT - MUST USE THIS

```
❌ Attempt 1/3 Failed

Status: 400 Bad Request
Response Time: 3.15s

Error Response:
{
  "path": "uri=/api/orders",
  "errorCode": "SYSTEM_ERROR",
  "message": "404 Not Found on GET request for products/5"
}

📄 Code Context - Where Error Occurred:

   File: MockServerClient.java:89
   
   ┌────────────────────────────────────────────────────────
   85  │ public ProductDTO fetchProduct(Long productId) {
   86  │     String url = mockServerUrl + "/products/" + productId;
   87  │     log.info("Fetching product: {}", url);
   88  │     
   89 ❌│     ResponseEntity<ProductDTO> response = restTemplate
   90  │         .getForEntity(url, ProductDTO.class);
   91  │     
   92  │     if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
   93  │         throw new ResourceNotFoundException("Product not found");
   94  │     }
   └────────────────────────────────────────────────────────
   
   💬 This code makes HTTP GET request to mock server at 
      http://localhost:18083/products/5. Mock server returned 404
      because product ID 5 doesn't exist in db.json.

📄 Mock Data - Current State:

   File: mock-server/db.json
   
   ┌────────────────────────────────────────────────────────
   "products": [
     {"id": 1, "name": "iPhone 15 Pro Max", "price": 33990000, ...},
     {"id": 2, "name": "MacBook Pro M3", "price": 45990000, ...},
     {"id": 3, "name": "AirPods Pro", "price": 6490000, ...}
 ❌ // Missing: Product ID 5
   ]
   └────────────────────────────────────────────────────────

🔍 Error Analysis:

   Error Type: MISSING_DATA (404 from mock server)
   
   📊 Context Analysis:
      Existing products: IDs 1, 2, 3
      Requested product: ID 5
      Pattern: Non-sequential (gaps between IDs)
      
   💡 Decision: FIX MOCK DATA
      
      Reasoning:
      ✓ ID 5 is reasonable (not negative, not huge)
      ✓ Request structure is valid
      ✓ Code logic is correct (properly calls mock server)
      ✗ Mock data is incomplete (missing ID 5)

🔧 Proposed Fix:

   Target: mock-server/db.json
   Action: Add product ID 5 to products array
   
   Data to add:
   {
     "id": 5,
     "name": "Samsung Galaxy S24",
     "price": 22000000,
     "category": "electronics",
     "stock": 50,
     "description": "Flagship smartphone from Samsung"
   }

⚠️ Do you want me to apply this fix and retry? (yes/no)

This will:
  1. Add product ID 5 to mock-server/db.json
  2. Retry the API call automatically (Attempt 2/3)
```

---

## ❌ WRONG Output (What NOT to do)

```
❌ Attempt 1/3 Failed
Status: 400 Bad Request

Error: 404 Not Found on GET request for products/5

🔄 Auto-Retry Analysis
🔍 Error Type: MISSING_DATA
Root Cause: Product ID 5 doesn't exist

🔧 Proposed Fix: Add product to mock data
💡 Apply fix? (yes/no)
```

**Problems:**
- ❌ No code snippet shown
- ❌ No file path or line number
- ❌ User doesn't see WHERE error occurred
- ❌ No mock data state shown

---

## 📋 Checklist - MUST Complete All

Before showing "Proposed Fix", verify you have done:

- [ ] Read application logs (`type server\logs\application.log`)
- [ ] Parsed stack trace (extracted file path + line number)
- [ ] Read source file at error location
- [ ] Formatted code snippet with ❌ marker
- [ ] Explained what code does
- [ ] Read mock data (if relevant error type)
- [ ] Showed current mock data state
- [ ] THEN analyzed error
- [ ] THEN proposed fix

**If ANY step is missing, your output is INCOMPLETE.**

---

## 🎯 Why This Matters

**Without code snippet:**
```
User: "Sao lại lỗi vậy? 🤔"
User: *Phải tự mở file, tìm dòng code*
User: "Ah, code gọi mock server..."
```

**With code snippet:**
```
User: "Ah, lỗi ở dòng 89!"
User: "Code gọi mock server nhưng product không tồn tại"
User: "OK, add product vào mock data"
User: "yes" ✅
```

**HUGE DIFFERENCE in user experience!**

---

## 🚫 Common Mistakes to Avoid

### Mistake 1: Showing code too late
```
❌ WRONG Order:
Error → Analysis → Fix proposal → [Later] Code snippet

✅ CORRECT Order:
Error → Code snippet → Mock data → Analysis → Fix proposal
```

### Mistake 2: Not reading logs
```
❌ "Error detected. Analyzing..."
   [No log reading, no code snippet]

✅ Read logs immediately:
   "type server\logs\application.log"
```

### Mistake 3: Skipping mock data
```
❌ Show code but not mock data state

✅ Show both:
   Code (where error happens) + Mock data (current state)
```

### Mistake 4: No explanation
```
❌ Show code snippet without explanation

✅ Add 💬 explanation:
   "This code does X. Failed because Y."
```

---

## 🔧 Tools You Have

### Read logs (Windows):
```bash
type server\logs\application.log
```

### Read source files:
```
Use file reading tools:
- read_file() with path
- Extract from stack trace: "at X.Y(File.java:123)"
- Build path: server/src/main/java/...
```

### Read mock data:
```bash
type mock-server\db.json
```

---

## ✅ SUCCESS CRITERIA

Your output is CORRECT when:

1. ✅ User sees exact file and line number
2. ✅ User sees 5 lines of code context with ❌ marker
3. ✅ User sees explanation of what code does
4. ✅ User sees current mock data state (if relevant)
5. ✅ User can make informed decision
6. ✅ All information in ONE cohesive output

**If user has to ask "Where in the code?" - YOU FAILED!**

---

## 📖 Reference

See complete examples in: `#[[file:error-detection-flow.md]]`

**REMEMBER: Code snippet FIRST, analysis SECOND!**
