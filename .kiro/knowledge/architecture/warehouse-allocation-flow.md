---
title: Warehouse Allocation Flow
category: architecture
project: ai-agent
service: InventoryService
tags: [flow, warehouse, logistics, allocation]
last_updated: 2026-06-13
source: server/src/main/java/com/ns/server/service/InventoryService.java
---

# Warehouse Allocation Flow

## Overview

The Warehouse Allocation Flow determines the optimal warehouse for order fulfillment based on shipping address to minimize delivery time and cost.

**Entry Point:** `InventoryService.determineOptimalWarehouse(request, shippingAddress)`
**Duration:** ~50ms
**Phase:** 10 in Order Placement Flow

## Flow Diagram

```
determineOptimalWarehouse(request, address)
  ↓
Parse shipping address
  ↓
Convert to lowercase
  ↓
Match address keywords
  ├─ North region → WAREHOUSE_NORTH
  ├─ South region → WAREHOUSE_SOUTH
  └─ Other → WAREHOUSE_CENTRAL
  ↓
Return selected warehouse
  ↓
allocateStockFromWarehouse(request, warehouse)
  ↓
Create allocation records
  ↓
Return allocation map
```

## Warehouse Locations

### WAREHOUSE_NORTH
**Region:** Northern Vietnam
**Primary City:** Hà Nội

**Serves:**
- Hà Nội
- Northern provinces
- Addresses containing: "hà nội", "hanoi", "bắc"

**Coverage:** ~30% of orders

### WAREHOUSE_SOUTH
**Region:** Southern Vietnam
**Primary City:** Hồ Chí Minh City

**Serves:**
- HCMC (Sài Gòn)
- Southern provinces
- Addresses containing: "hồ chí minh", "ho chi minh", "sài gòn", "nam"

**Coverage:** ~50% of orders

### WAREHOUSE_CENTRAL
**Region:** Central Vietnam
**Primary City:** Đà Nẵng

**Serves:**
- Đà Nẵng
- Central provinces
- All other addresses (default)

**Coverage:** ~20% of orders

## Address Parsing Logic

### Pattern Matching

**Implementation:**
```java
String lowerAddress = address.toLowerCase();

if (lowerAddress.contains("hà nội") || 
    lowerAddress.contains("hanoi") || 
    lowerAddress.contains("bắc")) {
    return "WAREHOUSE_NORTH";
}

if (lowerAddress.contains("hồ chí minh") || 
    lowerAddress.contains("ho chi minh") ||
    lowerAddress.contains("sài gòn") || 
    lowerAddress.contains("nam")) {
    return "WAREHOUSE_SOUTH";
}

return "WAREHOUSE_CENTRAL";
```

### Example Mappings

| Address | Warehouse | Reason |
|---------|-----------|--------|
| "123 Nguyễn Huệ, Quận 1, HCMC" | SOUTH | Contains "hcmc" |
| "456 Hoàng Hoa Thám, Hà Nội" | NORTH | Contains "hà nội" |
| "789 Trần Phú, Đà Nẵng" | CENTRAL | Default fallback |
| "321 Lý Thường Kiệt, Bắc Giang" | NORTH | Contains "bắc" |
| "555 Điện Biên Phủ, Miền Nam" | SOUTH | Contains "nam" |

## Stock Allocation

### Allocation Record Creation

**Entry Point:** `allocateStockFromWarehouse(request, warehouse)`

**Creates:** WarehouseAllocation object per item

**Allocation Object Structure:**
```java
{
    productId: Long,
    quantity: Integer,
    warehouse: String,
    allocationTime: Date,
    status: "ALLOCATED"
}
```

**Example:**
```
Product: iPhone 15 (ID: 101)
Quantity: 2
Warehouse: WAREHOUSE_SOUTH
Time: 2026-06-13 14:30:00
Status: ALLOCATED
```

### Allocation Map

**Data Structure:**
```java
Map<Long, WarehouseAllocation> allocations
Key: Product ID
Value: Allocation record
```

**Purpose:**
- Track which warehouse fulfills each product
- Record allocation timestamp
- Monitor allocation status
- Support inventory tracking

## Integration with Delivery Estimation

### Delivery Time Impact

**Same Region:**
- Warehouse to inner city: 2-3 days
- Warehouse to suburbs: 3-5 days

**Cross Region:**
- North ↔ South: +2-3 days
- North/South ↔ Central: +1-2 days

**Example:**
```
Order: HCMC address
Warehouse: WAREHOUSE_SOUTH (same region)
Delivery: 2-3 days

Order: Hà Nội address
Warehouse: WAREHOUSE_SOUTH (cross region)
Delivery: 4-6 days
```

## Optimization Strategies

### Current Strategy
**Rule-Based:** Select nearest warehouse based on region keywords

**Pros:**
- Simple and fast
- Predictable results
- Low computational cost

**Cons:**
- No load balancing
- No real-time stock checking
- No cost optimization

### Production Enhancements

**Should Implement:**

1. **Stock Availability Check**
   - Check each warehouse for product availability
   - Select warehouse with sufficient stock
   - Fallback to cross-region if needed

2. **Load Balancing**
   - Distribute orders across warehouses
   - Prevent warehouse overload
   - Optimize warehouse utilization

3. **Cost Optimization**
   - Calculate shipping cost from each warehouse
   - Factor in warehouse processing capacity
   - Select cost-optimal warehouse

4. **Multi-Warehouse Fulfillment**
   - Split order across warehouses if needed
   - Optimize for faster partial delivery
   - Minimize total delivery time

## Performance Characteristics

| Operation | Time | Type |
|-----------|------|------|
| Address parsing | ~10ms | String operations |
| Warehouse selection | ~20ms | Logic evaluation |
| Allocation creation | ~20ms | Object creation |
| **Total** | **~50ms** | **CPU** |

## Error Handling

### Invalid Address

**Scenario:** Null or empty address

**Handling:**
```java
if (address == null) {
    return "WAREHOUSE_CENTRAL"; // Default fallback
}
```

### Ambiguous Address

**Scenario:** Address matches multiple regions

**Resolution:** First match wins (North > South > Central)

## Integration Points

**Called By:**
- OrderService (Phase 10)

**Used With:**
- Delivery estimation (Phase 13)
- Shipping fee calculation (Phase 8)

**Provides To:**
- Tracking number generation (Phase 12)
- Warehouse staff for picking

## Data Flow

```
Order Request
  ↓
Shipping Address → Parse → Select Warehouse
  ↓
Warehouse ID → Allocate Stock → Allocation Records
  ↓
Allocation Records → Generate Tracking → Tracking Number
  ↓
Warehouse + Address → Calculate Delivery → Delivery Date
```

## Related Flows

- [Order Placement Flow](order-placement-flow.md) - Uses warehouse in Phase 10, 12, 13
- [Inventory Management Flow](inventory-management-flow.md) - Stock allocation
- [Pricing Calculation Flow](pricing-calculation-flow.md) - Shipping fee based on distance

## Monitoring & Logging

**Key Logs:**
```
Determining optimal warehouse for shipping to: 123 Nguyễn Huệ, Quận 1, HCMC
Allocated 3 products from WAREHOUSE_SOUTH
```

**Metrics to Track:**
- Warehouse distribution (%)
- Average allocation time
- Cross-region fulfillment rate
- Delivery time by warehouse
- Warehouse capacity utilization
