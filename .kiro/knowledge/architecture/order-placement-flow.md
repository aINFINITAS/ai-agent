---
title: Order Placement Flow
category: architecture
project: ai-agent
service: OrderService
tags: [flow, order-processing, business-logic, integration]
last_updated: 2026-06-13
source: server/src/main/java/com/ns/server/service/OrderService.java
---

# Order Placement Flow

## Overview

The Order Placement Flow is a comprehensive 19-phase process that handles complete order lifecycle from validation to fulfillment. This is the core business flow of the system.

**Entry Point:** `OrderService.placeOrder(OrderRequestDTO request)`
**Duration:** ~2-3 seconds
**Dependencies:** MockServerClient, OrderValidationService, InventoryService, PricingService, UserAnalyticsService

## Flow Diagram

```
Request
  ↓
Phase 1: Pre-Order Validation (~10ms)
  ↓
Phase 2: User Fetching (~500ms - External API)
  ↓
Phase 3: User Analytics (~500ms - External API)
  ↓
Phase 4: Product Validation (~500ms - External API)
  ↓
Phase 5: Comprehensive Validation (~20ms)
  ↓
Phase 6: Inventory Reservation (~30ms)
  ↓
Phase 7: Pricing Calculation (~50ms)
  ↓
Phase 8: Order Totals (~20ms)
  ↓
Phase 9: Order Limit Verification (~10ms)
  ↓
Phase 10: Warehouse Allocation (~50ms)
  ↓
Phase 11: Payment Processing (~500ms - Simulated)
  ↓
Phase 12: Order ID Generation (~10ms)
  ↓
Phase 13: Delivery Estimation (~20ms)
  ↓
Phase 14: Stock Commitment (~20ms)
  ↓
Phase 15: Warning Generation (~15ms)
  ↓
Phase 16: Loyalty Points (~10ms)
  ↓
Phase 17: Response Building (~20ms)
  ↓
Phase 18: Order Storage (~10ms)
  ↓
Phase 19: Post-Order Actions (~20ms)
  ↓
Response
```

## Phase Details

### Phase 1: Pre-Order Validation
**Purpose:** Basic request validation and health checks
**Duration:** ~10ms

**Actions:**
- Check Mock Server availability
- Validate request is not null
- Validate User ID exists
- Validate items list is not empty

**Error Codes:**
- `SERVER_UNAVAILABLE` - Mock server is down
- `INVALID_REQUEST` - Request is null
- `MISSING_USER_ID` - User ID not provided
- `EMPTY_ORDER` - No items in order

### Phase 2: User Fetching
**Purpose:** Retrieve user information from external system
**Duration:** ~500ms
**External Call:** `mockServerClient.getUser(userId)`

**Actions:**
- Fetch user data from Mock Server
- Validate user exists
- Log user information

**Error Codes:**
- `USER_NOT_FOUND` - User does not exist
- `USER_FETCH_FAILED` - External API call failed

### Phase 3: User Analytics
**Purpose:** Analyze user profile and calculate trust metrics
**Duration:** ~500ms
**Delegates to:** UserAnalyticsService

**Calculated Metrics:**
- Engagement Score (0-100)
- Trust Score (0-100)
- User Tier (PLATINUM, GOLD, SILVER, BRONZE, STANDARD)
- Activity Frequency
- Account Age

**Error Codes:**
- `ANALYSIS_FAILED` - Unable to analyze user
- `INSUFFICIENT_TRUST` - Trust score below 30

**See:** [User Analytics Flow](user-analytics-flow.md)

### Phase 4: Product Validation
**Purpose:** Validate all products exist and have sufficient stock
**Duration:** ~500ms per product
**Delegates to:** InventoryService

**Actions:**
- Fetch product details for each item
- Check available stock
- Build product map

**Error Codes:**
- `PRODUCT_NOT_FOUND` - Product does not exist
- `INSUFFICIENT_STOCK` - Not enough inventory

**See:** [Inventory Management Flow](inventory-management-flow.md)

### Phase 5: Comprehensive Validation
**Purpose:** Business rule validation
**Duration:** ~20ms
**Delegates to:** OrderValidationService

