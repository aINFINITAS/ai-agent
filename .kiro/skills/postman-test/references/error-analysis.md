# Error Analysis Guide

Complete guide for analyzing API errors and deciding between fixing request vs mock data.

---

## 🎯 Core Principle

**When an API test fails, AI must intelligently decide:**

1. **Fix REQUEST** - The test input is wrong
2. **Fix MOCK DATA** - The test data is missing/insufficient  
3. **ASK USER** - Ambiguous, need human decision

---

## 📊 Analysis Framework

### Step 1: Extract Error Information

```python
def extract_error_info(error, request):
    return {
        'http_status': error.status_code,          # 400, 404, etc.
        'error_message': error.message,             # Full error text
        'error_type': classify_error(error),        # MISSING_DATA, VALIDATION, etc.
        'request_body': request.body,               # What was sent
        'request_params': request.params,           # URL params
        'request_headers': request.headers          # Headers
    }
```

---

### Step 2: Classify Error Type

```python
def classify_error(error):
    status = error.status_code
    message = error.message.lower()
    
    # 404 = Missing data
    if status == 404:
        return "MISSING_DATA"
    
    # 400 with validation keywords
    if status == 400:
        validation_keywords = [
            "validation", "invalid", "must be", 
            "required", "format", "constraint"
        ]
        if any(kw in message for kw in validation_keywords):
            return "VALIDATION_ERROR"
        
        # Stock-related 400
        stock_keywords = ["stock", "insufficient", "out of stock"]
        if any(kw in message for kw in stock_keywords):
            return "INSUFFICIENT_STOCK"
    
    # 500 = Server error (not fixable)
    if status >= 500:
        return "SERVER_ERROR"
    
    # 401/403 = Auth error (not fixable)
    if status in [401, 403]:
        return "AUTH_ERROR"
    
    return "UNKNOWN"
```

---

### Step 3: Gather Context

```python
def gather_context(mock_data_path, entity_type):
    """
    Read mock data to understand current state
    """
    mock_data = read_json(mock_data_path)
    
    entities = mock_data.get(entity_type.lower() + 's', [])
    
    return {
        'existing_ids': [e['id'] for e in entities],
        'id_range': {
            'min': min(ids) if ids else None,
            'max': max(ids) if ids else None
        },
        'is_sequential': is_sequential(ids),
        'count': len(entities),
        'sample': entities[0] if entities else None
    }


def is_sequential(ids):
    """Check if IDs are sequential (1,2,3,4) vs random (1,5,12,20)"""
    if len(ids) < 2:
        return True
    
    sorted_ids = sorted(ids)
    gaps = [sorted_ids[i+1] - sorted_ids[i] for i in range(len(sorted_ids)-1)]
    
    # Sequential if all gaps are 1
    return all(gap == 1 for gap in gaps)
```

---

### Step 4: Make Decision

```python
def decide_fix_target(error_info, context, request):
    """
    Core decision logic
    """
    error_type = error_info['error_type']
    
    if error_type == "MISSING_DATA":
        return decide_missing_data(error_info, context, request)
    
    elif error_type == "VALIDATION_ERROR":
        return decide_validation(error_info, context, request)
    
    elif error_type == "INSUFFICIENT_STOCK":
        return decide_stock(error_info, context, request)
    
    elif error_type in ["SERVER_ERROR", "AUTH_ERROR"]:
        return {
            'target': 'NOT_FIXABLE',
            'reason': 'Server-side or auth issue - manual intervention required'
        }
    
    else:
        return {
            'target': 'ASK_USER',
            'reason': 'Unknown error type - need human analysis'
        }
```

---

## 🔍 Decision Functions

### Missing Data Decision

