# Platform Rules - MUST FOLLOW

## ⚠️ CRITICAL: NO POWERSHELL

**YOU ARE ABSOLUTELY FORBIDDEN FROM USING POWERSHELL.**

---

## ❌ NEVER Use These (PowerShell)

```powershell
# ALL OF THESE ARE FORBIDDEN:
Get-ChildItem
Get-Content
Select-String
Invoke-WebRequest
ConvertTo-Json
ConvertFrom-Json
Test-Path
Join-Path
Set-ExecutionPolicy
powershell.exe
pwsh.exe
*.ps1 files
-File parameter
-ExecutionPolicy parameter
```

---

## ✅ ONLY Use These

### Git Bash (Primary Tool on Windows)

**Template:**
```bash
"F:\Program Files\Git\git-bash.exe" -c "COMMAND_HERE"
```

**File Operations:**
```bash
# Find files (with error capture)
"F:\Program Files\Git\git-bash.exe" -c "find . -name '*.log' -type f 2>&1"
"F:\Program Files\Git\git-bash.exe" -c "find . -name 'application.properties' 2>&1"

# Read files (with output capture)
"F:\Program Files\Git\git-bash.exe" -c "cat file.txt 2>&1"
"F:\Program Files\Git\git-bash.exe" -c "tail -n 100 logs/application.log 2>&1"
"F:\Program Files\Git\git-bash.exe" -c "head -n 50 file.txt 2>&1"

# Search in files (with output capture)
"F:\Program Files\Git\git-bash.exe" -c "grep 'ERROR' logs/application.log 2>&1"
"F:\Program Files\Git\git-bash.exe" -c "grep -r 'server.port' . 2>/dev/null"
```

**API Calls:**
```bash
# GET (with silent mode and status capture)
"F:\Program Files\Git\git-bash.exe" -c "curl -s -w '\nHTTP_STATUS:%{http_code}\n' -X GET 'http://localhost:8080/api/orders' 2>&1"

# POST with JSON (silent mode, status capture)
"F:\Program Files\Git\git-bash.exe" -c "curl -s -w '\nHTTP_STATUS:%{http_code}\n' -X POST 'http://localhost:8080/api/orders' -H 'Content-Type: application/json' --data-raw '{\"userId\":1}' 2>&1"

# With timing info
"F:\Program Files\Git\git-bash.exe" -c "curl -s -w '\nHTTP_STATUS:%{http_code}\nTIME:%{time_total}s\n' -X GET 'http://localhost:8080/api/orders' 2>&1"
```

**Critical flags to prevent terminal flash:**
- `2>&1` - Redirect stderr to stdout (captures ALL output)
- `-s` - Silent mode for curl (no progress bar that causes flash)
- `-w '...'` - Write format string for status/timing info

### CMD (Fallback Only)

**Use ONLY when Git Bash is not available or for very simple operations.**

```cmd
# Find files
dir /s /b *.log
dir /s /b application.properties

# Read files
type logs\application.log
type application.properties

# Search in files
findstr "ERROR" logs\application.log
findstr "server.port" application.properties

# Navigation
cd server
cd ..
```

**CMD Limitations:**
- No tail/head commands
- No grep (use findstr - limited)
- No curl (must use Git Bash)
- No pipe operations

---

## Decision Tree

```
Need to:
├─ Execute curl command?
│  └─ Use Git Bash (CMD cannot do curl)
│
├─ Search for files?
│  ├─ Simple search → CMD: dir /s /b *.log
│  └─ Complex search → Git Bash: find . -name '*.log'
│
├─ Read file contents?
│  ├─ Entire file → CMD: type file.txt
│  └─ Last N lines → Git Bash: tail -n 100 file.txt
│
├─ Search in files?
│  ├─ Simple text → CMD: findstr "text" file.txt
│  └─ Regex pattern → Git Bash: grep 'pattern' file.txt
│
└─ Complex operations?
   └─ Always use Git Bash
```

---

## Why No PowerShell?

1. **User requirement** - User explicitly requested no PowerShell
2. **Consistency** - Git Bash provides same commands across Windows/Linux/Mac
3. **Portability** - Skill should work on any system with Git installed
4. **Simplicity** - Fewer command variations to maintain

---

## Quick Reference

| Task | Git Bash | CMD |
|------|----------|-----|
| Find files | `find . -name '*.log'` | `dir /s /b *.log` |
| Read file | `cat file.txt` | `type file.txt` |
| Last N lines | `tail -n 100 file.txt` | ❌ Not available |
| Search text | `grep 'ERROR' file.txt` | `findstr "ERROR" file.txt` |
| Curl API | `curl -X GET 'url'` | ❌ Not available |
| Regex search | `grep -E 'pattern' file` | ❌ Limited with findstr |

---

## Checking Your Commands

Before executing, ask yourself:

1. ✅ Does it start with `"F:\Program Files\Git\git-bash.exe" -c` or is it a CMD command?
2. ❌ Does it contain `Get-`, `Select-`, `Invoke-`, `ConvertTo-`, `ConvertFrom-`?
3. ❌ Does it use `.ps1` files?
4. ❌ Does it use `powershell` or `pwsh`?

If ANY answer to questions 2-4 is YES → **DON'T USE IT!**

---

## Examples of Violations

### ❌ WRONG - Using PowerShell

```powershell
# Violation 1
Get-ChildItem -Recurse -Filter "*.log"

# Violation 2
Get-Content logs/application.log -Tail 100

# Violation 3
Select-String -Path file.log -Pattern "ERROR"

# Violation 4
Invoke-WebRequest -Uri "http://localhost:8080/api/orders"

# Violation 5
powershell -ExecutionPolicy Bypass -File script.ps1

# Violation 6
$body = @{userId=1} | ConvertTo-Json
```

### ✅ CORRECT - Using Git Bash

```bash
# Correct 1
"F:\Program Files\Git\git-bash.exe" -c "find . -name '*.log' -type f"

# Correct 2
"F:\Program Files\Git\git-bash.exe" -c "tail -n 100 logs/application.log"

# Correct 3
"F:\Program Files\Git\git-bash.exe" -c "grep 'ERROR' file.log"

# Correct 4
"F:\Program Files\Git\git-bash.exe" -c "curl -X GET 'http://localhost:8080/api/orders'"

# Correct 5
"F:\Program Files\Git\git-bash.exe" -c "bash script.sh"

# Correct 6 - JSON in curl
"F:\Program Files\Git\git-bash.exe" -c "curl -X POST 'http://localhost:8080/api/orders' --data-raw '{\"userId\":1}'"
```

---

## Remember

**POWERSHELL = FORBIDDEN**

**GIT BASH = PRIMARY TOOL**

**CMD = FALLBACK FOR SIMPLE TASKS**

---

**Last Updated:** 2026-06-13
