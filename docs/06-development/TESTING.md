# 🧪 Testing Guide

## Test Scripts

### PowerShell Script
```powershell
cd server
.\test-api.ps1
```

### Bash Script
```bash
cd server
./test-api.sh
```

## Manual Testing

### Test 1: Health Check

```bash
curl http://localhost:8080/api/orders/health
```

**Expected:** `Order Service is running`

---

### Test 2: Simple Order (Admin User)

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": [{"productId": 1, "quantity": 1}],
    "shippingAddress": "123 Nguyen Hue, Quan 1, TP.HCM",
    "billingAddress": "123 Nguyen Hue, Quan 1, TP.HCM",
    "paymentMethod": "COD"
  }'
```

**Expected:**
- Status: 200 OK
- Order ID generated
- Total calculated
- Admin discount applied (15%)

---

### Test 3: Multiple Items with Coupon

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 2,
    "items": [
      {"productId": 1, "quantity": 2},
      {"productId": 2, "quantity": 3}
    ],
    "shippingAddress": "456 Le Loi, Quan 1, TP.HCM",
    "billingAddress": "456 Le Loi, Quan 1, TP.HCM",
    "paymentMethod": "CREDIT_CARD",
    "couponCode": "WELCOME2024"
  }'
```

**Expected:**
- Multiple discounts applied
- Coupon discount 20%
- Quantity discount
- Category discounts

---

### Test 4: Get All Orders

```bash
curl http://localhost:8080/api/orders
```

**Expected:** Array of orders

---

### Test 5: Get User Orders

```bash
curl http://localhost:8080/api/orders/user/1
```

**Expected:** Orders for user ID 1

---

### Test 6: Invalid Order (Validation Test)

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": []
  }'
```

**Expected:**
- Status: 400 Bad Request
- Error: "Order must contain at least one item"

---

## Test Scenarios

### ✅ Valid Scenarios

1. **Admin Order** - User 1, single item, COD
2. **Premium User** - User 2, multiple items, coupon
3. **Regular User** - User 3, bulk order, E-Wallet
4. **Weekend Order** - Time-based discount applied
5. **High Value Order** - Free shipping triggered
6. **Low Stock Warning** - Warning message included

### ❌ Invalid Scenarios

1. **Empty Items** - Should fail validation
2. **Invalid User** - User ID 999 not found
3. **Invalid Product** - Product ID 999 not found
4. **Insufficient Stock** - Quantity > available
5. **Invalid Payment** - Unknown payment method
6. **Exceed Order Limit** - Trust score too low

## Verification Checklist

### Prerequisites
- [ ] Mock Server running (port 18083)
- [ ] Order Service running (port 8080)
- [ ] Data in mock-server/db.json

### Order Processing
- [ ] User fetched from Mock Server
- [ ] Posts analyzed for engagement
- [ ] Comments analyzed for activity
- [ ] Trust score calculated
- [ ] Products validated
- [ ] Stock reserved
- [ ] Pricing calculated (all 5 layers)
- [ ] Tax applied
- [ ] Shipping fee calculated
- [ ] Warehouse allocated
- [ ] Payment processed
- [ ] Order ID generated
- [ ] Tracking number created
- [ ] Delivery estimated
- [ ] Loyalty points calculated

### Response Validation
- [ ] Order ID format correct
- [ ] Tracking number format correct
- [ ] All prices calculated
- [ ] Discounts applied correctly
- [ ] Warnings present (if applicable)
- [ ] Validation messages included

## Expected Logs

Khi đặt hàng, logs hiển thị 19 phases:

```
=== Starting Order Placement Process ===
Phase 1: Pre-Order Validation
Phase 2: Fetching User Information
Phase 3: Analyzing User Profile
Phase 4: Validating Products and Stock
Phase 5: Performing Comprehensive Validation
Phase 6: Reserving Inventory
Phase 7: Calculating Pricing
Phase 8: Calculating Order Totals
Phase 9: Verifying Order Limits
Phase 10: Allocating Warehouse
Phase 11: Processing Payment
Phase 12: Generating Order ID and Tracking
Phase 13: Calculating Delivery Estimate
Phase 14: Finalizing Order
Phase 15: Generating Order Messages
Phase 16: Building Order Response
Phase 17: Storing Order
Phase 18: Post-Order Processing
Phase 19: Complete
=== Order Completed Successfully ===
```

## Test Data

### Users (from Mock Server)
- **User 1**: Admin role - 15% discount
- **User 2**: Premium role - 10% discount
- **User 3**: Regular user - 0% discount

### Products
- **Product 1**: Laptop Dell XPS 13 - 25M VND (Electronics)
- **Product 2**: iPhone 15 Pro Max - 30M VND (Electronics)
- **Product 3**: Tủ Lạnh Samsung - 15M VND (Electronics)
- **Product 4**: Clean Code Book - 500K VND (Books)

### Coupons
- **WELCOME2024**: 20% off
- **VIP50**: 25% off
- **FLASH30**: 30% off

## 📚 Related Docs

- [API Endpoints](../03-api-docs/ENDPOINTS.md)
- [Quick Start](../01-getting-started/QUICK_START.md)
- [Troubleshooting](../05-troubleshooting/RUNTIME_ISSUES.md)

---

**Test Coverage:** 6 automated scenarios
**Manual Tests:** Comprehensive examples provided
