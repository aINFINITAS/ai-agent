# Trace Format Rules

Guidelines for formatting execution trace output with code snippets.

---

## Core Principles

1. **Success traces:** Minimal format (no code snippets)
2. **Error traces:** Detailed format with code snippets
3. **Show context:** ±3 to ±5 lines around error
4. **Mark errors clearly:** Use ❌ emoji
5. **Explain flow:** Show how errors propagate

---

## Format Rules

### 1. Use Numbered Entries

```
✅ [1] OrderController.placeOrder():45
✅ [2] OrderValidationService.validateUser():23
❌ [3] MockServerClient.fetchProduct():93
```

**Benefits:**
- Easy to reference specific steps
- Clear sequential flow
- Quick error identification

---

### 2. Success Format (Minimal)

**For INFO and DEBUG level entries:**

```
✅ [1] OrderController.placeOrder():45
    Received order placement request for user: 1

✅ [2] OrderValidationService.validateUser():23-28
    User validated successfully
```

**Do NOT show:**
- Full code snippets
- Log levels (INFO/DEBUG)
- Verbose messages

**Show only:**
- Class.method():line
- Brief summary message
- Line range for multi-line operations

---

### 3. Error Format (Detailed)

**For ERROR and WARN level entries:**

```
❌ [3] MockServerClient.fetchProduct():89-95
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
    
    💬 What happened: Mock server doesn't have product ID 5
```

**Must include:**
- ❌ marker in entry header
- ERROR/WARN level
- Code snippet with context
- ❌ marker on exact error line
- Brief explanation

---

## Code Snippet Rules

### When to Show Code Snippets

| Log Level | Show Code? | Context Lines |
|-----------|-----------|---------------|
| INFO      | ❌ No     | -             |
| DEBUG     | ❌ No     | -             |
| WARN      | ✅ Yes    | ±3 lines      |
| ERROR     | ✅ Yes    | ±5 lines      |

---

### Code Context Format

```
📄 Code Context ({ClassName}.java:{start}-{end}):
┌────────────────────────────────────────────────────────
{lineNum}  │ {code line}
{lineNum}  │ {code line}
{lineNum} ❌│ {ERROR LINE HERE}
{lineNum}  │ {code line}
{lineNum}  │ {code line}
└────────────────────────────────────────────────────────

💬 What happened: {Brief explanation}
```

**Elements:**
1. **Header:** File name and line range
2. **Box drawing:** `┌─ └─ │` for visual clarity
3. **Line numbers:** Left-aligned, 2-3 digits
4. **Error marker:** ❌ on the exact error line
5. **Explanation:** Brief context after code

---

### How to Read Source Code

**Step 1: Parse log entry**
```
2024-06-13 10:30:45 [ERROR] com.ns.server.controller.OrderController:45 - Error message
```

**Extract:**
- File path: `server/src/main/java/com/ns/server/controller/OrderController.java`
- Line number: `45`
- Log level: `ERROR`

**Step 2: Read source file**

Use `read_file` tool with line range:
```
start_line = 45 - 5 = 40
end_line = 45 + 5 = 50
```

**Step 3: Find method name**

Look backwards from error line (usually within 5-20 lines):
```java
40  │ @PostMapping("/orders")
41  │ public ResponseEntity<OrderResponseDTO> placeOrder(
42  │     @RequestBody OrderRequestDTO request
43  │ ) {
44  │     try {
45 ❌│         throw new OrderException("Error");  ← Error here
```

Method: `placeOrder()`

---

## Error Summary Format

```
──────────────────────────────────────────────────────────────

❌ Error Summary:
   
   Flow: OrderController → InventoryService → MockServerClient
   
   ⚠️  Root Cause (MockServerClient.fetchProduct():93):
       Mock server returned 404 for GET /products/5
   
   📍 Error Propagation:
       [3] MockServerClient throws ResourceNotFoundException
       [4] InventoryService catches and wraps into OrderException  
       [5] OrderController catches and returns 400 response

💡 Diagnosis:
   Product ID 5 doesn't exist in mock system

🔧 Fix Required:
   Add product with id=5 to mock-server/db.json
```

**Sections:**
1. **Flow:** High-level component flow
2. **Root Cause:** Original failure point
3. **Error Propagation:** How error moves through layers
4. **Diagnosis:** What the problem is
5. **Fix Required:** How to resolve it

---

## Visual Elements

### Emojis

