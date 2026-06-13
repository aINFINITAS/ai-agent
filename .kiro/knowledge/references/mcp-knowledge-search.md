---
title: MCP Knowledge Search Server
category: reference
project: ai-agent
service: vectordb
tags: [mcp, knowledge-search, agent, tools, integration]
last_updated: 2026-06-13
source: mcp-server-implementation
---

# MCP Knowledge Search Server

## Overview

Model Context Protocol server that exposes LanceDB semantic search as tools for AI agents.

**Location**: `mcp_server/knowledge_search_server.py`

**Protocol**: MCP (Model Context Protocol)

**Purpose**: Enable agents to search knowledge base through standardized tool interface

## Features

### 5 Tools Available

1. **search_knowledge** - Semantic search with filters
2. **get_context** - Formatted context for LLM
3. **search_multiple** - Multi-topic search
4. **list_services** - List available services
5. **get_stats** - Knowledge base statistics

## Quick Setup

### Step 1: Install MCP Dependencies

```bash
pip install -r mcp_server/requirements.txt
```

### Step 2: Configure in Kiro

Create or edit `.kiro/settings/mcp.json`:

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

**Important**: Update the path in `args` to your actual project path.

### Step 3: Restart Kiro

Server will connect automatically.

## Tool Specifications

### 1. search_knowledge

Search knowledge base with semantic similarity.

**Input Schema:**
```json
{
  "query": "string (required)",
  "service": "string (optional)",
  "limit": "integer (optional, default: 5, max: 20)",
  "min_similarity": "number (optional, default: 0.0, range: 0-1)"
}
```

**Example:**
```json
{
  "query": "payment processing flow",
  "service": "architecture",
  "limit": 5,
  "min_similarity": 0.7
}
```

**Output**: Formatted results with content, similarity, and metadata.

### 2. get_context

Get formatted context for LLM consumption.

**Input Schema:**
```json
{
  "query": "string (required)",
  "max_tokens": "integer (optional, default: 2000, max: 8000)",
  "limit": "integer (optional, default: 10, max: 50)"
}
```

**Example:**
```json
{
  "query": "how does order placement work",
  "max_tokens": 2000,
  "limit": 10
}
```

**Output**: Markdown-formatted context with citations.

### 3. search_multiple

Search multiple topics and combine unique results.

**Input Schema:**
```json
{
  "queries": "array of strings (required, max: 10)",
  "limit_per_query": "integer (optional, default: 3, max: 10)"
}
```

**Example:**
```json
{
  "queries": ["payment", "orders", "inventory"],
  "limit_per_query": 3
}
```

**Output**: Combined unique results across all queries.

### 4. list_services

List all available services.

**Input Schema:**
```json
{}
```

**Output**: List of service categories.

### 5. get_stats

Get knowledge base statistics.

**Input Schema:**
```json
{}
```

**Output**: Statistics about chunks, files, and distribution.

## Usage in Agent

### Example 1: Search Documentation

Agent prompt:
```
"Search the knowledge base for payment processing architecture"
```

Agent uses:
```json
{
  "tool": "search_knowledge",
  "arguments": {
    "query": "payment processing architecture",
    "service": "architecture",
    "limit": 5
  }
}
```

### Example 2: Get Context for Answer

Agent prompt:
```
"I need context about order placement to answer a question"
```

Agent uses:
```json
{
  "tool": "get_context",
  "arguments": {
    "query": "order placement flow",
    "max_tokens": 2000
  }
}
```

### Example 3: Research Multiple Topics

Agent prompt:
```
"Research payment, orders, and inventory systems"
```

Agent uses:
```json
{
  "tool": "search_multiple",
  "arguments": {
    "queries": ["payment", "orders", "inventory"],
    "limit_per_query": 2
  }
}
```

## Architecture

```
┌──────────────────┐
│   Kiro Agent     │  Uses tools through MCP
└────────┬─────────┘
         │ MCP Protocol
         │
┌────────▼─────────────────┐
│ knowledge_search MCP     │  Exposes 5 tools
│       Server             │
└────────┬─────────────────┘
         │ Python API
         │
┌────────▼─────────────────┐
│   agent_search.py        │  Search implementation
└────────┬─────────────────┘
         │
┌────────▼─────────────────┐
│   LanceDB Vector DB      │  6,838+ chunks
└──────────────────────────┘
```

## Advantages of MCP Integration

### 1. Standardized Interface
- Tools follow MCP specification
- Consistent with other MCP servers
- Easy for agents to discover and use

### 2. Auto-Approval
- Pre-approved tools don't require user confirmation
- Faster agent workflow
- Better user experience

### 3. Type Safety
- Input schema validation
- Clear parameter requirements
- Better error messages

### 4. Discoverability
- Agent can list available tools
- Self-documenting through schemas
- Easy to understand capabilities

## Testing

### Test Server Connection

```bash
# Check if server is running
# (View in Kiro MCP panel or output)
```

### Test in Kiro Agent

Try these prompts:
```
"Search the knowledge base for payment processing"

"Get context about order placement with 2000 tokens"

"List all services in the knowledge base"

"Show me statistics about the knowledge base"

"Search for payment, orders, and inventory information"
```

## Troubleshooting

### Server Not Connecting

1. **Check config path**: Verify path in `mcp.json` is absolute and correct
2. **Check dependencies**: `pip install -r mcp_server/requirements.txt`
3. **Check database**: Run `python scripts/status.py`
4. **Restart Kiro**: Reconnect MCP servers

### Tools Not Showing

1. **Check MCP panel**: View connected servers
2. **Check logs**: Kiro output panel
3. **Verify autoApprove**: Tools listed in config

### Search Errors

1. **Database not indexed**: Run `python scripts/ingest.py`
2. **Import errors**: Check `agent_search.py` exists in `scripts/`
3. **Path issues**: Use absolute paths in config

## Performance

- **Tool invocation**: <100ms overhead
- **Search**: Sub-second (after initial model load)
- **Context generation**: <200ms
- **First query**: 2-3s (model loading)

## Security

- **Local only**: Server runs locally, no network exposure
- **Read-only**: Tools only read from knowledge base
- **Sandboxed**: Runs in Python environment
- **Auto-approved**: Pre-configured safe tools

## Related Documentation

- [MCP Server README](../../mcp_server/README.md)
- [Agent API Reference](lancedb-agent-api.md)
- [Usage Guide](lancedb-usage-guide.md)
- [Quick Start](lancedb-quick-start.md)
