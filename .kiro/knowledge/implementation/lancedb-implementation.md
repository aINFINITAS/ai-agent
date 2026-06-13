---
title: LanceDB Implementation Guide
category: implementation
project: ai-agent
service: vectordb
tags: [lancedb, implementation, setup, embedding, python]
last_updated: 2026-06-13
source: lancedb-implementation-guide
---

# LanceDB Implementation Guide

## Dependencies

### Required Packages

```bash
pip install lancedb
pip install sentence-transformers
pip install pandas
pip install pyarrow
```

### Embedding Model

**Selected Model**: `intfloat/multilingual-e5-base`

**Rationale:**
- Supports English language
- Supports Vietnamese language
- Good retrieval quality (balanced precision/recall)
- Can run locally without API calls
- Moderate size (~500MB)

**Alternative Models:**
- `all-MiniLM-L6-v2`: Smaller, English-only, faster
- `multilingual-e5-large`: Better quality, larger, slower
- `bge-base-en-v1.5`: Strong English performance

## Database Schema

### Table Definition

```python
import lancedb

db = lancedb.connect("vectordb/lancedb")

# Create table with schema
table = db.create_table(
    "knowledge",
    data=[{
        "chunk_id": "example_001",
        "service": "payment",
        "path": "knowledge/payment/api.md",
        "file_name": "api.md",
        "text": "Sample text content",
        "vector": [0.1, 0.2, ...],  # 768 dimensions for e5-base
        "last_modified": "2026-06-13T10:00:00Z",
        "document_type": "md",
        "tags": ["api", "documentation"]
    }],
    mode="overwrite"
)
```

### Field Specifications

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| chunk_id | str | Yes | Unique identifier (format: `{service}_{file}_{index}`) |
| service | str | Yes | Service name extracted from path |
| path | str | Yes | Relative file path from project root |
| file_name | str | Yes | Base filename for quick reference |
| text | str | Yes | Chunk content (800 tokens max) |
| vector | List[float] | Yes | 768-dimensional embedding |
| last_modified | str | No | ISO 8601 timestamp |
| document_type | str | No | File extension (md, txt, rst) |
| tags | List[str] | No | Custom metadata tags |

## Ingestion Implementation

### File Scanner

```python
import os
from pathlib import Path

def scan_knowledge_files(root_dir="knowledge"):
    """Recursively scan knowledge directory for documents."""
    supported_extensions = {".md", ".txt", ".rst", ".adoc"}
    
    for path in Path(root_dir).rglob("*"):
        if path.is_file() and path.suffix in supported_extensions:
            # Extract service name from path
            parts = path.parts
            service = parts[1] if len(parts) > 1 else "general"
            
            yield {
                "path": str(path),
                "service": service,
                "file_name": path.name,
                "document_type": path.suffix[1:],
                "last_modified": os.path.getmtime(path)
            }
```

### Document Chunker

```python
from typing import List, Dict

def chunk_document(
    text: str,
    chunk_size: int = 800,
    overlap: int = 100
) -> List[str]:
    """
    Split document into overlapping chunks.
    
    Args:
        text: Document content
        chunk_size: Maximum tokens per chunk
        overlap: Token overlap between chunks
        
    Returns:
        List of text chunks
    """
    # Simple token estimation: ~4 chars per token
    chars_per_chunk = chunk_size * 4
    chars_overlap = overlap * 4
    
    chunks = []
    start = 0
    
    while start < len(text):
        end = start + chars_per_chunk
        chunk = text[start:end]
        
        # Try to break at sentence boundary
        if end < len(text):
            last_period = chunk.rfind(". ")
            if last_period > chars_per_chunk * 0.5:
                chunk = chunk[:last_period + 1]
                end = start + last_period + 1
        
        chunks.append(chunk.strip())
        start = end - chars_overlap
    
    return chunks
```

### Embedding Generator

