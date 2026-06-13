---
title: MCP Knowledge Search Server - Detailed Setup Guide
category: reference
project: ai-agent
service: MCP Server
tags: [mcp, setup, installation, configuration, troubleshooting]
last_updated: 2026-06-13
source: mcp_server/knowledge_search_server.py
---

# MCP Knowledge Search Server - Detailed Setup Guide

## Step 1: Install MCP Package

```bash
pip install mcp
```

Kiểm tra đã cài đặt:
```bash
python -c "import mcp; print('MCP installed:', mcp.__version__)"
```

---

## Step 2: Create Config File

### Option A: Automated (Recommended) ⭐

Run setup script:

```bash
# Windows
.kiro\knowledge\scripts\setup_mcp.bat

# Linux/Mac
.kiro/knowledge/scripts/setup_mcp.sh
```

Script will automatically:
- Install `mcp` package
- Create `.kiro/settings` folder in home directory
- Create `mcp.json` file with correct path
- Display results

### Option B: Manual Setup

#### 1. Create Config Directory

```bash
# Windows
mkdir %USERPROFILE%\.kiro\settings

# Linux/Mac
mkdir -p ~/.kiro/settings
```

#### 2. Create mcp.json File

**Windows**: `%USERPROFILE%\.kiro\settings\mcp.json`
**Linux/Mac**: `~/.kiro/settings/mcp.json`

```json
{
  "mcpServers": {
    "knowledge-search": {
      "command": "python",
      "args": [
        "F:/PROJECT/ai-agent/mcp_server/knowledge_search_server.py"
      ],
      "disabled": false,
      "autoApprove": [
        "search_knowledge",
        "get_context",
        "search_multiple",
        "list_services",
        "get_stats"
      ]
    }
  }
}
```

