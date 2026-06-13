#!/usr/bin/env python3
"""
LanceDB Knowledge Base Ingestion Script

Indexes markdown files from the knowledge directory into LanceDB with semantic search.
Uses intfloat/multilingual-e5-base embeddings with smart chunking.

Usage:
    python scripts/ingest.py              # Full rebuild
    python scripts/ingest.py --fast       # Use smaller, faster model
    python scripts/ingest.py --help       # Show options
"""

import lancedb
from pathlib import Path
from sentence_transformers import SentenceTransformer
import re
from typing import List, Dict
import sys
import argparse
import os

# Load HF_TOKEN from environment if available (optional, for faster downloads)
# To set: setx HF_TOKEN "your_token" (Windows) or export HF_TOKEN="your_token" (Linux/Mac)
# Get token from: https://huggingface.co/settings/tokens


def estimate_tokens(text: str) -> int:
    """Estimate token count (roughly 4 characters per token)."""
    return len(text) // 4


def find_chunk_boundary(text: str, target_pos: int, search_window: int = 200) -> int:
    """
    Find the best break point near target position.
    
    Priority:
    1. Markdown header (## )
    2. Paragraph break (\n\n)
    3. Sentence end (. \n)
    4. Target position
    """
    if target_pos >= len(text):
        return len(text)
    
    start = max(0, target_pos - search_window)
    end = min(len(text), target_pos + search_window)
    section = text[start:end]
    
    # Try markdown header
    header_pos = section.rfind("\n## ")
    if header_pos > 0:
        return start + header_pos + 1
    
    # Try paragraph break
    para_pos = section.rfind("\n\n")
    if para_pos > search_window * 0.3:
        return start + para_pos + 2
    
    # Try sentence with newline
    sentence_newline = section.rfind(". \n")
    if sentence_newline > search_window * 0.3:
        return start + sentence_newline + 2
    
    # Try sentence
    sentence_pos = section.rfind(". ")
    if sentence_pos > search_window * 0.3:
        return start + sentence_pos + 2
    
    # Fallback to target
    return target_pos


def chunk_document(
    text: str,
    chunk_size: int = 800,
    overlap: int = 100
) -> List[Dict[str, any]]:
    """
    Split document into overlapping semantic chunks.
    
    Args:
        text: Document text to chunk
        chunk_size: Target size in tokens
        overlap: Overlap size in tokens
    
    Returns:
        List of chunks with metadata
    """
    # Convert tokens to characters (~4 chars per token)
    chars_per_chunk = chunk_size * 4
    chars_overlap = overlap * 4
    
    # Skip if document is very short
    if len(text) < 100:
        return []
    
    # Handle short documents
    if len(text) < chars_per_chunk:
        return [{
            "index": 0,
            "text": text.strip(),
            "token_estimate": estimate_tokens(text)
        }]
    
    chunks = []
    start = 0
    chunk_index = 0
    
    while start < len(text):
        # Calculate end position
        end = min(start + chars_per_chunk, len(text))
        
        # Find best boundary (unless at document end)
        if end < len(text):
            end = find_chunk_boundary(text, end)
        
        # Extract chunk
        chunk_text = text[start:end].strip()
        
        # Only add non-empty chunks
        if chunk_text:
            chunks.append({
                "index": chunk_index,
                "text": chunk_text,
                "token_estimate": estimate_tokens(chunk_text)
            })
            chunk_index += 1
        
        # Move to next chunk with overlap
        start = max(start + 1, end - chars_overlap)
    
    return chunks


def extract_service_from_path(file_path: Path, knowledge_dir: Path) -> str:
    """Extract service name from file path."""
    try:
        # Get relative path from knowledge directory
        rel_path = file_path.relative_to(knowledge_dir)
        # First directory is the service
        if len(rel_path.parts) > 1:
            return rel_path.parts[0]
        return "root"
    except ValueError:
        return "unknown"


