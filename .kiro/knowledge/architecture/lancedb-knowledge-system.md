---
title: LanceDB Knowledge System Overview
category: architecture
project: ai-agent
service: vectordb
tags: [lancedb, system, overview, knowledge-base, rag]
last_updated: 2026-06-13
source: lancedb-implementation-guide
---

# LanceDB Knowledge System Overview

## Executive Summary

A local semantic search system that enables AI agents to retrieve relevant technical documentation from a structured knowledge base. The system indexes markdown files from `./knowledge`, generates vector embeddings, and provides sub-second search with service-aware filtering.

## System Purpose

### Primary Goals

1. **Enable RAG Workflows**: Provide context to LLM agents from documentation
2. **Service-Aware Search**: Filter results by service (auth, payment, etc.)
3. **Local Operation**: No external dependencies or API costs
4. **Resource Efficiency**: Run on modest hardware
5. **Easy Maintenance**: Simple rebuild and update process

### Target Users

- **AI Agents**: Automated retrieval for RAG pipelines
- **Developers**: Quick documentation lookup
- **Search Systems**: Semantic search backend
- **Documentation Tools**: Integration with doc generators

## System Architecture

### High-Level Components

```
┌──────────────────────────────────────────────────────┐
│                  Knowledge Sources                    │
│  (./knowledge/{service}/**/*.{md,txt,rst})           │
└────────────────────┬─────────────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────────────┐
│              Ingestion Pipeline                       │
│  ┌─────────┐  ┌─────────┐  ┌──────────────────┐    │
│  │ Scanner │→ │ Chunker │→ │ Embedding Model  │    │
│  └─────────┘  └─────────┘  └──────────────────┘    │
└────────────────────┬─────────────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────────────┐
│                    LanceDB                            │
│  ┌────────────────────────────────────────────────┐ │
│  │  Table: knowledge                              │ │
│  │  - chunk_id, service, path, text, vector       │ │
│  │  - 768-dimensional embeddings                  │ │
│  │  - Metadata: file_name, last_modified, etc.    │ │
│  └────────────────────────────────────────────────┘ │
└────────────────────┬─────────────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────────────┐
│               Search Pipeline                         │
│  ┌─────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │  Query  │→ │ Vector Search│→ │   Results    │   │
│  │Embedding│  │  + Filtering │  │  (Top K)     │   │
│  └─────────┘  └──────────────┘  └──────────────┘   │
└────────────────────┬─────────────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────────────┐
│                 Agent Context                         │
│  Assembled chunks sent to LLM for RAG                │
└──────────────────────────────────────────────────────┘
```

## Technology Stack

### Core Dependencies

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| Vector DB | LanceDB | Latest | Local vector storage |
| Embeddings | sentence-transformers | Latest | Generate embeddings |
| Model | multilingual-e5-base | - | Bilingual embeddings |
| Storage | Apache Arrow/Parquet | - | Columnar storage |
| Scripting | Python 3.8+ | 3.8+ | Implementation language |

### Why This Stack?

- **LanceDB**: Local-first, efficient, no server required
- **E5 Model**: Bilingual (EN/VI), good quality, runs locally
- **Python**: Simple, great ML ecosystem, agent-friendly
- **Arrow**: Efficient, interoperable, minimal overhead

## Directory Structure

```
project/
├── knowledge/                    # Source documentation
│   ├── auth/                    # Authentication service
│   ├── payment/                 # Payment service
│   ├── notification/            # Notification service
│   └── ...
│
├── vectordb/                    # Vector database
│   └── lancedb/                # LanceDB storage directory
│       ├── knowledge.lance/    # Table data
│       └── ...
│
├── scripts/                     # Management scripts
│   ├── ingest.py              # Initial indexing
│   ├── search.py              # Search interface
│   └── rebuild.py             # Index rebuild
│
└── .kiro/knowledge/            # System documentation
    ├── architecture/           # Architecture docs
    ├── implementation/         # Implementation guides
    ├── playbooks/             # Operational procedures
    ├── references/            # Reference docs
    └── troubleshooting/       # Issue resolution
```