```python
def decide_missing_data(error_info, context, request):
    """
    404 Not Found - Should we fix request or add mock data?
    """
    # Extract requested ID
    requested_id = extract_entity_id(error_info['error_message'])
    
    # No existing data - definitely add mock data
    if not context['existing_ids']:
        return {
            'target': 'MOCK_DATA',
            'reason': 'No mock data exists yet',
            'action': f'Create initial mock data with ID {requested_id}'
        }
    
    # Invalid ID (negative, zero)
    if requested_id <= 0:
        return {
            'target': 'REQUEST',
            'reason': 'Invalid ID (must be positive)',
            'action': f'Change ID from {requested_id} to 1'
        }
    
    # ID way outside existing range (e.g., 999 when max is 10)
    if requested_id > context['id_range']['max'] * 10:
        return {
            'target': 'REQUEST',
            'reason': f'ID {requested_id} is way outside existing range (1-{context["id_range"]["max"]})',
            'action': f'Change to existing ID or reasonable new ID'
        }
    
    # Sequential IDs and requested is next in sequence
    if context['is_sequential']:
        next_id = context['id_range']['max'] + 1
        if requested_id == next_id:
            return {
                'target': 'MOCK_DATA',
                'reason': f'ID {requested_id} is next sequential ID',
                'action': f'Add entity with ID {requested_id}'
            }
    
    # ID is within or near existing range
    if requested_id <= context['id_range']['max'] * 2:
        return {
            'target': 'MOCK_DATA',
            'reason': f'ID {requested_id} is within reasonable range',
            'action': f'Add entity with ID {requested_id}'
        }
    
    # Ambiguous case
    return {
        'target': 'ASK_USER',
        'reason': 'Unclear if ID is valid or typo',
        'options': [
            f'1. Fix request: Use existing ID (1-{context["id_range"]["max"]})',
            f'2. Fix mock data: Add entity with ID {requested_id}'
        ]
    }
```

---

### Validation Error Decision

```python
def decide_validation(error_info, context, request):
    """
    400 Validation - ALWAYS fix request (client-side error)
    """
    message = error_info['error_message']
    
    # Extract field and constraint
    field = extract_field_name(message)
    constraint = extract_constraint(message)
    
    return {
        'target': 'REQUEST',
        'reason': 'Validation errors are always client-side issues',
        'action': f'Fix {field} to satisfy: {constraint}',
        'explanation': 'Server correctly rejected invalid data'
    }
```

---

### Insufficient Stock Decision

```python
def decide_stock(error_info, context, request):
    """
    Stock error - Check if quantity is reasonable
    """
    available = extract_available_stock(error_info['error_message'])
    required = extract_required_quantity(request)
    product_id = extract_product_id(request)
    
    # No stock at all - definitely fix mock data
    if available == 0:
        return {
            'target': 'MOCK_DATA',
            'reason': 'Product has zero stock',
            'action': f'Set stock to 100 for testing'
        }
    
    # Unreasonably high quantity (>100)
    if required > 100:
        return {
            'target': 'REQUEST',
            'reason': f'Requested quantity ({required}) is unusually high',
            'action': f'Reduce quantity to reasonable amount ({available} or less)'
        }
    
    # Reasonable quantity, low stock
    if required <= 100 and required > available:
        return {
            'target': 'MOCK_DATA',
            'reason': f'Requested quantity ({required}) is reasonable, stock ({available}) is low',
            'action': f'Increase stock from {available} to {max(required + 50, 100)}'
        }
    
    # Edge case - ask user
    return {
        'target': 'ASK_USER',
        'reason': 'Borderline case',
        'options': [
            f'1. Fix request: Reduce quantity to {available}',
            f'2. Fix mock data: Increase stock to {required + 50}'
        ]
    }
```

---

## 📋 Decision Matrix Summary

| Error Type | Condition | Decision | Reasoning |
|------------|-----------|----------|-----------|
| **MISSING_DATA (404)** | ID <= 0 | REQUEST | Invalid ID |
| | ID > max_id * 10 | REQUEST | Way outside range |
| | ID = max_id + 1 (sequential) | MOCK_DATA | Next in sequence |
| | ID <= max_id * 2 | MOCK_DATA | Reasonable range |
| | Ambiguous | ASK_USER | Unclear intent |
| **VALIDATION (400)** | Any validation error | REQUEST | Always client error |
| **INSUFFICIENT_STOCK** | Quantity > 100 | REQUEST | Unreasonable |
| | Quantity <= 100, stock low | MOCK_DATA | Reasonable request |
| | Stock = 0 | MOCK_DATA | No stock exists |
| | Borderline | ASK_USER | Unclear |
| **SERVER_ERROR (500)** | Any | NOT_FIXABLE | Code issue |
| **AUTH_ERROR (401/403)** | Any | NOT_FIXABLE | Auth issue |

