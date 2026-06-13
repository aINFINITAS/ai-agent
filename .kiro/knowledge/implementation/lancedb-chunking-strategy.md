---
title: LanceDB Chunking Strategy
category: implementation
project: ai-agent
service: vectordb
tags: [chunking, text-processing, embeddings, retrieval]
last_updated: 2026-06-13
source: lancedb-implementation-guide
---

# LanceDB Chunking Strategy

## Overview

Documents must be split into manageable chunks for effective semantic search. The chunking strategy balances retrieval precision, context preservation, and computational efficiency.

## Core Parameters

### Chunk Size

**Target**: 800 tokens

**Rationale:**
- Small enough for focused retrieval
- Large enough to preserve context
- Fits comfortably in embedding model input (typically 512 tokens)
- Allows ~10 chunks in an 8K context window

### Overlap

**Target**: 100 tokens

**Rationale:**
- Prevents context loss at chunk boundaries
- Ensures important information isn't split
- Small enough to avoid excessive duplication
- ~12.5% overlap provides safety margin

## Chunking Rules

### Never Index Entire Files

❌ **Wrong**: One chunk per file
```python
chunks = [entire_file_content]  # Bad: loses granularity
```

✅ **Correct**: Multiple chunks per file
```python
chunks = split_document(content, chunk_size=800, overlap=100)
```

### Preserve Section Boundaries

When possible, break at natural boundaries:

1. **Markdown headers**: Break after `##` sections
2. **Paragraphs**: Break at double newlines
3. **Sentences**: Break at `. ` when near limit
4. **Code blocks**: Keep complete code blocks together

### Include Source Metadata

Every chunk must preserve its origin:

```python
{
    "chunk_id": "payment_api_001",
    "service": "payment",
    "path": "knowledge/payment/api.md",
    "file_name": "api.md",
    "text": "... chunk content ..."
}
```

## Chunking Algorithm

### Boundary Detection

```python
def find_chunk_boundary(text: str, target_pos: int) -> int:
    """
    Find the best break point near target position.
    
    Priority:
    1. Markdown header (## )
    2. Paragraph break (\n\n)
    3. Sentence end (. )
    4. Word boundary
    """
    search_window = 200  # chars
    start = max(0, target_pos - search_window)
    end = min(len(text), target_pos + search_window)
    section = text[start:end]
    
    # Try markdown header
    header_pos = section.rfind("\n## ")
    if header_pos > 0:
        return start + header_pos
    
    # Try paragraph break
    para_pos = section.rfind("\n\n")
    if para_pos > search_window * 0.3:
        return start + para_pos
    
    # Try sentence
    sentence_pos = section.rfind(". ")
    if sentence_pos > search_window * 0.3:
        return start + sentence_pos + 1
    
    # Fallback to target
    return target_pos
```

### Complete Chunker

```python
def chunk_document(
    text: str,
    chunk_size: int = 800,
    overlap: int = 100
) -> List[Dict[str, str]]:
    """
    Split document into overlapping semantic chunks.
    
    Returns:
        List of chunks with metadata
    """
    # Token estimation: ~4 chars per token
    chars_per_chunk = chunk_size * 4
    chars_overlap = overlap * 4
    
    chunks = []
    start = 0
    chunk_index = 0
    
    while start < len(text):
        # Calculate end position
        end = min(start + chars_per_chunk, len(text))
        
        # Find best boundary
        if end < len(text):
            end = find_chunk_boundary(text, end)
        
        # Extract chunk
        chunk_text = text[start:end].strip()
        
        if chunk_text:
            chunks.append({
                "index": chunk_index,
                "text": chunk_text,
                "start_pos": start,
                "end_pos": end,
                "token_estimate": len(chunk_text) // 4
            })
            chunk_index += 1
        
        # Move to next chunk with overlap
        start = max(start + 1, end - chars_overlap)
    
    return chunks
```

## Special Cases

### Code Blocks

Keep complete code blocks together:

```python
def preserve_code_blocks(text: str) -> List[str]:
    """Identify code block boundaries."""
    in_code = False
    code_boundaries = []
    
    for i, line in enumerate(text.split("\n")):
        if line.strip().startswith("```"):
            in_code = not in_code
            code_boundaries.append(i)
    
    return code_boundaries
```

When a code block spans multiple chunks, keep the entire block in one chunk even if it exceeds the target size slightly.

### Markdown Tables

Keep complete tables in a single chunk:

```python
def detect_table(text: str, pos: int) -> tuple:
    """Check if position is within a markdown table."""
    lines = text[:pos].split("\n")
    
    # Look backwards for table markers
    for i in range(len(lines) - 1, max(0, len(lines) - 20), -1):
        if "|" in lines[i]:
            continue
        else:
            # Found end of table
            return False, 0
    
    return True, 0  # In table
```

### Short Documents

Documents under chunk_size don't need splitting:

```python
if len(text) < chars_per_chunk:
    return [{
        "index": 0,
        "text": text.strip(),
        "start_pos": 0,
        "end_pos": len(text),
        "token_estimate": len(text) // 4
    }]
```

## Quality Validation

### Chunk Quality Metrics

After chunking, validate:

1. **Size Distribution**: Most chunks near target size
2. **Overlap Coverage**: Each boundary overlaps properly
3. **Content Completeness**: No missing text
4. **Boundary Quality**: Breaks at natural points

```python
def validate_chunks(chunks: List[Dict]) -> bool:
    """Validate chunk quality."""
    # Check size distribution
    sizes = [c["token_estimate"] for c in chunks]
    avg_size = sum(sizes) / len(sizes)
    
    if avg_size < 400 or avg_size > 1200:
        print(f"Warning: Average chunk size {avg_size} outside target range")
    
    # Check completeness
    total_chars = sum(len(c["text"]) for c in chunks)
    if total_chars < original_length * 0.95:
        print("Warning: Potential content loss during chunking")
    
    return True
```

## Performance Considerations

### Chunking Speed

- Target: > 1000 chunks/second
- Bottleneck: Usually boundary detection
- Optimization: Pre-compute sentence/paragraph positions

### Memory Usage

- Process files incrementally
- Don't load all chunks into memory
- Stream to database

```python
def chunk_and_insert_streaming(file_path: str, db_table):
    """Stream chunks directly to database."""
    with open(file_path, "r") as f:
        content = f.read()
    
    for chunk in chunk_document(content):
        embedding = generate_embedding(chunk["text"])
        db_table.add([{
            "text": chunk["text"],
            "vector": embedding,
            # ... other fields
        }])
```

## Related Documentation

- [LanceDB Implementation](lancedb-implementation.md)
- [LanceDB Architecture](../architecture/lancedb-semantic-search.md)
- [Search Configuration](../references/lancedb-search-config.md)
