# ⚙️ 19 Phases Order Processing

## Tổng Quan

Mỗi đơn hàng đi qua **19 bước xử lý** phức tạp, đảm bảo validation, pricing, inventory, và business logic được thực hiện đầy đủ.

## Processing Pipeline

```
Request → 19 Phases → Response
         (~500-1000ms)
```

## Chi Tiết 19 Phases

### Phase 1: Pre-Order Validation ⚡
**Thời gian:** ~10ms

**Nhiệm vụ:**
- Kiểm tra Mock Server availability
- Validate request format
- Check required fields

**Code:**
```java
log.info("Phase 1: Pre-Order Validation");
if (!mockServerClient.isServerHealthy()) {
    throw new OrderException("Mock server is not available");
}
```

---

### Phase 2: User Fetching 👤
**Thời gian:** ~500ms (Mock Server call)

**Nhiệm vụ:**
- Lấy thông tin user từ Mock Server
- Validate user exists
- Extract user role

**Code:**
```java
log.info("Phase 2: Fetching User Information");
UserDTO user = mockServerClient.getUser(request.getUserId());
```

**Data Retrieved:**
- User ID, Name, Email
- Role (admin/premium/user)
- Phone, Address

---

### Phase 3: User Analytics 📊
**Thời gian:** ~500ms (Mock Server calls)

**Nhiệm vụ:**
- Lấy posts của user
- Lấy comments của user
- Tính engagement score
- Tính trust score
- Xác định user tier
- Recommend order limit

**Code:**
```java
log.info("Phase 3: Analyzing User Profile");
var analytics = userAnalyticsService.analyzeUser(user.getId());
```

**Calculated:**
- Engagement Score: Based on posts/comments
- Trust Score: 0-100
- User Tier: PLATINUM/GOLD/SILVER/BRONZE/STANDARD
- Order Limit: Dynamic based on trust

---

### Phase 4: Product Validation 🛍️
**Thời gian:** ~500ms per product

**Nhiệm vụ:**
- Validate từng product trong order
- Check product exists
- Verify stock availability
- Get product details

**Code:**
```java
log.info("Phase 4: Validating Products and Stock");
for (OrderItemDTO item : request.getItems()) {
    ProductDTO product = mockServerClient.getProduct(item.getProductId());
    inventoryService.checkAvailability(item.getProductId(), item.getQuantity());
}
```

---

### Phase 5: Comprehensive Validation ✅
**Thời gian:** ~20ms

**Nhiệm vụ:**
- Validate user info (email, phone)
- Validate items (quantity > 0, no duplicates)
- Validate addresses (format, components)
- Validate payment method
- Business rules validation

**Code:**
```java
log.info("Phase 5: Performing Comprehensive Validation");
orderValidationService.validateOrder(request, user, products);
```

**Checks:**
- Email format
- Address components (street, district, city)
- Payment method valid
- Min/max order value
- Product combinations

---

### Phase 6: Inventory Reservation 📦
**Thời gian:** ~30ms

**Nhiệm vụ:**
- Reserve stock (concurrent-safe)
- Prevent overselling
- Lock inventory

**Code:**
```java
log.info("Phase 6: Reserving Inventory");
inventoryService.reserveStock(request.getUserId(), request.getItems());
```

**Features:**
- Thread-safe using synchronized
- Prevents race conditions
- Can be rolled back if order fails

---

### Phase 7: Pricing Calculation 💰
**Thời gian:** ~50ms

**Nhiệm vụ:**
- Calculate base price
- Apply 5 discount layers:
  1. Role discount
  2. Category discount  
  3. Quantity discount
  4. Time discount
  5. Coupon discount

**Code:**
```java
log.info("Phase 7: Calculating Pricing");
double price = pricingService.calculateItemPrice(item, user, analytics);
```

**Discounts:**
- Admin: 15% | Premium: 10% | User: 0%
- Electronics: 5% | Books: 10% | Clothing: 15%
- 5+ items: 5% | 10+ items: 10% | 20+ items: 15%
- Weekend: 5% | Tuesday: 8%
- Coupon: WELCOME 20% | VIP 25% | FLASH 30%

---

### Phase 8: Order Totals 🧮
**Thời gian:** ~20ms

**Nhiệm vụ:**
- Calculate subtotal
- Calculate total discount
- Calculate tax (category-based)
- Calculate shipping fee
- Calculate grand total

**Code:**
```java
log.info("Phase 8: Calculating Order Totals");
double tax = pricingService.calculateTax(subtotal, products);
double shipping = pricingService.calculateShippingFee(weight, address);
double total = subtotal - discount + tax + shipping;
```

---

### Phase 9: Order Limit Verification 🛡️
**Thời gian:** ~10ms

**Nhiệm vụ:**
- Check order total vs user limit
- Trust-based verification
- Fraud detection

**Code:**
```java
log.info("Phase 9: Verifying Order Limits");
if (orderTotal > analytics.getRecommendedOrderLimit()) {
    throw new OrderException("INSUFFICIENT_TRUST", "Order exceeds limit");
}
```

---

### Phase 10: Warehouse Allocation 🏭
**Thời gian:** ~50ms

**Nhiệm vụ:**
- Chọn warehouse tối ưu
- Based on shipping address
- 3 warehouses: NORTH, SOUTH, CENTRAL

**Code:**
```java
log.info("Phase 10: Allocating Warehouse");
String warehouse = inventoryService.allocateWarehouse(shippingAddress);
```

**Logic:**
- Quận 1-12 (HCMC): SOUTH
- Hà Nội: NORTH
- Đà Nẵng: CENTRAL
- Others: Nearest warehouse

