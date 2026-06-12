# 📡 API Endpoints

## Base URL
```
http://localhost:8080/api/orders
```

## Endpoints Overview

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/health` | Health check |
| POST | `/` | Đặt hàng mới |
| GET | `/` | Lấy tất cả đơn hàng |
| GET | `/{orderId}` | Chi tiết đơn hàng |
| GET | `/user/{userId}` | Đơn hàng của user |
| DELETE | `/{orderId}` | Hủy đơn hàng |

---

## 1. Health Check

**Endpoint:** `GET /api/orders/health`

**Response:**
```
Order Service is running
```

**Curl:**
```bash
curl http://localhost:8080/api/orders/health
```

---

## 2. Place Order

**Endpoint:** `POST /api/orders`

**Request Body:**
```json
{
  "userId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ],
  "shippingAddress": "123 Nguyen Hue, Quan 1, TP.HCM",
  "billingAddress": "123 Nguyen Hue, Quan 1, TP.HCM",
  "paymentMethod": "CREDIT_CARD",
  "couponCode": "WELCOME2024",
  "specialInstructions": "Giao buổi sáng"
}
```

**Payment Methods:**
- `COD` - Cash on Delivery
- `CREDIT_CARD`
- `DEBIT_CARD`
- `BANK_TRANSFER`
- `E_WALLET`

**Response:**
```json
{
  "orderId": "ORD-1718265600000-000001-5432",
  "userId": 1,
  "userName": "Nguyen Van A",
  "userEmail": "nguyenvana@example.com",
  "items": [...],
  "subtotal": 50000000.0,
  "discount": 7500000.0,
  "tax": 5100000.0,
  "shippingFee": 30000.0,
  "total": 47630000.0,
  "status": "CONFIRMED",
  "trackingNumber": "TRK-SOU-00005432-2",
  "orderDate": "2026-06-12T10:30:00Z",
  "estimatedDeliveryDate": "2026-06-16T10:30:00Z",
  "loyaltyPointsEarned": "You earned 14289 loyalty points!",
  "validationMessages": [...],
  "warnings": [...]
}
```

**Curl:**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": [{"productId": 1, "quantity": 2}],
    "shippingAddress": "123 Nguyen Hue, Quan 1, TP.HCM",
    "billingAddress": "123 Nguyen Hue, Quan 1, TP.HCM",
    "paymentMethod": "CREDIT_CARD",
    "couponCode": "WELCOME2024"
  }'
```

---

## 3. Get All Orders

**Endpoint:** `GET /api/orders`

**Response:**
```json
[
  {
    "orderId": "ORD-...",
    "userId": 1,
    "total": 47630000.0,
    "status": "CONFIRMED",
    ...
  }
]
```

**Curl:**
```bash
curl http://localhost:8080/api/orders
```

---

## 4. Get Order by ID

**Endpoint:** `GET /api/orders/{orderId}`

**Parameters:**
- `orderId` (path) - Order ID

**Response:**
```json
{
  "orderId": "ORD-1718265600000-000001-5432",
  ...
}
```

**Curl:**
```bash
curl http://localhost:8080/api/orders/ORD-1718265600000-000001-5432
```

---

## 5. Get User Orders

**Endpoint:** `GET /api/orders/user/{userId}`

**Parameters:**
- `userId` (path) - User ID

**Response:**
```json
[
  {
    "orderId": "ORD-...",
    "userId": 1,
    ...
  }
]
```

**Curl:**
```bash
curl http://localhost:8080/api/orders/user/1
```

---

## 6. Cancel Order

**Endpoint:** `DELETE /api/orders/{orderId}`

**Parameters:**
- `orderId` (path) - Order ID

**Response:**
```
Order ORD-... has been cancelled
```

**Curl:**
```bash
curl -X DELETE http://localhost:8080/api/orders/ORD-1718265600000-000001-5432
```

---

## Error Responses

### 400 Bad Request
```json
{
  "error": "VALIDATION_FAILED",
  "message": "Order must contain at least one item"
}
```

### 404 Not Found
```json
{
  "error": "ORDER_NOT_FOUND",
  "message": "Order ORD-... not found"
}
```

### 500 Internal Server Error
```json
{
  "error": "SERVER_ERROR",
  "message": "An unexpected error occurred"
}
```

## 📚 Related Docs

- [API Examples](EXAMPLES.md)
- [Testing Guide](../06-development/TESTING.md)
- [Quick Start](../01-getting-started/QUICK_START.md)

---

**Base URL:** http://localhost:8080/api/orders