- ✅ Success step
- ❌ Error step
- ⚠️ Root cause/warning
- 📍 Propagation point
- 💡 Diagnosis
- 🔧 Fix required
- 💬 Explanation
- 📄 Code context

### Box Drawing

```
┌────────────────────  Top border
│                     Left border
└────────────────────  Bottom border
```

### Separators

```
──────────────────────────────────────────────────────────────
Use for major section breaks (e.g., before Error Summary)
```

---

## Complete Example

### Success Trace (Minimal)

```
📋 Execution Trace:

✅ [1] OrderController.placeOrder():45
    Received order placement request for user: 1

✅ [2] OrderValidationService.validateUser():23-28
    User validated successfully
    
✅ [3] InventoryService.validateProduct():55-65
    Product: ID=1, Price=$29.99, Stock=100, Required=2 ✓

✅ [4] PricingService.calculateTotal():34
    Total calculated: $59.98

✅ [5] OrderService.createOrder():78
    Order placed successfully: ORDER-1234567890

✅ Success: Request completed in 523ms
```

---

### Error Trace (Detailed)

```
📋 Execution Trace:

✅ [1] OrderController.placeOrder():45
    Received order placement request for user: 1

✅ [2] InventoryService.validateProduct():55
    Validating product: 5, quantity: 1

❌ [3] MockServerClient.fetchProduct():89-95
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
    
    💬 What happened: Mock server doesn't have product ID 5

❌ [4] InventoryService.validateProduct():65-69
    ERROR: Product with id 5 not found
    
    📄 Code Context (InventoryService.java:64-69):
    ┌────────────────────────────────────────────────────────
    64  │ try {
    65  │     ProductDTO product = mockServerClient.fetchProduct(productId);
    66  │ } catch (ResourceNotFoundException e) {
    67 ❌│     logger.error("Product with id {} not found", productId);
    68  │     throw new OrderException("Product not found");
    69  │ }
    └────────────────────────────────────────────────────────
    
    💬 What happened: Caught exception and wrapped into OrderException

❌ [5] OrderController.placeOrder():50-54
    Returning error response: 400 BAD_REQUEST
    
    📄 Code Context (OrderController.java:50-54):
    ┌────────────────────────────────────────────────────────
    50  │     return ResponseEntity.ok(response);
    51  │ } catch (OrderException e) {
    52 ❌│     logger.error("Order failed: {}", e.getMessage());
    53  │     return ResponseEntity.badRequest()
    54  │         .body(new ErrorResponse(e.getMessage()));
    └────────────────────────────────────────────────────────

──────────────────────────────────────────────────────────────

❌ Error Summary:
   
   Flow: OrderController → InventoryService → MockServerClient
   
   ⚠️  Root Cause (MockServerClient.fetchProduct():93):
       Mock server returned 404 for GET /products/5
   
   📍 Error Propagation:
       [3] MockServerClient throws ResourceNotFoundException
       [4] InventoryService catches and wraps into OrderException  
       [5] OrderController catches and returns 400 response

💡 Diagnosis:
   Product ID 5 doesn't exist in mock system

🔧 Fix Required:
   Add product with id=5 to mock-server/db.json:
   
   {
     "products": [
       {
         "id": 5,
         "name": "New Product",
         "price": 49.99,
         "stock": 100
       }
     ]
   }
```

---

## Anti-Patterns (Don't Do This)

### ❌ Too Verbose

```
# Don't show code for INFO/DEBUG
✅ [1] OrderController.placeOrder():45
    [INFO] Received order placement request for user: 1
    
    Code:
    logger.info("Received order placement request for user: {}", request.getUserId());
```

### ❌ No Context

```
# Don't show error without context
❌ [3] MockServerClient.fetchProduct():93
    ERROR: Product not found
```

### ❌ Too Much Context

```
# Don't show entire method (20+ lines)
📄 Code Context (MockServerClient.java:80-110):
... 30 lines of code ...
```

### ❌ No Error Marker

```
# Always mark the exact error line
92  │ if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
93  │     throw new ResourceNotFoundException("Product not found");  ← Missing ❌
```

---

## Implementation Tips

1. **Parse logs first:** Extract class, method, line, level
2. **Read source file:** Use read_file with line range
3. **Format consistently:** Use templates above
4. **Keep it focused:** Show only relevant code
5. **Explain clearly:** Add brief context after code
6. **Show flow:** Connect errors through layers
