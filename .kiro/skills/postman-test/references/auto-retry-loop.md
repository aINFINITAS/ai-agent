# Auto-Retry Loop

Automatic error detection, fix, and retry logic for API testing.

---

## 🔄 Retry Loop Overview

When API call fails due to fixable issues (missing data, validation errors), automatically:

1. **Detect** the error type
2. **Fix** the issue (update mock data, adjust request)
3. **Retry** the API call
4. **Repeat** up to MAX_RETRIES times

---

## Retry Flow Diagram

```
┌─────────────────────────────────────────────────────────┐
│ Execute API Call                                        │
└─────────────────────┬───────────────────────────────────┘
                      │
                      ▼
              ┌───────────────┐
              │  Success?     │
              └───┬───────┬───┘
                  │       │
              Yes │       │ No
                  │       │
                  ▼       ▼
         ┌────────────┐  ┌──────────────────┐
         │  Return    │  │ Error Analysis   │
         │  Result    │  └────────┬─────────┘
         └────────────┘           │
                                  ▼
                         ┌─────────────────┐
                         │ Is Fixable?     │
                         └────┬──────┬─────┘
                              │      │
                          Yes │      │ No
                              │      │
                              ▼      ▼
                    ┌──────────────┐ ┌─────────────┐
                    │ Apply Fix    │ │ Report Error│
                    └──────┬───────┘ └─────────────┘
                           │
                           ▼
                  ┌─────────────────┐
                  │ Retry Count < 3?│
                  └────┬──────┬─────┘
                       │      │
                   Yes │      │ No
                       │      │
                       ▼      ▼
         ┌────────────────┐  ┌──────────────────┐
         │ Retry API Call │  │ Max Retries      │
         └────────┬───────┘  │ Report Final Err │
                  │          └──────────────────┘
                  │
                  └─────────► (Back to Execute API Call)
```

---

## Configuration

```javascript
const RETRY_CONFIG = {
  MAX_RETRIES: 3,           // Maximum retry attempts
  RETRY_DELAY_MS: 1000,     // Delay between retries (1 second)
  AUTO_FIX_ENABLED: true,   // Enable automatic fixing
  REQUIRE_USER_APPROVAL: true,  // ⚠️ MUST ask user before applying fix
  FIXABLE_ERROR_TYPES: [
    'MISSING_DATA',         // 404 errors, data not found
    'VALIDATION_ERROR',     // 400 errors, invalid data
    'INSUFFICIENT_STOCK',   // Business logic errors
    'MOCK_SERVER_DOWN'      // Mock server issues
  ]
};
```

---

## Fixable Error Types

### 1. MISSING_DATA (404, Data Not Found)

**Error patterns:**
```
- "User with id 1 not found"
- "Product with id 5 not found"
- "Order not found"
- HTTP 404 status
```

**Decision Logic:**

```python
def analyze_missing_data_error(error, request):
    # Extract entity info from error
    entity_type = extract_entity_type(error.message)  # "Product"
    entity_id = extract_entity_id(error.message)      # 5
    
    # Decision: Should we fix request or mock data?
    
    # Option 1: Fix Request (if ID seems invalid)
    if entity_id < 0:
        return FixDecision(
            target="REQUEST",
            reason="Negative ID is invalid",
            fix="Change productId from -5 to 1"
        )
    
    if entity_id > 1000:
        return FixDecision(
            target="REQUEST",
            reason="ID too large, likely a typo",
            fix="Change productId from 9999 to 1"
        )
    
    # Option 2: Fix Mock Data (if ID seems reasonable)
    if 1 <= entity_id <= 100:
        return FixDecision(
            target="MOCK_DATA",
            reason="Valid ID range, data should exist",
            fix=f"Add {entity_type} ID {entity_id} to mock-server/db.json"
        )
    
    # Option 3: Ask User (ambiguous case)
    return FixDecision(
        target="ASK_USER",
        reason="Unclear if request or data is wrong",
        options=[
            f"1. Fix request: Use existing product ID (1-4)",
            f"2. Fix mock data: Add product ID {entity_id}"
        ]
    )
```

**Fix Actions:**

**A. Fix Request:**
```json
// Original request (wrong):
{
  "userId": 1,
  "items": [{"productId": 999, "quantity": 2}]  // ❌ ID too large
}

// Fixed request:
{
  "userId": 1,
  "items": [{"productId": 1, "quantity": 2}]    // ✅ Use valid ID
}
```

**B. Fix Mock Data:**
```json
// Add to mock-server/db.json:
{
  "products": [
    {
      "id": 5,
      "name": "Auto-Generated Product",
      "price": 29.99,
      "stock": 100,
      "category": "Test"
    }
  ]
}
```

