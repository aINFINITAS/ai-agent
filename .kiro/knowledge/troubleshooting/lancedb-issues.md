---
title: LanceDB Troubleshooting Guide
category: troubleshooting
project: ai-agent
service: vectordb
tags: [lancedb, troubleshooting, debugging, errors]
last_updated: 2026-06-13
source: lancedb-implementation-guide
---

# LanceDB Troubleshooting Guide

## Common Issues

### Issue 1: Search Returns No Results

**Symptoms:**
- Search query returns empty list
- Or returns results with very low similarity

**Root Causes:**

1. **Query-Passage Mismatch**
   - E5 models require "query:" prefix for queries
   - And "passage:" prefix for indexed content
   - Mismatch causes poor retrieval

2. **Service Filter Too Restrictive**
   - Wrong service name in filter
   - Typo in service value
   - Service not in index

3. **Similarity Threshold Too High**
   - Threshold set too strict
   - No documents meet threshold

**Resolution:**

```python
# Check 1: Verify query prefix
embedder = EmbeddingGenerator()
query_vector = embedder.embed_query("search text")  # Should add "query:" prefix

# Check 2: Verify service exists
services = table.to_pandas()["service"].unique()
print(f"Available services: {services}")

# Check 3: Test without filters
results = table.search(query_vector).limit(10).to_list()
print(f"Found {len(results)} results without filters")

# Check 4: Lower threshold temporarily
results = [r for r in results if r["_distance"] >= 0.5]
```

**Prevention:**
- Always use embedding wrapper that adds prefixes
- Validate service names against schema
- Start with low threshold, tune upward

---

### Issue 2: Out of Memory During Rebuild

**Symptoms:**
- Python process killed during rebuild
- System becomes unresponsive
- `MemoryError` exception

**Root Causes:**

1. **Loading All Chunks at Once**
   - Storing all chunks in memory before inserting
   - Large documentation set exceeds RAM

2. **Embedding Model Too Large**
   - Model doesn't fit in available RAM
   - Multiple model instances loaded

**Resolution:**

```python
# Solution 1: Batch processing
def rebuild_in_batches(batch_size=1000):
    """Process and insert in batches."""
    batch = []
    
    for file_info in scan_files():
        chunks = process_file(file_info)
        batch.extend(chunks)
        
        if len(batch) >= batch_size:
            # Insert batch
            table.add(batch)
            batch = []
            
            # Optional: Force garbage collection
            import gc
            gc.collect()
    
    # Insert remaining
    if batch:
        table.add(batch)

# Solution 2: Use smaller model
embedder = SentenceTransformer("all-MiniLM-L6-v2")  # Only ~80MB

# Solution 3: Enable model quantization
embedder = SentenceTransformer(
    "intfloat/multilingual-e5-base",
    device="cpu",
    model_kwargs={"torch_dtype": "float16"}  # Half precision
)
```

**Prevention:**
- Always process in batches
- Monitor memory usage during rebuild
- Use appropriate model for available RAM

---

### Issue 3: Slow Search Performance

**Symptoms:**
- Search takes > 2 seconds
- System feels sluggish during search

**Root Causes:**

1. **Large Index Without Optimization**
   - Index not tuned for query patterns
   - No probes configuration

2. **Too Many Results Requested**
   - Requesting 100+ results
   - Large limit with complex filters

3. **Disk I/O Bottleneck**
   - Database on slow disk
   - Insufficient disk cache

**Resolution:**

```python
# Solution 1: Tune probes
results = table.search(query_vector).nprobes(10).limit(10)

# Solution 2: Reduce result count
results = table.search(query_vector).limit(10)  # Not 100

# Solution 3: Add refine factor
results = table.search(query_vector).limit(10).refine_factor(2)

# Solution 4: Move database to SSD
# Update db path to SSD location

# Solution 5: Warm up cache
def warmup_cache():
    """Pre-load frequently used data."""
    sample_queries = get_common_queries()
    for query in sample_queries:
        table.search(query).limit(5).to_list()
```

**Prevention:**
- Profile search performance regularly
- Use SSD for vector database
- Set appropriate limit values
- Cache frequent queries

---

### Issue 4: Inconsistent Search Results

**Symptoms:**
- Same query returns different results across runs
- Results seem random

**Root Causes:**

1. **Non-Deterministic ANN Search**
   - Approximate nearest neighbor is probabilistic
   - Different runs may explore different paths

2. **Index Changes Between Searches**
   - Concurrent writes during search
   - Index rebuilt between queries

**Resolution:**

```python
# Solution 1: Use exact search for debugging
# (Note: Slower but deterministic)
results = table.search(query_vector).nprobes(100).limit(10)

# Solution 2: Avoid concurrent writes
# Use write lock during critical operations
import threading
write_lock = threading.Lock()

with write_lock:
    table.add(new_chunks)

# Solution 3: Set random seed (if supported)
import random
random.seed(42)
```

**Prevention:**
- Don't write to index during active search periods
- Use versioning for index snapshots
- Accept slight non-determinism in production

---

### Issue 5: Missing or Incorrect Metadata