**Validations:**
- Email format validation
- Phone number validation
- Address completeness (street, district, city)
- Payment method validity
- No duplicate items
- Quantity greater than 0
- Min/max order value rules

**Error Codes:**
- `VALIDATION_FAILED` - One or more validations failed

### Phase 6: Inventory Reservation
**Purpose:** Reserve stock to prevent overselling
**Duration:** ~30ms
**Thread-Safe:** Uses synchronized block

**Actions:**
- Check available stock (current - reserved)
- Reserve requested quantities
- Update reservation map

**Rollback:** Released if order fails after this point

**Error Codes:**
- `INVENTORY_RESERVATION_FAILED` - Cannot reserve stock
- `RESERVATION_FAILED` - Concurrent reservation conflict

**See:** [Inventory Management Flow](inventory-management-flow.md)

### Phase 7: Pricing Calculation
**Purpose:** Calculate prices with multi-layer discounts
**Duration:** ~50ms per item
**Delegates to:** PricingService

**Discount Layers:**
1. Role-based (Admin 15%, Premium 10%)
2. Category-based (Electronics 5%, Books 10%, Clothing 15%)
3. Quantity-based (5+ items: 5%, 10+ items: 10%, 20+ items: 15%)
4. Time-based (Weekend 5%, Tuesday 8%)
5. Coupon-based (WELCOME 20%, VIP 25%, FLASH 30%)

**See:** [Pricing Calculation Flow](pricing-calculation-flow.md)

### Phase 8: Order Totals
**Purpose:** Calculate final order amounts
**Duration:** ~20ms

**Calculations:**
- Subtotal (sum of item subtotals)
- Total Discount (sum of item discounts)
- Tax (category-based rates)
- Shipping Fee (weight + distance + surcharges)
- Grand Total (subtotal - discount + tax + shipping)

### Phase 9: Order Limit Verification
**Purpose:** Prevent orders exceeding user's trust-based limit
**Duration:** ~10ms

**Logic:**
- Get recommended limit from analytics
- Compare order total vs limit
- Reject if exceeded

**Error Codes:**
- `ORDER_LIMIT_EXCEEDED` - Order total exceeds user limit

### Phase 10: Warehouse Allocation
**Purpose:** Select optimal warehouse for fulfillment
**Duration:** ~50ms
**Delegates to:** InventoryService

**Selection Logic:**
- Hà Nội / North → WAREHOUSE_NORTH
- HCMC / South → WAREHOUSE_SOUTH
- Other → WAREHOUSE_CENTRAL

**Actions:**
- Determine warehouse based on shipping address
- Allocate stock from selected warehouse
- Create warehouse allocation records

**See:** [Warehouse Allocation Flow](warehouse-allocation-flow.md)

### Phase 11: Payment Processing
**Purpose:** Process payment (simulated)
**Duration:** ~500ms

**Payment Methods:**
- COD - Always approved
- CREDIT_CARD / DEBIT_CARD - 95% success rate
- BANK_TRANSFER - Pending confirmation
- E_WALLET / PAYPAL - 97-99% success rate (higher for admin)

**Error Codes:**
- `PAYMENT_FAILED` - Payment declined
- `INVALID_AMOUNT` - Amount <= 0
- `UNSUPPORTED_METHOD` - Invalid payment method

**Rollback:** Releases reserved stock on failure

**See:** [Payment Processing Flow](payment-processing-flow.md)

### Phase 12: Order ID Generation
**Purpose:** Generate unique identifiers
**Duration:** ~10ms

**Generated:**
- Order ID: `ORD-{timestamp}-{userId}-{random}`
- Tracking Number: `TRK-{warehouse}-{random}-{checksum}`

### Phase 13: Delivery Estimation
**Purpose:** Calculate estimated delivery date
**Duration:** ~20ms

**Factors:**
- Location (inner city, suburbs, rural)
- Warehouse location
- Processing time (1-2 days)

**Estimates:**
- Inner city: 2-3 days
- Suburbs: 3-5 days
- Rural: 5-7 days