**Agent Output:**
```
🔍 Error Analysis:

Error: Product with id 5 not found (404)

📊 Analysis Result:
   Entity: Product
   ID: 5
   Current mock data: Products 1-4 exist
   
💡 Decision: FIX MOCK DATA
   
   Reasoning:
   - ID 5 is in reasonable range (1-100)
   - IDs 1-4 already exist in mock data
   - Likely testing with new product
   - Request structure is valid
   
🔧 Proposed Fix:
   Target: mock-server/db.json
   Action: Add product ID 5
   
   {
     "id": 5,
     "name": "Auto-Product-5",
     "price": 29.99,
     "stock": 100,
     "category": "Test"
   }

💡 Apply this fix? (yes/no)
```

---

### 2. VALIDATION_ERROR (400, Invalid Data)

**Error patterns:**
```
- "Invalid email format"
- "Price must be positive"
- "Quantity must be greater than 0"
- "Required field missing"
- HTTP 400 status
```

**Decision Logic:**

```python
def analyze_validation_error(error, request):
    # Extract validation details
    field_name = extract_field_name(error.message)      # "quantity"
    constraint = extract_constraint(error.message)      # "must be greater than 0"
    current_value = get_field_value(request, field_name)
    
    # Decision: Always fix REQUEST (validation errors are request issues)
    
    if "quantity" in field_name and "greater than 0" in constraint:
        if current_value <= 0:
            return FixDecision(
                target="REQUEST",
                reason="Invalid quantity value in request",
                fix=f"Change quantity from {current_value} to 1"
            )
    
    if "email" in field_name and "invalid format" in constraint:
        return FixDecision(
            target="REQUEST",
            reason="Malformed email in request",
            fix=f"Fix email format: {current_value} → valid@example.com"
        )
    
    if "price" in field_name and "positive" in constraint:
        if current_value <= 0:
            return FixDecision(
                target="REQUEST",
                reason="Negative/zero price in request",
                fix=f"Change price from {current_value} to 29.99"
            )
    
    if "required field" in constraint.lower():
        return FixDecision(
            target="REQUEST",
            reason=f"Missing required field: {field_name}",
            fix=f"Add {field_name} to request body"
        )
    
    return FixDecision(
        target="ASK_USER",
        reason="Unknown validation error",
        message="Please check request body manually"
    )
```

**Fix Actions:**

**Always Fix Request** (validation = client error):

```json
// Original request (invalid):
{
  "userId": 1,
  "items": [
    {"productId": 1, "quantity": 0}     // ❌ quantity must be > 0
  ]
}

// Fixed request:
{
  "userId": 1,
  "items": [
    {"productId": 1, "quantity": 1}     // ✅ Fixed to minimum valid
  ]
}
```

**Agent Output:**
```
🔍 Error Analysis:

Error: Validation failed - quantity must be greater than 0 (400)

📊 Analysis Result:
   Field: quantity
   Current Value: 0
   Constraint: must be greater than 0
   Violation: Request has invalid value
   
💡 Decision: FIX REQUEST
   
   Reasoning:
   - Validation errors = client-side issue
   - Mock data is likely correct
   - Request body has invalid value
   - Server correctly rejected bad data
   
🔧 Proposed Fix:
   Target: Request Body
   Action: Change quantity from 0 to 1
   
   Before:
   {
     "items": [{"productId": 1, "quantity": 0}]
   }
   
   After:
   {
     "items": [{"productId": 1, "quantity": 1}]
   }

💡 Apply this fix? (yes/no)
```

---

### 3. INSUFFICIENT_STOCK

**Error patterns:**
```
- "Insufficient stock: available=5, required=10"
- "Out of stock"
- "Stock quantity exceeded"
```

**Decision Logic:**

```python
def analyze_insufficient_stock_error(error, request):
    # Extract stock info
    available = extract_available_stock(error.message)    # 5
    required = extract_required_quantity(request)         # 10
    product_id = extract_product_id(request)              # 1
    
    # Decision: Should we fix request or mock data?
    
    # Option 1: Fix Request (if requested quantity is unreasonably high)
    if required > 100:
        return FixDecision(
            target="REQUEST",
            reason=f"Requested quantity ({required}) is unusually high",
            fix=f"Reduce quantity from {required} to {available or 10}"
        )
    
    # Option 2: Fix Mock Data (if request is reasonable)
    if required <= 100:
        new_stock = max(required + 50, 100)  # Add buffer
        return FixDecision(
            target="MOCK_DATA",
            reason=f"Requested quantity ({required}) is reasonable, increase stock",
            fix=f"Update product {product_id} stock from {available} to {new_stock}"
        )
    
    # Option 3: Ask User
    return FixDecision(
        target="ASK_USER",
        reason="Unclear if quantity or stock is wrong",
        options=[
            f"1. Fix request: Reduce quantity to {available}",
            f"2. Fix mock data: Increase stock to {required + 50}"
        ]
    )
```

**Fix Actions:**

**A. Fix Request** (quantity too high):
```json
// Original request (unreasonable):
{
  "userId": 1,
  "items": [{"productId": 1, "quantity": 500}]  // ❌ Way too high
}

// Fixed request:
{
  "userId": 1,
  "items": [{"productId": 1, "quantity": 10}]   // ✅ Reasonable
}
```