---

## 🎨 Output Format

### Decision Output Template

```
🔍 Error Analysis

Error: {error_message}
HTTP Status: {status_code}
Error Type: {error_type}

📊 Context Analysis:
   Existing Data: {summary of existing mock data}
   Request Data: {relevant parts of request}
   Pattern: {data pattern observations}

💡 Decision: {FIX_REQUEST | FIX_MOCK_DATA | ASK_USER}

Reasoning:
{bullet points explaining the decision}

🔧 Proposed Fix:
   Target: {Request Body | mock-server/db.json | Infrastructure}
   Action: {specific fix description}
   
   {before/after comparison if applicable}

💡 Apply this fix? (yes/no)
```

---

### Decision Output Template with Code Snippet ⭐ NEW

```
🔍 Error Analysis

Error: {error_message}
HTTP Status: {status_code}
Error Type: {error_type}

📄 Code Context - Error Location:

   File: {file_path}:{line_number}
   
   ┌────────────────────────────────────────────────────────
   {line_number - 2}  │ {code line}
   {line_number - 1}  │ {code line}
   {line_number}     ❌│ {code line where error occurred}  ← ERROR HERE
   {line_number + 1}  │ {code line}
   {line_number + 2}  │ {code line}
   └────────────────────────────────────────────────────────
   
   💬 {explanation of what this code does and why it failed}

📊 Context Analysis:
   Existing Data: {summary of existing mock data}
   Request Data: {relevant parts of request}
   Pattern: {data pattern observations}

💡 Decision: {FIX_REQUEST | FIX_MOCK_DATA | ASK_USER}

Reasoning:
{bullet points explaining the decision}

🔧 Proposed Fix:
   Target: {Request Body | mock-server/db.json | Infrastructure}
   Action: {specific fix description}
   
   {before/after comparison if applicable}

💡 Apply this fix? (yes/no)
```

---

### Example Outputs

#### Example 1: Fix Request (with Code Context)

```
🔍 Error Analysis

Error: Product with id 999 not found
HTTP Status: 404
Error Type: MISSING_DATA

📄 Code Context - Error Location:

   File: MockServerClient.java:89-95
   
   ┌────────────────────────────────────────────────────────
   87  │ public ProductDTO fetchProduct(Long productId) {
   88  │     String url = mockServerUrl + "/products/" + productId;
   89  │     ResponseEntity<ProductDTO> response = restTemplate
   90  │         .getForEntity(url, ProductDTO.class);
   91  │     
   92 ❌│     if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
   93  │         throw new ResourceNotFoundException("Product not found");
   94  │     }
   95  │     return response.getBody();
   96  │ }
   └────────────────────────────────────────────────────────
   
   💬 This code calls mock server to fetch product by ID. Mock server
      returned 404 because product ID 999 doesn't exist in mock data.

📊 Context Analysis:
   Existing Products: IDs 1-4 (sequential)
   Requested Product: ID 999
   Pattern: Sequential IDs, large gap
   Mock Server URL: http://localhost:18083/products/999

💡 Decision: FIX REQUEST

Reasoning:
✓ ID 999 is way outside existing range (1-4)
✓ Existing pattern is sequential
✓ Likely a typo or test error
✗ No business reason for ID 999
✓ Mock server correctly returned 404

🔧 Proposed Fix:
   Target: Request Body
   Action: Change productId from 999 to 1
   
   Before:
   {
     "items": [{"productId": 999, "quantity": 2}]
   }
   
   After:
   {
     "items": [{"productId": 1, "quantity": 2}]
   }

💡 Apply this fix? (yes/no)
```

---

#### Example 2: Fix Mock Data (with Code Context)

