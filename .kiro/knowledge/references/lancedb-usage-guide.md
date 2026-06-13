---
title: LanceDB Usage Guide
category: reference
project: ai-agent
service: vectordb
tags: [lancedb, usage, examples, guide, tutorial]
last_updated: 2026-06-13
source: lancedb-implementation
---

# LanceDB Usage Guide

## Quick Start

### CLI Search (Fastest)

```bash
# Simple search
python scripts\agent_search.py "payment processing"

# With filters
python scripts\agent_search.py "order flow" --service architecture --limit 5
```

### Python API

```python
import sys
sys.path.insert(0, 'scripts')
from agent_search import search, get_context

# Search
results = search("your query", limit=5)

# Get context for LLM
context = get_context("your query", max_tokens=2000)
```

## Common Use Cases

### 1. Q&A Bot

```python
from agent_search import search

class KnowledgeBot:
    def ask(self, question):
        results = search(question, limit=1)
        if results and results[0]['similarity'] > 0.7:
            return results[0]['text']
        return "No relevant information found"

bot = KnowledgeBot()
answer = bot.ask("How does payment processing work?")
```

### 2. Context for LLM

```python
from agent_search import get_context

def build_prompt(user_question):
    context = get_context(user_question, max_tokens=2000)
    
    prompt = f"""Context from documentation:
{context}

User Question: {user_question}

Answer based on the context above:"""
    
    return prompt
```

### 3. Multi-Topic Research

```python
from agent_search import search_multiple

topics = ["payment", "orders", "inventory"]
results = search_multiple(topics, limit_per_query=3)

for result in results:
    print(f"[{result['service']}] {result['file_name']}")
```

### 4. Service-Specific Search

```python
from agent_search import search

# Architecture only
arch_results = search("system design", service="architecture")

# Implementation only
impl_results = search("how to implement", service="implementation")

# Decisions only
decision_results = search("why we chose", service="decisions")
```

## Result Format

```python
{
    'service': 'architecture',
    'file_name': 'payment-processing-flow.md',
    'path': 'architecture/payment-processing-flow.md',
    'text': 'Payment processing involves...',
    'similarity': 0.85,  # 0-1, higher is better
    'token_estimate': 250
}
```

## Best Practices

### Query Optimization

```python
# ❌ Too specific
search("How do I implement payment gateway with Stripe API v2023")

# ✅ Better
search("payment gateway integration")

# ✅ Best
search("payment gateway", service="implementation")
```

### Similarity Thresholds

```python
results = search("query")

if not results:
    print("No results")
elif results[0]['similarity'] < 0.6:
    print("Low confidence match")
elif results[0]['similarity'] < 0.8:
    print("Good match")
else:
    print("Excellent match")
```

### Token Management

```python
# Small context window
context = get_context("query", max_tokens=1000)

# Large context window
context = get_context("query", max_tokens=4000)

# Balance search depth vs token limit
context = get_context("query", max_tokens=2000, limit=20)
```

## Error Handling

```python
try:
    results = search("my query")
    
    if not results:
        handle_no_results()
    elif results[0]['similarity'] < 0.6:
        handle_low_confidence()
    else:
        process_results(results)
        
except Exception as e:
    logger.error(f"Search error: {e}")
    handle_search_error()
```

## Integration Examples

### Flask API

```python
from flask import Flask, request, jsonify
from agent_search import search

app = Flask(__name__)

@app.route('/api/search')
def api_search():
    query = request.args.get('q')
    limit = int(request.args.get('limit', 5))
    
    results = search(query, limit=limit)
    
    return jsonify({
        'query': query,
        'count': len(results),
        'results': results
    })
```

### CLI Assistant

```python
from agent_search import search

def cli_assistant():
    print("Knowledge Assistant - Type 'exit' to quit\n")
    
    while True:
        query = input("Question: ")
        
        if query.lower() == 'exit':
            break
        
        results = search(query, limit=3)
        
        for i, r in enumerate(results, 1):
            print(f"\n{i}. {r['file_name']}")
            print(f"   {r['text'][:150]}...")
```

## Available Services

- `architecture` - System design and flows
- `implementation` - Implementation guides
- `decisions` - Technology choices
- `references` - Reference documentation
- `playbooks` - Operational procedures
- `troubleshooting` - Problem resolution

## Performance

- First query: 2-3s (model load)
- Subsequent queries: <100ms
- Database: 6,838 chunks
- Model: 768-dim embeddings

## Testing

```bash
# Test search
python scripts\agent_search.py "test query"

# Run examples
python scripts\agent_example.py

# Check status
python scripts\status.py
```

## Related Documentation

- [Agent API Reference](lancedb-agent-api.md)
- [Quick Start Guide](lancedb-quick-start.md)
- [Troubleshooting](../troubleshooting/lancedb-issues.md)
