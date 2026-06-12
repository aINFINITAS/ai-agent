# 🔗 Mock Server Integration

## Tổng Quan

Order Service tích hợp với Mock Server để lấy dữ liệu:
- **Mock Server:** http://localhost:18083
- **Client Class:** MockServerClient.java
- **Endpoints:** 7 integration points

## Integration Architecture

```
Order Service
    ↓
MockServerClient
    ↓ HTTP REST Calls
Mock Server (json-server)
    ↓
db.json (data storage)
```

## MockServerClient Methods

### 1. User Data

```java
// Get single user
UserDTO getUser(Long userId)
→ GET http://localhost:18083/users/{userId}

// Get all users
List<UserDTO> getAllUsers()
→ GET http://localhost:18083/users
```

**Usage:**
- User validation
- User info for order response
- Role-based discounts

### 2. Product Data

```java
// Get single product
ProductDTO getProduct(Long productId)
→ GET http://localhost:18083/products/{productId}

// Get all products
List<ProductDTO> getAllProducts()
→ GET http://localhost:18083/products
```

**Usage:**
- Product validation
- Price information
- Category-based discounts
- Stock availability

### 3. Social Data (Analytics)

```java
// Get user posts
List<PostDTO> getPostsByUserId(Long userId)
→ GET http://localhost:18083/posts?userId={userId}

// Get all comments
List<CommentDTO> getAllComments()
→ GET http://localhost:18083/comments
```

**Usage:**
- Engagement score calculation
- Trust score calculation
- User tier determination
- Order limit recommendations

### 4. Health Check

```java
// Check server health
boolean isServerHealthy()
→ GET http://localhost:18083/
```

**Usage:**
- Pre-order validation
- Service availability check

## Data Flow

### Order Placement Flow

```
1. Client sends order request
   ↓
2. OrderService receives request
   ↓
3. MockServerClient.getUser(userId)
   → Fetch user info
   ↓
4. MockServerClient.getPostsByUserId(userId)
   → Fetch user posts for analytics
   ↓
5. MockServerClient.getAllComments()
   → Fetch comments for analytics
   ↓
6. UserAnalyticsService analyzes data
   → Calculate trust score
   ↓
7. For each item:
   MockServerClient.getProduct(productId)
   → Validate product & get price
   ↓
8. Process order with all collected data
```

## Mock Server Data

### Users (3 records)

```json
{
  "id": 1,
  "name": "Nguyen Van A",
  "email": "nguyenvana@example.com",
  "role": "admin",
  "phone": "+84901234567",
  "address": "123 Nguyen Hue, Quan 1, TP.HCM"
}
```

**Roles:**
- `admin` - 15% discount
- `premium` - 10% discount
- `user` - 0% discount

### Products (4 records)

```json
{
  "id": 1,
  "name": "Laptop Dell XPS 13",
  "price": 25000000,
  "category": "electronics",
  "stock": 15,
  "weight": 1.2
}
```

**Categories:**
- `electronics` - 5% discount, 12% tax
- `books` - 10% discount, 0% tax
- `clothing` - 15% discount, 10% tax
- `food` - 0% discount, 5% tax

### Posts (3 records)

```json
{
  "id": 1,
  "userId": 1,
  "title": "My first post",
  "body": "This is the content",
  "views": 100
}
```

**Used for:**
- Engagement score (posts count, views)

### Comments (3 records)

```json
{
  "id": 1,
  "postId": 1,
  "name": "Nguyen Van A",
  "email": "nguyenvana@example.com",
  "body": "Great post!"
}
```

**Used for:**
- Activity level analysis
- User engagement tracking

## Error Handling

### Connection Errors

```java
try {
    UserDTO user = mockServerClient.getUser(userId);
} catch (ResourceAccessException e) {
    throw new OrderException(
        "SERVER_UNAVAILABLE",
        "Mock server is not available"
    );
}
```

### Not Found (404)

```java
try {
    UserDTO user = mockServerClient.getUser(userId);
} catch (HttpClientErrorException.NotFound e) {
    throw new OrderException(
        "USER_NOT_FOUND",
        "User with ID " + userId + " not found"
    );
}
```

### Timeout

```java
// RestTemplate configured with timeouts
.setConnectTimeout(Duration.ofSeconds(5))
.setReadTimeout(Duration.ofSeconds(10))
```

## Configuration

### application.properties

```properties
# Mock Server URL
mock.server.url=http://localhost:18083

# Connection timeouts (if using RestTemplateBuilder)
spring.rest.connection-timeout=5000
spring.rest.read-timeout=10000
```

### AppConfig.java

```java
@Configuration
public class AppConfig {
    @Value("${mock.server.url}")
    private String mockServerUrl;
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
```

## Testing Integration

### Mock Server Running?

```bash
curl http://localhost:18083
```

### Test Each Endpoint

```bash
# Users
curl http://localhost:18083/users
curl http://localhost:18083/users/1

# Products
curl http://localhost:18083/products
curl http://localhost:18083/products/1

# Posts
curl http://localhost:18083/posts?userId=1

# Comments
curl http://localhost:18083/comments
```

## Troubleshooting

### Mock Server Not Running

**Symptom:** `Connection refused`

**Solution:**
```bash
cd mock-server
npm start
```

### Wrong Port

**Symptom:** `Cannot connect to localhost:18083`

**Check:** 
- Mock server port in `server.js`
- `mock.server.url` in `application.properties`

### Empty Response

**Symptom:** `[]` returned

**Check:**
- `mock-server/db.json` has data
- Correct endpoint URL
- Query parameters (for posts)

## 📚 Related Docs

- [Architecture Overview](OVERVIEW.md)
- [Code Structure](CODE_STRUCTURE.md)
- [Runtime Issues](../05-troubleshooting/RUNTIME_ISSUES.md)

---

**Endpoints Integrated:** 7
**Data Sources:** Users, Products, Posts, Comments
**Integration Method:** REST + JSON