```
🔍 Error Analysis

Error: Product with id 5 not found
HTTP Status: 404
Error Type: MISSING_DATA

📄 Code Context - Error Location:

   File: InventoryService.java:55-65
   
   ┌────────────────────────────────────────────────────────
   53  │ public void validateProduct(Long productId, Integer quantity) {
   54  │     log.info("Validating product: ID={}", productId);
   55  │     
   56  │     ProductDTO product = mockServerClient.fetchProduct(productId);
   57  │     
   58 ❌│     if (product == null) {
   59  │         throw new OrderException("Product with id " + productId + " not found");
   60  │     }
   61  │     
   62  │     if (product.getStock() < quantity) {
   63  │         throw new OrderException("Insufficient stock");
   64  │     }
   65  │     log.info("Product validated: {}", product.getName());
   66  │ }
   └────────────────────────────────────────────────────────
   
   💬 This code validates product exists before creating order. The
      fetchProduct() call returned null because product ID 5 doesn't
      exist in mock data yet (only 1-4 exist).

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

📊 Context Analysis:
   Existing Products: IDs 1-4 (sequential)
   Requested Product: ID 5
   Pattern: Sequential, ID 5 is next in sequence

💡 Decision: FIX MOCK DATA

Reasoning:
✓ ID 5 is next sequential ID after 4
✓ Request structure is valid
✓ Likely testing with new product
✗ No indication request is wrong
✓ Code logic is correct, data is missing

🔧 Proposed Fix:
   Target: mock-server/db.json
   Action: Add Product ID 5 to products array
   
   Add after line 4:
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

#### Example 3: Validation Error (with Code Context)

```
🔍 Error Analysis

Error: Validation failed - quantity must be greater than 0
HTTP Status: 400
Error Type: VALIDATION_ERROR

📄 Code Context - Error Location:

   File: OrderValidationService.java:45-52
   
   ┌────────────────────────────────────────────────────────
   43  │ public void validateOrderItems(List<OrderItemDTO> items) {
   44  │     for (OrderItemDTO item : items) {
   45 ❌│         if (item.getQuantity() == null || item.getQuantity() <= 0) {
   46  │             throw new ValidationException(
   47  │                 "quantity must be greater than 0"
   48  │             );
   49  │         }
   50  │         if (item.getProductId() == null) {
   51  │             throw new ValidationException("productId is required");
   52  │         }
   53  │     }
   54  │ }
   └────────────────────────────────────────────────────────
   
   💬 This code validates order items before processing. It checks that
      quantity is positive. The validation failed because quantity was 0.

📄 Request Body - Problem:

   {
     "userId": 1,
     "items": [
       {
         "productId": 1,
         "quantity": 0  ❌ ← This triggered validation error
       }
     ]
   }

📊 Context Analysis:
   Field: quantity
   Current Value: 0
   Constraint: must be > 0
   Violation Type: Business rule validation

💡 Decision: FIX REQUEST (Validation = Always Client Error)

Reasoning:
✓ Server validation is correct
✓ Quantity 0 violates business logic
✓ Request has invalid value
✗ Mock data is not involved
✓ Code logic is correct, request is wrong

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

💡 Apply this fix? (yes/no)
```

---

#### Example 4: Insufficient Stock (with Code Context)

```
🔍 Error Analysis

Error: Insufficient stock - available: 5, required: 10
HTTP Status: 400
Error Type: INSUFFICIENT_STOCK

📄 Code Context - Error Location:

   File: InventoryService.java:62-68
   
   ┌────────────────────────────────────────────────────────
   60  │     }
   61  │     
   62  │     if (product.getStock() < quantity) {
   63 ❌│         throw new OrderException(
   64  │             "Insufficient stock: available=" + product.getStock() + 
   65  │             ", required=" + quantity
   66  │         );
   67  │     }
   68  │     
   69  │     log.info("Product validated: {}", product.getName());
   └────────────────────────────────────────────────────────
   
   💬 This code checks if product has enough stock for the order.
      The check failed because current stock (5) is less than
      requested quantity (10).

📄 Mock Data - Current Stock:

   File: mock-server/db.json
   
   ┌────────────────────────────────────────────────────────
   {
     "id": 1,
     "name": "Product A",
     "price": 29.99,
     "stock": 5,  ❌ ← Only 5 units available, need 10
     "category": "Electronics"
   }
   └────────────────────────────────────────────────────────

📊 Context Analysis:
   Product: ID 1 (Product A)
   Current Stock: 5 units
   Requested Quantity: 10 units
   Shortage: 5 units

💡 Decision: FIX MOCK DATA

Reasoning:
✓ Requested quantity (10) is reasonable for testing
✓ Stock of 5 is too low for comprehensive tests
✓ Request represents valid use case
✗ No indication quantity is wrong
✓ Code logic is correct, test data insufficient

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
     "stock": 100  // Increased for testing scenarios
   }

