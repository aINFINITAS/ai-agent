# 🏗️ Tổng Quan Kiến Trúc

## 📊 Kiến Trúc Hệ Thống

```
┌─────────────────────────────────────────────────────┐
│  Client (Postman, curl, Browser)                   │
└──────────────────┬──────────────────────────────────┘
                   │ HTTP REST API
                   ▼
┌─────────────────────────────────────────────────────┐
│  Order Service (Port 8080)                          │
│  ┌───────────────────────────────────────────────┐  │
│  │ Controller Layer                              │  │
│  │  - OrderController                            │  │
│  └─────────────────┬─────────────────────────────┘  │
│                    │                                 │
│  ┌─────────────────▼─────────────────────────────┐  │
│  │ Service Layer (Core Logic - 1,650+ lines)    │  │
│  │  - OrderService           (450 lines)         │  │
│  │  - OrderValidationService (350 lines)         │  │
│  │  - InventoryService       (300 lines)         │  │
│  │  - PricingService         (350 lines)         │  │
│  │  - UserAnalyticsService   (300 lines)         │  │
│  └─────────────────┬─────────────────────────────┘  │
│                    │                                 │
│  ┌─────────────────▼─────────────────────────────┐  │
│  │ Client Layer                                  │  │
│  │  - MockServerClient       (150 lines)         │  │
│  └─────────────────┬─────────────────────────────┘  │
└────────────────────┼─────────────────────────────────┘
                     │ HTTP REST Calls
                     ▼
┌─────────────────────────────────────────────────────┐
│  Mock Server (Port 18083)                           │
│  - GET /users          - User data                  │
│  - GET /products       - Product catalog            │
│  - GET /posts          - User posts (analytics)     │
│  - GET /comments       - User comments (analytics)  │
└─────────────────────────────────────────────────────┘
```

## 📦 Các Thành Phần Chính

### 1. Controller Layer
- **OrderController**: Xử lý HTTP requests
- **Endpoints**: 6 REST endpoints
- **Responsibility**: Request/Response mapping

### 2. Service Layer
- **OrderService**: Điều phối 19 bước xử lý đơn hàng
- **OrderValidationService**: Validation logic
- **InventoryService**: Quản lý kho 3 warehouse
- **PricingService**: Tính giá phức tạp (5 discount layers)
- **UserAnalyticsService**: Phân tích hành vi user

### 3. Client Layer
- **MockServerClient**: Gọi API đến Mock Server
- **Integration**: 7 endpoints được tích hợp

### 4. Data Layer
- **DTOs**: 7 Data Transfer Objects
- **Storage**: In-memory (có thể thay bằng database)

## 🔄 Luồng Xử Lý Đơn Hàng (19 Phases)

```
1. Pre-Order Validation
   ↓
2. Fetch User (Mock Server)
   ↓
3. Analyze User (Posts + Comments)
   ↓
4. Validate Products (Mock Server)
   ↓
5. Comprehensive Validation
   ↓
6. Reserve Inventory
   ↓
7. Calculate Pricing (5 layers)
   ↓
8. Calculate Totals
   ↓
9. Verify Order Limits
   ↓
10. Allocate Warehouse
   ↓
11. Process Payment
   ↓
12. Generate Order ID
   ↓
13. Estimate Delivery
   ↓
14. Commit Stock
   ↓
15. Generate Warnings
   ↓
16. Calculate Loyalty Points
   ↓
17. Build Response
   ↓
18. Store Order
   ↓
19. Post-Order Actions
```

## 🎯 Design Patterns

- **Layered Architecture**: Controller → Service → Client
- **Service Layer Pattern**: Business logic separation
- **DTO Pattern**: Data transfer objects
- **Builder Pattern**: Complex object construction
- **Exception Handling**: Global exception handler

## 📊 Thống Kê

| Component | Files | Lines | Complexity |
|-----------|-------|-------|------------|
| Services | 5 | 1,650+ | ⭐⭐⭐⭐⭐ |
| Client | 1 | 150+ | ⭐⭐⭐ |
| Controller | 1 | 70+ | ⭐⭐ |
| DTOs | 7 | 170+ | ⭐ |
| Config | 2 | 45+ | ⭐ |
| **Total** | **18** | **2,150+** | **⭐⭐⭐⭐⭐** |

## 🔗 Integration Points

### Mock Server Endpoints
1. **GET /users/{id}** - Fetch user info
2. **GET /posts?userId={id}** - User posts for analytics
3. **GET /comments** - All comments for analytics
4. **GET /products/{id}** - Product details
5. **GET /users** - All users
6. **GET /products** - All products
7. **GET /** - Health check

## 🚀 Technology Stack

- **Java 25**: Programming language
- **Spring Boot 4.1.0**: Application framework
- **Gradle**: Build tool
- **Lombok**: Reduce boilerplate
- **RestTemplate**: HTTP client
- **Jackson**: JSON processing
- **SLF4J**: Logging

## 📚 Learn More

- [Code Structure](CODE_STRUCTURE.md) - Chi tiết cấu trúc code
- [Integration](INTEGRATION.md) - Tích hợp Mock Server
- [Features](../04-features/ORDER_PROCESSING.md) - Các tính năng

---

**Architecture:** Layered & Clean
**Quality:** Production-ready
**Scalability:** High
