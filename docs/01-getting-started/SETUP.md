# ⚙️ Cài Đặt Chi Tiết

## 📋 Yêu Cầu Hệ Thống

### Bắt Buộc
- **Java:** JDK 21 trở lên (khuyến nghị Java 25)
- **Node.js:** Version 14+ (cho Mock Server)
- **Gradle:** Đã có sẵn (wrapper included)

### Kiểm Tra
```bash
# Kiểm tra Java
java -version

# Kiểm tra Node.js
node -v
npm -v

# Kiểm tra Gradle wrapper
cd server
./gradlew --version
```

## 🔧 Cài Đặt Mock Server

### 1. Di chuyển vào thư mục
```bash
cd mock-server
```

### 2. Cài đặt dependencies
```bash
npm install
```

### 3. Khởi động server
```bash
npm start
```

### 4. Xác nhận hoạt động
```bash
curl http://localhost:18083
```

**Kết quả mong đợi:** Danh sách endpoints có sẵn

## 🔧 Cài Đặt Order Service

### 1. Di chuyển vào thư mục
```bash
cd server
```

### 2. Build project
```bash
# Windows
gradlew.bat clean build -x test

# Linux/Mac
./gradlew clean build -x test
```

### 3. Chạy service
```bash
# Windows
run.bat

# Linux/Mac
./gradlew bootRun
```

### 4. Xác nhận hoạt động
```bash
curl http://localhost:8080/api/orders/health
```

**Kết quả mong đợi:** `Order Service is running`

## 📝 Cấu Hình

### application.properties

Location: `server/src/main/resources/application.properties`

```properties
# Server Configuration
server.port=8080
spring.application.name=order-service

# Mock Server URL
mock.server.url=http://localhost:18083

# Logging
logging.level.root=INFO
logging.level.com.ns.server=DEBUG
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
```

### Thay Đổi Cổng

Nếu cổng 8080 đã được sử dụng:

```properties
server.port=8081  # Hoặc cổng khác
```

## 🚦 Kiểm Tra Hoàn Chỉnh

### 1. Mock Server Ready
```bash
curl http://localhost:18083/users
curl http://localhost:18083/products
```

### 2. Order Service Ready
```bash
curl http://localhost:8080/api/orders/health
```

### 3. Integration Works
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": [{"productId": 1, "quantity": 1}],
    "shippingAddress": "Test Address",
    "billingAddress": "Test Address",
    "paymentMethod": "COD"
  }'
```

## 🎯 Ports Used

| Service | Port | URL |
|---------|------|-----|
| Mock Server | 18083 | http://localhost:18083 |
| Order Service | 8080 | http://localhost:8080 |

## 📚 Next Steps

- [Quick Start](QUICK_START.md) - Chạy nhanh 3 bước
- [API Documentation](../03-api-docs/ENDPOINTS.md) - Tài liệu API
- [Testing](../06-development/TESTING.md) - Hướng dẫn test

---

**✅ Setup Complete!**
