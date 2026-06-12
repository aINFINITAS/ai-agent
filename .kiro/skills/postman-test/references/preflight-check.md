# Pre-flight Check

Always verify server is running before executing API calls.

---

## Before Calling API

**Always check if server is running first:**

```bash
# Try health check endpoint
curl -X GET "http://localhost:{PORT}{PREFIX}/health" --max-time 5
```

---

## If Health Check Fails

### 1. Ask User

```
⚠️ Cannot connect to server at localhost:{PORT}

Is the server currently running?

Options:
1. Yes, server is running (I'll check the port/endpoint)
2. No, I'm updating code (skip API test for now)
3. Let me start the server (I'll wait)
```

### 2. If User Says "No, I'm updating code"

```
Understood. I'll skip the API test since you're currently working on the code.

Would you like me to:
- Review the code you're working on?
- Help with the implementation?
- Prepare test data for when server is ready?
```

### 3. If User Says "Let me start the server"

```
Take your time. Let me know when the server is ready and I'll run the test.

Typical server start commands:
- Spring Boot: cd server && gradlew bootRun
- Node.js: npm start or node server.js
```

---

## Health Check Patterns

### Spring Boot

```bash
# Actuator endpoint (most common)
curl -X GET "http://localhost:8082/actuator/health"

# Custom health endpoint
curl -X GET "http://localhost:8082/api/health"

# Simple root endpoint
curl -X GET "http://localhost:8082/"
```

### Express/Node.js

```bash
# Standard health endpoint
curl -X GET "http://localhost:3000/health"

# With API prefix
curl -X GET "http://localhost:3000/api/health"

# Root endpoint
curl -X GET "http://localhost:3000/"
```

### Custom Health Check

```bash
# Try the simplest GET endpoint
curl -X GET "http://localhost:{PORT}{PREFIX}/" --max-time 5
```

---

## Health Check Response Examples

### Success (Server Running)

```bash
# HTTP 200
{"status":"UP"}

# or
OK

# or
{"health":"healthy"}
```

### Failure (Server Not Running)

```bash
# Connection refused
curl: (7) Failed to connect to localhost port 8082: Connection refused

# Connection timeout
curl: (28) Connection timed out after 5001 milliseconds
```

---

## Agent Decision Flow

```
1. Try health check
   ├─ Success (200 OK) → Proceed with API test
   └─ Failure → Ask user

2. User response:
   ├─ "Yes, running" → Check port/endpoint configuration
   ├─ "No, updating code" → Skip test, offer to help with code
   └─ "Let me start server" → Wait for user confirmation
```