💡 Apply this fix? (yes/no)
```

---

## 🧪 Testing the Analysis

### Test Cases to Consider

```python
test_cases = [
    # Case 1: Clear request fix
    {
        'existing_ids': [1, 2, 3, 4],
        'requested_id': -5,
        'expected_decision': 'REQUEST',
        'expected_reason': 'Negative ID invalid'
    },
    
    # Case 2: Clear mock data fix
    {
        'existing_ids': [1, 2, 3, 4],
        'requested_id': 5,
        'expected_decision': 'MOCK_DATA',
        'expected_reason': 'Next sequential ID'
    },
    
    # Case 3: Ambiguous
    {
        'existing_ids': [1, 5, 10, 20],
        'requested_id': 7,
        'expected_decision': 'ASK_USER',
        'expected_reason': 'Non-sequential pattern, unclear'
    },
    
    # Case 4: Validation always request
    {
        'error': 'quantity must be greater than 0',
        'expected_decision': 'REQUEST',
        'expected_reason': 'Validation error'
    },
    
    # Case 5: High stock request
    {
        'available_stock': 50,
        'requested_quantity': 1000,
        'expected_decision': 'REQUEST',
        'expected_reason': 'Quantity too high'
    },
    
    # Case 6: Low stock reasonable request
    {
        'available_stock': 5,
        'requested_quantity': 10,
        'expected_decision': 'MOCK_DATA',
        'expected_reason': 'Reasonable quantity, increase stock'
    }
]
```

---

## 🔍 How to Extract Code Snippets

### Step 1: Read Application Logs

```python
def read_application_logs():
    """
    Read server logs to find error stack trace
    """
    log_paths = [
        "server/logs/application.log",
        "logs/app.log",
        "server.log"
    ]
    
    for log_path in log_paths:
        if file_exists(log_path):
            return read_file(log_path, lines=100)  # Last 100 lines
    
    return None
```

### Step 2: Parse Stack Trace

```python
def parse_stack_trace(log_content):
    """
    Extract file paths and line numbers from stack trace
    """
    # Look for Java stack trace pattern
    # Example: "at com.ns.server.service.InventoryService.validateProduct(InventoryService.java:58)"
    
    stack_trace_pattern = r'at ([\w\.]+)\((\w+\.java):(\d+)\)'
    
    matches = re.findall(stack_trace_pattern, log_content)
    
    trace_entries = []
    for match in matches:
        class_path = match[0]      # com.ns.server.service.InventoryService
        file_name = match[1]        # InventoryService.java
        line_number = int(match[2]) # 58
        
        trace_entries.append({
            'class': class_path,
            'file': file_name,
            'line': line_number
        })
    
    return trace_entries
```

### Step 3: Find Error Location

```python
def find_error_location(trace_entries):
    """
    Identify where error actually occurred (not framework code)
    """
    # Skip framework/library entries
    skip_packages = [
        'org.springframework',
        'java.lang',
        'java.util',
        'org.apache',
        'com.fasterxml'
    ]
    
    for entry in trace_entries:
        # Skip framework code
        if any(entry['class'].startswith(pkg) for pkg in skip_packages):
            continue
        
        # This is application code - likely error location
        return entry
    
    # Fallback to first entry
    return trace_entries[0] if trace_entries else None
```

### Step 4: Read Code File and Extract Snippet

```python
def extract_code_snippet(file_path, line_number, context_lines=5):
    """
    Read code file and extract snippet around error line
    """
    try:
        with open(file_path, 'r') as f:
            all_lines = f.readlines()
        
        # Calculate range
        start = max(0, line_number - context_lines - 1)
        end = min(len(all_lines), line_number + context_lines)
        
        snippet = {
            'file': file_path,
            'error_line': line_number,
            'lines': []
        }
        
        for i in range(start, end):
            snippet['lines'].append({
                'number': i + 1,
                'text': all_lines[i].rstrip(),
                'is_error': (i + 1) == line_number
            })
        
        return snippet
        
    except Exception as e:
        return None
