# Trace Format Examples

**Updated format with code snippets for errors**

Complete examples of trace output format with class, method, line, and code snippets.

---

## Success Trace Example

```
✅ API Test Results

Status: 201 Created
Response Time: 523ms

Response Body:
{
  "orderId": "ORDER-1234567890",
  "userId": 1,
  "status": "PENDING",
  "totalAmount": 59.98
}

📋 Execution Trace:

[1] OrderController.placeOrder():45
    [INFO] Received order placement request for user: 1
    Code: logger.info("Received order placement request for user: {}", request.getUserId());

[2] OrderValidationService.validateUser():23
    [DEBUG] Validating user: 1
    Code: logger.debug("Validating user: {}", userId);

[3] MockServerClient.fetchUser():89
    [DEBUG] Calling GET http://localhost:18083/users/1
    Code: Response<UserDTO> response = restTemplate.getForEntity(url, UserDTO.class);

[4] OrderValidationService.validateUser():28
    [DEBUG] User validated successfully
    Code: return validateUserResponse(response);

[5] InventoryService.validateProduct():55
    [DEBUG] Validating product: 1, quantity: 2
    Code: ProductDTO product = mockServerClient.fetchProduct(productId);

[6] InventoryService.checkStock():65
    [DEBUG] Stock sufficient: available=100, required=2
    Code: if (product.getStock() >= quantity) {

[7] PricingService.calculateTotal():34
    [DEBUG] Calculating total: 59.98
    Code: BigDecimal total = items.stream()...

[8] OrderService.createOrder():78
    [INFO] Order placed successfully: ORDER-1234567890
    Code: logger.info("Order placed successfully: {}", order.getId());

✅ Success: Request completed in 523ms
```

---

## Error Trace Example

```
❌ API Test Failed

Status: 400 Bad Request
Response Time: 234ms

Error Response:
{
  "error": "Product with id 5 not found",
  "timestamp": "2024-06-13T10:35:20"
}

📋 Execution Trace:

[1] OrderController.placeOrder():45
    [INFO] Received order placement request for user: 1
    Code: logger.info("Received order placement request for user: {}", request.getUserId());

[2] InventoryService.validateProduct():55
    [DEBUG] Validating product: 5, quantity: 1
    Code: ProductDTO product = mockServerClient.fetchProduct(productId);

[3] MockServerClient.fetchProduct():89
    [DEBUG] Calling GET http://localhost:18083/products/5
    Code: Response<ProductDTO> response = restTemplate.getForEntity(url, ProductDTO.class);

[4] MockServerClient.fetchProduct():95
    [ERROR] Mock server returned 404: Product not found
    Code: if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
    Code:     throw new ResourceNotFoundException("Product not found");
    Code: }

[5] InventoryService.validateProduct():67
    [ERROR] Product with id 5 not found
    Code: } catch (ResourceNotFoundException e) {
    Code:     logger.error("Product with id {} not found", productId);
    Code:     throw new OrderException("Product not found");
    Code: }

[6] OrderController.placeOrder():52
    [ERROR] OrderException caught and handled
    Code: } catch (OrderException e) {
    Code:     return ResponseEntity.badRequest().body(...);
    Code: }

❌ Error Summary:
   Entry Point: OrderController.placeOrder():45
   Failure Point: MockServerClient.fetchProduct():95
   Error Handler: InventoryService.validateProduct():67
   Response Sent: OrderController.placeOrder():52

💡 Diagnosis:
- Request reached server successfully
- User validation likely passed (no errors before step 2)
- Failed at product validation (step 2)
- Mock server returned 404 for GET /products/5

🔧 Root Cause:
   Location: MockServerClient.fetchProduct():95
   Issue: Mock server doesn't have product with id=5
   Code: Response returned 404 status

💡 Suggested Fix:
Add product 5 to mock server database
```

---

## Format Rules

### Required Elements

Each trace entry MUST include:
1. **Entry number** - [1], [2], [3]...
2. **Class.Method():Line** - e.g., OrderController.placeOrder():45
3. **Log level** - [INFO], [DEBUG], [ERROR], [WARN]
4. **Message** - The actual log message
5. **Code snippet** - The actual line(s) of code

### Code Snippet Rules

- Show 1-4 lines of code per entry
- For simple logs: 1 line
- For error handling: 2-4 lines (try-catch block)
- Use `Code:` prefix for each line
- Indent multi-line code snippets

### Entry Numbering

- Start from [1]
- Sequential through the trace
- Makes it easy to reference: "See step [4]"

### Summary Section (For Errors)

Always include:
- Entry Point (where request started)
- Failure Point (where error occurred)
- Error Handler (where exception was caught)
- Response Sent (where response was returned)

---

## How to Generate This Format

### Step 1: Parse Log Line

```
2024-06-13 10:30:45 [INFO] com.ns.server.controller.OrderController:45 - Received request
```

Extract:
- Class: OrderController
- Line: 45
- Level: INFO
- Message: Received request

### Step 2: Read Source File

```bash
# Read around line 45
sed -n '40,50p' OrderController.java
```

Find:
- Method name (look above line 45)
- Exact code at line 45

### Step 3: Format Output

```
[1] OrderController.placeOrder():45
    [INFO] Received request
    Code: logger.info("Received request");
```

### Step 4: Repeat for All Log Entries

Build complete trace with all entries

### Step 5: Add Summary (If Error)

Identify key points and add error summary

---

## Compact Format (Alternative)

For very long traces (>15 entries), use compact format:

```
📋 Execution Trace (Compact):

[1] OrderController.placeOrder():45 [INFO] Received order request
[2] OrderValidationService.validateUser():23 [DEBUG] Validating user: 1
[3] MockServerClient.fetchUser():89 [DEBUG] GET /users/1
[4] OrderValidationService.validateUser():28 [DEBUG] User validated
[5] InventoryService.validateProduct():55 [DEBUG] Validating product: 1
[6] MockServerClient.fetchProduct():89 [DEBUG] GET /products/1
[7] InventoryService.checkStock():65 [DEBUG] Stock sufficient
[8] PricingService.calculateTotal():34 [DEBUG] Total: 59.98
[9] OrderService.createOrder():78 [INFO] Order created: ORDER-123

✅ Success (9 steps, 523ms)

For detailed code snippets, check the log file.
```

Use compact format when:
- Many log entries (>15)
- All successful (no errors to debug)
- User wants quick overview

Use full format when:
- Error occurred (need debugging)
- Complex flow (need to understand)
- User asks for details

---

**Last Updated:** 2026-06-13
