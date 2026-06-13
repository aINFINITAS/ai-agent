---
title: LanceDB Semantic Search Architecture
category: architecture
project: ai-agent
service: vectordb
tags: [lancedb, semantic-search, rag, embeddings, vector-database]
last_updated: 2026-06-13
source: lancedb-implementation-guide
---

# LanceDB Semantic Search Architecture

## Overview

A local semantic search system built on LanceDB to provide AI agents with efficient retrieval of technical documentation across multiple services. The system indexes markdown documentation from `./knowledge` and enables service-aware RAG queries.

## System Components

### 1. Document Ingestion Pipeline

```
Load Files → Chunk Documents → Generate Embeddings → Insert Into LanceDB
```

**Components:**
- **File Scanner**: Recursively loads documentation files
- **Chunker**: Splits documents into semantic chunks
- **Embedding Generator**: Converts text to vector embeddings
- **Database Writer**: Inserts chunks with metadata

### 2. Vector Database

**Technology**: LanceDB
- Local-first vector database
- Columnar storage format (Apache Arrow)
- Efficient filtering and search
- No external dependencies

**Schema:**
```python
{
    "chunk_id": str,        # Unique identifier
    "service": str,         # Service name (auth, payment, etc.)
    "path": str,           # File path
    "file_name": str,      # File name only
    "text": str,           # Chunk content
    "vector": List[float], # Embedding vector
    "last_modified": str,  # Optional: file timestamp
    "document_type": str,  # Optional: md, txt, rst
    "tags": List[str]      # Optional: metadata tags
}
```

### 3. Search Pipeline

```
Query → Embedding → Vector Search → Filter → Top K Results → Context Builder
```

**Features:**
- Semantic vector search
- Service-aware filtering
- Top-K retrieval with configurable limits
- Context assembly with token management

## Service-Aware Search

### Service Detection

Agent determines the active service context before searching:

```
User Task: "Fix payment webhook issue"
  ↓
Detected Service: payment
  ↓
Filtered Search: WHERE service='payment'
  ↓
Better Precision + Lower Token Usage
```

### Multi-Service Queries

For cross-service issues, search multiple services:

```python
results = table.search(query_vector)
    .where("service IN ('payment', 'notification')")
    .limit(10)
```

## Integration with Agent Workflow

### Priority Order

1. **CodeGraph**: Code structure and symbol relationships
2. **LanceDB**: Documentation knowledge
3. **General Memory**: Historical context

### Context Assembly

```
User Request
    ↓
Detect Service
    ↓
CodeGraph Search (code structure)
    ↓
LanceDB Search (documentation)
    ↓
Merge Results
    ↓
Build Context (max 8 chunks)
    ↓
LLM
```

## Storage Structure

```
project/
├── knowledge/           # Source documents
│   ├── auth/
│   ├── payment/
│   ├── notification/
│   ├── frontend/
│   └── infra/
│
├── vectordb/           # Vector database
│   └── lancedb/       # LanceDB storage
│
└── scripts/           # Maintenance scripts
    ├── ingest.py
    ├── search.py
    └── rebuild.py
```

## Performance Characteristics

### Search Latency
- Target: < 1 second for typical queries
- Factors: Index size, K value, filter complexity

### Index Size
- 5k chunks: Few minutes to build
- 50k chunks: Tens of minutes to build
- Depends on embedding model speed

### Resource Usage
- Local embedding model: ~500MB-2GB RAM
- LanceDB index: Proportional to chunk count
- Optimized for low-resource environments

## Scalability Considerations

### Supported Document Types
- Primary: `*.md`, `*.txt`, `*.rst`
- Optional: `*.adoc`, `*.json`

### Document Sources
- Recursive scan: `knowledge/**/*.{md,txt,rst}`
- Preserves: file path, service name, content
- Metadata: file modification time, document type

## Related Documentation

- [LanceDB Implementation Details](../implementation/lancedb-implementation.md)
- [Chunking Strategy](../implementation/lancedb-chunking-strategy.md)
- [Search Configuration](../references/lancedb-search-config.md)
- [Rebuild Process](../playbooks/lancedb-rebuild.md)