```python
from sentence_transformers import SentenceTransformer

class EmbeddingGenerator:
    def __init__(self, model_name="intfloat/multilingual-e5-base"):
        self.model = SentenceTransformer(model_name)
    
    def embed(self, texts: List[str]) -> List[List[float]]:
        """Generate embeddings for text chunks."""
        # E5 models require "query: " or "passage: " prefix
        passages = [f"passage: {text}" for text in texts]
        embeddings = self.model.encode(passages)
        return embeddings.tolist()
    
    def embed_query(self, query: str) -> List[float]:
        """Generate embedding for search query."""
        query_text = f"query: {query}"
        embedding = self.model.encode([query_text])
        return embedding[0].tolist()
```

### Complete Ingestion Pipeline

```python
def ingest_knowledge_base():
    """Complete ingestion pipeline."""
    import lancedb
    from datetime import datetime
    
    # Initialize
    db = lancedb.connect("vectordb/lancedb")
    embedder = EmbeddingGenerator()
    
    # Prepare data
    records = []
    chunk_counter = {}
    
    # Scan and process files
    for file_info in scan_knowledge_files():
        with open(file_info["path"], "r", encoding="utf-8") as f:
            content = f.read()
        
        # Chunk document
        chunks = chunk_document(content)
        
        # Generate embeddings
        embeddings = embedder.embed(chunks)
        
        # Create records
        service = file_info["service"]
        for idx, (chunk, embedding) in enumerate(zip(chunks, embeddings)):
            chunk_id = f"{service}_{file_info['file_name']}_{idx:03d}"
            
            records.append({
                "chunk_id": chunk_id,
                "service": service,
                "path": file_info["path"],
                "file_name": file_info["file_name"],
                "text": chunk,
                "vector": embedding,
                "last_modified": datetime.now().isoformat(),
                "document_type": file_info["document_type"]
            })
    
    # Create table
    table = db.create_table("knowledge", data=records, mode="overwrite")
    
    print(f"Ingested {len(records)} chunks from knowledge base")
    return table
```

## Search Implementation

### Basic Search

```python
def search_knowledge(
    query: str,
    limit: int = 10,
    service: str = None
):
    """Search knowledge base."""
    import lancedb
    
    db = lancedb.connect("vectordb/lancedb")
    table = db.open_table("knowledge")
    embedder = EmbeddingGenerator()
    
    # Generate query embedding
    query_vector = embedder.embed_query(query)
    
    # Build search
    search = table.search(query_vector).limit(limit)
    
    # Apply service filter
    if service:
        search = search.where(f"service = '{service}'")
    
    # Execute
    results = search.to_list()
    
    return results
```

### Service-Aware Search

```python
def search_with_service_detection(
    query: str,
    detected_service: str = None,
    limit: int = 10,
    fallback_limit: int = 20
):
    """
    Search with automatic service detection fallback.
    
    If service-specific search returns few results,
    expand to all services.
    """
    results = []
    
    # Try service-specific search first
    if detected_service:
        results = search_knowledge(
            query=query,
            limit=limit,
            service=detected_service
        )
    
    # Fallback to general search if needed
    if len(results) < 5:
        results = search_knowledge(
            query=query,
            limit=fallback_limit,
            service=None
        )
    
    return results
```

## Configuration

### Retrieval Configuration

```python
# Default configuration
CONFIG = {
    "top_k": 10,              # Results per query
    "top_k_fallback": 20,     # Fallback when service filter returns few results
    "max_context_chunks": 8,  # Maximum chunks to include in context
    "similarity_threshold": 0.7,  # Minimum similarity score
    "chunk_size": 800,        # Tokens per chunk
    "chunk_overlap": 100      # Overlap between chunks
}
```

## Related Documentation

- [LanceDB Architecture](../architecture/lancedb-semantic-search.md)
- [Chunking Strategy Details](lancedb-chunking-strategy.md)
- [Rebuild Playbook](../playbooks/lancedb-rebuild.md)
- [Search Configuration](../references/lancedb-search-config.md)
