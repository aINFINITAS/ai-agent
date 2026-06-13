# Changelog - Postman Test Skill

## Version 2.0 - Auto-Retry Loop with User Approval (2026-06-13)

### ✨ New Features

#### 🔄 Auto-Retry Loop
- Automatically detects fixable API errors
- Proposes intelligent fixes
- **Requires user approval before applying changes** ⚠️
- Supports up to 3 retry attempts
- 1-second delay between retries

#### 🧠 Intelligent Error Analysis ⭐ NEW
- **Context-aware decision making** - Analyzes existing mock data patterns
- **Smart Request vs Mock Data decisions** - Knows when to fix request or add data
- **Code snippet extraction** - Shows exact error location in source code
- **Stack trace parsing** - Reads application logs and pinpoints error
- **Pattern recognition** - Detects sequential vs random ID patterns

#### 🔧 Fixable Error Types
1. **MISSING_DATA (404)** - Analyzes if ID is valid or needs mock data
2. **VALIDATION_ERROR (400)** - Always fixes request (client-side errors)
3. **INSUFFICIENT_STOCK** - Decides based on quantity reasonableness
4. **MOCK_SERVER_DOWN** - Attempts to restart mock server

#### 💡 User Approval Modes

**Mode 1: Ask for Each Fix (Default)**
- Safest option
- Agent asks permission before each modification
- Recommended for all environments

**Mode 2: Auto-Approve All**
- Use with extreme caution
- Only for local development
- Skips approval prompts
- Enable: "Auto-approve all fixes"

**Mode 3: Dry-Run**
- Preview fixes without applying
- Educational/documentation purposes
- Enable: "Dry-run mode"

#### ⚠️ Safety Features

**Agent WILL ask approval before:**
- Modifying any files (mock-server/db.json, etc.)
- Restarting servers
- Changing significant request parameters

**Agent WILL NOT auto-fix:**
- Production data/APIs
- Authentication/credentials
- Source code files
- Database schemas
- Infrastructure configs

These require manual intervention only.

---

### 📋 Workflow Changes

**Old Workflow (v1.0):**
```
1. Execute API
2. Error? → Show error
3. Suggest manual fix
4. Stop
```

**New Workflow (v2.0):**
```
1. Execute API
2. Error?
   ├─ Fixable?
   │  ├─ Yes → Propose fix
   │  │  ├─ User approval? 
   │  │  │  ├─ Yes → Apply fix → Retry (up to 3x)
   │  │  │  └─ No → Stop, show manual instructions
   │  └─ No → Stop, show error details
   └─ Success → Return result
```

---

### 📚 New Documentation

#### New Files:
- `references/auto-retry-loop.md` - Complete auto-retry documentation

#### Updated Files:
- `SKILL.md` - Added auto-retry to main workflow
- All example outputs updated with user approval flow

---

### 🎯 Usage Examples

#### Example 1: User Approves Fix

```
User: "Test tạo order với productId=5"

Agent:
❌ Error: Product ID 5 not found (404)

🔧 Proposed Fix:
   Add product ID 5 to mock-server/db.json
   
   {
     "id": 5,
     "name": "Auto-Product-5",
     "price": 29.99,
     "stock": 100
   }

💡 Apply this fix and retry? (yes/no)

User: "yes"

Agent:
✅ Fix applied
✅ Retry successful: 201 Created
```

#### Example 2: User Declines Fix

```
User: "Test tạo order với productId=5"

Agent:
❌ Error: Product ID 5 not found (404)

🔧 Proposed Fix: Add product ID 5 to mock data
💡 Apply this fix and retry? (yes/no)

User: "no"

Agent:
❌ User declined fix. Stopping retry loop.

💡 To fix manually:
   1. Add product to mock-server/db.json
   2. Restart mock server
   3. Retry test
```

---

### 🔧 Configuration

**Default Settings:**
```javascript
MAX_RETRIES: 3
RETRY_DELAY: 1000ms
AUTO_FIX_ENABLED: true
REQUIRE_USER_APPROVAL: true  // ⚠️ Always ask
```

**Disable Auto-Retry:**
```
User: "Test nhưng đừng retry"
```

**Auto-Approve Mode (use carefully):**
```
User: "Auto-approve all fixes"
```

**Dry-Run Mode:**
```
User: "Preview fixes only"
```

---

### ⚠️ Breaking Changes

None. Auto-retry is additive and requires explicit user approval.

---

### 🐛 Bug Fixes

None. This is a new feature release.

---

### 📊 Impact

**Before (v1.0):**
- Manual intervention required for every error
- Copy/paste fixes into files
- Re-run tests manually
- Time-consuming iteration

**After (v2.0):**
- Intelligent fix proposals
- One-click approval and retry
- Faster development iteration
- User maintains full control via approval

---

### 🎓 Migration Guide

No migration needed. Existing tests work as before.

**To use new auto-retry:**
1. Run test as normal
2. When error occurs, wait for proposed fix
3. Type "yes" to approve, "no" to decline
4. Agent handles the rest

---

### 📝 Notes

- User approval is **REQUIRED by default** for safety
- Auto-approve mode should **only be used in local dev environments**
- All file modifications are logged in output
- Non-fixable errors (500, auth issues) skip retry loop
- Max 3 retries to prevent infinite loops

---

## Version 1.0 - Initial Release

### Features
- Pre-flight health checks
- Auto-detect server configuration
- Generate curl commands
- Postman import support
- Execute API calls with fallbacks
- Read and parse application logs
- Execution flow tracing
- Mock system detection
- Platform-specific command handling (Windows)

---

**Legend:**
- ✨ New Feature
- 🔧 Enhancement
- 🐛 Bug Fix
- ⚠️ Breaking Change
- 📚 Documentation