**Symptoms:**
- Service field is empty or wrong
- File paths are incorrect
- Chunks lack source information

**Root Causes:**

1. **Path Parsing Logic Error**
   - Service name extraction fails
   - Incorrect path splitting

2. **Encoding Issues**
   - Unicode characters in paths
   - Windows vs Unix path separators

**Resolution:**

```python
# Solution 1: Robust path parsing
from pathlib import Path

def extract_service(file_path: str) -> str:
    """Extract service from path safely."""
    path = Path(file_path)
    parts = path.parts
    
    # Assuming structure: knowledge/{service}/...
    if len(parts) > 1 and parts[0] == "knowledge":
        return parts[1]
    else:
        return "general"

# Solution 2: Validate metadata before insert
def validate_chunk(chunk: dict) -> bool:
    """Validate chunk has required metadata."""
    required = ["chunk_id", "service", "path", "text", "vector"]
    return all(field in chunk and chunk[field] for field in required)

# Solution 3: Handle encoding
def read_file_safely(path: str) -> str:
    """Read file with encoding fallback."""
    try:
        return open(path, "r", encoding="utf-8").read()
    except UnicodeDecodeError:
        return open(path, "r", encoding="latin-1").read()
```

**Prevention:**
- Validate all metadata during ingestion
- Use pathlib for cross-platform paths
- Test with diverse file paths

---

### Issue 6: Index Corruption

**Symptoms:**
- Database won't open
- Errors reading table
- Inconsistent record counts

**Root Causes:**

1. **Interrupted Write**
   - Process killed during insertion
   - Disk full during write
   - Power loss

2. **Concurrent Access Conflict**
   - Multiple processes writing simultaneously
   - Read during write operation

**Resolution:**

```python
# Solution: Full rebuild
import shutil
import os

# 1. Backup corrupted index (optional)
if os.path.exists("vectordb/lancedb"):
    shutil.move("vectordb/lancedb", "vectordb/lancedb.corrupted")

# 2. Rebuild from scratch
rebuild_index()

# 3. Validate
validate_index()
```

**Prevention:**
- Use atomic writes where possible
- Implement process locks for concurrent access
- Monitor disk space before large writes
- Regular backups

---

## Debugging Techniques

### Enable Verbose Logging

```python
import logging

logging.basicConfig(level=logging.DEBUG)
logger = logging.getLogger("lancedb")
logger.setLevel(logging.DEBUG)
```

### Inspect Database State

```python
def inspect_database(db_path="vectordb/lancedb"):
    """Print database diagnostics."""
    db = lancedb.connect(db_path)
    table = db.open_table("knowledge")
    
    print(f"Total records: {len(table)}")
    print(f"Schema: {table.schema}")
    
    # Sample records
    df = table.to_pandas()
    print(f"\nServices: {df['service'].value_counts()}")
    print(f"\nSample record:\n{df.iloc[0]}")
    
    # Check for nulls
    print(f"\nNull counts:\n{df.isnull().sum()}")
```

### Profile Search Performance

```python
import time

def profile_search(query: str, iterations: int = 10):
    """Profile search performance."""
    embedder = EmbeddingGenerator()
    query_vector = embedder.embed_query(query)
    
    timings = []
    for _ in range(iterations):
        start = time.time()
        results = table.search(query_vector).limit(10).to_list()
        elapsed = time.time() - start
        timings.append(elapsed)
    
    print(f"Average: {sum(timings)/len(timings)*1000:.1f}ms")
    print(f"Min: {min(timings)*1000:.1f}ms")
    print(f"Max: {max(timings)*1000:.1f}ms")
    print(f"Results: {len(results)}")
```

### Validate Embeddings

```python
def validate_embeddings(sample_size=10):
    """Check embedding quality."""
    df = table.to_pandas().sample(sample_size)
    
    for _, row in df.iterrows():
        vector = row["vector"]
        
        # Check dimensions
        assert len(vector) == 768, f"Wrong dimension: {len(vector)}"
        
        # Check for NaN
        assert not any(math.isnan(v) for v in vector), "NaN in vector"
        
        # Check magnitude
        magnitude = sum(v**2 for v in vector) ** 0.5
        assert 0.1 < magnitude < 10, f"Unusual magnitude: {magnitude}"
    
    print(f"Validated {sample_size} embeddings - all OK")
```

## Getting Help

### Information to Collect

When reporting issues:

1. LanceDB version: `pip show lancedb`
2. Python version: `python --version`
3. OS: Windows/Linux/Mac
4. Index size: Number of chunks
5. Error message and stack trace
6. Minimal reproduction script

### Useful Commands

```bash
# Check dependencies
pip list | grep -E "lancedb|sentence-transformers|pyarrow"

# Check disk usage
du -sh vectordb/lancedb

# Check memory usage
ps aux | grep python
```

## Related Documentation

- [LanceDB Implementation](../implementation/lancedb-implementation.md)
- [Rebuild Playbook](../playbooks/lancedb-rebuild.md)
- [Search Configuration](../references/lancedb-search-config.md)