**⚠️ IMPORTANT**: 
- Replace `F:/PROJECT/ai-agent` with your actual path
- Use forward slashes `/` (not `\`)
- Path must be absolute, not relative

#### 3. Verify Config Path

```bash
# Check your path
cd f:\PROJECT\ai-agent
echo %CD%

# Path in config must match the output above
```

---

## Step 3: Test Server Locally (Optional but Recommended)

Before integrating with Kiro, test if server runs:

```bash
cd f:\PROJECT\ai-agent
python mcp_server/knowledge_search_server.py
```

**If OK**: Server will start and wait for input (no errors)
**If error**: Fix before continuing

Common errors:
- `ModuleNotFoundError: No module named 'mcp'` → Run `pip install mcp`
- `ImportError: agent_search` → Check scripts/agent_search.py exists
- Database errors → Run `python scripts/ingest.py`

---

## Step 4: Restart Kiro

### Method 1: Restart Application
1. Close Kiro completely
2. Open Kiro again

### Method 2: Reconnect MCP Servers (Faster)
1. Open Command Palette (`Ctrl+Shift+P` or `Cmd+Shift+P`)
2. Type "MCP"
3. Select "MCP: Reconnect All Servers"

---

## Step 5: Verify Connection

### Check 1: MCP Panel

1. Open Kiro sidebar
2. Look for "MCP Servers" or "Powers" panel
3. Should see "knowledge-search" server listed
4. Status should be "Connected" or green indicator

### Check 2: Available Tools

Server provides 5 tools:
- ✅ search_knowledge
- ✅ get_context
- ✅ search_multiple
- ✅ list_services
- ✅ get_stats

### Check 3: Output Panel

1. Open Output Panel (View → Output)
2. Select "MCP" from dropdown
3. Look for logs like:
   ```
   [knowledge-search] Server started
   [knowledge-search] Connected
   ```

---

## Step 6: Test in Chat

Try these prompts:

### Test 1: Basic Search
```
Search the knowledge base for payment processing
```

Agent should use `search_knowledge` tool.

### Test 2: Get Context
```
Get me context about order placement with max 2000 tokens
```

Agent should use `get_context` tool.

### Test 3: List Services
```
What services are documented in the knowledge base?
```

Agent should use `list_services` tool.

### Test 4: Statistics
```
Show me statistics about the knowledge base
```

Agent should use `get_stats` tool.

### Test 5: Multiple Topics
```
Search for information about payment, orders, and inventory
```

Agent should use `search_multiple` tool.

---

## Troubleshooting

### Problem 1: Server Not Showing in MCP Panel

**Solutions:**
1. Check config file location:
   ```bash
   # Windows
   type %USERPROFILE%\.kiro\settings\mcp.json
   
   # Linux/Mac
   cat ~/.kiro/settings/mcp.json
   ```

2. Verify path in config is correct:
   - Must be absolute path
   - Use forward slashes `/`
   - Point to `knowledge_search_server.py`

3. Check config syntax (valid JSON):
   - No trailing commas
   - Proper quotes
   - Balanced brackets

4. Restart Kiro (not just reconnect)

### Problem 2: Server Shows But Tools Don't Work

**Solutions:**
1. Check database is indexed:
   ```bash
   python scripts/status.py
   ```

2. If not indexed:
   ```bash
   python scripts/ingest.py
   ```

3. Check server logs in Output panel

4. Test server directly:
   ```bash
   python mcp_server/knowledge_search_server.py
   ```

### Problem 3: Import Errors

**Error:** `ModuleNotFoundError: No module named 'agent_search'`

**Solution:**
```bash
# Check file exists
dir scripts\agent_search.py

# If missing, file should exist in project
```

**Error:** `ModuleNotFoundError: No module named 'mcp'`

**Solution:**
```bash
pip install mcp
```

**Error:** `ModuleNotFoundError: No module named 'lancedb'`

**Solution:**
```bash
pip install -r scripts/requirements.txt
```

### Problem 4: Path Issues

**Error in logs:** `File not found` or `No such file`

**Solution:**
1. Get absolute path:
   ```bash
   cd f:\PROJECT\ai-agent
   echo %CD%
   # Output: F:\PROJECT\ai-agent
   ```

2. Update config with correct path:
   ```json
   "args": [
     "F:/PROJECT/ai-agent/mcp_server/knowledge_search_server.py"
   ]
   ```

3. Note: Use `/` not `\`

### Problem 5: autoApprove Not Working

Tools still ask for confirmation each time.

**Solution:**
1. Check `autoApprove` list in config
2. Tool names must match exactly:
   - `search_knowledge`
   - `get_context`
   - `search_multiple`
   - `list_services`
   - `get_stats`

3. Restart Kiro after updating config

---

## Config Examples

### Minimal Config (Knowledge Search Only)

```json
{
  "mcpServers": {
    "knowledge-search": {
      "command": "python",
      "args": ["F:/PROJECT/ai-agent/mcp_server/knowledge_search_server.py"],
      "disabled": false
    }
  }
}
```

### With Auto-Approve

```json
{
  "mcpServers": {
    "knowledge-search": {
      "command": "python",
      "args": ["F:/PROJECT/ai-agent/mcp_server/knowledge_search_server.py"],
      "disabled": false,
      "autoApprove": [
        "search_knowledge",
        "get_context",
        "search_multiple",
        "list_services",
        "get_stats"
      ]
    }
  }
}
```

### Multiple MCP Servers

```json
{
  "mcpServers": {
    "knowledge-search": {
      "command": "python",
      "args": ["F:/PROJECT/ai-agent/mcp_server/knowledge_search_server.py"],
      "disabled": false,
      "autoApprove": ["search_knowledge", "get_context"]
    },
    "another-server": {
      "command": "node",
      "args": ["path/to/server.js"],
      "disabled": false
    }
  }
}
```

---

## Pre-Flight Checklist

Before testing, verify:

- [ ] `pip install mcp` completed
- [ ] File `mcp.json` exists at `~/.kiro/settings/mcp.json`
- [ ] Path in config is absolute and correct
- [ ] Path uses forward slash `/`
- [ ] Config file is valid JSON (no syntax errors)
- [ ] Database is indexed (`python scripts/status.py`)
- [ ] Kiro has been restarted
- [ ] MCP server shows in panel
- [ ] Tools available in chat

---

## Advanced: Development Mode

To debug MCP server:

### 1. Run with Logging

```bash
set PYTHONUNBUFFERED=1
python mcp_server/knowledge_search_server.py
```

### 2. Check Kiro Logs

View → Output → Select "MCP" from dropdown

### 3. Test Tools Manually

Create a test client script to invoke tools directly.

---

## Summary Commands

```bash
# Setup
pip install mcp
.kiro\knowledge\scripts\setup_mcp.bat  # Windows
# or
.kiro/knowledge/scripts/setup_mcp.sh   # Linux/Mac

# Test server
python mcp_server/knowledge_search_server.py

# Check database
python scripts/status.py

# Rebuild if needed
python scripts/rebuild.py

# Check config
type %USERPROFILE%\.kiro\settings\mcp.json
```

---

## Next Steps After Setup

1. ✅ Verify server connected
2. ✅ Test with simple search prompt
3. ✅ Try all 5 tools
4. 📖 Read usage examples in chat
5. 🎯 Use in your workflows

---

## Related Documentation

- [MCP Quick Start](mcp-quick-start.md) - Fast setup checklist
- [MCP Knowledge Search](mcp-knowledge-search.md) - Complete technical documentation
- [LanceDB Agent API](lancedb-agent-api.md) - Python API reference
- [LanceDB Usage Guide](lancedb-usage-guide.md) - Usage patterns

---

**Done!** MCP server should now be working. Agent can search knowledge base! 🎉