def ingest_knowledge_base(
    knowledge_dir: str = ".kiro/knowledge",
    db_path: str = "vectordb/lancedb",
    model_name: str = "sentence-transformers/paraphrase-multilingual-MiniLM-L12-v2",
    chunk_size: int = 800,
    overlap: int = 100,
    batch_size: int = 128
):
    """
    Ingest markdown files into LanceDB with semantic embeddings.
    
    Args:
        knowledge_dir: Path to knowledge directory
        db_path: Path to LanceDB storage
        model_name: Sentence transformer model name
        chunk_size: Target chunk size in tokens
        overlap: Chunk overlap in tokens
        batch_size: Number of chunks to process at once (higher = faster but more RAM)
    """
    print("=" * 60)
    print("LanceDB Knowledge Base Ingestion")
    print("=" * 60)
    
    # Initialize paths
    knowledge_path = Path(knowledge_dir)
    if not knowledge_path.exists():
        print(f"Error: Knowledge directory not found: {knowledge_dir}")
        sys.exit(1)
    
    print(f"\n📁 Knowledge directory: {knowledge_path.absolute()}")
    print(f"💾 Database path: {db_path}")
    print(f"🤖 Model: {model_name}")
    print(f"📊 Chunk size: {chunk_size} tokens, overlap: {overlap} tokens")
    print(f"⚡ Batch size: {batch_size} chunks (optimized for speed)\n")
    
    # Initialize model
    print("Loading embedding model...")
    try:
        # Try to use GPU if available
        import torch
        device = 'cuda' if torch.cuda.is_available() else 'cpu'
        print(f"Using device: {device}")
        model = SentenceTransformer(model_name, device=device)
        print(f"✓ Model loaded: {model_name}\n")
    except Exception as e:
        print(f"Error loading model: {e}")
        sys.exit(1)
    
    # Connect to database
    print("Connecting to LanceDB...")
    db = lancedb.connect(db_path)
    print(f"✓ Connected to database\n")
    
    # Scan files
    print("Scanning markdown files...")
    md_files = list(knowledge_path.rglob("*.md"))
    print(f"Found {len(md_files)} markdown files\n")
    
    if len(md_files) == 0:
        print("No markdown files found. Nothing to index.")
        sys.exit(0)
    
    # Process files
    print("Processing files and generating embeddings...")
    records = []
    file_count = 0
    chunk_count = 0
    
    # Collect all chunks first before generating embeddings
    all_chunks_data = []
    
    for file_path in md_files:
        # Skip .gitkeep and similar
        if file_path.name.startswith('.'):
            continue
        
        try:
            with open(file_path, "r", encoding="utf-8") as f:
                content = f.read()
            
            # Extract service from path
            service = extract_service_from_path(file_path, knowledge_path)
            
            # Chunk document
            chunks = chunk_document(content, chunk_size, overlap)
            
            if not chunks:
                continue
            
            file_count += 1
            
            # Store chunk metadata for batch processing
            for chunk in chunks:
                chunk_id = f"{service}_{file_path.stem}_{chunk['index']:03d}"
                
                all_chunks_data.append({
                    "chunk_id": chunk_id,
                    "service": service,
                    "path": str(file_path.relative_to(knowledge_path)),
                    "file_name": file_path.name,
                    "text": chunk["text"],
                    "token_estimate": chunk["token_estimate"]
                })
                
                chunk_count += 1
            
            # Progress indicator
            if file_count % 5 == 0:
                print(f"  Processed {file_count} files, {chunk_count} chunks...")
        
        except Exception as e:
            print(f"  ⚠ Error processing {file_path.name}: {e}")
            continue
    
    print(f"\n✓ Collected {chunk_count} chunks from {file_count} files")
    
    # Generate embeddings in batches for better performance
    print("\nGenerating embeddings in batches...")
    print(f"Total chunks to process: {len(all_chunks_data):,}")
    
    for i in range(0, len(all_chunks_data), batch_size):
        batch = all_chunks_data[i:i + batch_size]
        # No need for "passage:" prefix with MiniLM model
        batch_texts = [item['text'] for item in batch]
        
        # Generate embeddings for entire batch at once
        embeddings = model.encode(
            batch_texts, 
            show_progress_bar=False,
            batch_size=batch_size,
            normalize_embeddings=True  # Normalize for better similarity search
        )
        
        # Add embeddings to records
        for j, item in enumerate(batch):
            records.append({
                **item,
                "vector": embeddings[j].tolist()
            })
        
        # Progress indicator - show every 512 chunks
        if (i + batch_size) % 512 == 0 or i + batch_size >= len(all_chunks_data):
            progress = min(i + batch_size, len(all_chunks_data))
            percent = (progress / len(all_chunks_data)) * 100
            print(f"  Progress: {progress:,}/{len(all_chunks_data):,} chunks ({percent:.1f}%)")
    
    print(f"✓ Generated embeddings for all {len(records):,} chunks")
    
    
    if len(records) == 0:
        print("No chunks generated. Nothing to index.")
        sys.exit(0)
    
    # Create table
    print("Creating LanceDB table...")
    try:
        table = db.create_table("knowledge", data=records, mode="overwrite")
        print(f"✓ Created table 'knowledge'\n")
    except Exception as e:
        print(f"Error creating table: {e}")
        sys.exit(1)
    
    # Summary statistics
    print("=" * 60)
    print("Ingestion Summary")
    print("=" * 60)
    print(f"Files indexed: {file_count}")
    print(f"Total chunks: {len(records)}")
    print(f"Average chunks per file: {len(records) / file_count:.1f}")
    
    # Service breakdown
    services = {}
    for record in records:
        service = record["service"]
        services[service] = services.get(service, 0) + 1
    
    print(f"\nChunks per service:")
    for service, count in sorted(services.items(), key=lambda x: x[1], reverse=True):
        print(f"  {service:20s}: {count:4d} chunks")
    
    print("\n✓ Ingestion complete!")
    print(f"\nTest search with: python scripts/search.py \"your query\"\n")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(
        description="Ingest markdown files into LanceDB knowledge base",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  python scripts/ingest.py                    # Standard indexing
  python scripts/ingest.py --fast             # Use ultra-fast model
  python scripts/ingest.py --batch-size 256   # Larger batches (needs more RAM)
        """
    )
    
    parser.add_argument(
        "--fast",
        action="store_true",
        help="Use ultra-fast lightweight model (BookingCare/gte-multilingual-base-v2.1-m2v)"
    )
    
    parser.add_argument(
        "--vietnamese-only",
        action="store_true",
        help="Use Vietnamese-specialized model (dangvantuan/vietnamese-embedding)"
    )
    
    parser.add_argument(
        "--batch-size",
        type=int,
        default=128,
        help="Batch size for embedding generation (default: 128)"
    )
    
    parser.add_argument(
        "--chunk-size",
        type=int,
        default=800,
        help="Chunk size in tokens (default: 800)"
    )
    
    args = parser.parse_args()
    
    # Select model based on flags
    if args.fast:
        model_name = "BookingCare/gte-multilingual-base-v2.1-m2v"
        print("🚀 Using ULTRA-FAST model (500x faster, 50x smaller)")
    elif args.vietnamese_only:
        model_name = "dangvantuan/vietnamese-embedding"
        print("🇻🇳 Using Vietnamese-specialized model")
    else:
        model_name = "sentence-transformers/paraphrase-multilingual-MiniLM-L12-v2"
    
    ingest_knowledge_base(
        model_name=model_name,
        chunk_size=args.chunk_size,
        batch_size=args.batch_size
    )
