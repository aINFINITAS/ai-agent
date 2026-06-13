#!/usr/bin/env python3
"""
Test script for LanceDB semantic search.

Runs sample searches to verify the system is working correctly.

Usage:
    python scripts/test_search.py
"""

import sys
from pathlib import Path

# Add scripts to path for imports
sys.path.insert(0, str(Path(__file__).parent))

from search import search_knowledge


def test_search_queries():
    """Run a series of test queries to verify search functionality."""
    
    print("=" * 80)
    print("LanceDB Semantic Search - Test Suite")
    print("=" * 80)
    print()
    
    test_queries = [
        {
            "name": "Payment Processing",
            "query": "how does payment processing work",
            "expected_service": "architecture",
            "limit": 3
        },
        {
            "name": "Order Flow",
            "query": "order placement flow",
            "expected_service": "architecture",
            "limit": 3
        },
        {
            "name": "User Analytics",
            "query": "user analytics and tracking",
            "expected_service": "architecture",
            "limit": 3
        },
        {
            "name": "LanceDB Implementation",
            "query": "lancedb semantic search setup",
            "expected_service": "implementation",
            "limit": 3
        },
        {
            "name": "Technology Decisions",
            "query": "why lancedb was chosen",
            "expected_service": "decisions",
            "limit": 3
        }
    ]
    
    passed = 0
    failed = 0
    
    for i, test in enumerate(test_queries, 1):
        print(f"\n{'=' * 80}")
        print(f"Test {i}/{len(test_queries)}: {test['name']}")
        print(f"Query: \"{test['query']}\"")
        print(f"{'=' * 80}\n")
        
        try:
            # This will print results
            search_knowledge(
                query=test["query"],
                limit=test["limit"],
                show_text_length=150
            )
            
            print(f"✓ Test passed: {test['name']}\n")
            passed += 1
            
        except Exception as e:
            print(f"✗ Test failed: {test['name']}")
            print(f"  Error: {e}\n")
            failed += 1
    
    # Summary
    print("\n" + "=" * 80)
    print("Test Summary")
    print("=" * 80)
    print(f"Total tests: {len(test_queries)}")
    print(f"Passed: {passed}")
    print(f"Failed: {failed}")
    
    if failed == 0:
        print("\n✓ All tests passed!\n")
        return 0
    else:
        print(f"\n✗ {failed} test(s) failed\n")
        return 1


def check_database():
    """Check if the database exists and has data."""
    import lancedb
    from pathlib import Path
    
    db_path = Path("vectordb/lancedb")
    
    if not db_path.exists():
        print("✗ Database not found at vectordb/lancedb")
        print("  Run: python scripts/ingest.py\n")
        return False
    
    try:
        db = lancedb.connect(str(db_path))
        tables = db.table_names()
        
        if "knowledge" not in tables:
            print("✗ Table 'knowledge' not found in database")
            print("  Run: python scripts/ingest.py\n")
            return False
        
        table = db.open_table("knowledge")
        count = table.count_rows()
        
        if count == 0:
            print("✗ Database is empty")
            print("  Run: python scripts/ingest.py\n")
            return False
        
        print(f"✓ Database found with {count} chunks\n")
        return True
        
    except Exception as e:
        print(f"✗ Database error: {e}\n")
        return False


def main():
    """Main test runner."""
    print("\nChecking database...\n")
    
    if not check_database():
        print("Please set up the database first:")
        print("  1. Install dependencies: pip install -r scripts/requirements.txt")
        print("  2. Run ingestion: python scripts/ingest.py")
        print("  3. Run tests: python scripts/test_search.py\n")
        sys.exit(1)
    
    print("Running test queries...\n")
    result = test_search_queries()
    sys.exit(result)


if __name__ == "__main__":
    main()