**B. Fix Mock Data** (reasonable request):
```json
// Original mock data:
{
  "id": 1,
  "name": "Product A",
  "stock": 5      // ❌ Too low
}

// Fixed mock data:
{
  "id": 1,
  "name": "Product A", 
  "stock": 100    // ✅ Sufficient
}
```

**Agent Output:**
```
🔍 Error Analysis:

Error: Insufficient stock - available: 5, required: 10

📊 Analysis Result:
   Product ID: 1
   Current Stock: 5
   Requested Quantity: 10
   Shortage: 5 units
   
💡 Decision: FIX MOCK DATA
   
   Reasoning:
   - Requested quantity (10) is reasonable
   - Current stock (5) is unusually low for testing
   - Better to have sufficient test data
   - Request represents valid use case
   
🔧 Proposed Fix:
   Target: mock-server/db.json
   Action: Update product 1 stock from 5 to 100
   
   Before:
   {
     "id": 1,
     "stock": 5
   }
   
   After:
   {
     "id": 1,
     "stock": 100    // Added buffer for testing
   }

💡 Apply this fix? (yes/no)
```

**Alternative (if quantity is unreasonable):**
```
🔍 Error Analysis:

Error: Insufficient stock - available: 50, required: 500

📊 Analysis Result:
   Product ID: 1
   Current Stock: 50
   Requested Quantity: 500
   Issue: Quantity unusually high
   
💡 Decision: FIX REQUEST
   
   Reasoning:
   - Requested quantity (500) is unusually high
   - Current stock (50) is reasonable
   - Likely a typo or test error
   - Reduce to reasonable amount
   
🔧 Proposed Fix:
   Target: Request Body
   Action: Reduce quantity from 500 to 50
   
   Before:
   {
     "items": [{"productId": 1, "quantity": 500}]
   }
   
   After:
   {
     "items": [{"productId": 1, "quantity": 50}]
   }

💡 Apply this fix? (yes/no)
```

---

### 4. MOCK_SERVER_DOWN

**Error patterns:**
```
- "Connection refused: localhost:18083"
- "Failed to connect"
- curl error (7)
```

**Auto-fix actions:**
- Start mock server (if possible)
- Wait and retry
- Suggest manual server start

**Example:**
```bash
# Detect: Connection refused on port 18083
# Fix: Start mock server
cd mock-server
npm run start:middlewares

# Wait: 2 seconds for server to start
# Retry: Call API again
```

---

## Non-Fixable Errors

These errors should NOT trigger auto-retry:

- **500 Internal Server Error** (Server logic error)
- **401/403 Unauthorized/Forbidden** (Auth issues)
- **Network timeout** (Server too slow)
- **Syntax errors** (Invalid JSON, malformed request)
- **Unknown errors** (Cannot determine cause)

For these, report error and stop.

---

## 🎯 Decision Matrix: Request vs Mock Data

### Quick Reference Table

| Error Type | Scenario | Decision | Fix Target | Reasoning |
|------------|----------|----------|------------|-----------|
| **404 Not Found** | ID < 0 or > 1000 | FIX REQUEST | Change to valid ID | Invalid ID range |
| **404 Not Found** | ID 1-100, reasonable | FIX MOCK DATA | Add entity to mock | Valid ID, data missing |
| **404 Not Found** | Ambiguous ID range | ASK USER | User decides | Unclear intent |
| **400 Validation** | Any validation error | FIX REQUEST | Fix request body | Always client error |
| **Insufficient Stock** | Quantity > 100 | FIX REQUEST | Reduce quantity | Unreasonable amount |
| **Insufficient Stock** | Quantity ≤ 100 | FIX MOCK DATA | Increase stock | Reasonable request |
| **Insufficient Stock** | Borderline case | ASK USER | User decides | Ambiguous |

---

### Decision Algorithm

