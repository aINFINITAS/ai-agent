#!/usr/bin/env python3
"""
Example: How an Agent would use the LanceDB knowledge base.

This demonstrates typical agent workflows for searching and retrieving knowledge.
"""

import sys
sys.path.insert(0, '.')

from agent_search import search, get_context, search_multiple, list_services, get_stats


def example_1_basic_search():
    """Example 1: Basic semantic search."""
    print("=" * 80)
    print("Example 1: Basic Search")
    print("=" * 80)
    
    results = search("how does payment processing work", limit=3)
    
    print(f"\nQuery: 'how does payment processing work'")
    print(f"Found {len(results)} results:\n")
    
    for i, result in enumerate(results, 1):
        print(f"{i}. [{result['service']}] {result['file_name']}")
        print(f"   Similarity: {result['similarity']:.3f}")
        print(f"   Preview: {result['text'][:150]}...\n")


def example_2_service_filter():
    """Example 2: Search with service filter."""
    print("\n" + "=" * 80)
    print("Example 2: Service-Filtered Search")
    print("=" * 80)
    
    results = search(
        query="order placement",
        service="architecture",
        limit=3
    )
    
    print(f"\nQuery: 'order placement' in service='architecture'")
    print(f"Found {len(results)} results:\n")
    
    for result in results:
        print(f"- {result['file_name']}: {result['text'][:100]}...")


def example_3_get_context():
    """Example 3: Get formatted context for agent."""
    print("\n" + "=" * 80)
    print("Example 3: Get Context for Agent")
    print("=" * 80)
    
    context = get_context(
        query="lancedb implementation",
        max_tokens=1000,
        limit=5
    )
    
    print("\nFormatted context ready for agent consumption:")
    print("\n" + context[:500] + "...")
    print(f"\n[Context length: ~{len(context.split())} words]")


def example_4_multiple_queries():
    """Example 4: Search multiple related topics."""
    print("\n" + "=" * 80)
    print("Example 4: Multiple Related Queries")
    print("=" * 80)
    
    queries = [
        "order placement flow",
        "payment processing",
        "inventory management"
    ]
    
    results = search_multiple(queries, limit_per_query=2)
    
    print(f"\nSearching for: {queries}")
    print(f"Found {len(results)} unique results:\n")
    
    for result in results:
        print(f"- [{result['service']}] {result['file_name']}")


def example_5_explore_services():
    """Example 5: Explore available services."""
    print("\n" + "=" * 80)
    print("Example 5: Explore Knowledge Base")
    print("=" * 80)
    
    services = list_services()
    stats = get_stats()
    
    print("\nAvailable Services:")
    for service in services:
        count = stats['services'].get(service, 0)
        print(f"  - {service}: {count} chunks")
    
    print(f"\nTotal Statistics:")
    print(f"  - Total chunks: {stats['total_chunks']}")
    print(f"  - Total files: {stats['total_files']}")
    print(f"  - Average chunk size: ~{stats['avg_chunk_tokens']} tokens")


def example_6_agent_workflow():
    """Example 6: Complete agent workflow."""
    print("\n" + "=" * 80)
    print("Example 6: Complete Agent Workflow")
    print("=" * 80)
    
    # Step 1: Agent receives user question
    user_question = "How does the system handle user analytics?"
    print(f"\nUser Question: {user_question}")
    
    # Step 2: Agent searches knowledge base
    print("\n[Agent] Searching knowledge base...")
    results = search(user_question, limit=5)
    
    # Step 3: Agent filters relevant results
    print(f"[Agent] Found {len(results)} relevant documents")
    relevant = [r for r in results if r['similarity'] > 0.7]
    print(f"[Agent] {len(relevant)} highly relevant (similarity > 0.7)")
    
    # Step 4: Agent gets context
    context = get_context(user_question, max_tokens=1500)
    
    # Step 5: Agent generates response (simulated)
    print("\n[Agent] Retrieved context from:")
    for result in relevant:
        print(f"  - {result['file_name']} (similarity: {result['similarity']:.3f})")
    
    print("\n[Agent] Ready to generate response based on retrieved knowledge")
    print(f"[Agent] Context size: ~{len(context.split())} words")


def main():
    """Run all examples."""
    print("\n")
    print("╔" + "=" * 78 + "╗")
    print("║" + " " * 20 + "Agent LanceDB Integration Examples" + " " * 24 + "║")
    print("╚" + "=" * 78 + "╝")
    
    try:
        example_1_basic_search()
        example_2_service_filter()
        example_3_get_context()
        example_4_multiple_queries()
        example_5_explore_services()
        example_6_agent_workflow()
        
        print("\n" + "=" * 80)
        print("All examples completed successfully! ✓")
        print("=" * 80)
        print("\nThe agent can now use these functions to search the knowledge base.")
        print("\nUsage in agent code:")
        print("  from agent_search import search, get_context")
        print("  results = search('your query', limit=5)")
        print("  context = get_context('your query', max_tokens=2000)")
        print()
        
    except Exception as e:
        print(f"\n❌ Error: {e}")
        print("\nMake sure the knowledge base is indexed:")
        print("  python scripts/ingest.py")
        return 1
    
    return 0


if __name__ == "__main__":
    sys.exit(main())
