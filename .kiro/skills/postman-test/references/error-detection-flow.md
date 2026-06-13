# Error Detection Flow with Immediate Code Context

Complete flow showing how to display code snippet IMMEDIATELY when error is detected.

---

## 🎯 Key Principle

**Show code snippet at Error Detection stage, NOT later in analysis!**

```
❌ WRONG Flow:
API fails → Show error message → Later show code snippet

✅ CORRECT Flow:
API fails → Read logs → Extract code snippet → Show error WITH code
```

---

## 📋 Complete Error Detection Output

### Template with Code Snippet First

```
🔄 Retry Loop Active

Attempt 1/3:
❌ Error Detected: HTTP 404 - Product with id 5 not found

📄 Code Context - Where Error Occurred:

   File: {file_path}:{line_number}
   
   ┌────────────────────────────────────────────────────────
   {line-2}  │ {code}
   {line-1}  │ {code}
   {line}   ❌│ {code}  ← ERROR THROWN HERE
   {line+1}  │ {code}
   {line+2}  │ {code}
   └────────────────────────────────────────────────────────
   
   💬 {explanation of what code does and why it failed}

📄 Mock Data - Current State (if relevant):

   File: {mock_file_path}
   
   ┌────────────────────────────────────────────────────────
   {current mock data showing the issue}
❌ // Missing: {what's missing}
   └────────────────────────────────────────────────────────

🔍 Error Analysis:

   Error Type: {MISSING_DATA | VALIDATION_ERROR | etc.}
   {Key analysis points}

💡 Decision: {FIX_REQUEST | FIX_MOCK_DATA}
   
   Reasoning:
   {bullet points}
   
🔧 Proposed Fix:
   Target: {file or request}
   Action: {what to do}
   
   {before/after or data to add}

💡 Do you want me to apply this fix and retry? (yes/no)
```

---

## 🔍 Immediate Code Extraction Workflow

### Step-by-Step Process

```python
def on_api_error_detected(response):
    """
    Called IMMEDIATELY when API returns error status
    """
    print("❌ Error Detected: HTTP {response.status} - {response.error_message}")
    
    # Step 1: IMMEDIATELY read logs (don't wait)
    log_content = read_application_logs()
    
    # Step 2: Extract code context (parallel with analysis)
    code_context = None
    if log_content:
        stack_trace = parse_stack_trace(log_content)
        if stack_trace:
            error_location = find_app_code_location(stack_trace)
            if error_location:
                code_context = extract_code_snippet(error_location)
    
    # Step 3: Display code BEFORE analysis
    if code_context:
        print(format_code_context(code_context))
    else:
        print("⚠️ Code context not available (logs not readable)")
    
    # Step 4: Show mock data state (if relevant)
    if is_data_related_error(response):
        mock_state = read_mock_data_state()
        print(format_mock_data_state(mock_state, response))
    
    # Step 5: THEN do error analysis
    analysis = analyze_error(response, code_context, mock_state)
    print(format_error_analysis(analysis))
    
    # Step 6: Propose fix
    fix = generate_fix_proposal(analysis)
    print(format_fix_proposal(fix))
    
    # Step 7: Ask for approval
    return ask_user_approval(fix)
```

---

## 📊 Real Examples

### Example 1: Missing Product (404)

```
🔄 Retry Loop Active

Attempt 1/3:
❌ Error Detected: HTTP 404 - Product with id 5 not found

📄 Code Context - Where Error Occurred:

   File: server/src/main/java/com/ns/server/service/InventoryService.java:58
   
   ┌────────────────────────────────────────────────────────
   53  │ public void validateProduct(Long productId, Integer qty) {
   54  │     log.info("Validating product: ID={}", productId);
   55  │     
   56  │     ProductDTO product = mockServerClient.fetchProduct(productId);
   57  │     
   58 ❌│     if (product == null) {  ← ERROR THROWN HERE
   59  │         throw new OrderException("Product with id " + productId + " not found");
   60  │     }
   61  │     
   62  │     if (product.getStock() < qty) {
   63  │         throw new OrderException("Insufficient stock");
   └────────────────────────────────────────────────────────
   
   💬 This code validates that product exists before creating order.
      MockServerClient.fetchProduct(5) returned null because product
      ID 5 doesn't exist in mock-server/db.json.

📄 Mock Data - Current State:

   File: mock-server/db.json
   
   ┌────────────────────────────────────────────────────────
   "products": [
     {"id": 1, "name": "Product A", "price": 29.99, "stock": 100},
     {"id": 2, "name": "Product B", "price": 39.99, "stock": 50},
     {"id": 3, "name": "Product C", "price": 19.99, "stock": 200},
     {"id": 4, "name": "Product D", "price": 49.99, "stock": 75}
 ❌ // Missing: Product ID 5
   ]
   └────────────────────────────────────────────────────────

🔍 Error Analysis:

   Error Type: MISSING_DATA (404)
   Requested ID: 5
   Existing IDs: 1-4 (sequential)
   Pattern: Sequential

💡 Decision: FIX MOCK DATA
   
   Reasoning:
   ✓ ID 5 is next sequential ID after 4
   ✓ Request is valid (userId=1, quantity=2)
   ✓ Code logic is correct
   ✗ Mock data is incomplete
   
🔧 Proposed Fix:
   Target: mock-server/db.json
   Action: Add product ID 5 to products array
   
   Add to products:
   {
     "id": 5,
     "name": "Auto-Product-5",
     "price": 29.99,
     "stock": 100,
     "category": "Test"
   }

💡 Do you want me to apply this fix and retry? (yes/no)
```

---

### Example 2: Validation Error (400)