```python
def decide_fix_target(error_type, error, request, context):
    """
    Intelligent decision: Should we fix request or mock data?
    
    Returns:
        FixDecision with target (REQUEST/MOCK_DATA/ASK_USER)
    """
    
    if error_type == "MISSING_DATA":
        # Extract entity ID
        entity_id = extract_entity_id(error.message)
        
        # Check ID validity
        if entity_id < 0:
            return fix_request("Negative ID is invalid")
        
        if entity_id > 1000:
            return fix_request("ID too large, likely a typo")
        
        # Check existing data range
        existing_ids = get_existing_entity_ids(context.mock_data)
        
        if entity_id in range_of(existing_ids):
            # ID is within existing range but missing
            return fix_mock_data(f"ID {entity_id} should exist")
        
        if entity_id == max(existing_ids) + 1:
            # Next sequential ID
            return fix_mock_data(f"ID {entity_id} is next in sequence")
        
        # Ambiguous case
        return ask_user([
            f"Fix request: Use existing ID (1-{max(existing_ids)})",
            f"Fix mock data: Add entity ID {entity_id}"
        ])
    
    elif error_type == "VALIDATION_ERROR":
        # Validation errors are ALWAYS request issues
        return fix_request("Validation = client-side error")
    
    elif error_type == "INSUFFICIENT_STOCK":
        # Extract quantities
        available = extract_available_stock(error.message)
        required = extract_required_quantity(request)
        
        # Check if request is reasonable
        if required > 100:
            # Unreasonably high
            return fix_request(f"Quantity {required} is too high")
        
        if available == 0:
            # Out of stock entirely
            return fix_mock_data("Product should have stock")
        
        if required <= available * 2:
            # Request is close to current stock
            return fix_mock_data(f"Increase stock to support testing")
        
        # Ambiguous
        return ask_user([
            f"Fix request: Reduce to {available}",
            f"Fix mock data: Increase to {required + 50}"
        ])
    
    elif error_type == "MOCK_SERVER_DOWN":
        # Infrastructure issue
        return fix_infrastructure("Restart mock server")
    
    else:
        # Unknown error type
        return ask_user(["Manual investigation required"])


def fix_request(reason):
    return FixDecision(target="REQUEST", reason=reason)

def fix_mock_data(reason):
    return FixDecision(target="MOCK_DATA", reason=reason)

def fix_infrastructure(reason):
    return FixDecision(target="INFRASTRUCTURE", reason=reason)

def ask_user(options):
    return FixDecision(target="ASK_USER", options=options)
```

---

### Context-Aware Analysis

**Agent should consider:**

1. **Existing Mock Data**
   - What IDs already exist?
   - What's the ID range? (1-4, 1-10, 1-100?)
   - Are IDs sequential or random?

2. **Request Patterns**
   - Is this ID within expected range?
   - Is the quantity reasonable?
   - Does the data format match schema?

3. **Error Message Details**
   - What exactly failed?
   - Which field caused the error?
   - What constraint was violated?

4. **Business Logic**
   - Is this a valid use case?
   - Should this data exist?
   - Is the request reasonable for the domain?

**Example Analysis:**

```
📊 Context Analysis:

Mock Data Status:
├─ Products: IDs 1-4 exist
├─ Users: IDs 1-10 exist  
└─ Orders: IDs 1-50 exist

Request:
{
  "userId": 1,        // ✅ Exists (1-10 range)
  "items": [
    {
      "productId": 5, // ❌ Missing (1-4 range)
      "quantity": 2   // ✅ Reasonable
    }
  ]
}

Error: Product with id 5 not found

Decision Analysis:
├─ User ID 1: Valid (exists in mock)
├─ Product ID 5: Next sequential ID after 4
├─ Quantity 2: Reasonable amount
└─ Likely testing with new product

💡 Decision: FIX MOCK DATA
   Add Product ID 5 (next in sequence)
```

---

## Implementation Logic

### Pseudo-code

```python
def execute_api_with_retry(request, max_retries=3):
    retry_count = 0
    last_error = None
    
    while retry_count < max_retries:
        # Execute API call
        result = execute_api_call(request)
        
        # Success - return result
        if result.is_success():
            if retry_count > 0:
                log(f"✅ Success after {retry_count} retries")
            return result
        
        # Failure - analyze error
        error_type = detect_error_type(result)
        
        # Non-fixable error - stop immediately
        if not is_fixable(error_type):
            return result
        
        # Fixable error - propose fix
        log(f"� Attempt {retry_count + 1}/{max_retries}: Detected {error_type}")
        
        # Generate fix proposal
        fix_proposal = generate_fix_proposal(error_type, result, request)
        
        # ⚠️ ASK USER FOR APPROVAL
        log(f"\n🔧 Proposed Fix:\n{fix_proposal.description}\n")
        log(f"💡 Do you want me to apply this fix and retry? (yes/no)")
        
        user_approval = wait_for_user_response()
        
        if user_approval.lower() not in ['yes', 'y', 'ok', 'apply', 'fix']:
            log(f"❌ User declined fix. Stopping retry loop.")
            return result
        
        # Apply fix with user approval
        log(f"✅ Applying fix...")
        fix_result = apply_fix(error_type, result, request)
        
        if not fix_result.success:
            log(f"❌ Failed to apply fix: {fix_result.reason}")
            return result
        
        # Update request with fixed data (if needed)
        request = fix_result.updated_request
        
        # Increment retry counter
        retry_count += 1
        last_error = result
        
        # Wait before retry
        wait(RETRY_DELAY_MS)
        
        log(f"🔄 Retrying ({retry_count}/{max_retries})...")
    
    # Max retries reached
    log(f"❌ Max retries ({max_retries}) reached. Last error:")
    return last_error
```

---

## Apply Fix Logic

### Fix for MISSING_DATA

