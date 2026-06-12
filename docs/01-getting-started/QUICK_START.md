# 🚀 Quick Start Guide

## ⚡ Chạy Nhanh (3 Bước)

### Bước 1: Start Mock Server

```bash
cd mock-server
npm install  # Chỉ lần đầu tiên
npm start
```

✅ **Kiểm tra:** http://localhost:18083 hiển thị danh sách endpoints

### Bước 2: Start Order Service

```bash
cd server
run.bat  # Windows
```

hoặc

```bash
cd server
./gradlew bootRun  # Linux/Mac
```

✅ **Kiểm tra:** http://localhost:8080/api/orders/health trả về `Order Service is running`

### Bước 3: Test API

**Option A - Script tự động (PowerShell):**
```powershell
cd server
.\test-api.ps1
```

**Option B - Curl:**
```bash
curl http://localhost:8080/api/orders/health
```

**Option C - Đặt hàng thử:**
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

## 🎯 Kết Quả Mong Đợi

Sau khi đặt hàng thành công, bạn sẽ nhận được:

```json
{
  "orderId": "ORD-1718265600000-000001-5432",
  "userId": 1,
  "userName": "Nguyen Van A",
  "total": 23780000.0,
  "status": "CONFIRMED",
  "trackingNumber": "TRK-SOU-00005432-2",
  "estimatedDeliveryDate": "2026-06-16T10:30:00Z",
  "loyaltyPointsEarned": "You earned 7134 loyalty points!"
}
```

## ❌ Troubleshooting

**Mock Server không start?**
```bash
cd mock-server
rm -rf node_modules package-lock.json
npm install
npm start
```

**Order Service không build?**
```bash
cd server
./gradlew clean build -x test
```

**Port bị chiếm?**
Sửa `server/src/main/resources/application.properties`:
```properties
server.port=8081  # Thay đổi từ 8080
```

## 📚 Bước Tiếp Theo

- [Thiết lập chi tiết](SETUP.md) - Cài đặt và cấu hình
- [API Endpoints](../03-api-docs/ENDPOINTS.md) - Tất cả các API
- [Testing Guide](../06-development/TESTING.md) - Hướng dẫn test

---

**🎉 Chúc mừng! Hệ thống đã sẵn sàng hoạt động.**
