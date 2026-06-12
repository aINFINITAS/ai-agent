# Execution Methods

Guide for executing curl commands on Windows with multiple fallback options.

---

## Agent Decision Flow

**DO NOT hard-code execution method. Agent should try available options in order:**

1. **Try direct curl** (if available in PATH)
2. **Try Git Bash** (if Git is installed)
3. **Try alternative methods** (wget, etc.)
4. **Ask user to use Postman** (fallback)

---

## Option 1 - Direct curl (Try First)

```bash
curl -s -w '\nHTTP_STATUS:%{http_code}\n' \
  -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{"userId":1}' 2>&1
```

**When it works:**
- curl is installed and in PATH
- Most straightforward method
- Use this for all future calls

**When it fails:**
- curl not found
- → Try Option 2

---

## Option 2 - Git Bash

```bash
"F:\Program Files\Git\git-bash.exe" -c "curl -s -w '\nHTTP_STATUS:%{http_code}\n' -X POST 'http://localhost:8082/api/orders' -H 'Content-Type: application/json' --data-raw '{\"userId\":1}' 2>&1"
```

**Important:** Escape double quotes inside JSON: `\"userId\":1`

**When it works:**
- Git Bash is installed
- Use this for all future calls

**When it fails:**
- Git Bash not at that path
- → Try Option 3

---

## Option 3 - Alternative Git Bash Paths

Try these paths in order:

```bash
# Path 1
"C:\Program Files\Git\bin\bash.exe" -c "curl ..."

# Path 2
"C:\Program Files\Git\usr\bin\bash.exe" -c "curl ..."

# Path 3
bash -c "curl ..."

# Path 4
git bash -c "curl ..."
```

**When it works:**
- Found Git Bash at different location
- Use this path for future calls

**When it fails:**
- Git not installed or not in standard location
- → Try Option 4

---

## Option 4 - Ask User (Fallback)

```
⚠️ I couldn't execute curl directly on your system.

However, I've already provided the curl command for Postman import above.

Please use Postman to:
1. Import the curl command (already provided)
2. Execute the request
3. Share the results if you need help analyzing them

Alternatively, if you have curl or Git Bash installed, let me know the correct path.
```

---

## Try and Adapt Pattern

```
Agent thinking process:

1. Try: curl -X GET "url"
   ├─ Works → Great! Use this for all future calls
   └─ Fails → Try next option

2. Try: "F:\Program Files\Git\git-bash.exe" -c "curl ..."
   ├─ Works → Use this for all future calls
   └─ Fails → Try next option

3. Try: bash -c "curl ..."
   ├─ Works → Use this for all future calls
   └─ Fails → Ask user

4. Inform user: "Please use Postman import (provided above)"
```

---

## Capture Full Response

### Basic Format

```bash
curl -s -w '\nHTTP_STATUS:%{http_code}\n' \
  -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{...}' 2>&1
```

### With Timing

```bash
curl -s -w '\nHTTP_STATUS:%{http_code}\nTIME_TOTAL:%{time_total}s\n' \
  -X POST "http://localhost:8082/api/orders" \
  -H "Content-Type: application/json" \
  --data-raw '{...}' 2>&1
```

### Key Flags

- `-s` - Silent mode (no progress bar)
- `-w '...'` - Write custom output format
- `2>&1` - Capture all output (stdout + stderr)

---

## What to Capture

1. **HTTP status code** (200, 201, 400, 404, 500, etc.)
2. **Response body** (JSON or error message)
3. **Response time** (optional)
4. **Connection errors** (if any)

---

## Example Output

### Success

```
{"orderId":"ORDER-123","status":"PENDING"}
HTTP_STATUS:201
TIME_TOTAL:0.523s
```

### Error (4xx/5xx)

```
{"error":"Product with id 5 not found"}
HTTP_STATUS:400
TIME_TOTAL:0.234s
```

### Connection Error

```
curl: (7) Failed to connect to localhost port 8082: Connection refused
```

---

## Response Parsing

### Parse HTTP Status

```bash
# Extract status code
echo "$response" | grep "HTTP_STATUS:" | cut -d':' -f2
```

### Parse Response Body

```bash
# Get everything before HTTP_STATUS line
echo "$response" | sed '/HTTP_STATUS:/,$d'
```

### Parse Time

```bash
# Extract time
echo "$response" | grep "TIME_TOTAL:" | cut -d':' -f2
```

---

## Common Issues

### Issue 1: curl not found

```
'curl' is not recognized as an internal or external command
```

**Solution:** Try Git Bash or ask user to use Postman

### Issue 2: Connection refused

```
curl: (7) Failed to connect to localhost port 8082: Connection refused
```

**Solution:** Server is not running. Run pre-flight check first.

### Issue 3: JSON parsing error

```
curl: (3) URL using bad/illegal format or missing URL
```

**Solution:** Check JSON escaping, especially in Git Bash (need `\"` for quotes)

### Issue 4: Timeout

```
curl: (28) Connection timed out after 5001 milliseconds
```

**Solution:** Server is slow or not responding. Check server logs.

---

## Platform-Specific Notes

### Windows CMD

- Use `&` for command chaining (not `&&`)
- Use `\` for line continuation
- Paths with spaces need quotes: `"C:\Program Files\..."`

### Git Bash on Windows

- Escape double quotes in JSON: `\"`
- Use forward slashes: `/c/Program Files/...`
- Can use Unix commands: `grep`, `tail`, `find`

### PowerShell

**❌ DO NOT USE PowerShell commands:**
- `Invoke-WebRequest`
- `Invoke-RestMethod`
- PowerShell scripts (`.ps1`)

**Reason:** Inconsistent behavior and hard to maintain
