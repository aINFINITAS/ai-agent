---
title: LanceDB Search Configuration Reference
category: reference
project: ai-agent
service: vectordb
tags: [lancedb, search, configuration, parameters, tuning]
last_updated: 2026-06-13
source: lancedb-implementation-guide
---

# LanceDB Search Configuration Reference

## Search Parameters

### Top K (Result Limit)

**Parameter**: `limit`
**Default**: 10
**Range**: 1-100

Controls how many results to retrieve from the vector database.

```python
results = table.search(query_vector).limit(10).to_list()
```

**Guidelines:**
- **10**: Standard queries, balanced precision/cost
- **20**: Fallback when service filter returns few results
- **5**: High-precision queries with strong context
- **50**: Exploratory queries or multi-service searches

### Similarity Threshold

**Parameter**: `threshold` (custom implementation)
**Default**: 0.7
**Range**: 0.0-1.0

Filter results by minimum cosine similarity score.

```python
results = [r for r in results if r["_distance"] >= 0.7]
```

**Guidelines:**
- **0.9+**: Highly related content only
- **0.7-0.9**: Good semantic match
- **0.5-0.7**: Broader relevance
- **< 0.5**: Potentially unrelated

### Service Filter

**Parameter**: `where` clause
**Default**: None (search all services)

Filter results by service name.

```python
# Single service
results = table.search(query_vector).where("service = 'payment'").limit(10)

# Multiple services
results = table.search(query_vector).where("service IN ('payment', 'notification')").limit(10)
```

## Context Assembly

### Maximum Context Chunks

**Parameter**: `max_context_chunks`
**Default**: 8
**Purpose**: Limit chunks sent to LLM

```python
def assemble_context(results: List[Dict], max_chunks: int = 8) -> str:
    """Assemble context from search results."""
    selected = results[:max_chunks]
    
    context_parts = []
    for chunk in selected:
        context_parts.append(f"[{chunk['service']}] {chunk['file_name']}")
        context_parts.append(chunk['text'])
        context_parts.append("---")
    
    return "\n".join(context_parts)
```

**Token Budget:**
- 8 chunks × 800 tokens = ~6,400 tokens
- Leaves room for: query, system prompt, response

### Deduplication

Remove duplicate or highly similar chunks:

```python
def deduplicate_results(results: List[Dict], threshold: float = 0.95) -> List[Dict]:
    """Remove near-duplicate chunks."""
    from sklearn.metrics.pairwise import cosine_similarity
    
    unique = []
    vectors = []
    
    for result in results:
        vector = result["vector"]
        
        # Check against existing
        is_duplicate = False
        for existing_vector in vectors:
            similarity = cosine_similarity([vector], [existing_vector])[0][0]
            if similarity > threshold:
                is_duplicate = True
                break
        
        if not is_duplicate:
            unique.append(result)
            vectors.append(vector)
    
    return unique
```

## Search Strategies

### Strategy 1: Service-First

Best for: Service-specific tasks

```python
def search_service_first(query: str, service: str):
    """Search within service first, expand if needed."""
    results = search(query, service=service, limit=10)
    
    if len(results) < 5:
        # Expand to all services
        results = search(query, service=None, limit=20)
    
    return results
```

### Strategy 2: Multi-Service

Best for: Cross-cutting concerns

```python
def search_multi_service(query: str, services: List[str]):
    """Search across multiple services."""
    all_results = []
    
    for service in services:
        results = search(query, service=service, limit=5)
        all_results.extend(results)
    
    # Re-rank by similarity
    all_results.sort(key=lambda x: x["_distance"], reverse=True)
    
    return all_results[:10]
```

### Strategy 3: Hierarchical

Best for: Complex queries

```python
def search_hierarchical(query: str, service: str):
    """
    1. Search service documentation
    2. Search related services
    3. Search general knowledge
    """
    results = []
    
    # Tier 1: Primary service
    results.extend(search(query, service=service, limit=5))
    
    # Tier 2: Related services
    related = get_related_services(service)
    for rel_service in related:
        results.extend(search(query, service=rel_service, limit=2))
    
    # Tier 3: General (if needed)
    if len(results) < 8:
        general = search(query, service=None, limit=10)
        results.extend([r for r in general if r not in results])
    
    return results[:10]
```

## Performance Tuning

### Index Optimization

**Probes** (LanceDB-specific):
Controls speed vs accuracy tradeoff.

```python
# Faster, less accurate
table.search(query_vector).nprobes(1).limit(10)

# Slower, more accurate
table.search(query_vector).nprobes(20).limit(10)
```

Default: Auto-selected by LanceDB

### Refine Factor

**Refine Factor**: Over-fetch and re-rank

```python
# Fetch 50, return top 10
table.search(query_vector).limit(10).refine_factor(5)
```

Use when: Precision is critical

### Batch Search

Search multiple queries efficiently:

```python
def batch_search(queries: List[str], embedder, table):
    """Search multiple queries in batch."""
    # Generate all embeddings at once
    query_vectors = embedder.embed(queries)
    
    # Search in parallel (if supported)
    results = []
    for vector in query_vectors:
        results.append(table.search(vector).limit(10).to_list())
    
    return results
```

## Monitoring

### Search Metrics

Track these metrics:

```python
import time

def search_with_metrics(query: str, **kwargs):
    """Search with performance tracking."""
    start = time.time()
    
    results = search(query, **kwargs)
    
    latency = time.time() - start
    
    metrics = {
        "query": query,
        "latency_ms": latency * 1000,
        "result_count": len(results),
        "avg_similarity": sum(r["_distance"] for r in results) / len(results) if results else 0
    }
    
    log_metrics(metrics)
    
    return results
```

**Key Metrics:**
- Search latency (target: < 1 second)
- Result count
- Average similarity score
- Service distribution

## Configuration Profiles

### Development

```python
DEV_CONFIG = {
    "top_k": 20,
    "max_context_chunks": 10,
    "similarity_threshold": 0.6,
    "nprobes": 5
}
```

### Production

```python
PROD_CONFIG = {
    "top_k": 10,
    "max_context_chunks": 8,
    "similarity_threshold": 0.7,
    "nprobes": 10
}
```

### High Precision

```python
PRECISION_CONFIG = {
    "top_k": 5,
    "max_context_chunks": 5,
    "similarity_threshold": 0.85,
    "refine_factor": 5
}
```

## Query Optimization

### Query Enhancement

Improve query quality:

```python
def enhance_query(query: str, service: str = None) -> str:
    """Add context to improve search."""
    enhanced = query
    
    # Add service context
    if service:
        enhanced = f"In {service} service: {query}"
    
    # Add keywords
    if "error" in query.lower():
        enhanced += " troubleshooting debugging"
    
    return enhanced
```

### Query Expansion

Use synonyms and related terms:

```python
EXPANSIONS = {
    "auth": ["authentication", "authorization", "login", "user"],
    "payment": ["billing", "transaction", "charge", "invoice"],
    "error": ["exception", "failure", "issue", "problem"]
}

def expand_query(query: str) -> str:
    """Expand query with related terms."""
    words = query.lower().split()
    expanded = []
    
    for word in words:
        expanded.append(word)
        if word in EXPANSIONS:
            expanded.extend(EXPANSIONS[word][:2])
    
    return " ".join(expanded)
```

## Related Documentation

- [LanceDB Implementation](../implementation/lancedb-implementation.md)
- [LanceDB Architecture](../architecture/lancedb-semantic-search.md)
- [Search Troubleshooting](../troubleshooting/lancedb-search-issues.md)