```

### Step 5: Format for Display

```python
def format_code_snippet(snippet):
    """
    Format code snippet for user display
    """
    output = []
    output.append(f"📄 Code Context - Error Location:")
    output.append(f"")
    output.append(f"   File: {snippet['file']}:{snippet['error_line']}")
    output.append(f"   ")
    output.append(f"   ┌────────────────────────────────────────────────────────")
    
    for line in snippet['lines']:
        if line['is_error']:
            # Highlight error line
            output.append(f"   {line['number']:3d} ❌│ {line['text']}  ← ERROR HERE")
        else:
            output.append(f"   {line['number']:3d}  │ {line['text']}")
    
    output.append(f"   └────────────────────────────────────────────────────────")
    
    return '\n'.join(output)
```

### Complete Workflow

```python
def analyze_error_with_code_context(error, request):
    """
    Complete workflow: Extract and display code snippet
    """
    # 1. Read application logs
    log_content = read_application_logs()
    
    if not log_content:
        return analyze_without_logs(error, request)
    
    # 2. Parse stack trace
    trace_entries = parse_stack_trace(log_content)
    
    if not trace_entries:
        return analyze_without_logs(error, request)
    
    # 3. Find error location (skip framework code)
    error_location = find_error_location(trace_entries)
    
    # 4. Build file path
    file_path = build_file_path(error_location)
    
    # 5. Extract code snippet
    snippet = extract_code_snippet(file_path, error_location['line'])
    
    # 6. Format and display
    code_context = format_code_snippet(snippet)
    explanation = explain_code_context(snippet, error)
    
    # 7. Continue with decision analysis
    return {
        'code_context': code_context,
        'explanation': explanation,
        'decision': make_decision(error, request, context)
    }
```

### Example: From Log to Code Snippet

**Input - Application Log:**
```
2026-06-13 10:30:15 ERROR [http-nio-8082-exec-1] c.n.s.e.GlobalExceptionHandler : Order failed
com.ns.server.exception.OrderException: Product with id 5 not found
    at com.ns.server.service.InventoryService.validateProduct(InventoryService.java:58)
    at com.ns.server.service.OrderService.createOrder(OrderService.java:78)
    at com.ns.server.controller.OrderController.placeOrder(OrderController.java:45)
```

**Output - Code Snippet:**
```
📄 Code Context - Error Location:

   File: server/src/main/java/com/ns/server/service/InventoryService.java:58
   
   ┌────────────────────────────────────────────────────────
   53  │ public void validateProduct(Long productId, Integer qty) {
   54  │     log.info("Validating product: ID={}", productId);
   55  │     
   56  │     ProductDTO product = mockServerClient.fetchProduct(productId);
   57  │     
   58 ❌│     if (product == null) {  ← ERROR HERE
   59  │         throw new OrderException("Product with id " + productId + " not found");
   60  │     }
   61  │     
   62  │     if (product.getStock() < qty) {
   63  │         throw new OrderException("Insufficient stock");
   └────────────────────────────────────────────────────────
   
   💬 This code validates that a product exists before creating an order.
      The fetchProduct() call returned null because product ID 5 doesn't
      exist in mock data (only IDs 1-4 exist).
```

### When Logs Not Available

```
🔍 Error Analysis

Error: Product with id 5 not found
HTTP Status: 404
Error Type: MISSING_DATA

⚠️ Note: Could not read application logs for detailed trace.
         Analysis based on error message and API response only.

📊 Context Analysis:
   [Continue with analysis...]
```

---

## 📚 Integration with Main Skill

This error analysis is automatically invoked during the auto-retry loop:

```
Workflow:
1. Execute API call
2. Error detected
3. → Call error_analysis.analyze(error, request, context)
4. → Get decision (REQUEST / MOCK_DATA / ASK_USER)
5. → Generate appropriate fix
6. → Ask user approval
7. → Apply fix if approved
8. → Retry
```

---

## 🎓 Key Principles

1. **Context is King** - Always analyze existing data before deciding
2. **Patterns Matter** - Sequential vs random IDs affect decisions
3. **Validation = Request** - Validation errors are always client-side
4. **Be Conservative** - When in doubt, ask user
5. **Explain Reasoning** - Always show why a decision was made
6. **User Control** - Final approval always with user

---

This makes API testing intelligent and adaptive! 🚀
