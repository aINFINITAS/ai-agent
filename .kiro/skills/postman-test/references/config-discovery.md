# Configuration Discovery

Guide for auto-detecting server configuration from project files.

---

## Find Config Files

**Agent decides best method based on situation.**

### Option 1 - Search with find (if Git Bash available)

```bash
"F:\Program Files\Git\git-bash.exe" -c "find . -name 'application.properties' -o -name 'application.yml' | head -5 2>&1"
```

### Option 2 - Search with dir (CMD, always available)

```cmd
dir /s /b application.properties
dir /s /b application.yml
dir /s /b package.json
```

### Option 3 - Check common locations directly

```cmd
type server\src\main\resources\application.properties
type application.properties
type package.json
```

### Agent Decision Flow

1. Try the simplest method first (check common paths)
2. If not found, use search (dir or find)
3. If still not found, ask user

---

## Extract Configuration Values

Look for these keys in config files:

- `server.port` or `PORT` → Server port (default: 8080)
- `server.servlet.context-path` or `API_PREFIX` → API prefix (default: /api)
- `logging.file.name` → Log file path
- `mock.server.url` → Mock server URL

### Extract using available tools

**CMD:**
```cmd
type application.properties | findstr "server.port"
type application.properties | findstr "context-path"
type application.properties | findstr "logging.file"
```

**Git Bash (if needed):**
```bash
"F:\Program Files\Git\git-bash.exe" -c "grep 'server.port' application.properties 2>&1"
```

---

## If Configuration Not Found

Ask user:

```
I couldn't auto-detect your configuration. Please provide:
- Server port: ? (default: 8080)
- API prefix: ? (e.g., /api, /v1/api, or empty)
- Log file path: ? (e.g., logs/application.log)
```

---

## Common Configuration Locations

### Spring Boot (Java)
- `server/src/main/resources/application.properties`
- `server/src/main/resources/application.yml`
- `src/main/resources/application.properties`

### Node.js/Express
- `package.json` (check `scripts` and `config` sections)
- `.env` files
- `config/default.json`

### Docker
- `docker-compose.yml`
- `Dockerfile`

---

## Example Configuration Files

### application.properties (Spring Boot)
```properties
server.port=8082
server.servlet.context-path=/api
logging.file.name=logs/application.log
mock.server.url=http://localhost:18083
```

### package.json (Node.js)
```json
{
  "config": {
    "port": 3000,
    "api_prefix": "/api/v1"
  },
  "scripts": {
    "start": "node server.js"
  }
}
```

### .env (Node.js)
```bash
PORT=3000
API_PREFIX=/api
LOG_PATH=logs/app.log
MOCK_SERVER_URL=http://localhost:18083
```
