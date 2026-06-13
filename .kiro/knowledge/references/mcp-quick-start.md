---
title: MCP Knowledge Search Server - Quick Start
category: reference
project: ai-agent
service: MCP Server
tags: [mcp, setup, quick-start, knowledge-search, lancedb]
last_updated: 2026-06-13
source: mcp_server/knowledge_search_server.py
---

# MCP Knowledge Search Server - Quick Start

## Status

✅ **MCP package installed**: Version 1.27.2
✅ **Config created**: `C:\Users\vutam\.kiro\settings\mcp.json`
✅ **Server ready**: `knowledge_search_server.py`

---

## Next Steps (3 Steps)

### 1️⃣ Restart Kiro

Đóng và mở lại Kiro (hoặc Command Palette → "MCP: Reconnect All Servers")

### 2️⃣ Verify Connection

**Option A: Check MCP Panel**
- Mở Kiro sidebar
- Tìm "MCP Servers" hoặc "Powers" panel
- Should see: ✅ `knowledge-search` (Connected)

**Option B: Check Output**
- View → Output
- Select "MCP" from dropdown
- Look for: `[knowledge-search] Connected`

### 3️⃣ Test in Chat

Thử các prompts:

```
Search the knowledge base for payment processing
```

```
Get context about order placement
```

```
List all services in the knowledge base
```

```
Show me knowledge base statistics
```

---

## 5 Tools Available

| Tool | Purpose | Example Prompt |
|------|---------|----------------|
| `search_knowledge` | Semantic search | "Search KB for payment" |
| `get_context` | Get LLM context | "Get context about orders" |
| `search_multiple` | Multi-topic | "Search payment, orders, inventory" |
| `list_services` | List services | "What services are documented?" |
| `get_stats` | Statistics | "Show KB stats" |

---

## Test Prompts

Copy-paste các câu này vào chat:

### Basic Search
```
Search the knowledge base for "payment processing flow"
```

### Filtered Search
```
Search the knowledge base for "order placement" in architecture service
```

### Get Context
```
Get me context about "inventory management" with max 2000 tokens
```

### Multiple Topics
```
Search for information about payment, orders, and inventory systems
```

### List Services
```
What services are available in the knowledge base?
```

### Statistics
```
Show me statistics about the knowledge base
```

---

## Config Location

**File**: `C:\Users\vutam\.kiro\settings\mcp.json`

**Content**:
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

---

## Troubleshooting

### Server Not Showing?

1. **Check config file**:
   ```bash
   type C:\Users\vutam\.kiro\settings\mcp.json
   ```

2. **Restart Kiro** (not just reconnect)

3. **Check logs**: View → Output → MCP

### Tools Not Working?

1. **Check database**:
   ```bash
   python scripts\status.py
   ```

2. **If not indexed**:
   ```bash
   python scripts\ingest.py
   ```

### Import Errors?

```bash
# Make sure dependencies installed
pip install -r scripts\requirements.txt
pip install -r mcp_server\requirements.txt
```

---

## How Agent Uses Tools

### Example Conversation

**You**: "Search the knowledge base for payment processing"

**Agent**: 
1. Recognizes need to search KB
2. Uses `search_knowledge` tool
3. Parameters: `{query: "payment processing", limit: 5}`
4. Gets results from LanceDB
5. Presents findings to you

**You**: "Get more context about that with 2000 tokens"

**Agent**:
1. Uses `get_context` tool
2. Parameters: `{query: "payment processing", max_tokens: 2000}`
3. Gets formatted context
4. Can use in follow-up answers

---

## Architecture

```
┌─────────────┐
│  You (Chat) │
└──────┬──────┘
       │
┌──────▼────────┐
│  Kiro Agent   │ Decides when to use tools
└──────┬────────┘
       │ MCP Protocol
┌──────▼─────────────┐
│ knowledge-search   │ 5 tools exposed
│    MCP Server      │
└──────┬─────────────┘
       │ Python API
┌──────▼─────────────┐
│ agent_search.py    │ Search logic
└──────┬─────────────┘
       │
┌──────▼─────────────┐
│ LanceDB (6,838)    │ Vector database
└────────────────────┘
```

---

## What's Auto-Approved?

These tools don't need confirmation:
- ✅ search_knowledge
- ✅ get_context
- ✅ search_multiple
- ✅ list_services
- ✅ get_stats

**Why?** All are read-only and safe.

---

## Next Steps

1. ✅ **Setup Complete** - Done!
2. ⏭️ **Restart Kiro** - Do this now
3. ⏭️ **Verify Connection** - Check MCP panel
4. ⏭️ **Test Tools** - Try search prompts
5. 🎯 **Use in Workflows** - Agent can now search KB!

---

## Related Documentation

- [MCP Setup Guide](mcp-setup-guide.md) - Detailed setup instructions
- [MCP Knowledge Search](mcp-knowledge-search.md) - Complete technical documentation
- [LanceDB Agent API](lancedb-agent-api.md) - Python API reference

---

## Quick Commands

```bash
# Test server manually
python mcp_server\knowledge_search_server.py

# Check database status
python scripts\status.py

# Rebuild database
python scripts\rebuild.py

# View config
type C:\Users\vutam\.kiro\settings\mcp.json
```

---

**Done!** Restart Kiro và test thử! 🚀

Try: `"Search the knowledge base for payment processing"`
