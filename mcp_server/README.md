# Knowledge Search MCP Server

Model Context Protocol server for LanceDB semantic search.

## Overview

This MCP server exposes the LanceDB knowledge base search capabilities as tools that AI agents can use through the Model Context Protocol.

## Features

### Available Tools

1. **search_knowledge** - Semantic search with filters
2. **get_context** - Get formatted context for LLM
3. **search_multiple** - Search multiple topics
4. **list_services** - List available services
5. **get_stats** - Get knowledge base statistics

## Installation

### 1. Install Dependencies

```bash
pip install -r mcp_server/requirements.txt
```

### 2. Configure in Kiro

Add to `.kiro/settings/mcp.json` (create if doesn't exist):

```json
{
  "mcpServers": {
    "knowledge-search": {
      "command": "python",
      "args": [
        "f:/PROJECT/ai-agent/mcp_server/knowledge_search_server.py"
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

**Note**: Update the path in `args` to match your actual project location.

### 3. Restart Kiro

The MCP server will connect automatically.

## Usage in Agent

Once configured, the agent can use these tools:

### Search Knowledge

```
Use the search_knowledge tool with:
- query: "payment processing flow"
- service: "architecture"  (optional)
- limit: 5
```

### Get Context

```
Use the get_context tool with:
- query: "how does order placement work"
- max_tokens: 2000
```

### Multiple Queries

```
Use the search_multiple tool with:
- queries: ["payment", "orders", "inventory"]
- limit_per_query: 3
```

## Tool Descriptions

### search_knowledge

Search the knowledge base using semantic similarity.

**Parameters:**
- `query` (required): Natural language query
- `service` (optional): Filter by service (architecture, implementation, etc.)
- `limit` (optional): Max results (default: 5, max: 20)
- `min_similarity` (optional): Minimum similarity 0-1 (default: 0.0)

**Returns:** Formatted results with content, similarity scores, and metadata.

### get_context

Get formatted context for LLM consumption.

**Parameters:**
- `query` (required): Search query
- `max_tokens` (optional): Token limit (default: 2000, max: 8000)
- `limit` (optional): Max chunks to search (default: 10, max: 50)

**Returns:** Formatted markdown with citations, ready for LLM prompts.

### search_multiple

Search multiple topics and combine results.

**Parameters:**
- `queries` (required): Array of search queries (max: 10)
- `limit_per_query` (optional): Results per query (default: 3, max: 10)

**Returns:** Unique results across all queries.

### list_services

List all available services in knowledge base.

**Returns:** List of service categories.

### get_stats

Get knowledge base statistics.

**Returns:** Stats about chunks, files, and service distribution.

## Testing

### Test Server Directly

```bash
# Test with stdio
python mcp_server/knowledge_search_server.py
```

### Test in Kiro

1. Open Command Palette
2. Search "MCP"
3. Select "Reconnect MCP Servers"
4. Try using the tools in chat

### Example Prompts

```
"Search the knowledge base for payment processing flow"

"Get context about order placement with max 2000 tokens"

"List all available services in the knowledge base"

"Get statistics about the knowledge base"
```

## Troubleshooting

### Server Not Showing Up

1. Check `.kiro/settings/mcp.json` syntax
2. Verify Python path in config
3. Check server logs in Kiro output panel
4. Restart Kiro

### Import Errors

```bash
# Make sure dependencies are installed
pip install -r mcp_server/requirements.txt

# Check agent_search.py exists
ls scripts/agent_search.py
```

### Search Not Working

1. Check if database is indexed: `python scripts/status.py`
2. If not indexed: `python scripts/ingest.py`
3. Check server logs for errors

## Development

### Run with Logging

```bash
# Set log level
export PYTHONUNBUFFERED=1
python mcp_server/knowledge_search_server.py
```

### Test Changes

```bash
# Restart server in Kiro
Command Palette > "Reconnect MCP Servers"
```

## Architecture

```
┌─────────────┐
│  Kiro Agent │
└──────┬──────┘
       │ MCP Protocol
       │
┌──────▼──────────────┐
│  knowledge_search   │
│   MCP Server        │
└──────┬──────────────┘
       │
┌──────▼──────────────┐
│  agent_search.py    │
│  (Search API)       │
└──────┬──────────────┘
       │
┌──────▼──────────────┐
│  LanceDB            │
│  (Vector DB)        │
└─────────────────────┘
```

## Related Documentation

- [Agent API Reference](../.kiro/knowledge/references/lancedb-agent-api.md)
- [Usage Guide](../.kiro/knowledge/references/lancedb-usage-guide.md)
- [MCP Protocol](https://github.com/modelcontextprotocol/servers)
