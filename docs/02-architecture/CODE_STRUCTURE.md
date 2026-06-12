# 📁 Cấu Trúc Code

## Tổng Quan Cấu Trúc

```
server/src/main/java/com/ns/server/
├── ServerApplication.java          # Main application
├── client/
│   └── MockServerClient.java      # Mock Server integration
├── config/
│   └── AppConfig.java              # Spring configuration
├── controller/
│   └── OrderController.java        # REST endpoints
├── service/
│   ├── OrderService.java           # Main orchestration
│   ├── OrderValidationService.java # Validation logic
│   ├── InventoryService.java       # Warehouse management
│   ├── PricingService.java         # Pricing calculations
│   └── UserAnalyticsService.java   # User analytics
├── dto/
│   ├── OrderRequestDTO.java        # Request mapping
│   ├── OrderResponseDTO.java       # Response mapping
│   ├── OrderItemDTO.java
│   ├── UserDTO.java
│   ├── ProductDTO.java
│   ├── PostDTO.java
│   └── CommentDTO.java
└── exception/
    ├── OrderException.java
    └── GlobalExceptionHandler.java
```

## Chi Tiết Từng Layer

### 🎯 Controller Layer

**OrderController.java** (~70 lines)
- `POST /api/orders` - Place order
- `GET /api/orders` - Get all orders
- `GET /api/orders/{id}` - Get order by ID
- `GET /api/orders/user/{userId}` - Get user orders
- `DELETE /api/orders/{id}` - Cancel order
- `GET /api/orders/health` - Health check

### 🎯 Service Layer

**OrderService.java** (~450 lines)
```java
// Main methods:
placeOrder()           // 19-phase processing
getOrderById()
getAllOrders()
getUserOrders()
cancelOrder()
```

**PricingService.java** (~350 lines)
```java
// Pricing methods:
calculateItemPrice()           // 5 discount layers
calculateRoleDiscount()
calculateCategoryDiscount()
calculateQuantityDiscount()
calculateTimeDiscount()
applyCouponDiscount()
calculateTax()
calculateShippingFee()
calculateLoyaltyPoints()
```

**InventoryService.java** (~300 lines)
```java
// Inventory methods:
reserveStock()             // Concurrent-safe
allocateWarehouse()        // 3 warehouses
commitStockReduction()
checkAvailability()
generateLowStockWarning()
```

**UserAnalyticsService.java** (~300 lines)
```java
// Analytics methods:
analyzeUser()
calculateEngagementScore()
calculateTrustScore()
determineUserTier()
calculateOrderLimit()
```

**OrderValidationService.java** (~350 lines)
```java
// Validation methods:
validateOrder()
validateUser()
validateItems()
validateAddresses()
validatePaymentMethod()
validateBusinessRules()
```

### 🔌 Client Layer

**MockServerClient.java** (~150 lines)
```java
// Integration methods:
getUser(Long userId)
getAllUsers()
getProduct(Long productId)
getAllProducts()
getPostsByUserId(Long userId)
getAllComments()
isServerHealthy()
```

### 📦 DTO Layer

**Data Transfer Objects** - Mapping giữa layers

```java
OrderRequestDTO    // Client → Server
OrderResponseDTO   // Server → Client
OrderItemDTO       // Item details
UserDTO            // User data from Mock Server
ProductDTO         // Product data from Mock Server
PostDTO            // Post data for analytics
CommentDTO         // Comment data for analytics
```

### ⚠️ Exception Layer

**OrderException.java** - Custom exceptions
```java
VALIDATION_FAILED
USER_NOT_FOUND
PRODUCT_NOT_FOUND
INSUFFICIENT_STOCK
PAYMENT_FAILED
...
```

**GlobalExceptionHandler.java** - Centralized error handling

### ⚙️ Configuration

**AppConfig.java**
```java
@Bean
RestTemplate restTemplate()  // HTTP client

@Value("${mock.server.url}")
String mockServerUrl;
```

## Design Patterns Used

| Pattern | Usage | Location |
|---------|-------|----------|
| **Layered Architecture** | Separation of concerns | Overall |
| **Service Layer** | Business logic isolation | Services |
| **DTO Pattern** | Data transfer | DTOs |
| **Builder Pattern** | Complex object creation | DTOs |
| **Singleton** | Spring beans | Services |
| **Strategy** | Multiple pricing strategies | PricingService |
| **Template Method** | Order processing phases | OrderService |
| **Factory** | Order ID generation | OrderService |

## Dependencies Flow

```
Controller
    ↓
OrderService
    ↓
├─→ OrderValidationService
├─→ InventoryService
├─→ PricingService
├─→ UserAnalyticsService
    └─→ MockServerClient
```

## Code Organization Principles

### ✅ SOLID Principles

- **Single Responsibility**: Mỗi service có một nhiệm vụ rõ ràng
- **Open/Closed**: Mở rộng qua inheritance và composition
- **Liskov Substitution**: DTOs có thể thay thế nhau
- **Interface Segregation**: Clients chỉ phụ thuộc vào methods cần thiết
- **Dependency Inversion**: Phụ thuộc vào abstractions (Spring DI)

### ✅ Clean Code

- Meaningful names
- Small methods
- DRY (Don't Repeat Yourself)
- Comprehensive error handling
- Detailed logging

### ✅ Spring Boot Best Practices

- Constructor injection
- @Service annotations
- @RestController for REST APIs
- @Value for configuration
- Exception handling với @ControllerAdvice

## 📚 Learn More

- [Architecture Overview](OVERVIEW.md)
- [Integration Details](INTEGRATION.md)
- [Code Stats](../06-development/STATS.md)

---

**Architecture:** Clean & Layered
**Patterns:** 8+ design patterns
**Quality:** Production-ready
