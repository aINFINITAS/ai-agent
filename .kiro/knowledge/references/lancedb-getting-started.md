---
title: LanceDB Getting Started
category: reference
project: ai-agent
service: vectordb
tags: [lancedb, getting-started, quickstart, tutorial]
last_updated: 2026-06-13
source: lancedb-implementation
---

# LanceDB Getting Started

## Overview

LanceDB semantic search system for knowledge base retrieval.

**Status**: ✅ Production Ready
**Database**: 6,838+ chunks indexed
**Performance**: Sub-second search

## Quick Start (3 Steps)

### Step 1: Test Search (CLI)

```bash
python scripts\agent_search.py "payment processing"
```

### Step 2: Use in Python

```python
import sys
sys.path.insert(0, 'scripts')
from agent_search import search

results = search("your query", limit=5)
```

### Step 3: Get Context for Agent

```python
from agent_search import get_context

context = get_context("your query", max_tokens=2000)
```

## Basic Usage

### Search Knowledge Base

```python
from agent_search import search

# Simple search
results = search("payment processing")

# With options
results = search(
    query="order placement",
    service="architecture",  # Filter by service
    limit=5,                # Max results
    min_similarity=0.7      # Min confidence
)

# View results
for result in results:
    print(f"File: {result['file_name']}")
    print(f"Similarity: {result['similarity']:.0%}")
    print(f"Text: {result['text'][:200]}...")
```

### Get Formatted Context

```python
from agent_search import get_context

# Get context for LLM
context = get_context(
    query="how does payment work",
    max_tokens=2000,  # Token limit
    limit=10          # Max chunks to search
)

# Use in prompt
prompt = f"""Context:
{context}

Question: {user_question}

Answer:"""
```

## Common Patterns

### Pattern 1: Q&A Bot

```python
from agent_search import search

def answer_question(question):
    results = search(question, limit=1)
    
    if not results:
        return "No information found"
    
    if results[0]['similarity'] < 0.7:
        return "Low confidence answer"
    
    return results[0]['text']
```

### Pattern 2: Multi-Topic Search

```python
from agent_search import search_multiple

topics = ["payment", "orders", "inventory"]
results = search_multiple(topics, limit_per_query=2)
```

### Pattern 3: Service-Specific Search

```python
# Architecture only
arch = search("system design", service="architecture")

# Implementation only
impl = search("how to", service="implementation")
```

## Available Services

- `architecture` - System flows and design
- `implementation` - Implementation guides
- `decisions` - Technology choices
- `references` - Reference docs
- `playbooks` - Operations
- `troubleshooting` - Problem resolution

## Result Format

```python
{
    'service': 'architecture',
    'file_name': 'payment-processing-flow.md',
    'path': 'architecture/payment-processing-flow.md',
    'text': 'Content...',
    'similarity': 0.85,  # 0-1 (higher = better)
    'token_estimate': 250
}
```

## Maintenance

### Rebuild Index (After Content Changes)

```bash
python scripts\rebuild.py --backup
```

### Check Status

```bash
python scripts\status.py
```

## Next Steps

1. **Learn More**: See [Usage Guide](lancedb-usage-guide.md)
2. **Agent API**: Check [Agent API Reference](lancedb-agent-api.md)
3. **Full Guide**: Read [Quick Start](lancedb-quick-start.md)
4. **Run Demo**: `python scripts/demo.py`

## Help

```bash
# CLI help
python scripts\agent_search.py --help

# Run examples
python scripts\agent_example.py

# Interactive demo
python scripts/demo.py
```

## Related Documentation

- [Agent API Reference](lancedb-agent-api.md) - Complete API docs
- [Usage Guide](lancedb-usage-guide.md) - Patterns and examples
- [Architecture](../architecture/lancedb-semantic-search.md) - System design
- [Troubleshooting](../troubleshooting/lancedb-issues.md) - Common issues
