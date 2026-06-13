#!/usr/bin/env python3
"""
Agent-friendly LanceDB search interface.

Provides simple functions for agents to query the knowledge base.
Optimized for agent context windows with focused, relevant results.
"""

import sys
from typing import List, Dict, Optional
import lancedb
from sentence_transformers import SentenceTransformer

# Global cache for model and database
_model = None
_db = None
_table = None


def _get_model():
    """Lazy load the embedding model."""
    global _model
    if _model is None:
        _model = SentenceTransformer("intfloat/multilingual-e5-base")
    return _model


def _get_table():
    """Lazy load the database table."""
    global _db, _table
    if _table is None:
        _db = lancedb.connect("vectordb/lancedb")
        _table = _db.open_table("knowledge")
    return _table


def search(
    query: str,
    service: Optional[str] = None,
    limit: int = 5,
    min_similarity: float = 0.0
) -> List[Dict]:
    """
    Search the knowledge base with semantic similarity.
    
    Args:
        query: Natural language search query
        service: Optional service filter (e.g., 'architecture', 'implementation')
        limit: Maximum number of results (default: 5)
        min_similarity: Minimum similarity threshold 0-1 (default: 0.0)
    
    Returns:
        List of result dictionaries with keys:
        - service: Service category
        - file_name: Source file name
        - path: Full file path
        - text: Chunk content
        - similarity: Similarity score 0-1
        - token_estimate: Approximate token count
    
    Example:
        >>> results = search("payment processing flow", limit=3)
        >>> for r in results:
        >>>     print(f"{r['file_name']}: {r['text'][:100]}...")
    """
    try:
        model = _get_model()
        table = _get_table()
        
        # Generate query embedding
        query_vector = model.encode([f"query: {query}"])[0]
        
        # Build search
        search_query = table.search(query_vector).limit(limit)
        
        # Add service filter if specified
        if service:
            search_query = search_query.where(f"service = '{service}'")
        
        # Execute search
        results = search_query.to_list()
        
        # Format results
        formatted_results = []
        for result in results:
            distance = result.get('_distance', 0)
            similarity = 1 - distance
            
            # Filter by minimum similarity
            if similarity < min_similarity:
                continue
            
            formatted_results.append({
                'service': result['service'],
                'file_name': result['file_name'],
                'path': result['path'],
                'text': result['text'],
                'similarity': round(similarity, 3),
                'token_estimate': result.get('token_estimate', 0)
            })
        
        return formatted_results
        
    except Exception as e:
        print(f"Error during search: {e}", file=sys.stderr)
        return []


def search_by_service(service: str, query: str, limit: int = 5) -> List[Dict]:
    """
    Convenience method to search within a specific service.
    
    Args:
        service: Service to search in (e.g., 'architecture', 'implementation')
        query: Search query
        limit: Maximum results
    
    Returns:
        List of result dictionaries
    """
    return search(query, service=service, limit=limit)


def get_context(query: str, max_tokens: int = 2000, limit: int = 10) -> str:
    """
    Get formatted context for agent consumption.
    Returns concatenated text from top results, limited by token count.
    
    Args:
        query: Search query
        max_tokens: Maximum tokens to return (default: 2000)
        limit: Maximum number of chunks to search (default: 10)
    
    Returns:
        Formatted string with source citations
    
    Example:
        >>> context = get_context("payment processing", max_tokens=1000)
        >>> print(context)
    """
    results = search(query, limit=limit)
    
    if not results:
        return "No relevant documentation found."
    
    context_parts = []
    current_tokens = 0
    
    for result in results:
        chunk_tokens = result['token_estimate']
        
        # Check if adding this chunk would exceed limit
        if current_tokens + chunk_tokens > max_tokens:
            break
        
        # Format chunk with citation
        citation = f"[{result['service']}/{result['file_name']}]"
        chunk_text = f"{citation}\n{result['text']}\n"
        
        context_parts.append(chunk_text)
        current_tokens += chunk_tokens
    
    if not context_parts:
        return "No relevant documentation found within token limit."
    
    header = f"# Knowledge Base Context (Query: \"{query}\")\n\n"
    return header + "\n---\n\n".join(context_parts)


def search_multiple(queries: List[str], limit_per_query: int = 3) -> List[Dict]:
    """
    Search multiple queries and combine unique results.
    Useful for gathering comprehensive context on a topic.
    
    Args:
        queries: List of search queries
        limit_per_query: Results per query (default: 3)
    
    Returns:
        List of unique result dictionaries
    """
    seen_chunks = set()
    all_results = []
    
    for query in queries:
        results = search(query, limit=limit_per_query)
        
        for result in results:
            chunk_id = f"{result['path']}:{result['text'][:50]}"
            
            if chunk_id not in seen_chunks:
                seen_chunks.add(chunk_id)
                all_results.append(result)
    
    return all_results


def list_services() -> List[str]:
    """
    Get list of all available services in the knowledge base.
    
    Returns:
        List of service names
    """
    try:
        table = _get_table()
        # Use search to get sample results instead of to_pandas
        sample = table.search([0.0] * 768).limit(1000).to_list()
        services = list(set([r['service'] for r in sample]))
        return sorted(services)
    except Exception as e:
        print(f"Error listing services: {e}", file=sys.stderr)
        return []


def get_stats() -> Dict:
    """
    Get knowledge base statistics.
    
    Returns:
        Dictionary with stats about the knowledge base
    """
    try:
        table = _get_table()
        count = table.count_rows()
        
        # Get sample for stats
        sample = table.search([0.0] * 768).limit(1000).to_list()
        
        services = {}
        files = set()
        total_tokens = 0
        
        for r in sample:
            service = r['service']
            services[service] = services.get(service, 0) + 1
            files.add(r['file_name'])
            total_tokens += r.get('token_estimate', 0)
        
        return {
            'total_chunks': count,
            'total_files': len(files),
            'services': services,
            'avg_chunk_tokens': int(total_tokens / len(sample)) if sample else 0
        }
    except Exception as e:
        print(f"Error getting stats: {e}", file=sys.stderr)
        return {
            'total_chunks': 0,
            'total_files': 0,
            'services': {},
            'avg_chunk_tokens': 0
        }


# CLI interface for testing
if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python agent_search.py <query> [--service <service>] [--limit <n>]")
        print("\nExamples:")
        print("  python agent_search.py 'payment processing'")
        print("  python agent_search.py 'order flow' --service architecture")
        print("  python agent_search.py 'lancedb setup' --limit 3")
        sys.exit(1)
    
    query = sys.argv[1]
    service = None
    limit = 5
    
    # Parse arguments
    i = 2
    while i < len(sys.argv):
        if sys.argv[i] == '--service' and i + 1 < len(sys.argv):
            service = sys.argv[i + 1]
            i += 2
        elif sys.argv[i] == '--limit' and i + 1 < len(sys.argv):
            limit = int(sys.argv[i + 1])
            i += 2
        else:
            i += 1
    
    # Perform search
    results = search(query, service=service, limit=limit)
    
    # Display results
    print(f"\nSearch: \"{query}\"")
    if service:
        print(f"Service: {service}")
    print(f"Found {len(results)} results\n")
    print("=" * 80)
    
    for i, result in enumerate(results, 1):
        print(f"\n{i}. [{result['service']}] {result['file_name']}")
        print(f"   Similarity: {result['similarity']:.3f} | Tokens: ~{result['token_estimate']}")
        print(f"\n   {result['text'][:200]}...")
        print("\n" + "-" * 80)
