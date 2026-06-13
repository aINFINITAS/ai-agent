---
title: LanceDB Index Rebuild Playbook
category: playbooks
project: ai-agent
service: vectordb
tags: [lancedb, rebuild, maintenance, operations]
last_updated: 2026-06-13
source: lancedb-implementation-guide
---

# LanceDB Index Rebuild Playbook

## When to Rebuild

Rebuild the LanceDB index when:

1. **Initial Setup**: First-time installation
2. **Major Updates**: Large documentation changes (>20% of files)
3. **Schema Changes**: Modified chunk metadata or structure
4. **Model Changes**: Switching embedding models
5. **Corruption**: Index corruption or inconsistency
6. **Performance Degradation**: Search quality or speed issues

## Rebuild Process

### Overview

```
Delete Existing Table
    ↓
Scan Knowledge Folder
    ↓
Generate Chunks
    ↓
Generate Embeddings
    ↓
Recreate Index
    ↓
Validate
```

### Expected Runtime

| Chunk Count | Estimated Time |
|-------------|----------------|
| 1,000 | < 1 minute |
| 5,000 | 2-5 minutes |
| 10,000 | 5-10 minutes |
| 50,000 | 20-40 minutes |

**Factors affecting speed:**
- Embedding model (e5-base: ~100 chunks/sec)
- CPU/GPU availability
- Disk I/O speed

## Rebuild Script

### Complete Implementation

```python
#!/usr/bin/env python3
"""
Rebuild LanceDB knowledge base index.

Usage:
    python scripts/rebuild.py [--verbose] [--dry-run]
"""

import argparse
import logging
from pathlib import Path
from datetime import datetime
import lancedb
from sentence_transformers import SentenceTransformer

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)


def scan_knowledge_files(root_dir: str = "knowledge"):
    """Scan for documentation files."""
    supported_exts = {".md", ".txt", ".rst", ".adoc"}
    files = []
    
    for path in Path(root_dir).rglob("*"):
        if path.is_file() and path.suffix in supported_exts:
            parts = path.parts
            service = parts[1] if len(parts) > 1 else "general"
            
            files.append({
                "path": str(path),
                "service": service,
                "file_name": path.name,
                "document_type": path.suffix[1:]
            })
    
    logger.info(f"Found {len(files)} documentation files")
    return files


def chunk_document(text: str, chunk_size: int = 800, overlap: int = 100):
    """Split document into chunks."""
    chars_per_chunk = chunk_size * 4
    chars_overlap = overlap * 4
    
    chunks = []
    start = 0
    
    while start < len(text):
        end = start + chars_per_chunk
        chunk = text[start:end]
        
        # Find sentence boundary
        if end < len(text):
            last_period = chunk.rfind(". ")
            if last_period > chars_per_chunk * 0.5:
                chunk = chunk[:last_period + 1]
                end = start + last_period + 1
        
        chunk = chunk.strip()
        if chunk:
            chunks.append(chunk)
        
        start = end - chars_overlap
    
    return chunks


def rebuild_index(
    knowledge_dir: str = "knowledge",
    db_path: str = "vectordb/lancedb",
    model_name: str = "intfloat/multilingual-e5-base",
    dry_run: bool = False
):
    """
    Rebuild the entire LanceDB index.
    
    Args:
        knowledge_dir: Root directory of documentation
        db_path: LanceDB database path
        model_name: Embedding model name
        dry_run: If True, don't actually modify database
    """
    logger.info("Starting rebuild process")
    start_time = datetime.now()
    
    # Step 1: Scan files
    logger.info("Scanning knowledge directory...")
    files = scan_knowledge_files(knowledge_dir)
    
    if not files:
        logger.error("No documentation files found!")
        return False
    
    # Step 2: Initialize embedding model
    logger.info(f"Loading embedding model: {model_name}")
    model = SentenceTransformer(model_name)
    
    # Step 3: Process files
    logger.info("Processing documents...")
    records = []
    
    for file_info in files:
        try:
            with open(file_info["path"], "r", encoding="utf-8") as f:
                content = f.read()
            
            # Chunk document
            chunks = chunk_document(content)
            logger.debug(f"  {file_info['path']}: {len(chunks)} chunks")
            
            # Generate embeddings
            passages = [f"passage: {text}" for text in chunks]
            embeddings = model.encode(passages, show_progress_bar=False)
            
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
                    "vector": embedding.tolist(),
                    "last_modified": datetime.now().isoformat(),
                    "document_type": file_info["document_type"]
                })
        
        except Exception as e:
            logger.error(f"Error processing {file_info['path']}: {e}")
            continue
    
    logger.info(f"Generated {len(records)} chunks")
    
    # Step 4: Create database
    if not dry_run:
        logger.info("Writing to LanceDB...")
        db = lancedb.connect(db_path)
        
        # Drop existing table if exists
        try:
            db.drop_table("knowledge")
            logger.info("Dropped existing table")
        except:
            pass
        
        # Create new table
        table = db.create_table("knowledge", data=records)
        logger.info(f"Created table with {len(table)} records")
    else:
        logger.info("Dry run - skipping database write")
    
    # Step 5: Summary
    elapsed = (datetime.now() - start_time).total_seconds()
    logger.info(f"Rebuild complete in {elapsed:.1f} seconds")
    logger.info(f"  Files processed: {len(files)}")
    logger.info(f"  Chunks created: {len(records)}")
    logger.info(f"  Avg chunks/file: {len(records)/len(files):.1f}")
    
    return True


def validate_index(db_path: str = "vectordb/lancedb"):
    """Validate the rebuilt index."""
    logger.info("Validating index...")
    
    try:
        db = lancedb.connect(db_path)
        table = db.open_table("knowledge")
        
        # Check record count
        count = len(table)
        logger.info(f"Total records: {count}")
        
        # Check services
        services = table.to_pandas()["service"].unique()
        logger.info(f"Services: {', '.join(services)}")
        
        # Sample search
        sample = table.to_pandas().iloc[0]
        results = table.search(sample["vector"]).limit(5).to_list()
        logger.info(f"Sample search returned {len(results)} results")
        
        logger.info("Validation passed")
        return True
    
    except Exception as e:
        logger.error(f"Validation failed: {e}")
        return False


def main():
    parser = argparse.ArgumentParser(description="Rebuild LanceDB index")
    parser.add_argument("--knowledge-dir", default="knowledge", help="Knowledge directory")
    parser.add_argument("--db-path", default="vectordb/lancedb", help="Database path")
    parser.add_argument("--model", default="intfloat/multilingual-e5-base", help="Embedding model")
    parser.add_argument("--dry-run", action="store_true", help="Don't modify database")
    parser.add_argument("--verbose", action="store_true", help="Verbose output")
    parser.add_argument("--validate", action="store_true", help="Validate after rebuild")
    
    args = parser.parse_args()
    
    if args.verbose:
        logger.setLevel(logging.DEBUG)
    
    # Rebuild
    success = rebuild_index(
        knowledge_dir=args.knowledge_dir,
        db_path=args.db_path,
        model_name=args.model,
        dry_run=args.dry_run
    )
    
    # Validate
    if success and args.validate and not args.dry_run:
        validate_index(args.db_path)


if __name__ == "__main__":
    main()
```