```python
def fix_missing_data(error, request):
    # Parse error message
    # Example: "Product with id 5 not found"
    entity_type = extract_entity_type(error.message)  # "Product"
    entity_id = extract_entity_id(error.message)      # 5
    
    # Generate mock data
    mock_data = generate_mock_entity(entity_type, entity_id)
    
    # Add to mock-server/db.json
    db_file = "mock-server/db.json"
    db = read_json(db_file)
    
    entity_key = entity_type.lower() + "s"  # "products"
    if entity_key not in db:
        db[entity_key] = []
    
    # Check if already exists
    exists = any(item["id"] == entity_id for item in db[entity_key])
    if not exists:
        db[entity_key].append(mock_data)
        write_json(db_file, db)
        log(f"✅ Added {entity_type} ID {entity_id} to mock data")
        return FixResult(success=True, updated_request=request)
    
    return FixResult(success=False, reason="Data already exists")
```

---

### Fix for VALIDATION_ERROR

```python
def fix_validation_error(error, request):
    # Parse validation error
    # Example: "quantity must be greater than 0"
    field_name = extract_field_name(error.message)    # "quantity"
    constraint = extract_constraint(error.message)    # "greater than 0"
    
    # Fix request body
    body = request.body
    
    if field_name == "quantity" and "greater than" in constraint:
        # Find and fix quantity field
        for item in body.get("items", []):
            if item.get("quantity", 0) <= 0:
                item["quantity"] = 1  # Set to minimum valid value
        
        log(f"✅ Fixed {field_name} in request body")
        return FixResult(success=True, updated_request=request)
    
    # Add more validation fix rules here...
    
    return FixResult(success=False, reason="Unknown validation error")
```

---

### Fix for INSUFFICIENT_STOCK

```python
def fix_insufficient_stock(error, request):
    # Parse error message
    # Example: "Insufficient stock: available=5, required=10"
    product_id = extract_product_id_from_request(request)
    required = extract_required_quantity(error.message)  # 10
    
    # Update mock data
    db_file = "mock-server/db.json"
    db = read_json(db_file)
    
    for product in db.get("products", []):
        if product["id"] == product_id:
            old_stock = product["stock"]
            product["stock"] = max(required + 50, 100)  # Add buffer
            write_json(db_file, db)
            log(f"✅ Updated product {product_id} stock: {old_stock} → {product['stock']}")
            return FixResult(success=True, updated_request=request)
    
    return FixResult(success=False, reason="Product not found in mock data")
```

---

## Agent Response Format

### During Retry (with User Approval)

```
🔄 Retry Loop Active

Attempt 1/3:
❌ Error: Product with id 5 not found (404)

� Analysis: Fixable error detected (MISSING_DATA)

�🔧 Proposed Fix:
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

**User responds:** "yes"

```
✅ Applying fix...
✅ Added product ID 5 to mock-server/db.json
🔄 Retrying API call...

Attempt 2/3:
✅ Success: 201 Created

───────────────────────────────────────────────────────

✅ Final Result (after 1 retry with user-approved fix):

Status: 201 Created
Response Time: 523ms

Response Body:
{
  "orderId": "ORDER-1234567890",
  "status": "PENDING",
  "total": 29.99
}

📋 Execution Trace:
[Success trace - see trace-rules.md]

✅ Test Passed: Order created successfully
💡 Note: Fix was applied with user approval
```

---

### User Declines Fix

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
     "stock": 100
   }

💡 Do you want me to apply this fix and retry? (yes/no)
```

**User responds:** "no"

```
❌ User declined fix. Stopping retry loop.

───────────────────────────────────────────────────────

❌ Final Result: Test Failed

Status: 404 Not Found

Error Response:
{
  "error": "Product with id 5 not found"
}

📋 Execution Trace:
[Error trace - see trace-rules.md]

❌ Error Summary:
   
   Root Cause: Product ID 5 doesn't exist in mock data
   
💡 Manual Fix Available:
   If you change your mind, you can:
   1. Add product to mock-server/db.json manually
   2. Run the test again
   
   Or ask me to apply the fix: "Apply the fix now"
```

---

### Max Retries Reached (with User Approvals)

```
🔄 Retry Loop Active

Attempt 1/3:
❌ Error: Product with id 5 not found (404)

🔧 Proposed Fix: Add product ID 5
💡 Apply fix? (yes/no)
```
**User:** "yes"

```
✅ Applied fix
🔄 Retrying...

Attempt 2/3:
❌ Error: Product with id 5 not found (404)

🔧 Proposed Fix: Reload mock server
💡 Apply fix? (yes/no)
```
**User:** "yes"

```
⚠️ Mock server reload attempted
🔄 Retrying...

Attempt 3/3:
❌ Error: Product with id 5 not found (404)
❌ Max retries (3) reached

───────────────────────────────────────────────────────

❌ Final Result: Test Failed

Status: 404 Not Found
Retry Attempts: 3 (all with user approval)

Last Error:
Product with id 5 not found

📋 Execution Trace:
[Error trace - see trace-rules.md]

❌ Error Summary:
   
   Root Cause: Product data not syncing with mock server
   
💡 Manual Action Required:
   1. Restart mock server manually:
      cd mock-server
      npm run start:middlewares
   
   2. Verify mock data:
      type mock-server\db.json
   
   3. Retry the test
```

