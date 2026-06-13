# AI Agent Knowledge Base

Structured knowledge repository for AI agents, semantic search, and RAG pipelines.

## Directory Structure

```
.kiro/knowledge/
├── memory/              # Agent memory and context
├── projects/            # Project overviews and status
├── architecture/        # System design and flows
├── implementation/      # Technical implementation details
├── troubleshooting/     # Problem diagnosis and solutions
├── decisions/           # Architecture Decision Records (ADRs)
├── references/          # API docs and external references
├── tasks/               # Task definitions and requirements
├── playbooks/           # Operational procedures
├── scripts/             # Automation scripts (.sh, .bat)
└── generated/           # Auto-generated documentation
```

## Valid Categories

All markdown files must have one of these categories in frontmatter:

- `architecture` - System design, service responsibilities, dependencies, flows
- `implementation` - Business logic, API behavior, design patterns
- `troubleshooting` - Symptoms, root causes, resolutions
- `decision` - Context, problem, options, decision, consequences
- `reference` - API documentation, library references
- `project` - Project overviews, roadmaps, status
- `memory` - Agent memory, conversation context
- `tasks` - Task definitions, requirements, acceptance criteria
- `playbooks` - Operational procedures, maintenance workflows
- `scripts` - Script documentation (companion to .sh/.bat files)

## Document Requirements

### Frontmatter (Required)

Every markdown file must start with:

```yaml
---
title: Document Title
category: architecture  # Must be one of valid categories
project: ai-agent
service: service-name
tags: [tag1, tag2, tag3]
last_updated: 2026-06-13
source: source-reference
---
```

### Content Guidelines

1. **Clear headings** - Use descriptive section headers
2. **Focused sections** - One topic per section
3. **Practical examples** - Include code samples where relevant
4. **Link related docs** - Cross-reference related knowledge
5. **Keep chunks manageable** - Aim for 800 tokens per section
6. **Update timestamps** - Change `last_updated` when editing

## Adding New Documentation

### 1. Create File in Correct Directory

```bash
# Example: Add architecture document
notepad .kiro\knowledge\architecture\new-system-flow.md
```

### 2. Add Required Frontmatter

```yaml
---
title: New System Flow
category: architecture
project: ai-agent
service: new-service
tags: [flow, system, architecture]
last_updated: 2026-06-13
source: new-system-implementation
---
```

### 3. Write Content

- Use clear markdown formatting
- Include code examples
- Add diagrams if helpful (as code blocks)
- Cross-reference related documents

### 4. Rebuild Index

```bash
python scripts\rebuild.py
```

### 5. Verify

```bash
# Check stats
python scripts\status.py

# Test search
python scripts\agent_search.py "new system"
```

## Maintenance

### When to Rebuild Index

Rebuild when:
- ✅ Adding new `.md` files
- ✅ Editing existing `.md` files
- ✅ Deleting `.md` files
- ✅ Moving or renaming files

No rebuild needed for:
- ❌ Code changes (`.java`, `.js`, etc.)
- ❌ Configuration changes
- ❌ Non-markdown files

### Quick Commands

```bash
# Rebuild index
python scripts\rebuild.py

# Check status
python scripts\status.py

# Test search
python scripts\agent_search.py "query"

# Full re-index
python scripts\ingest.py
```

### Best Practices

1. **Batch updates** - Add multiple files, rebuild once
2. **Descriptive names** - Use clear, searchable filenames
3. **Update metadata** - Always update `last_updated` field
4. **Remove duplicates** - Consolidate similar content
5. **Keep organized** - Use correct category directories

## File Naming Conventions

### Good Examples
```
payment-processing-flow.md
user-authentication-guide.md
lancedb-troubleshooting.md
order-placement-implementation.md
```

### Bad Examples
```
doc1.md
notes.md
temp.md
untitled.md
```

## Integration with MCP

The knowledge base is indexed and searchable via MCP (Model Context Protocol):

1. **Semantic Search** - Natural language queries
2. **Service Filtering** - Filter by service/category
3. **Context Retrieval** - Get formatted context for LLMs
4. **Real-time Updates** - Index updates immediately after rebuild

### MCP Tools Available

- `search_knowledge` - Semantic search across knowledge base
- `get_context` - Get formatted, token-limited context
- `search_multiple` - Search multiple topics
- `list_services` - List available service categories
- `get_stats` - Get knowledge base statistics

## Related Documentation

- [Knowledge Base Maintenance](playbooks/knowledge-base-maintenance.md)
- [LanceDB Implementation](implementation/lancedb-implementation.md)
- [LanceDB Knowledge System](architecture/lancedb-knowledge-system.md)

## Quick Start

### For Writers

1. Create `.md` file in appropriate category directory
2. Add required frontmatter
3. Write content using markdown
4. Run `python scripts\rebuild.py`
5. Test with `python scripts\agent_search.py "your topic"`

### For Readers

1. Use MCP tools in agent chat
2. Search semantically: "how does payment processing work"
3. Filter by category: `service="architecture"`
4. Get formatted context for specific topics

### For Maintainers

1. Check status: `python scripts\status.py`
2. Rebuild regularly: `python scripts\rebuild.py`
3. Backup before major changes: `python scripts\rebuild.py --backup`
4. Monitor chunk count and distribution

## Statistics

Current knowledge base (example):

```
Total chunks: 11,657
Total files: 29
Average: ~402 chunks per file

Distribution:
  architecture    : ~3,500 chunks
  implementation  : ~2,800 chunks
  references      : ~2,400 chunks
  playbooks       : ~1,200 chunks
  decisions       : ~800 chunks
  troubleshooting : ~600 chunks
  projects        : ~357 chunks
```

## Performance

- **Indexing time**: ~2-12 minutes (depends on file count and model)
- **Search latency**: <100ms after initial load
- **Index size**: ~10-20MB per 1,000 chunks
- **Model size**: 120MB (paraphrase-multilingual-MiniLM-L12-v2)

## Support

For issues or questions:

1. Check [Knowledge Base Maintenance](playbooks/knowledge-base-maintenance.md)
2. Check [Troubleshooting](troubleshooting/)
3. Run diagnostic: `python scripts\status.py`
4. Rebuild: `python scripts\rebuild.py`
