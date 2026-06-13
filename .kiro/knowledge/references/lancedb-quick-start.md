---
title: LanceDB Quick Start Guide
category: reference
project: ai-agent
service: vectordb
tags: [lancedb, quickstart, tutorial, getting-started]
last_updated: 2026-06-13
source: lancedb-implementation-guide
---

# LanceDB Quick Start Guide

## Installation

### 1. Install Dependencies

```bash
pip install lancedb sentence-transformers pandas pyarrow
```

### 2. Verify Installation

```bash
python -c "import lancedb; print(lancedb.__version__)"
```

## Directory Structure

Create the following structure:

```
project/
├── knowledge/           # Your documentation
│   ├── auth/
│   ├── payment/
│   └── notification/
├── vectordb/           # LanceDB storage (auto-created)
└── scripts/           # Management scripts
    ├── ingest.py
    ├── search.py
    └── rebuild.py
```

## Quick Start: 5 Minutes

### Step 1: Create Ingestion Script

Save as `scripts/ingest.py`:

```python
#!/usr/bin/env python3
import lancedb
from pathlib import Path
from sentence_transformers import SentenceTransformer

# Initialize
model = SentenceTransformer("intfloat/multilingual-e5-base")
db = lancedb.connect("vectordb/lancedb")

# Scan files
records = []
for file_path in Path("knowledge").rglob("*.md"):
    service = file_path.parts[1]
    
    with open(file_path, "r", encoding="utf-8") as f:
        content = f.read()
    
    # Simple chunking: split by paragraphs
    chunks = content.split("\n\n")
    
    for idx, chunk in enumerate(chunks):
        if len(chunk) < 50:  # Skip very short chunks
            continue
        
        # Generate embedding
        embedding = model.encode([f"passage: {chunk}"])[0]
        
        records.append({
            "chunk_id": f"{service}_{file_path.name}_{idx}",
            "service": service,
            "path": str(file_path),
            "file_name": file_path.name,
            "text": chunk,
            "vector": embedding.tolist()
        })

# Create table
table = db.create_table("knowledge", data=records, mode="overwrite")
print(f"Indexed {len(records)} chunks")
```

### Step 2: Run Ingestion

```bash
python scripts/ingest.py
```

### Step 3: Create Search Script

Save as `scripts/search.py`:

```python
#!/usr/bin/env python3
import sys
import lancedb
from sentence_transformers import SentenceTransformer

# Initialize
model = SentenceTransformer("intfloat/multilingual-e5-base")
db = lancedb.connect("vectordb/lancedb")
table = db.open_table("knowledge")

# Get query from command line
query = " ".join(sys.argv[1:]) if len(sys.argv) > 1 else "authentication"

# Search
query_vector = model.encode([f"query: {query}"])[0]
results = table.search(query_vector).limit(10).to_list()

# Display results
print(f"\nSearch results for: {query}\n")
for i, result in enumerate(results, 1):
    print(f"{i}. [{result['service']}] {result['file_name']}")
    print(f"   {result['text'][:100]}...")
    print(f"   Similarity: {result['_distance']:.3f}\n")
```

### Step 4: Search

```bash
python scripts/search.py "how to authenticate users"
```

## Common Operations

### Search Within Service

```python
results = table.search(query_vector) \
    .where("service = 'payment'") \
    .limit(10) \
    .to_list()
```

### Search Multiple Services

```python
results = table.search(query_vector) \
    .where("service IN ('payment', 'auth')") \
    .limit(10) \
    .to_list()
```

### Add New Documents

```python
# Generate new chunks
new_chunks = [...]

# Add to existing table
table.add(new_chunks)
```

### Update Single File

```python
# Remove old chunks
table.delete(f"path = 'knowledge/payment/api.md'")

# Add new chunks
table.add(new_chunks)
```

### Rebuild Index

```python
# Drop and recreate
db.drop_table("knowledge")
# Run ingestion again
```

## Integration with Agent

### Basic RAG Pattern

```python
def agent_search(user_query: str, detected_service: str = None):
    """Search knowledge base for agent context."""
    
    # Generate query embedding
    query_vector = model.encode([f"query: {user_query}"])[0]
    
    # Search with optional service filter
    search = table.search(query_vector).limit(10)
    if detected_service:
        search = search.where(f"service = '{detected_service}'")
    
    results = search.to_list()
    
    # Format for LLM context
    context = "\n\n".join([
        f"Source: {r['file_name']}\n{r['text']}"
        for r in results[:5]
    ])
    
    return context
```

### Use in Agent Prompt

```python
def build_agent_prompt(user_query: str, service: str = None):
    """Build prompt with retrieved context."""
    
    context = agent_search(user_query, service)
    
    prompt = f"""You are a helpful assistant.

Retrieved Documentation:
{context}

User Question: {user_query}

Please answer based on the documentation above."""
    
    return prompt
```

## Configuration Tips

### Development Config

```python
# Fast iteration, broader results
CONFIG = {
    "chunk_size": 500,      # Smaller chunks
    "top_k": 20,           # More results
    "threshold": 0.6       # Lower threshold
}
```

### Production Config

```python
# Balanced performance
CONFIG = {
    "chunk_size": 800,     # Balanced chunks
    "top_k": 10,          # Focused results
    "threshold": 0.7      # Good quality
}
```

## Monitoring

### Check Index Status

```python
def check_status():
    db = lancedb.connect("vectordb/lancedb")
    table = db.open_table("knowledge")
    df = table.to_pandas()
    
    print(f"Total chunks: {len(df)}")
    print(f"\nChunks per service:")
    print(df["service"].value_counts())
    print(f"\nFiles indexed: {df['path'].nunique()}")
```

### Test Search Quality

```python
def test_queries():
    """Test with known queries."""
    test_cases = [
        ("authentication flow", "auth"),
        ("payment processing", "payment"),
        ("error handling", None)
    ]
    
    for query, expected_service in test_cases:
        results = agent_search(query)
        top_service = results[0]["service"] if results else None
        
        status = "✓" if top_service == expected_service else "✗"
        print(f"{status} {query}: {top_service}")
```

## Next Steps

1. **Improve Chunking**: Implement smarter chunking strategy
   - See: [Chunking Strategy](../implementation/lancedb-chunking-strategy.md)

2. **Optimize Search**: Tune search parameters
   - See: [Search Configuration](lancedb-search-config.md)

3. **Automate Rebuild**: Set up scheduled rebuilds
   - See: [Rebuild Playbook](../playbooks/lancedb-rebuild.md)

4. **Add Monitoring**: Track search metrics
   - See: [Troubleshooting Guide](../troubleshooting/lancedb-issues.md)

## Common Issues

### "No such table: knowledge"

**Solution**: Run ingestion script first to create the table.

### Search returns no results

**Solution**: Check if you're using correct query prefix:
```python
# Wrong
embedding = model.encode(["my query"])

# Correct
embedding = model.encode(["query: my query"])
```

### Out of memory

**Solution**: Process files in batches, use smaller model, or add more RAM.

## Resources

- [LanceDB Documentation](https://lancedb.github.io/lancedb/)
- [Sentence Transformers](https://www.sbert.net/)
- [E5 Model Paper](https://arxiv.org/abs/2212.03533)

## Related Documentation

- [Full Implementation Guide](../implementation/lancedb-implementation.md)
- [Architecture Overview](../architecture/lancedb-semantic-search.md)
- [Troubleshooting](../troubleshooting/lancedb-issues.md)