---

## Enable/Disable Auto-Retry

### Enable (Default)

Agent automatically detects errors and proposes fixes, but **ALWAYS asks for user approval** before applying.

### Disable

User can disable auto-retry entirely:

```
User: "Test API này nhưng đừng retry"
or
User: "Disable auto-retry"
or
User: "Run once, no retry"
```

Agent will execute once and report errors without proposing fixes.

---

## User Approval Modes

### Mode 1: Ask for Each Fix (Default - Recommended)

**Behavior:** Agent asks user approval before each fix

```
❌ Error detected
🔧 Proposed fix: [details]
💡 Apply this fix? (yes/no)
```

**When to use:** 
- Default mode for safety
- When testing in shared environments
- When mock data is critical

### Mode 2: Auto-Approve All Fixes

**⚠️ Use with caution!**

User can enable auto-approve mode:

```
User: "Auto-approve all fixes"
User: "Apply fixes automatically"
User: "Yes to all fixes"
```

**Behavior:** Agent applies all proposed fixes without asking

```
❌ Error detected: Product ID 5 not found
🔧 Auto-applying fix: Adding product to mock data...
✅ Fix applied (auto-approved)
🔄 Retrying...
```

**When to use:**
- Local development environment only
- Testing with disposable mock data
- Rapid iteration during development

**⚠️ Warning:** This mode modifies files without confirmation. Only use in safe environments.

### Mode 3: Dry-Run Mode

User can preview fixes without applying:

```
User: "Test but show fixes only, don't apply"
User: "Dry-run mode"
User: "Preview fixes"
```

**Behavior:** Agent proposes fixes but never applies them

```
❌ Error detected: Product ID 5 not found

🔧 Proposed Fix (DRY-RUN):
   Would add to mock-server/db.json:
   {
     "id": 5,
     "name": "Auto-Product-5",
     "price": 29.99,
     "stock": 100
   }

ℹ️ Dry-run mode: Fix not applied
❌ Test failed (as expected in dry-run)

💡 To apply this fix, run: "Apply the fix" or re-run without dry-run
```

**When to use:**
- Understanding what fixes would be needed
- Documentation purposes
- Learning the system behavior

---

## Retry Statistics

Track and report retry statistics:

```
📊 Retry Statistics:

Total API Calls: 5
├─ First Try Success: 3 (60%)
├─ Success After Retry: 1 (20%)
│  ├─ Retry 1: 1
│  └─ Retry 2: 0
└─ Failed After Retries: 1 (20%)

Common Fixes Applied:
├─ Missing Data: 1
├─ Validation Error: 0
└─ Insufficient Stock: 0

Average Retries per Call: 0.4
```

---

## Best Practices

### When to Use Auto-Retry

✅ **Good use cases:**
- Testing with mock data (easy to fix)
- Development/testing environment
- Known fixable issues (404, validation)
- Iterative API development

❌ **Avoid auto-retry for:**
- Production environments
- Integration tests with real data
- Performance/load testing
- Security testing

### Retry Limits

- **Max retries: 3** (reasonable limit)
- **Delay: 1 second** (give systems time to update)
- **Timeout per request: 30 seconds** (prevent hanging)

### User Control

Always give user control:
- **Ask for approval before applying fixes** (default)
- Show what fix is being applied
- Allow disabling auto-retry
- Report all retry attempts
- Stop on non-fixable errors

---

## ⚠️ Safety & Security Considerations

### File Modifications

Auto-fix may modify files. Agent must:

1. **Always show file changes** before applying
2. **Ask for user approval** (unless auto-approve mode)
3. **Show file path** being modified
4. **Validate file exists** before modifying
5. **Backup original** if possible (optional)

**Example safe modification:**
```
🔧 Proposed Fix:
   File: mock-server/db.json
   Action: Add new entry to "products" array
   
   Changes:
   + {
   +   "id": 5,
   +   "name": "Product 5",
   +   "price": 29.99,
   +   "stock": 100
   + }
   
💡 This will modify mock-server/db.json. Apply? (yes/no)
```

### Never Auto-Fix These

**🚫 Agent MUST NOT auto-fix:**

1. **Production data** (production databases, live APIs)
2. **Authentication/Authorization** (tokens, credentials, API keys)
3. **Security configs** (CORS, firewalls, SSL settings)
4. **Source code** (Java/JavaScript/etc. files)
5. **Database schema** (ALTER TABLE, CREATE TABLE)
6. **Environment variables** (.env files with real credentials)
7. **Docker/Infrastructure** (docker-compose.yml, Kubernetes configs)

**Instead:** Provide manual fix instructions only

### Safe Auto-Fix Targets

**✅ Agent CAN auto-fix:**

