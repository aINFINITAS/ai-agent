# Postman Import Guide

Always provide a Postman-ready curl command for users to import.

---

## Curl Format for Postman

### Standard Format

```bash
curl -X {METHOD} "{URL}" \
  -H "Header-Name: Header-Value" \
  --data-raw '{JSON_BODY}'
```

### Examples

**GET Request:**
```bash
curl -X GET "http://localhost:8082/api/orders"
```

**GET with Query Parameters:**
```bash
curl -X GET "http://localhost:8082/api/orders?status=pending&page=1"
```

**POST with JSON:**
```bash
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":2}],"shippingAddress":"123 Main St","billingAddress":"123 Main St","paymentMethod":"credit_card"}'
```

**POST with Headers:**
```bash
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGc..." \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":2}]}'
```

**PUT Request:**
```bash
curl -X PUT "http://localhost:8082/api/orders/ORDER-123" \
  -H "Content-Type: application/json" \
  --data-raw '{"status":"shipped"}'
```

**DELETE Request:**
```bash
curl -X DELETE "http://localhost:8082/api/orders/ORDER-123"
```

---

## Import Instructions

Always include these instructions with the curl:

```
📮 Postman Import:

1. Copy the curl command above
2. Open Postman
3. Click "Import" (top left)
4. Select "Raw text" tab
5. Paste the curl command
6. Click "Continue"
7. Click "Import"

The request will be automatically created with:
- Correct HTTP method
- Full URL with parameters
- All headers
- Request body (if applicable)
```

---

## Format Rules

### ✅ DO

1. **Use standard curl format** (no Git Bash wrapper)
   ```bash
   curl -X POST "http://localhost:8082/api/orders" ...
   ```

2. **Use `--data-raw` for JSON** (not `-d` or `--data`)
   ```bash
   --data-raw '{"key":"value"}'
   ```

3. **Use double quotes for URLs**
   ```bash
   "http://localhost:8082/api/orders"
   ```

4. **Use single quotes for JSON body**
   ```bash
   --data-raw '{"userId":1}'
   ```

5. **Escape quotes in JSON if needed**
   ```bash
   --data-raw '{"name":"John \"Doe\""}'
   ```

6. **Include all headers explicitly**
   ```bash
   -H "Content-Type: application/json" \
   -H "Authorization: Bearer token"
   ```

7. **Use backslash for multi-line** (optional, improves readability)
   ```bash
   curl -X POST "http://localhost:8082/api/orders" \
     -H "Content-Type: application/json" \
     --data-raw '{"userId":1}'
   ```

### ❌ DON'T

1. **Don't use Git Bash wrapper in Postman curl**
   ```bash
   # ❌ WRONG for Postman
   "F:\Program Files\Git\git-bash.exe" -c "curl ..."
   ```

2. **Don't escape quotes unnecessarily**
   ```bash
   # ❌ WRONG
   --data-raw "{\"userId\":1}"
   
   # ✅ CORRECT
   --data-raw '{"userId":1}'
   ```

3. **Don't use `-d` or `--data`** (use `--data-raw`)
   ```bash
   # ❌ WRONG
   -d '{"userId":1}'
   
   # ✅ CORRECT
   --data-raw '{"userId":1}'
   ```

4. **Don't forget Content-Type header**
   ```bash
   # ❌ WRONG (missing header)
   curl -X POST "url" --data-raw '{"userId":1}'
   
   # ✅ CORRECT
   curl -X POST "url" -H "Content-Type: application/json" --data-raw '{"userId":1}'
   ```

---

## Response Format Template

Always provide curl in this format at the end of response:

```
---

📮 Postman Import (Copy this curl command):

curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":2}],"shippingAddress":"123 Main St","billingAddress":"123 Main St","paymentMethod":"credit_card"}'

To import into Postman:
1. Copy the curl command above
2. Open Postman → Click "Import" → "Raw text"
3. Paste and click "Continue" → "Import"
```

---

## Special Cases

### With Authentication Token

```bash
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  --data-raw '{"userId":1}'
```

### With Multiple Headers

