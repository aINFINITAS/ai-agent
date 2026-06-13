---
inclusion: always
---

# Knowledge Agent Best Practices

This steering file provides essential guidelines for working with this project's knowledge base, MCP tools, and file structure conventions.

## 1. Available MCP Tools

This project has the **knowledge-search** MCP server configured with the following tools:

### search_knowledge
**Purpose:** Semantic search across the knowledge base  
**When to use:** Finding architecture, implementation details, decisions, troubleshooting guides

**Parameters:**
- `query` (required): Natural language search query
- `service` (optional): Filter by category - `architecture`, `implementation`, `decisions`, `references`, `troubleshooting`, `playbooks`, `systems`
- `limit` (optional): Max results (default: 5, max: 20)
- `min_similarity` (optional): Threshold 0.0-1.0 (default: 0.0)

**Example usage:**
```
Use mcp_knowledge_search_search_knowledge tool:
- query: "payment processing flow"
- service: "architecture"
- limit: 5
```

### get_context
**Purpose:** Get formatted, token-limited context ready for LLM consumption  
**When to use:** Need background information before implementing features

**Parameters:**
- `query` (required): Search query
- `max_tokens` (optional): Token limit (default: 2000, max: 8000)
- `limit` (optional): Max chunks to search (default: 10, max: 50)

**Example usage:**
```
Use mcp_knowledge_search_get_context tool:
- query: "how does order placement work"
- max_tokens: 2000
```

### search_multiple
**Purpose:** Search multiple related topics and combine unique results  
**When to use:** Comprehensive research across multiple domains

**Parameters:**
- `queries` (required): Array of search queries (max: 10)
- `limit_per_query` (optional): Results per query (default: 3, max: 10)

**Example usage:**
```
Use mcp_knowledge_search_search_multiple tool:
- queries: ["payment processing", "order flow", "inventory management"]
- limit_per_query: 3
```

### list_services
**Purpose:** Discover available service categories in knowledge base  
**When to use:** Planning searches, understanding knowledge structure

**Example usage:**
```
Use mcp_knowledge_search_list_services tool
```

### get_stats
**Purpose:** Get knowledge base statistics and health metrics  
**When to use:** Checking coverage, debugging search issues

**Example usage:**
```
Use mcp_knowledge_search_get_stats tool
```

## 2. Project Structure Awareness

**CRITICAL RULE:** Always check the current directory structure before creating new files to:
- Avoid duplicate files or directories
- Maintain consistent organization
- Respect existing conventions

### Before Adding Files

1. **List the target directory first:**
   ```
   Use list_directory tool on the target folder
   ```

2. **Check for existing patterns:**
   - Look at naming conventions
   - Identify folder structure
   - Note file organization patterns

3. **Follow existing conventions:**
   - Match naming style (kebab-case, PascalCase, etc.)
   - Place files in appropriate subdirectories
   - Respect separation of concerns

### Key Project Directories

```
f:\PROJECT\ai-agent\
├── .kiro/
│   ├── knowledge/           # Knowledge base markdown files
│   │   ├── architecture/    # System flows and design
│   │   ├── implementation/  # Code patterns and details
│   │   ├── decisions/       # Architecture decision records
│   │   ├── playbooks/       # Operational procedures
│   │   └── troubleshooting/ # Debug guides
│   ├── steering/            # Agent guidance files
│   └── skills/              # Custom agent skills
├── server/                  # Java Spring Boot application
│   └── src/main/java/com/ns/server/
│       ├── controller/
│       ├── service/
│       ├── dto/
│       └── exception/
├── mock-server/             # Node.js JSON server for testing
├── mcp_server/              # MCP server implementation
└── scripts/                 # Python utility scripts
    ├── ingest.py           # Index knowledge base
    ├── search.py           # CLI search tool
    ├── agent_search.py     # Search API for MCP
    └── demo.py             # Demo script
```


## 3. Knowledge Search Best Practices

### When to Use Knowledge Search

**Always search knowledge base BEFORE:**
- Implementing new features that might have existing patterns
- Modifying order processing, payment, or inventory flows
- Making architectural decisions
- Troubleshooting system issues
- Adding integrations or external services

**Search strategies:**

1. **Broad exploration:**
   ```
   Use search_multiple with related terms:
   - queries: ["orders", "payment", "inventory"]
   ```

2. **Specific investigation:**
   ```
   Use search_knowledge with service filter:
   - query: "payment processing implementation details"
   - service: "implementation"
   ```

3. **Context gathering:**
   ```
   Use get_context for implementation:
   - query: "order placement flow"
   - max_tokens: 3000
   ```

### Service Categories Guide

**architecture:** System flows, component interactions, design patterns
- Example: "payment-processing-flow.md", "inventory-management-flow.md"

**implementation:** Code details, patterns, technical specifics
- Example: API implementations, database schemas, service logic

**decisions:** Architecture decision records (ADRs), technology choices
- Example: "lancedb-technology-choice.md"

**playbooks:** Operational procedures, maintenance tasks
- Example: "lancedb-rebuild.md"

**troubleshooting:** Debug guides, common issues, solutions
- Example: Error handling, performance issues

**references:** External docs, API specs, library documentation
- Example: Library usage guides, API references

### Search Query Patterns

**Good queries:**
- "how does payment processing work"
- "order validation rules"
- "inventory update flow"
- "user analytics implementation"

**Poor queries:**
- "code" (too vague)
- "java" (too generic)
- "fix bug" (not descriptive)

### Integrating Search Results

1. **Search first, implement second:**
   ```
   1. Search for relevant flows: "order placement"
   2. Read existing patterns
   3. Implement following established conventions
   ```

2. **Reference sources in code comments:**
   ```java
   // Based on order placement flow documented in:
   // .kiro/knowledge/architecture/order-placement-flow.md
   ```

3. **Update knowledge base after significant changes:**
   - Document new flows in appropriate service category
   - Update existing documentation when patterns change
   - Add troubleshooting entries for resolved issues

## Common Workflows

### Starting New Feature Development

```
1. Use list_services to see available categories
2. Use search_multiple: ["feature-name", "related-system", "similar-feature"]
3. Use get_context with relevant query
4. Check target directory structure with list_directory
5. Review existing file naming conventions
6. Implement following discovered patterns
7. Update knowledge base if adding significant new patterns
```

### Investigating Bug or Issue

```
1. Use search_knowledge with service="troubleshooting"
2. Use search_knowledge with service="implementation" for affected component
3. Check logs and relevant code
4. If resolved and non-trivial, add to troubleshooting knowledge
```

### Refactoring or Restructuring

```
1. Use list_directory on affected directories
2. Use search_knowledge to find related documentation
3. Plan changes maintaining consistency
4. Update knowledge base to reflect new structure
```

## Anti-Patterns to Avoid

❌ **Don't** create files without checking directory structure first  
✅ **Do** use list_directory before adding new files

❌ **Don't** implement features without searching for existing patterns  
✅ **Do** use knowledge search tools to discover established conventions

❌ **Don't** guess at service categories for knowledge base  
✅ **Do** use list_services and follow existing categorization

❌ **Don't** create duplicate or inconsistently named files  
✅ **Do** follow existing naming conventions observed via list_directory

❌ **Don't** implement without context  
✅ **Do** use get_context to understand system flows first

## Summary Checklist

Before implementing any feature:
- [ ] Used knowledge search to find relevant documentation
- [ ] Checked target directory structure with list_directory
- [ ] Identified existing naming and organization patterns
- [ ] Reviewed similar existing implementations
- [ ] Understand the broader system context

This ensures consistency, avoids duplication, and leverages existing knowledge effectively.
