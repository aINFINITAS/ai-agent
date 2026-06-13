#!/usr/bin/env python3
"""
LanceDB Knowledge Base Search Script

Performs semantic search over the indexed knowledge base.

Usage:
    python scripts/search.py "how to authenticate users"
    python scripts/search.py "payment processing" --service payment --limit 5
"""

import sys
import argparse
import lancedb
from sentence_transformers import SentenceTransformer
from pathlib import Path


def search_knowledge(
    query: str,
    db_path: str = "vectordb/lancedb",
    model_name: str = "intfloat/multilingual-e5-base",
    service: str = None,
    limit: int = 10,
    show_text_length: int = 200
):
    """
    Search the knowledge base with semantic similarity.
    
    Args:
        query: Search query
        db_path: Path to LanceDB storage
        model_name: Sentence transformer model name
        service: Optional service filter
        limit: Maximum number of results
        show_text_length: Characters of text to display
    """
    # Initialize
    print(f"Loading model {model_name}...")
    model = SentenceTransformer(model_name)
    
    print(f"Connecting to database at {db_path}...")
    db = lancedb.connect(db_path)
    
    try:
        table = db.open_table("knowledge")
    except Exception as e:
        print(f"\nError: Could not open 'knowledge' table: {e}")
        print("\nHave you run ingestion? Try: python scripts/ingest.py\n")
        sys.exit(1)
    
    # Generate query embedding (with query prefix for E5 model)
    print(f"Generating embedding for query: '{query}'")
    query_vector = model.encode([f"query: {query}"])[0]
    
    # Build search
    search = table.search(query_vector).limit(limit)
    
    # Add service filter if specified
    if service:
        search = search.where(f"service = '{service}'")
        print(f"Filtering by service: {service}")
    
    # Execute search
    print("\nSearching...\n")
    results = search.to_list()
    
    if not results:
        print("No results found.")
        return
    
    # Display results
    print("=" * 80)
    print(f"Search Results for: '{query}'")
    if service:
        print(f"Service Filter: {service}")
    print("=" * 80)
    print()
    
    for i, result in enumerate(results, 1):
        # Calculate similarity score (distance to similarity)
        distance = result.get('_distance', 0)
        similarity = 1 - distance
        
        print(f"{i}. [{result['service']}] {result['file_name']}")
        print(f"   Path: {result['path']}")
        print(f"   Similarity: {similarity:.3f} | Tokens: ~{result.get('token_estimate', 'N/A')}")
        print()
        
        # Show text preview
        text = result['text']
        if len(text) > show_text_length:
            text = text[:show_text_length] + "..."
        
        # Indent text
        for line in text.split('\n'):
            print(f"   {line}")
        
        print()
        print("-" * 80)
        print()


def main():
    """Main entry point with argument parsing."""
    parser = argparse.ArgumentParser(
        description="Search the LanceDB knowledge base",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  python scripts/search.py "how to authenticate users"
  python scripts/search.py "payment processing" --service payment
  python scripts/search.py "error handling" --limit 5
  python scripts/search.py "database schema" --show-text 300
        """
    )
    
    parser.add_argument(
        "query",
        nargs="+",
        help="Search query (multiple words will be joined)"
    )
    
    parser.add_argument(
        "--service",
        "-s",
        type=str,
        default=None,
        help="Filter results by service name"
    )
    
    parser.add_argument(
        "--limit",
        "-l",
        type=int,
        default=10,
        help="Maximum number of results to return (default: 10)"
    )
    
    parser.add_argument(
        "--show-text",
        "-t",
        type=int,
        default=200,
        help="Characters of text to display per result (default: 200)"
    )
    
    parser.add_argument(
        "--db-path",
        type=str,
        default="vectordb/lancedb",
        help="Path to LanceDB storage (default: vectordb/lancedb)"
    )
    
    parser.add_argument(
        "--model",
        type=str,
        default="intfloat/multilingual-e5-base",
        help="Sentence transformer model (default: intfloat/multilingual-e5-base)"
    )
    
    args = parser.parse_args()
    
    # Join query words
    query = " ".join(args.query)
    
    # Execute search
    search_knowledge(
        query=query,
        db_path=args.db_path,
        model_name=args.model,
        service=args.service,
        limit=args.limit,
        show_text_length=args.show_text
    )


if __name__ == "__main__":
    main()