```bash
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer token123" \
  -H "X-Request-ID: req-123456" \
  -H "X-API-Version: v1" \
  --data-raw '{"userId":1}'
```

### With Query Parameters

```bash
curl -X GET "http://localhost:8082/api/orders?userId=1&status=pending&page=1&pageSize=20"
```

### Complex JSON Body

```bash
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":2,"options":{"color":"red","size":"M"}},{"productId":2,"quantity":1}],"shippingAddress":"123 Main St, Apt 4B, Hanoi, Vietnam","billingAddress":"123 Main St, Apt 4B, Hanoi, Vietnam","paymentMethod":"credit_card","notes":"Please deliver after 6 PM"}'
```

### File Upload (Not directly supported in curl→Postman)

For file uploads, provide manual Postman setup instructions:

```
📮 For file upload, configure manually in Postman:

1. Create new POST request: http://localhost:8082/api/upload
2. Go to "Body" tab
3. Select "form-data"
4. Add key: "file", Type: "File"
5. Choose your file
6. Add other form fields as needed

curl equivalent (for reference):
curl -X POST "http://localhost:8082/api/upload" \
  -F "file=@/path/to/file.jpg" \
  -F "description=My file"
```

---

## Verification

After providing curl, mention:

```
✅ This curl command can be:
- Imported into Postman (copy → Import → Raw text)
- Executed directly in terminal (Linux/Mac/Git Bash)
- Saved for documentation or testing
```

---

## Common Issues

### Issue: Quotes in JSON not escaped properly

**Problem:**
```bash
# ❌ WRONG
--data-raw '{"name":"O'Reilly"}'
```

**Solution:**
```bash
# ✅ CORRECT
--data-raw '{"name":"O'\''Reilly"}'

# Or use double quotes and escape
--data-raw "{\"name\":\"O'Reilly\"}"
```

### Issue: Multi-line curl not working

**Problem:**
```bash
# ❌ WRONG (spaces after backslash)
curl -X POST "url" \  
  -H "Content-Type: application/json"
```

**Solution:**
```bash
# ✅ CORRECT (no spaces after backslash)
curl -X POST "url" \
  -H "Content-Type: application/json"
```

### Issue: Curl works in terminal but fails in Postman

**Check:**
1. Remove Git Bash wrapper if present
2. Ensure `--data-raw` is used (not `-d`)
3. Check quote types (single vs double)
4. Verify headers are included

---

## Examples by Endpoint Type

### Orders API

**Create Order:**
```bash
curl -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1,"items":[{"productId":1,"quantity":2}],"shippingAddress":"123 Main St","billingAddress":"123 Main St","paymentMethod":"credit_card"}'
```

**Get Order:**
```bash
curl -X GET "http://localhost:8082/api/orders/ORDER-1234567890"
```

**List Orders:**
```bash
curl -X GET "http://localhost:8082/api/orders"
```

**Update Order:**
```bash
curl -X PUT "http://localhost:8082/api/orders/ORDER-1234567890" \
  -H "Content-Type: application/json" \
  --data-raw '{"status":"shipped","trackingNumber":"TRACK-123"}'
```

**Cancel Order:**
```bash
curl -X DELETE "http://localhost:8082/api/orders/ORDER-1234567890"
```

### Users API

**Get User:**
```bash
curl -X GET "http://localhost:8082/api/users/1"
```

**Create User:**
```bash
curl -X POST "http://localhost:8082/api/users" \
  -H "Content-Type: application/json" \
  --data-raw '{"name":"John Doe","email":"john@example.com","role":"customer"}'
```

### Products API

**List Products:**
```bash
curl -X GET "http://localhost:8082/api/products?category=electronics&page=1&pageSize=20"
```

**Get Product:**
```bash
curl -X GET "http://localhost:8082/api/products/1"
```

**Search Products:**
```bash
curl -X POST "http://localhost:8082/api/products/search" \
  -H "Content-Type: application/json" \
  --data-raw '{"query":"laptop","filters":{"priceMin":500,"priceMax":2000},"sort":"price_asc"}'
```

---

**Last Updated:** 2026-06-13
