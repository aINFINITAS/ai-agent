---
title: Inventory Management Flow
category: architecture
project: ai-agent
service: InventoryService
tags: [flow, inventory, stock, warehouse, concurrency]
last_updated: 2026-06-13
source: server/src/main/java/com/ns/server/service/InventoryService.java
---

# Inventory Management Flow

## Overview

The Inventory Management Flow handles stock availability checking, reservation, commitment, and warehouse allocation with thread-safe operations to prevent overselling.

**Service:** InventoryService
**Concurrency Model:** Synchronized + ConcurrentHashMap
**Dependencies:** MockServerClient

## Key Operations

### 1. Stock Availability Check

**Entry Point:** `checkStockAvailability(OrderRequestDTO request)`
**Duration:** ~500ms per product
**Thread-Safe:** Yes (read-only)

**Flow:**
```
For each item in request:
  ↓
Fetch product from Mock Server
  ↓
Calculate available = current - reserved
  ↓
Check if available >= requested
  ↓
Throw exception if insufficient
  ↓
Add to product map
  ↓
Return complete product map
```

**Error Codes:**
- `PRODUCT_NOT_FOUND` - Product does not exist
- `INSUFFICIENT_STOCK` - Not enough inventory

### 2. Stock Reservation

**Entry Point:** `reserveStock(OrderRequestDTO, Map<Long, ProductDTO>)`
**Duration:** ~30ms
**Thread-Safe:** Synchronized method

**Purpose:** Prevent overselling during concurrent orders

**Flow:**
```
Enter synchronized block
  ↓
Verify all items can be reserved
  ↓
Update reservation map (product → quantity)
  ↓
Log reservations
  ↓
Exit synchronized block
```

**Concurrency Protection:**
- Synchronized method prevents race conditions
- ConcurrentHashMap for thread-safe map operations
- All-or-nothing reservation (atomic operation)

**Example:**
```
Product A: stock=100, reserved=20, available=80
Order requests: 15 units

After reservation:
Product A: stock=100, reserved=35, available=65
```

### 3. Stock Commitment

**Entry Point:** `commitStockReduction(OrderRequestDTO)`
**Duration:** ~20ms
**Irreversible:** Cannot rollback after this

**Purpose:** Finalize stock reduction after payment success

**Flow:**
```
For each item:
  ↓
Get current reservation count
  ↓
Reduce reservation by item quantity
  ↓
Update reservation map
  ↓
Log commitment
```

**Note:** In production, this would update database stock levels

### 4. Release Reserved Stock

**Entry Point:** `releaseReservedStock(OrderRequestDTO)`
**Duration:** ~20ms
**Thread-Safe:** Synchronized method

**Purpose:** Rollback reservations if order fails

**Flow:**
```
Enter synchronized block
  ↓
For each item:
  ↓
Reduce reservation count
  ↓
Ensure reservation count ≥ 0
  ↓
Log release
  ↓
Exit synchronized block
```

## Warehouse Management

### Warehouse Initialization

**Warehouses:**
- WAREHOUSE_NORTH - Hà Nội region
- WAREHOUSE_SOUTH - HCMC region
- WAREHOUSE_CENTRAL - Central Vietnam

**Data Structure:**
```java
Map<String, Map<Long, Integer>> warehouseStock
```

### Warehouse Selection

**Entry Point:** `determineOptimalWarehouse(request, shippingAddress)`
**Duration:** ~50ms

**Selection Logic:**
- Address contains "hà nội", "hanoi", "bắc" → WAREHOUSE_NORTH
- Address contains "hồ chí minh", "sài gòn", "nam" → WAREHOUSE_SOUTH
- Other addresses → WAREHOUSE_CENTRAL

**Example:**
```
Address: "123 Nguyễn Huệ, Quận 1, HCMC"
Result: WAREHOUSE_SOUTH
```

### Stock Allocation

**Entry Point:** `allocateStockFromWarehouse(request, warehouse)`
**Duration:** ~50ms

**Creates:** WarehouseAllocation objects for each item

**Allocation Object:**
- productId
- quantity
- warehouse
- allocationTime
- status (ALLOCATED)

## Warning Generation

### Low Stock Warnings

**Entry Point:** `checkLowStockWarnings(products, request)`
**Duration:** ~15ms

**Warning Thresholds:**
- availableAfterOrder < 5: Low stock warning
- availableAfterOrder == 0: Last items warning

**Example Messages:**
```
"Low stock warning: Product 'iPhone 15' will have only 3 units remaining"
"Last items: You are purchasing the last available units of 'MacBook Pro'"
```

### Restock Date Calculation

**Entry Point:** `calculateRestockDates(productIds)`
**Duration:** ~10ms per product

**Logic:** Simulates 5-14 days restock time (random)

## Concurrency Model

### Thread-Safety Mechanisms

1. **Synchronized Methods**
   - reserveStock()
   - releaseReservedStock()
   - Prevents concurrent modification

2. **ConcurrentHashMap**
   - reservedStock map
   - Thread-safe read/write operations

3. **Atomic Operations**
   - All-or-nothing reservations
   - No partial updates

### Race Condition Prevention

**Problem:** Two orders for last item

**Solution:**
```
Order A: Check stock (available=1)
Order B: Check stock (available=1)
Order A: Reserve (locks) → Success
Order B: Reserve (waits) → Check fails → Exception
```

## Data Structures

### Reservation Map
```java
Map<Long, Integer> reservedStock
Key: Product ID
Value: Total reserved quantity across all pending orders
```

### Warehouse Stock Map
```java
Map<String, Map<Long, Integer>> warehouseStock
Key: Warehouse name
Value: Map of product ID to quantity
```

## Integration Points

**Called By:**
- OrderService (Phase 4, 6, 10, 14)

**Dependencies:**
- MockServerClient (GET /products/{id})

## Performance Characteristics

| Operation | Time | Type |
|-----------|------|------|
| Check availability | ~500ms | External API |
| Reserve stock | ~30ms | CPU + Lock |
| Commit reduction | ~20ms | CPU |
| Release stock | ~20ms | CPU + Lock |
| Determine warehouse | ~50ms | CPU |
| Allocate from warehouse | ~50ms | CPU |

## Error Handling

### Insufficient Stock
```
Product: iPhone 15
Available: 5
Requested: 10
Error: INSUFFICIENT_STOCK
Message: "Insufficient stock for product 'iPhone 15'. Available: 5, Requested: 10"
```

### Reservation Failed
```
Concurrent orders exceeding available stock
Error: RESERVATION_FAILED
Message: "Unable to reserve stock for: MacBook Pro"
```

## Related Flows

- [Order Placement Flow](order-placement-flow.md) - Uses inventory in Phases 4, 6, 10, 14
- [Warehouse Allocation Flow](warehouse-allocation-flow.md) - Detailed warehouse logic

## Monitoring & Logging

**Key Logs:**
```
Reserving stock for user 1
Reserved 5 units of product 101
Committing stock reduction for user 1
Committed reduction of 5 units for product 101
```

**Metrics to Track:**
- Reservation success rate
- Stock-out frequency
- Concurrent order conflicts
- Warehouse distribution
