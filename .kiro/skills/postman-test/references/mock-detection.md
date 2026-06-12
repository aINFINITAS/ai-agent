# Mock System Detection

Guide for detecting mock/test data system type and providing appropriate fix suggestions.

---

## Auto-Detect Mock Implementation

Check project structure to identify mock system type:

### 1. File-based Mock (json-server, JSON files)

**Look for:**
```bash
- mock-server/db.json
- mocks/data.json
- data/db.json
- package.json with "json-server"
```

**Detection command:**
```bash
dir /s /b db.json
dir /s /b package.json
```

---

### 2. Mock API Server (WireMock, MockServer)

**Look for:**
```bash
- Dockerfile or docker-compose.yml with mock service
- wiremock/ directory
- mockserver/ directory
- mock-api/ directory
```

**Detection command:**
```bash
dir /s /b docker-compose.yml
dir /s /b Dockerfile
```

---

### 3. In-Memory Mock (H2, embedded DB)

**Look for in application.properties:**
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.h2.console.enabled=true
```

**Detection command:**
```bash
type application.properties | findstr "h2:mem"
```

---

### 4. Database Mock (Test DB, Docker DB)

**Look for:**
```bash
- docker-compose.yml with db service (postgres, mysql)
- testdata.sql or schema.sql
- application-test.properties
- db/migrations/ directory
```

**Detection command:**
```bash
dir /s /b docker-compose.yml
dir /s /b testdata.sql
```

---

## Fix Suggestions by Type

### 1. File-based Mock (JSON)

```
🔧 Mock Data Update Required

Mock Type: File-based (json-server)
File: mock-server/db.json

Action:
1. Open mock-server/db.json
2. Add the missing data:

{
  "products": [
    {
      "id": 5,
      "name": "New Product",
      "price": 49.99,
      "stock": 100
    }
  ]
}

3. Save the file
4. Mock server should auto-reload, or restart:
   cd mock-server
   npm run start:middlewares
```

---

### 2. Mock API Server

```
🔧 Mock Data Update Required

Mock Type: API-based Mock Server
Endpoint: POST http://localhost:18083/api/admin/products

Action:
1. Add product via API:

curl -X POST "http://localhost:18083/api/admin/products" \
  -H "Content-Type: application/json" \
  --data-raw '{"id":5,"name":"New Product","price":49.99,"stock":100}'

2. Verify:
curl -X GET "http://localhost:18083/products/5"
```

---

### 3. In-Memory Database (H2)

```
🔧 Mock Data Update Required

Mock Type: In-Memory Database (H2)

Option 1 - SQL Script:
1. Create or update: src/test/resources/data.sql
2. Add:

INSERT INTO products (id, name, price, stock) 
VALUES (5, 'New Product', 49.99, 100);

3. Restart server to reload data

Option 2 - H2 Console:
1. Access: http://localhost:8082/h2-console
2. JDBC URL: jdbc:h2:mem:testdb
3. Run SQL:

INSERT INTO products VALUES (5, 'New Product', 49.99, 100, 'Electronics');
```

---

### 4. Docker Database

```
🔧 Mock Data Update Required

Mock Type: Docker Database (PostgreSQL/MySQL)

Option 1 - SQL Script:
1. Create migration: db/migrations/add_test_data.sql
2. Add:

INSERT INTO products (id, name, price, stock, category) 
VALUES (5, 'New Product', 49.99, 100, 'Electronics');

3. Run migration or restart docker-compose:
   docker-compose down
   docker-compose up -d

Option 2 - Direct DB Insert:
docker exec -it <container_name> psql -U user -d dbname \
  -c "INSERT INTO products VALUES (5, 'New Product', 49.99, 100);"

Option 3 - MySQL:
docker exec -it <container_name> mysql -u user -p dbname \
  -e "INSERT INTO products VALUES (5, 'New Product', 49.99, 100);"
```

---

## Detection Logic

```
Decision tree:

1. Check for mock-server/db.json or similar
   ├─ Found → File-based Mock
   └─ Not found → Continue

2. Check for docker-compose.yml with mock service
   ├─ Found → Mock API Server
   └─ Not found → Continue

3. Check application.properties for h2:mem
   ├─ Found → In-Memory Database
   └─ Not found → Continue

4. Check for docker-compose.yml with database service
   ├─ Found → Docker Database
   └─ Not found → Ask user

5. Ask user: "What type of mock/test data system are you using?"
```

---

## Common Mock Data Scenarios

### Scenario 1: Missing User

```
❌ Error: User with id 1 not found

🔧 Fix (File-based Mock):

Add to mock-server/db.json:
{
  "users": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "role": "customer"
    }
  ]
}
```

---

### Scenario 2: Missing Product

```
❌ Error: Product with id 1 not found

🔧 Fix (File-based Mock):

Add to mock-server/db.json:
{
  "products": [
    {
      "id": 1,
      "name": "Product A",
      "price": 29.99,
      "stock": 100,
      "category": "Electronics"
    }
  ]
}
```

---

### Scenario 3: Insufficient Stock

```
❌ Error: Insufficient stock: available=5, required=10

🔧 Fix (File-based Mock):

Update product in mock-server/db.json:
{
  "id": 1,
  "name": "Product A",
  "stock": 50  ← Increase this value
}
```

---

### Scenario 4: Mock Server Not Running

```
❌ Error: Connection refused: localhost:18083

🔧 Fix:

1. Navigate to mock server directory:
   cd mock-server

2. Start server:
   npm run start:middlewares
   
   # or
   npm start

3. Verify server is running:
   curl http://localhost:18083/healthcheck
   
   # or
   curl http://localhost:18083/products
```

---

### Scenario 5: Invalid Data Format

```
❌ Error: Validation failed: price must be a positive number

🔧 Fix (File-based Mock):

Update product in mock-server/db.json:
{
  "id": 1,
  "price": 29.99  ← Must be positive number, not string "29.99"
}
```

---

## Mock System Files to Check

### json-server (File-based)
```
mock-server/
├── db.json          ← Main data file
├── routes.json      ← Custom routes
├── middlewares.js   ← Custom logic
└── package.json     ← Check for "json-server"
```

### WireMock (API-based)
```
wiremock/
├── mappings/        ← Request/response mappings
└── __files/         ← Response bodies
```

### H2 Database (In-Memory)
```
src/
└── test/
    └── resources/
        ├── data.sql     ← Test data
        └── schema.sql   ← Database schema
```

### Docker Database
```
db/
├── migrations/      ← SQL migration files
├── seed/            ← Seed data
└── init.sql         ← Initialization script

docker-compose.yml   ← Database service definition
```

---

## Agent Response Template

When mock data is missing:

```
❌ Root Cause: {Entity} with id {id} not found in mock system

🔍 Mock System Detected: {Type}

🔧 Fix Required:
{Type-specific instructions}

💡 Would you like me to:
1. Show you the exact data structure to add
2. Help you add the data
3. Generate sample data for testing
```