1. **Mock data files** (db.json, test-data.json)
2. **Test configuration** (test-specific settings)
3. **Request parameters** (fix validation in API call body)
4. **Local test databases** (H2 in-memory, test SQLite)
5. **Development servers** (restart local mock servers)

### Permission Checks

Before applying fix, agent should:

```python
def is_safe_to_modify(file_path):
    # Check 1: Is it a mock/test data file?
    if not is_mock_or_test_file(file_path):
        return False, "Not a mock/test file"
    
    # Check 2: Is it in a safe directory?
    safe_dirs = ["mock-server", "mocks", "test-data", "fixtures"]
    if not any(dir in file_path for dir in safe_dirs):
        return False, "Not in safe directory"
    
    # Check 3: Is it a safe file type?
    safe_extensions = [".json", ".yaml", ".yml"]
    if not any(file_path.endswith(ext) for ext in safe_extensions):
        return False, "Not a safe file type"
    
    # Check 4: Does file exist and is writable?
    if not os.path.exists(file_path) or not os.access(file_path, os.W_OK):
        return False, "File doesn't exist or not writable"
    
    return True, "Safe to modify"
```

### Audit Trail

Keep track of all auto-fixes:

```
📋 Auto-Fix Audit Log:

Test Session: 2026-06-13 10:30:00

Fix #1:
├─ Time: 10:30:15
├─ Error: Product ID 5 not found (404)
├─ Fix Applied: Added product to mock-server/db.json
├─ User Approval: Yes
└─ Result: Success on retry

Fix #2:
├─ Time: 10:32:45
├─ Error: Insufficient stock for product 1
├─ Fix Applied: Updated stock from 5 to 100
├─ User Approval: Yes
└─ Result: Success on retry

Total Fixes: 2
Success Rate: 100%
```

---

## Integration with Main Skill

Update `SKILL.md` to include retry loop:

```markdown
## 🎯 Test Process Overview

1. Pre-flight Check
2. Configuration Discovery
3. Generate Curl
4. Provide Postman Import
5. Execute API Call
6. **Auto-Retry Loop (if fails)** ← NEW
   - Detect error type
   - Apply fix (if possible)
   - Retry up to 3 times
7. Read Logs
8. Trace Execution
9. Report Results
```

---

## Example Usage

### User Request

```
User: "Test tạo order với userId=1, productId=5, quantity=2"
```

### Agent Response (with auto-retry)

```
✅ Pre-flight: Server running on port 8082
✅ Generated curl command
✅ Provided Postman import

🔄 Executing API call...

Attempt 1/3:
❌ Error: Product with id 5 not found (404)

🔧 Auto-fix: Adding product ID 5 to mock data...
✅ Added: Product ID 5 (name: "Auto-Product-5", price: 29.99, stock: 100)

🔄 Retrying...

Attempt 2/3:
✅ Success: 201 Created

───────────────────────────────────────────────────────

✅ API Test Results (after 1 retry)

Status: 201 Created
Response Time: 523ms

Response Body:
{
  "orderId": "ORDER-1718234567890",
  "status": "PENDING",
  "userId": 1,
  "items": [
    {"productId": 5, "quantity": 2, "price": 29.99}
  ],
  "total": 59.98,
  "createdAt": "2026-06-13T10:30:00Z"
}

📋 Execution Trace:
✅ [1] OrderController.placeOrder():45
✅ [2] OrderValidationService.validateUser():23
✅ [3] InventoryService.validateProduct():55
✅ [4] PricingService.calculateTotal():42
✅ [5] OrderService.createOrder():78

✅ Test Passed: Order created successfully
💡 Note: Auto-fix was applied (added missing product data)
```

---

## Summary

Auto-retry loop provides:

✅ **Automatic error recovery** for common issues
✅ **Intelligent fix suggestions** and application
✅ **Reduced manual intervention** in testing
✅ **Clear retry tracking** and reporting
✅ **User control** with enable/disable option
✅ **Smart decision-making** between request vs mock data fixes

This makes API testing more robust and developer-friendly! 🚀

---

## 📚 Real-World Examples

### Example 1: Missing Data (Sequential ID)

**Scenario:**
```bash
# Existing mock data
Products: 1, 2, 3, 4

# Request
POST /api/orders
{
  "userId": 1,
  "items": [{"productId": 5, "quantity": 2}]
}

# Error
404: Product with id 5 not found
```

**AI Analysis:**
```
🔍 Analyzing Error...

Context:
├─ Existing products: 1, 2, 3, 4
├─ Requested product: 5
└─ Pattern: Sequential IDs

💡 Decision: FIX MOCK DATA

Reasoning:
✓ ID 5 is next sequential number
✓ User likely testing with new product
✓ Request structure is valid
✗ No indication request is wrong

🔧 Proposed Fix:
   Target: mock-server/db.json
   Action: Add Product ID 5
```

---

### Example 2: Missing Data (Invalid ID)

