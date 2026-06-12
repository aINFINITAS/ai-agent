# 🔧 Xử Lý Lỗi Runtime

## 🚨 Mock Server Issues

### Mock Server Không Khởi Động

**Triệu chứng:**
```
Error: Cannot find module 'json-server'
```

**Giải pháp:**
```bash
cd mock-server
rm -rf node_modules package-lock.json
npm install
npm start
```

### Port 18083 Đã Được Sử Dụng

**Triệu chứng:**
```
Error: listen EADDRINUSE: address already in use :::18083
```

**Giải pháp:**
```bash
# Windows
netstat -ano | findstr :18083
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:18083 | xargs kill -9
```

## 🚨 Order Service Issues

### Cannot Connect to Mock Server

**Triệu chứng:**
```
Connection refused: http://localhost:18083
```

**Checklist:**
1. Mock Server đang chạy?
   ```bash
   curl http://localhost:18083
   ```

2. URL cấu hình đúng?
   ```properties
   # application.properties
   mock.server.url=http://localhost:18083
   ```

3. Port đúng?
   - Mock Server: 18083
   - Order Service: 8080

### User Not Found (404)

**Triệu chứng:**
```
User with ID 1 not found
```

**Giải pháp:**
Kiểm tra Mock Server có data:
```bash
curl http://localhost:18083/users
```

Nếu empty, kiểm tra `mock-server/db.json`

### Product Not Found (404)

**Triệu chứng:**
```
Product with ID 1 not found
```

**Giải pháp:**
```bash
curl http://localhost:18083/products
```

Đảm bảo `db.json` có products

### Validation Errors

**Triệu chứng:**
```
Validation failed: Missing required fields
```

**Checklist:**
- `userId` có trong request?
- `items` array không empty?
- `shippingAddress` có giá trị?
- `billingAddress` có giá trị?
- `paymentMethod` hợp lệ?

**Example valid request:**
```json
{
  "userId": 1,
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ],
  "shippingAddress": "123 Test St",
  "billingAddress": "123 Test St",
  "paymentMethod": "COD"
}
```

### Payment Failed

**Triệu chứng:**
```
Payment processing failed
```

**Valid payment methods:**
- `COD` - Cash on Delivery
- `CREDIT_CARD`
- `DEBIT_CARD`
- `BANK_TRANSFER`
- `E_WALLET`

### Insufficient Stock

**Triệu chứng:**
```
Insufficient stock for product X
```

**Giải pháp:**
- Giảm quantity trong request
- Hoặc reset inventory (restart service)

## 🔍 Debugging

### Enable Debug Logging

`application.properties`:
```properties
logging.level.com.ns.server=DEBUG
```

### View Logs

Service logs hiển thị 19 phases xử lý:
```
=== Starting Order Placement Process ===
Phase 1: Pre-Order Validation
Phase 2: Fetching User Information
...
Phase 19: Post-Order Processing
=== Order Completed Successfully ===
```

### Check Endpoint Health

```bash
# Order Service
curl http://localhost:8080/api/orders/health

# Mock Server
curl http://localhost:18083
```

## 🧪 Test Scenarios

### Simple Test
```bash
# Health check
curl http://localhost:8080/api/orders/health

# Get orders (should be [])
curl http://localhost:8080/api/orders
```

### Place Test Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": [{"productId": 1, "quantity": 1}],
    "shippingAddress": "Test",
    "billingAddress": "Test",
    "paymentMethod": "COD"
  }'
```

## 📚 Related Docs

- [Build Issues](BUILD_ISSUES.md)
- [API Endpoints](../03-api-docs/ENDPOINTS.md)
- [Testing Guide](../06-development/TESTING.md)

---

**Most Common Issues:** ✅ Documented
**Solutions Provided:** ✅ Complete