### Phase 14: Stock Commitment
**Purpose:** Finalize inventory reduction
**Duration:** ~20ms
**Irreversible:** Cannot be rolled back

**Actions:**
- Release reservations
- Commit stock reduction
- Update inventory records

### Phase 15: Warning Generation
**Purpose:** Generate customer warnings
**Duration:** ~15ms

**Warning Types:**
- Low stock warnings (< 5 units remaining)
- Last items warnings (0 units remaining)
- High value order alerts
- Unusual order patterns

### Phase 16: Loyalty Points
**Purpose:** Calculate reward points
**Duration:** ~10ms

**Calculation:**
- Base: 1 point per 10,000 VND
- Admin multiplier: 3x
- Premium multiplier: 2x
- Standard multiplier: 1x

### Phase 17: Response Building
**Purpose:** Build complete order response
**Duration:** ~20ms

**Response Includes:**
- Order ID and status
- User information
- Item details with pricing breakdown
- Subtotal, discount, tax, shipping, total
- Payment and shipping information
- Tracking number
- Delivery estimate
- Validation messages and warnings
- Loyalty points earned
- Order summary

### Phase 18: Order Storage
**Purpose:** Persist order data
**Duration:** ~10ms

**Storage:**
- In-memory map (simulates database)
- Key: Order ID
- Value: Complete OrderResponseDTO

**Production:** Would save to database with transaction

### Phase 19: Post-Order Actions
**Purpose:** Trigger async post-order processes
**Duration:** ~20ms

**Actions:**
- Log analytics data
- Send confirmation email (simulated)
- Update user history
- Schedule delivery
- Check reorder inventory thresholds
- Trigger notifications

## Error Handling

### Rollback Strategy
The flow implements rollback at critical points:

1. **Before Phase 6:** No rollback needed (no state changes)
2. **Phase 6-10:** Release reserved stock
3. **After Phase 11 (Payment):** Release stock, cancel payment
4. **After Phase 14:** Cannot rollback (committed)

### Exception Propagation
- All phases throw `OrderException` with error codes
- Exceptions include user-friendly messages
- System errors wrapped with `SYSTEM_ERROR` code

## Performance Characteristics

| Component | Time | Type |
|-----------|------|------|
| External API calls | ~1,500ms | Network I/O |
| Business logic | ~285ms | CPU |
| Simulated delays | ~500ms | Payment processing |
| **Total** | **~2,315ms** | **2-3 seconds** |

## Integration Points

### External Dependencies
1. **Mock Server** - User, product, analytics data
2. **Payment Gateway** - Payment processing (simulated)

### Internal Services
1. **OrderValidationService** - Business rule validation
2. **InventoryService** - Stock management
3. **PricingService** - Price calculation
4. **UserAnalyticsService** - User analysis

## Concurrency

### Thread Safety
- Phase 6 (Inventory Reservation): Synchronized
- Phase 14 (Stock Commitment): Uses atomic operations
- Reservation Map: ConcurrentHashMap

### Race Conditions
Protected against:
- Overselling (stock reservation)
- Duplicate orders (unique ID generation)
- Concurrent updates (synchronized blocks)

## Related Flows

- [User Analytics Flow](user-analytics-flow.md)
- [Inventory Management Flow](inventory-management-flow.md)
- [Pricing Calculation Flow](pricing-calculation-flow.md)
- [Payment Processing Flow](payment-processing-flow.md)
- [Warehouse Allocation Flow](warehouse-allocation-flow.md)

## Monitoring & Logging

### Key Metrics
- Total processing time
- Phase-by-phase timing
- Success/failure rates
- External API response times

### Log Examples
```
=== Starting Order Placement Process for User 1 ===
Phase 1: Pre-Order Validation
Phase 2: Fetching User Information
User found: Nguyen Van A (user@example.com)
Phase 3: Analyzing User Profile
User Analysis - Tier: PLATINUM, Trust Score: 95.0, Engagement Score: 87.5
...
Phase 19: Post-Order Processing
=== Order ORD-1718265600000-000001-5432 Completed Successfully in 2315ms ===
```