```
🔄 Retry Loop Active

Attempt 1/3:
❌ Error Detected: HTTP 400 - Validation failed: quantity must be greater than 0

📄 Code Context - Where Error Occurred:

   File: server/src/main/java/com/ns/server/service/OrderValidationService.java:45
   
   ┌────────────────────────────────────────────────────────
   43  │ public void validateOrderItems(List<OrderItemDTO> items) {
   44  │     for (OrderItemDTO item : items) {
   45 ❌│         if (item.getQuantity() == null || item.getQuantity() <= 0) {
   46  │             throw new ValidationException("quantity must be greater than 0");
   47  │         }
   48  │         if (item.getProductId() == null) {
   49  │             throw new ValidationException("productId is required");
   50  │         }
   └────────────────────────────────────────────────────────
   
   💬 This code validates order items before processing. Server correctly
      rejected the request because quantity was 0 (must be positive).

📄 Request Body - Problem Detected:

   {
     "userId": 1,
     "items": [
       {
         "productId": 1,
         "quantity": 0  ❌ ← Validation failed here (must be > 0)
       }
     ]
   }

🔍 Error Analysis:

   Error Type: VALIDATION_ERROR (400)
   Field: quantity
   Current Value: 0
   Constraint: must be > 0

💡 Decision: FIX REQUEST (Validation = Always Client Error)
   
   Reasoning:
   ✓ Server validation is correct
   ✓ Quantity 0 violates business rule
   ✓ Request has invalid value
   ✗ Mock data is not involved
   
🔧 Proposed Fix:
   Target: Request Body
   Action: Change quantity from 0 to 1 (minimum valid value)
   
   Before:
   {
     "items": [{"productId": 1, "quantity": 0}]
   }
   
   After:
   {
     "items": [{"productId": 1, "quantity": 1}]
   }

💡 Do you want me to apply this fix and retry? (yes/no)
```

---

### Example 3: Insufficient Stock (400)

```
🔄 Retry Loop Active

Attempt 1/3:
❌ Error Detected: HTTP 400 - Insufficient stock: available=5, required=10

📄 Code Context - Where Error Occurred:

   File: server/src/main/java/com/ns/server/service/InventoryService.java:62
   
   ┌────────────────────────────────────────────────────────
   60  │     }
   61  │     
   62 ❌│     if (product.getStock() < quantity) {
   63  │         throw new OrderException(
   64  │             "Insufficient stock: available=" + product.getStock() + 
   65  │             ", required=" + quantity
   66  │         );
   67  │     }
   68  │     
   69  │     log.info("Product validated successfully");
   └────────────────────────────────────────────────────────
   
   💬 This code checks if product has sufficient stock. Validation failed
      because current stock (5 units) is less than requested (10 units).

📄 Mock Data - Current Stock Level:

   File: mock-server/db.json
   
   ┌────────────────────────────────────────────────────────
   {
     "id": 1,
     "name": "Product A",
     "price": 29.99,
     "stock": 5,  ❌ ← Only 5 units, need 10
     "category": "Electronics"
   }
   └────────────────────────────────────────────────────────

🔍 Error Analysis:

   Error Type: INSUFFICIENT_STOCK (400)
   Product: ID 1
   Current Stock: 5 units
   Requested: 10 units
   Shortage: 5 units

💡 Decision: FIX MOCK DATA
   
   Reasoning:
   ✓ Requested quantity (10) is reasonable
   ✓ Stock level (5) is too low for testing
   ✓ Request represents valid use case
   ✗ No indication quantity is wrong
   
🔧 Proposed Fix:
   Target: mock-server/db.json
   Action: Increase product 1 stock from 5 to 100
   
   Before:
   {
     "id": 1,
     "stock": 5
   }
   
   After:
   {
     "id": 1,
     "stock": 100  // Increased for testing scenarios
   }

💡 Do you want me to apply this fix and retry? (yes/no)
```

---

## ⚠️ When Code Context Not Available

If logs cannot be read or don't contain stack trace:

```
🔄 Retry Loop Active

Attempt 1/3:
❌ Error Detected: HTTP 404 - Product with id 5 not found

⚠️ Code Context: Not available
   (Application logs not readable or no stack trace found)

🔍 Error Analysis:

   Error Type: MISSING_DATA (404)
   Analysis based on error message and API response.
   
   Requested: Product ID 5
   [Continue with analysis...]
```

---

## 🎯 Implementation Checklist

When implementing error detection:

- [ ] Read logs IMMEDIATELY when error detected
- [ ] Parse stack trace in parallel with error analysis
- [ ] Extract code snippet BEFORE showing analysis
- [ ] Show error location with ❌ marker
- [ ] Add explanation of what code does
- [ ] Show mock data state if relevant
- [ ] THEN proceed with error analysis
- [ ] Propose fix with context
- [ ] Ask user approval

---

## 📊 Timing

```
Old Flow (Wrong):
API fails (0ms) → Show error (10ms) → Analyze (500ms) → 
Show code (1000ms) → Propose fix (1500ms)
└─ User sees error message LONG BEFORE code context

New Flow (Correct):
API fails (0ms) → Read logs (50ms) → Parse trace (100ms) → 
Extract code (200ms) → Show ALL together (250ms)
└─ User sees COMPLETE picture immediately
```

---

## 🎓 Best Practices

### ✅ DO:
- Extract code snippet immediately
- Show code before detailed analysis
- Include mock data state
- Highlight exact error line
- Explain what code does

### ❌ DON'T:
- Wait until analysis to show code
- Show error message alone
- Assume user knows code structure
- Skip code context if available
- Show code without explanation

---

## 🚀 Result

User sees complete error picture immediately:
1. ✅ Error message
2. ✅ Exact code location (with ❌)
3. ✅ Code explanation
4. ✅ Mock data state
5. ✅ Smart analysis
6. ✅ Targeted fix proposal

**All in one cohesive output!** 🎯
