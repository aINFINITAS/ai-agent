---
title: LanceDB Agent API Reference
category: reference
project: ai-agent
service: vectordb
tags: [lancedb, agent, api, search, semantic-search]
last_updated: 2026-06-13
source: lancedb-implementation
---

# LanceDB Agent API Reference

## Overview

Python API for agents to search the knowledge base using semantic similarity.

**Module**: `scripts/agent_search.py`

## Quick Start

```python
import sys
sys.path.insert(0, 'scripts')
from agent_search import search, get_context

# Search
results = search("payment processing", limit=5)

# Get formatted context
context = get_context("order placement", max_tokens=2000)
```

## API Functions

### search()

Search knowledge base with semantic similarity.

**Signature:**
```python
search(
    query: str,
    service: Optional[str] = None,
    limit: int = 5,
    min_similarity: float = 0.0
) -> List[Dict]
```

**Parameters:**
- `query`: Natural language search query
- `service`: Optional service filter ('architecture', 'implementation', etc.)
- `limit`: Maximum results (default: 5)
- `min_similarity`: Minimum similarity threshold 0-1 (default: 0.0)

**Returns:** List of dictionaries with:
- `service`: Service category
- `file_name`: Source file name
- `path`: Relative file path
- `text`: Chunk content
- `similarity`: Similarity score 0-1
- `token_estimate`: Approximate tokens

**Example:**
```python
results = search("payment gateway", service="architecture", limit=3)
for r in results:
    print(f"{r['file_name']}: {r['similarity']:.2f}")
```

---

### get_context()

Get formatted context for agent consumption.

**Signature:**
```python
get_context(
    query: str,
    max_tokens: int = 2000,
    limit: int = 10
) -> str
```

**Parameters:**
- `query`: Search query
- `max_tokens`: Maximum tokens to return (default: 2000)
- `limit`: Maximum chunks to search (default: 10)

**Returns:** Formatted string with citations

**Example:**
```python
context = get_context("authentication flow", max_tokens=1500)
prompt = f"Context:\n{context}\n\nQuestion: {question}"
```

---

### search_multiple()

Search multiple queries and combine unique results.

**Signature:**
```python
search_multiple(
    queries: List[str],
    limit_per_query: int = 3
) -> List[Dict]
```

**Parameters:**
- `queries`: List of search queries
- `limit_per_query`: Results per query (default: 3)

**Returns:** List of unique result dictionaries

**Example:**
```python
results = search_multiple([
    "payment processing",
    "order placement",
    "inventory"
], limit_per_query=2)
```

---

### list_services()

Get list of available services in knowledge base.

**Signature:**
```python
list_services() -> List[str]
```

**Returns:** List of service names

**Example:**
```python
services = list_services()
# ['architecture', 'implementation', 'decisions', ...]
```

---

### get_stats()

Get knowledge base statistics.

**Signature:**
```python
get_stats() -> Dict
```

**Returns:** Dictionary with:
- `total_chunks`: Total number of chunks
- `total_files`: Number of files indexed
- `services`: Chunks per service
- `avg_chunk_tokens`: Average chunk size

**Example:**
```python
stats = get_stats()
print(f"Total chunks: {stats['total_chunks']}")
```

## Usage Patterns

### Pattern 1: Simple Q&A
```python
def answer_question(question: str) -> str:
    results = search(question, limit=3)
    if results and results[0]['similarity'] > 0.7:
        return results[0]['text']
    return "No relevant information found"
```

### Pattern 2: Context Retrieval
```python
def get_llm_context(query: str) -> str:
    context = get_context(query, max_tokens=2000)
    return f"Context:\n{context}\n\nQuestion: {query}"
```

### Pattern 3: Multi-Service Search
```python
def search_all_services(query: str):
    services = list_services()
    results = {}
    for service in services:
        r = search(query, service=service, limit=2)
        if r:
            results[service] = r
    return results
```

## Performance

- **First query**: 2-3 seconds (model loading)
- **Subsequent queries**: <100ms
- **Context retrieval**: <200ms
- **Database**: 6,838 chunks indexed

## Error Handling

```python
try:
    results = search("query")
    if not results:
        # No results found
        pass
    elif results[0]['similarity'] < 0.6:
        # Low confidence results
        pass
except Exception as e:
    # Handle search error
    print(f"Search error: {e}")
```

## CLI Usage

```bash
# Direct search
python scripts\agent_search.py "payment processing"

# With options
python scripts\agent_search.py "order flow" --service architecture --limit 3

# Help
python scripts\agent_search.py --help
```

## Related Documentation

- [LanceDB Quick Start](lancedb-quick-start.md)
- [LanceDB Architecture](../architecture/lancedb-semantic-search.md)
- [LanceDB Implementation](../implementation/lancedb-implementation.md)
- [Search Configuration](lancedb-search-config.md)