---

### Phase 11: Payment Processing 💳
**Thời gian:** ~500ms (simulated)

**Nhiệm vụ:**
- Simulate payment processing
- Support multiple payment methods
- Validate payment

**Code:**
```java
log.info("Phase 11: Processing Payment");
Thread.sleep(500); // Simulate payment gateway
log.info("Payment processed: {}", paymentMethod);
```

**Methods:**
- COD, CREDIT_CARD, DEBIT_CARD, BANK_TRANSFER, E_WALLET

---

### Phase 12: Order ID Generation 🆔
**Thời gian:** ~10ms

**Nhiệm vụ:**
- Generate unique order ID
- Generate tracking number
- Format: ORD-{timestamp}-{userId}-{random}

**Code:**
```java
log.info("Phase 12: Generating Order ID and Tracking");
String orderId = generateOrderId(userId);
String trackingNumber = generateTrackingNumber(warehouse);
```

**Formats:**
- Order ID: `ORD-1718265600000-000001-5432`
- Tracking: `TRK-SOU-00005432-2`

---

### Phase 13: Delivery Estimation 🚚
**Thời gian:** ~20ms

**Nhiệm vụ:**
- Calculate delivery date
- Based on location and warehouse
- Add processing time

**Code:**
```java
log.info("Phase 13: Calculating Delivery Estimate");
LocalDateTime deliveryDate = calculateDeliveryDate(address, warehouse);
```

**Timeframes:**
- Inner city: 2-3 days
- Suburbs: 3-5 days
- Rural: 5-7 days

---

### Phase 14: Stock Commitment 📉
**Thời gian:** ~20ms

**Nhiệm vụ:**
- Commit stock reduction
- Update inventory
- Cannot be rolled back after this

**Code:**
```java
log.info("Phase 14: Finalizing Order");
inventoryService.commitStockReduction(userId, items);
```

---

### Phase 15: Warning Generation ⚠️
**Thời gian:** ~15ms

**Nhiệm vụ:**
- Generate warnings if needed
- Low stock warnings
- High value order alerts

**Code:**
```java
log.info("Phase 15: Generating Order Messages");
List<String> warnings = generateWarnings(items, total);
```

---

### Phase 16: Loyalty Points 🎁
**Thời gian:** ~10ms

**Nhiệm vụ:**
- Calculate loyalty points
- Based on order total
- 30% of total as points

**Code:**
```java
loyaltyPoints = (int) (orderTotal * 0.30);
String message = "You earned " + loyaltyPoints + " loyalty points!";
```

---

### Phase 17: Response Building 📋
**Thời gian:** ~20ms

**Nhiệm vụ:**
- Build complete response
- Include all details
- Format for client

**Code:**
```java
log.info("Phase 16: Building Order Response");
OrderResponseDTO response = OrderResponseDTO.builder()
    .orderId(orderId)
    .total(total)
    ...
    .build();
```

---

### Phase 18: Order Storage 💾
**Thời gian:** ~10ms

**Nhiệm vụ:**
- Store order in memory
- (Production: Save to database)

**Code:**
```java
log.info("Phase 17: Storing Order");
orders.put(response.getOrderId(), response);
```

---

### Phase 19: Post-Order Actions 📧
**Thời gian:** ~20ms

**Nhiệm vụ:**
- Log analytics
- Send confirmation (simulated)
- Update user history
- Schedule delivery
- Check reorder inventory

**Code:**
```java
log.info("Phase 18: Post-Order Processing");
performPostOrderActions(response);
log.info("=== Order {} Completed Successfully ===", orderId);
```

---

## Summary

| Phase | Thời Gian | Type |
|-------|-----------|------|
| 1. Pre-Order Validation | 10ms | Validation |
| 2. User Fetching | 500ms | External API |
| 3. User Analytics | 500ms | External API |
| 4. Product Validation | 500ms | External API |
| 5. Comprehensive Validation | 20ms | Business Logic |
| 6. Inventory Reservation | 30ms | Internal |
| 7. Pricing Calculation | 50ms | Business Logic |
| 8. Order Totals | 20ms | Calculation |
| 9. Order Limit Verification | 10ms | Validation |
| 10. Warehouse Allocation | 50ms | Business Logic |
| 11. Payment Processing | 500ms | External (simulated) |
| 12. Order ID Generation | 10ms | Internal |
| 13. Delivery Estimation | 20ms | Calculation |
| 14. Stock Commitment | 20ms | Internal |
| 15. Warning Generation | 15ms | Business Logic |
| 16. Loyalty Points | 10ms | Calculation |
| 17. Response Building | 20ms | Internal |
| 18. Order Storage | 10ms | Storage |
| 19. Post-Order Actions | 20ms | Async Actions |
| **TOTAL** | **~2,315ms** | **~2-3 seconds** |

## Logs Example

```
2026-06-12 10:30:00 - === Starting Order Placement Process ===
2026-06-12 10:30:00 - Phase 1: Pre-Order Validation
2026-06-12 10:30:00 - Phase 2: Fetching User Information
2026-06-12 10:30:00 - User found: Nguyen Van A
2026-06-12 10:30:01 - Phase 3: Analyzing User Profile
2026-06-12 10:30:01 - Trust Score: 95.0, Tier: PLATINUM
...
2026-06-12 10:30:03 - === Order Completed Successfully ===
```

## 📚 Related

- [Pricing System](PRICING_SYSTEM.md)
- [User Analytics](USER_ANALYTICS.md)
- [Inventory Management](INVENTORY.md)

---

**Total Phases:** 19
**Average Time:** 2-3 seconds
**Success Rate:** High (with proper validation)
