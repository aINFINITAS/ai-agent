---
title: AI Agent Project Overview
category: project
project: ai-agent
service: All
tags: [overview, architecture, getting-started, mcp, lancedb]
last_updated: 2026-06-13
source: project-wide
---

# AI Agent Project Overview

## Description

Semantic search system for knowledge base management using LanceDB and MCP (Model Context Protocol) integration for AI agents.

## Key Features

- ✅ **LanceDB Vector Database** - Semantic search with 6,838 indexed chunks
- ✅ **MCP Server Integration** - Direct agent access via Model Context Protocol
- ✅ **Multi-interface Access** - CLI, Python API, and Agent tools
- ✅ **Sub-second Search** - Fast semantic retrieval
- ✅ **Production Ready** - Stable and tested

## Project Structure

```
ai-agent/
├── .kiro/
│   └── knowledge/          # Knowledge base (indexed content)
│       ├── architecture/   # System flows and designs
│       ├── implementation/ # Implementation details
│       ├── decisions/      # Architecture decisions
│       ├── references/     # Technical references
│       ├── troubleshooting/# Common issues and solutions
│       └── playbooks/      # Operational guides
├── mcp_server/            # MCP server for agent integration
│   ├── knowledge_search_server.py
│   └── README.md
├── scripts/               # Utility scripts
│   ├── agent_search.py    # Agent API
│   ├── ingest.py         # Index knowledge base
│   ├── search.py         # CLI search
│   └── rebuild.py        # Rebuild index
├── server/               # Java Spring Boot backend
│   └── src/main/java/com/ns/server/
├── mock-server/          # Node.js mock API server
├── vectordb/            # LanceDB storage
└── docs/                # Project documentation
```

## Quick Start Options

### 1. MCP Server (For AI Agents) ⭐ RECOMMENDED

**One-time setup:**
```bash
setup_mcp.bat
```

**Restart Kiro**, then use in chat:
```
Search the knowledge base for payment processing
```

See: [MCP Quick Start](.kiro/knowledge/references/mcp-quick-start.md)

### 2. CLI Search

```bash
python scripts\agent_search.py "your query"
```

### 3. Python API

```python
import sys
sys.path.insert(0, 'scripts')
from agent_search import search

results = search("your query", limit=5)
```

### 4. Interactive Demo

```bash
python scripts\demo.py
```

## System Status

- **Chunks Indexed**: 6,838
- **Files Indexed**: 17 markdown files
- **Search Performance**: Sub-second response
- **Status**: Production ready

## Components

### MCP Server

**Purpose**: Expose knowledge base to AI agents via MCP protocol

**Location**: `mcp_server/knowledge_search_server.py`

**Tools Provided**:
- `search_knowledge` - Semantic search
- `get_context` - Get formatted LLM context
- `search_multiple` - Multi-topic search
- `list_services` - List available services
- `get_stats` - Database statistics

**Documentation**: [MCP Knowledge Search](../references/mcp-knowledge-search.md)

### Search Scripts

**agent_search.py**: Agent-focused API with formatted output

**search.py**: CLI search interface for humans

**ingest.py**: Index/update knowledge base

**rebuild.py**: Full rebuild of search index

**status.py**: Check system health

### Backend Server

**Technology**: Java Spring Boot

**Purpose**: Order processing API with mock integrations

**Key Services**:
- OrderService - Order placement and validation
- InventoryService - Stock management
- PricingService - Price calculations
- PaymentService - Payment simulation

### Mock Server

**Technology**: Node.js with json-server

**Purpose**: Simulate external APIs (users, products, posts)

**Endpoints**: RESTful API with CRUD operations

## Usage Patterns

### Agent Workflow

1. Agent receives user query about system knowledge
2. Agent invokes MCP tool (e.g., `search_knowledge`)
3. LanceDB performs semantic search
4. Results returned with citations
5. Agent formats and presents to user

### Direct Search

```bash
# Simple search
python scripts/search.py "payment processing"

# Agent-formatted search
python scripts/agent_search.py "order placement flow"

# Check status
python scripts/status.py
```

## Key Technologies

| Technology | Purpose | Version |
|-----------|---------|---------|
| LanceDB | Vector database | Latest |
| MCP | Agent protocol | 1.27.2 |
| Python | Scripting & MCP server | 3.x |
| Java Spring Boot | Backend API | Latest |
| Node.js | Mock server | Latest |

## Dependencies

### Python Requirements

```bash
pip install -r scripts/requirements.txt
pip install -r mcp_server/requirements.txt
```

Key packages:
- lancedb
- sentence-transformers
- mcp
- pandas

### Java Requirements

- JDK 11+
- Gradle

### Node.js Requirements

- Node.js 14+
- npm

## Configuration

### MCP Server Config

**Location**: `~/.kiro/settings/mcp.json`

**Required**:
```json
{
  "mcpServers": {
    "knowledge-search": {
      "command": "python",
      "args": ["<absolute-path>/mcp_server/knowledge_search_server.py"],
      "disabled": false,
      "autoApprove": ["search_knowledge", "get_context"]
    }
  }
}
```

### Database Location

**LanceDB**: `./vectordb/`

## Documentation Index

### Getting Started
- [MCP Quick Start](../references/mcp-quick-start.md)
- [MCP Setup Guide](../references/mcp-setup-guide.md)
- [LanceDB Quick Start](../references/lancedb-quick-start.md)

### Technical References
- [MCP Knowledge Search](../references/mcp-knowledge-search.md)
- [LanceDB Agent API](../references/lancedb-agent-api.md)
- [LanceDB Usage Guide](../references/lancedb-usage-guide.md)

### Architecture
- [Payment Processing Flow](../architecture/payment-processing-flow.md)
- [Order Placement Flow](../architecture/order-placement-flow.md)
- [Inventory Management Flow](../architecture/inventory-management-flow.md)
- [User Analytics Flow](../architecture/user-analytics-flow.md)
- [LanceDB Semantic Search](../architecture/lancedb-semantic-search.md)

### Decisions
- [LanceDB Technology Choice](../decisions/lancedb-technology-choice.md)

### Playbooks
- [LanceDB Rebuild](../playbooks/lancedb-rebuild.md)

## Maintenance

### Rebuild Index

When knowledge base content changes:

```bash
python scripts/rebuild.py
```

### Update Knowledge

1. Add/modify markdown files in `.kiro/knowledge/`
2. Run `python scripts/ingest.py` (incremental)
3. Or `python scripts/rebuild.py` (full rebuild)

### Check Health

```bash
python scripts/status.py
```

## Support & Resources

- **Project Root**: `f:\PROJECT\ai-agent`
- **Knowledge Base**: `.kiro/knowledge/`
- **Issues**: Check troubleshooting docs
- **MCP Logs**: View → Output → MCP (in Kiro)

## Related Projects

- Mock Server - External API simulation
- Backend Server - Java order processing API
- Knowledge Base - Structured documentation repository