## Pre-Rebuild Checklist

Before rebuilding:

- [ ] Backup existing database (optional, but recommended)
- [ ] Verify knowledge directory exists and has content
- [ ] Check available disk space (estimate: 100MB per 10k chunks)
- [ ] Ensure Python dependencies installed
- [ ] Stop any services using the database

## Post-Rebuild Validation

After rebuild:

1. **Record Count**: Verify expected number of chunks
2. **Service Coverage**: Check all services are represented
3. **Sample Search**: Test search returns relevant results
4. **Embedding Dimensions**: Confirm vector dimensions match model
5. **Metadata Completeness**: Spot-check chunk metadata

## Incremental Updates

For small changes, consider incremental updates instead of full rebuild:

```python
def update_single_file(file_path: str, db_path: str = "vectordb/lancedb"):
    """Update chunks for a single file."""
    db = lancedb.connect(db_path)
    table = db.open_table("knowledge")
    
    # Delete old chunks
    table.delete(f"path = '{file_path}'")
    
    # Generate new chunks
    # ... (same as rebuild)
    
    # Insert new chunks
    table.add(new_records)
```

## Troubleshooting

### Out of Memory

If rebuild fails with OOM:
- Process files in batches
- Use smaller embedding model
- Increase system RAM or swap

### Slow Performance

If rebuild is too slow:
- Use GPU acceleration (if available)
- Reduce chunk overlap
- Use faster embedding model (e.g., MiniLM)

### Corrupt Index

If index becomes corrupt:
1. Delete entire `vectordb/lancedb` directory
2. Run full rebuild
3. Validate thoroughly

## Automation

Schedule periodic rebuilds:

```bash
# Cron job: Rebuild weekly on Sunday at 2 AM
0 2 * * 0 cd /path/to/project && python scripts/rebuild.py --validate
```

## Related Documentation

- [LanceDB Implementation](../implementation/lancedb-implementation.md)
- [LanceDB Architecture](../architecture/lancedb-semantic-search.md)
- [Troubleshooting Guide](../troubleshooting/lancedb-issues.md)