**Scenario:**
```bash
# Existing mock data
Products: 1, 2, 3, 4

# Request
POST /api/orders
{
  "userId": 1,
  "items": [{"productId": 999, "quantity": 2}]
}

# Error
404: Product with id 999 not found
```

**AI Analysis:**
```
🔍 Analyzing Error...

Context:
├─ Existing products: 1, 2, 3, 4 (sequential)
├─ Requested product: 999
└─ Gap: ID jumped from 4 to 999

💡 Decision: FIX REQUEST

Reasoning:
✓ ID 999 is way outside existing range
✓ Likely a typo or copy-paste error
✓ No business reason for ID 999
✗ Creating ID 999 would break pattern

🔧 Proposed Fix:
   Target: Request Body
   Action: Change productId from 999 to 1 (use existing)
   
   Before: {"productId": 999, "quantity": 2}
   After:  {"productId": 1, "quantity": 2}
```

---

### Example 3: Insufficient Stock (Reasonable Request)

**Scenario:**
```bash
# Existing mock data
{
  "id": 1,
  "name": "Product A",
  "stock": 5
}

# Request
POST /api/orders
{
  "userId": 1,
  "items": [{"productId": 1, "quantity": 10}]
}

# Error
400: Insufficient stock - available: 5, required: 10
```

**AI Analysis:**
```
🔍 Analyzing Error...

Context:
├─ Product stock: 5
├─ Requested quantity: 10
└─ Shortage: 5 units

💡 Decision: FIX MOCK DATA

Reasoning:
✓ Quantity 10 is reasonable for testing
✓ Stock of 5 is too low for comprehensive tests
✓ Request represents valid use case
✗ No indication quantity is wrong

🔧 Proposed Fix:
   Target: mock-server/db.json
   Action: Increase stock from 5 to 100
   
   Before: {"id": 1, "stock": 5}
   After:  {"id": 1, "stock": 100}
   
   Note: Added buffer for multiple test scenarios
```

---

### Example 4: Insufficient Stock (Unreasonable Request)

**Scenario:**
```bash
# Existing mock data
{
  "id": 1,
  "name": "Product A",
  "stock": 50
}

# Request
POST /api/orders
{
  "userId": 1,
  "items": [{"productId": 1, "quantity": 1000}]
}

# Error
400: Insufficient stock - available: 50, required: 1000
```

**AI Analysis:**
```
🔍 Analyzing Error...

Context:
├─ Product stock: 50 (reasonable)
├─ Requested quantity: 1000 (very high)
└─ Ratio: 20x current stock

💡 Decision: FIX REQUEST

Reasoning:
✓ Quantity 1000 is unusually high
✓ Stock of 50 is reasonable level
✓ Likely a typo (extra zero?)
✗ Creating stock of 1000+ is unrealistic

🔧 Proposed Fix:
   Target: Request Body
   Action: Reduce quantity from 1000 to 50
   
   Before: {"productId": 1, "quantity": 1000}
   After:  {"productId": 1, "quantity": 50}
   
   Note: Reduced to available stock level
```

---

### Example 5: Validation Error (Always Fix Request)

**Scenario:**
```bash
# Request
POST /api/orders
{
  "userId": 1,
  "items": [{"productId": 1, "quantity": 0}]
}

# Error
400: Validation failed - quantity must be greater than 0
```

**AI Analysis:**
```
🔍 Analyzing Error...

Context:
├─ Field: quantity
├─ Current value: 0
└─ Constraint: must be > 0

💡 Decision: FIX REQUEST (Validation = Always Client Error)

Reasoning:
✓ Server validation is correct
✓ Quantity 0 is invalid business logic
✓ Request has wrong value
✗ Mock data is not involved

🔧 Proposed Fix:
   Target: Request Body
   Action: Change quantity from 0 to 1
   
   Before: {"quantity": 0}
   After:  {"quantity": 1}
```

---

### Example 6: Ambiguous Case (Ask User)

**Scenario:**
```bash
# Existing mock data
Products: 1, 2, 3, 10, 15, 20 (non-sequential)

# Request
POST /api/orders
{
  "userId": 1,
  "items": [{"productId": 7, "quantity": 2}]
}

# Error
404: Product with id 7 not found
```

**AI Analysis:**
```
🔍 Analyzing Error...

Context:
├─ Existing products: 1, 2, 3, 10, 15, 20
├─ Requested product: 7
└─ Pattern: Non-sequential (gaps exist)

💡 Decision: ASK USER (Ambiguous)

Reasoning:
✓ ID 7 is within overall range (1-20)
✓ But pattern is non-sequential
? Could be new product OR typo
? Unclear if 7 should exist

❓ What would you like to do?

Option 1: Fix Request
   Use existing product ID: 1, 2, 3, 10, 15, or 20
   → "Change productId to [which ID?]"

Option 2: Fix Mock Data  
   Add Product ID 7 to mock data
   → "Add product 7 to mock-server/db.json"

Option 3: Cancel
   Stop retry loop and investigate manually

💬 Please choose: 1, 2, or 3
```

---