## Data Flow

### Ingestion Flow

```
1. Scan Files
   └─ knowledge/**/*.{md,txt,rst}
   
2. Extract Metadata
   └─ service, path, file_name, document_type
   
3. Chunk Documents
   └─ 800 tokens, 100 token overlap
   
4. Generate Embeddings
   └─ passage: {text} → 768-dimensional vector
   
5. Insert to LanceDB
   └─ chunk_id, service, path, text, vector, metadata
```

### Search Flow

```
1. Receive Query
   └─ "how to authenticate users"
   
2. Detect Service (Optional)
   └─ service = "auth"
   
3. Generate Query Embedding
   └─ query: {text} → 768-dimensional vector
   
4. Vector Search
   └─ table.search(vector).where("service = 'auth'").limit(10)
   
5. Retrieve Results
   └─ Top 10 most similar chunks
   
6. Assemble Context
   └─ Format for LLM consumption
   
7. Return to Agent
   └─ Agent includes context in prompt
```

## Key Features

### 1. Semantic Search

- Vector similarity search (cosine distance)
- Understands meaning, not just keywords
- Works across languages (English, Vietnamese)

### 2. Service-Aware Filtering

```python
# Search within specific service
results = search(query, service="payment")

# Search across multiple services
results = search(query, services=["payment", "auth"])
```

### 3. Chunking Strategy

- **Size**: 800 tokens (~3200 characters)
- **Overlap**: 100 tokens (~400 characters)
- **Boundaries**: Respects sentences, paragraphs, sections
- **Metadata**: Preserves source file, service, path

### 4. Efficient Storage

- Columnar format (Apache Arrow)
- Memory-mapped files
- ~100MB per 10k chunks
- Fast sequential access

### 5. Easy Rebuild

```bash
python scripts/rebuild.py
```

- Scans knowledge directory
- Generates chunks
- Creates embeddings
- Rebuilds index
- 5k chunks: ~5 minutes
- 50k chunks: ~30 minutes

## Performance Characteristics

### Search Performance

| Metric | Target | Typical |
|--------|--------|---------|
| Search Latency | < 1s | 200-500ms |
| Embedding Time | - | 50ms |
| Vector Search | - | 100ms |
| Results Assembly | - | 50ms |

### Index Performance

| Operation | Duration (5k chunks) | Duration (50k chunks) |
|-----------|---------------------|----------------------|
| Full Rebuild | 2-5 min | 20-40 min |
| Single File Update | < 1s | < 1s |
| Scan Files | < 1s | ~5s |
| Generate Embeddings | 1-3 min | 10-20 min |
| Insert to DB | < 1 min | 5-10 min |

### Resource Usage

| Resource | Usage |
|----------|-------|
| RAM | ~500MB (model) + ~100MB (index per 10k chunks) |
| Disk | ~100MB per 10k chunks |
| CPU | Moderate during indexing, low during search |

## Integration Points

### 1. Agent Workflow

```python
# Agent receives user query
user_query = "How does payment processing work?"

# Detect service context
service = detect_service(user_query)  # → "payment"

# Search knowledge base
results = lancedb_search(user_query, service=service)

# Also search code structure
code_results = codegraph_search(user_query)

# Merge results
context = assemble_context(results, code_results)

# Call LLM
response = llm.generate(context + user_query)
```

### 2. Priority Order

1. **CodeGraph**: Code structure, function definitions
2. **LanceDB**: Documentation, explanations, guides
3. **Memory**: Historical context, past conversations

### 3. Context Assembly

- Max 8 chunks in final context
- Deduplicate similar chunks
- Format with source attribution
- Fit within token budget

## Configuration

### Default Configuration

```python
CONFIG = {
    # Chunking
    "chunk_size": 800,              # tokens
    "chunk_overlap": 100,           # tokens
    
    # Search
    "top_k": 10,                   # results to retrieve
    "max_context_chunks": 8,       # chunks in context
    "similarity_threshold": 0.7,   # minimum similarity
    
    # Model
    "embedding_model": "intfloat/multilingual-e5-base",
    "embedding_dimensions": 768,
    
    # Storage
    "db_path": "vectordb/lancedb",
    "table_name": "knowledge"
}
```

