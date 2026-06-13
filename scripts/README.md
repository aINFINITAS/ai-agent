# LanceDB Semantic Search Scripts

Scripts for managing the LanceDB knowledge base with semantic search capabilities.

## Quick Start

### 1. Install Dependencies

```bash
pip install -r scripts/requirements.txt
```

This installs:
- `lancedb` - Vector database
- `sentence-transformers` - Embedding generation
- `pandas` - Data manipulation
- `pyarrow` - Data storage backend
- `transformers` & `torch` - ML model dependencies

### 2. Ingest Knowledge Base

```bash
python scripts/ingest.py
```

This will:
- Scan all `.md` files in `.kiro/knowledge/`
- Split documents into 800-token chunks with 100-token overlap
- Generate embeddings using `intfloat/multilingual-e5-base`
- Store in `vectordb/lancedb/`

### 3. Search

```bash
python scripts/search.py "how does authentication work"
```

## Scripts

### `demo.py`

Interactive demonstration of the LanceDB search system.

**Purpose**: Shows 7 different ways to use the system through guided examples

**Usage**:
```bash
python scripts/demo.py
```

**Demos included**:
1. Basic search - Simple semantic search
2. Filtered search - Search within specific services
3. Context retrieval - Get formatted LLM context
4. Multiple queries - Search multiple topics at once
5. Explore KB - View statistics and services
6. Practical Q&A - Simulated bot use case
7. Code examples - Copy-paste ready code

**When to use**: Learning the system, testing features, showcasing capabilities

---

### `ingest.py`

Indexes the knowledge base into LanceDB.

**Features:**
- Smart chunking with natural boundary detection
- Preserves markdown structure
- Service-based organization
- Progress tracking

**Schema:**
```
- chunk_id: Unique identifier (service_filename_index)
- service: Service category (from directory structure)
- path: Relative file path
- file_name: File name
- text: Chunk content
- token_estimate: Approximate token count
- vector: Embedding vector (768 dimensions)
```

**Usage:**
```bash
python scripts/ingest.py
```

### `search.py`

Search the knowledge base with semantic similarity.

**Usage:**
```bash
# Basic search
python scripts/search.py "payment processing"

# Filter by service
python scripts/search.py "api endpoints" --service payment

# Limit results
python scripts/search.py "error handling" --limit 5

# Show more text
python scripts/search.py "database schema" --show-text 300
```

**Options:**
- `--service, -s`: Filter by service name
- `--limit, -l`: Max results (default: 10)
- `--show-text, -t`: Characters to display (default: 200)
- `--db-path`: Database location
- `--model`: Embedding model name

### `rebuild.py`

Rebuild the entire knowledge base from scratch.

**When to use:**
- Schema changes
- Major content updates
- Index corruption

**Usage:**
```bash
# Rebuild without backup
python scripts/rebuild.py

# Rebuild with backup
python scripts/rebuild.py --backup
```

**Options:**
- `--backup, -b`: Create timestamped backup before rebuild
- `--knowledge-dir`: Path to knowledge directory
- `--db-path`: Database location

## Configuration

### Chunking Parameters

Edit `ingest.py` to adjust:

```python
chunk_size = 800    # Target tokens per chunk
overlap = 100       # Token overlap between chunks
```

### Search Parameters

Edit `search.py` to adjust defaults:

```python
limit = 10          # Default result count
show_text_length = 200  # Default text preview length
```

## Chunking Strategy

The ingestion script uses intelligent chunking:

1. **Target Size**: 800 tokens (~3200 characters)
2. **Overlap**: 100 tokens (~400 characters)
3. **Boundary Detection**:
   - Markdown headers (## )
   - Paragraph breaks (\n\n)
   - Sentence endings (. )
   - Word boundaries

This preserves context while enabling focused retrieval.

## Model Information

**Model**: `intfloat/multilingual-e5-base`

- **Dimensions**: 768
- **Max Tokens**: 512
- **Languages**: Multilingual (100+ languages)
- **Performance**: Excellent for semantic search

**Query Format**: Queries must use "query:" prefix, passages use "passage:" prefix for optimal results with E5 models.

## Database Structure

```
vectordb/
└── lancedb/
    ├── knowledge.lance/  # Vector index
    └── *.db              # Metadata
```

The database is stored in Apache Arrow format via Lance for efficient vector operations.

## Example Workflows

### Full Setup

```bash
# Install dependencies
pip install -r scripts/requirements.txt

# Index knowledge base
python scripts/ingest.py

# Test search
python scripts/search.py "how to handle orders"
```

### After Content Changes

```bash
# Quick rebuild
python scripts/rebuild.py

# Or with backup
python scripts/rebuild.py --backup
```

### Search Workflows

```bash
# Broad search
python scripts/search.py "authentication"

# Focused search
python scripts/search.py "oauth flow" --service auth --limit 3

# Deep dive
python scripts/search.py "payment gateway integration" --show-text 500
```

## Troubleshooting

### "No such table: knowledge"

**Solution**: Run ingestion first:
```bash
python scripts/ingest.py
```

### No results found

**Possible causes:**
1. Query too specific - try broader terms
2. Service filter too restrictive - remove `--service`
3. Content not indexed - check file paths

### Out of memory

**Solutions:**
1. Reduce chunk size in `ingest.py`
2. Process files in smaller batches
3. Use smaller model (e.g., `all-MiniLM-L6-v2`)

### Model download fails

**Solution**: Pre-download model:
```python
from sentence_transformers import SentenceTransformer
SentenceTransformer("intfloat/multilingual-e5-base")
```

## Performance

**Ingestion:**
- ~10-20 files/second (depending on file size)
- ~50-100 chunks/second including embeddings

**Search:**
- Sub-second for typical queries
- ~100ms for 10 results from 1000+ chunks

## Integration Examples

### Python Integration

```python
from search import search_knowledge

# Search from Python
results = search_knowledge(
    query="payment processing",
    service="payment",
    limit=5
)
```

### CLI Integration

```bash
# Use in scripts
RESULTS=$(python scripts/search.py "authentication" --limit 3)
echo "$RESULTS"
```

## Related Documentation

- [LanceDB Quick Start](.kiro/knowledge/references/lancedb-quick-start.md)
- [Chunking Strategy](.kiro/knowledge/implementation/lancedb-chunking-strategy.md)
- [Architecture Overview](.kiro/knowledge/architecture/lancedb-semantic-search.md)
- [Troubleshooting Guide](.kiro/knowledge/troubleshooting/lancedb-issues.md)

## Support

For issues or questions, check:
1. [Troubleshooting Guide](.kiro/knowledge/troubleshooting/lancedb-issues.md)
2. [LanceDB Docs](https://lancedb.github.io/lancedb/)
3. [Sentence Transformers Docs](https://www.sbert.net/)