## Operational Procedures

### Daily Operations

- **Search**: `python scripts/search.py "query"`
- **Monitor**: Check search latency, result quality
- **Validate**: Spot-check results for relevance

### Weekly Operations

- **Update**: Incremental updates for changed files
- **Review**: Check for stale documentation
- **Metrics**: Analyze search patterns, common queries

### Monthly Operations

- **Rebuild**: Full index rebuild
- **Cleanup**: Remove obsolete chunks
- **Optimize**: Tune search parameters based on metrics

### As-Needed Operations

- **Add Service**: Index new service documentation
- **Schema Change**: Rebuild with updated schema
- **Model Upgrade**: Rebuild with new embedding model

## Success Criteria

### Functional Requirements

- ✅ Index documentation from `./knowledge`
- ✅ Semantic search returns relevant chunks
- ✅ Service filtering works correctly
- ✅ Rebuild process is automated
- ✅ Agent can retrieve context before LLM call

### Performance Requirements

- ✅ Search latency < 1 second for typical queries
- ✅ Rebuild completes in < 30 minutes for 50k chunks
- ✅ Memory usage < 2GB
- ✅ Disk usage < 1GB for 50k chunks

### Quality Requirements

- ✅ Search precision > 80% at top-5
- ✅ No missing chunks after rebuild
- ✅ Correct service attribution
- ✅ Proper chunk boundaries

## Future Enhancements

### Planned (Next 3-6 Months)

1. **Incremental Indexing**: Update without full rebuild
2. **Reranking**: Improve precision with reranking model
3. **Freshness Tracking**: Flag stale documentation
4. **Hybrid Search**: Combine BM25 + vector search

### Under Consideration (6+ Months)

5. **MCP Memory Integration**: Unified knowledge access
6. **Cross-Service Dependencies**: Document relationships
7. **Multi-Modal Search**: Code, docs, diagrams together
8. **Query Expansion**: LLM-based query enhancement

See [Future Enhancements](../references/lancedb-future-enhancements.md) for details.

## Documentation Index

### Getting Started
- **[Quick Start](../references/lancedb-quick-start.md)**: 5-minute setup guide

### Architecture
- **[System Architecture](../architecture/lancedb-semantic-search.md)**: Design and components

### Implementation
- **[Implementation Guide](../implementation/lancedb-implementation.md)**: Full code examples
- **[Chunking Strategy](../implementation/lancedb-chunking-strategy.md)**: Document splitting

### Operations
- **[Rebuild Playbook](../playbooks/lancedb-rebuild.md)**: Index maintenance
- **[Search Configuration](../references/lancedb-search-config.md)**: Tuning and optimization
- **[Troubleshooting](../troubleshooting/lancedb-issues.md)**: Common issues

### Decisions
- **[Technology Choice](../decisions/lancedb-technology-choice.md)**: Why LanceDB

### Future
- **[Future Enhancements](../references/lancedb-future-enhancements.md)**: Roadmap

## Related Systems

### Integration with Existing Systems

- **CodeGraph**: Code structure search (complementary)
- **Agent Memory**: Historical context (complementary)
- **Documentation**: Knowledge sources (input)
- **LLM**: Context consumer (output)

### Comparison with Alternatives

| System | Use Case | Coverage |
|--------|----------|----------|
| CodeGraph | Code structure, symbols | Source code |
| LanceDB | Documentation, guides | Markdown docs |
| Memory | Conversation history | Agent sessions |
| Web Search | Current information | Internet |

## Contact & Support

### Documentation Issues

Report issues with documentation:
- Missing information
- Incorrect details
- Unclear explanations

### System Issues

Report system issues:
- Search not working
- Rebuild failures
- Performance problems

See [Troubleshooting Guide](../troubleshooting/lancedb-issues.md) for common issues.

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | 2026-06-13 | Initial implementation documentation |

---

**Last Updated**: 2026-06-13  
**Maintained By**: AI Agent Development Team  
**Review Frequency**: Monthly or after major changes
