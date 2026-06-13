#!/usr/bin/env python3
"""
Demo Script - LanceDB Semantic Search Usage
Chạy script này để xem cách sử dụng hệ thống.
"""

import sys
sys.path.insert(0, 'scripts')

from agent_search import search, get_context, search_multiple, list_services, get_stats


def print_header(title):
    """Print formatted header."""
    print("\n" + "=" * 80)
    print(f"  {title}")
    print("=" * 80 + "\n")


def demo_1_basic_search():
    """Demo 1: Tìm kiếm cơ bản."""
    print_header("DEMO 1: Tìm Kiếm Cơ Bản")
    
    print("Câu hỏi: 'How does payment processing work?'\n")
    
    # Search
    results = search("payment processing", limit=3)
    
    print(f"✅ Tìm thấy {len(results)} kết quả:\n")
    
    for i, result in enumerate(results, 1):
        print(f"{i}. 📄 {result['file_name']}")
        print(f"   📊 Similarity: {result['similarity']:.0%}")
        print(f"   📁 Service: {result['service']}")
        print(f"   📝 {result['text'][:150]}...")
        print()
    
    input("\nNhấn Enter để tiếp tục...")


def demo_2_filtered_search():
    """Demo 2: Tìm kiếm có filter."""
    print_header("DEMO 2: Tìm Kiếm Với Filter")
    
    print("Tìm kiếm: 'order placement' TRONG service='architecture'\n")
    
    # Filtered search
    results = search(
        query="order placement",
        service="architecture",
        limit=3
    )
    
    print(f"✅ Tìm thấy {len(results)} kết quả trong Architecture:\n")
    
    for i, result in enumerate(results, 1):
        print(f"{i}. {result['file_name']}")
        print(f"   Similarity: {result['similarity']:.2f}")
        print(f"   Preview: {result['text'][:100]}...\n")
    
    input("Nhấn Enter để tiếp tục...")


def demo_3_context_retrieval():
    """Demo 3: Lấy context cho LLM."""
    print_header("DEMO 3: Lấy Context Cho LLM/Agent")
    
    query = "lancedb implementation details"
    print(f"Query: '{query}'\n")
    print("Đang lấy context với max_tokens=800...\n")
    
    # Get context
    context = get_context(query, max_tokens=800, limit=5)
    
    print("📋 Context đã được format:\n")
    print("-" * 80)
    print(context[:500] + "...")
    print("-" * 80)
    
    print(f"\n✅ Context length: ~{len(context.split())} words")
    print("💡 Context này có thể dùng trực tiếp trong LLM prompt")
    
    input("\nNhấn Enter để tiếp tục...")


def demo_4_multiple_queries():
    """Demo 4: Tìm nhiều topics."""
    print_header("DEMO 4: Tìm Nhiều Topics Cùng Lúc")
    
    topics = [
        "payment processing",
        "order placement",
        "inventory management"
    ]
    
    print("Tìm kiếm các topics:")
    for topic in topics:
        print(f"  - {topic}")
    print()
    
    # Search multiple
    results = search_multiple(topics, limit_per_query=2)
    
    print(f"✅ Tìm thấy {len(results)} unique results:\n")
    
    for result in results:
        print(f"  [{result['service']:15s}] {result['file_name']}")
    
    input("\nNhấn Enter để tiếp tục...")


def demo_5_explore_kb():
    """Demo 5: Khám phá knowledge base."""
    print_header("DEMO 5: Khám Phá Knowledge Base")
    
    print("Đang lấy thông tin về knowledge base...\n")
    
    # Get services
    services = list_services()
    print("📁 Available Services:")
    for service in services:
        print(f"  - {service}")
    
    print()
    
    # Get stats
    stats = get_stats()
    print("📊 Statistics:")
    print(f"  Total chunks: {stats.get('total_chunks', 'N/A')}")
    print(f"  Total files: {stats.get('total_files', 'N/A')}")
    print(f"  Avg chunk size: ~{stats.get('avg_chunk_tokens', 'N/A')} tokens")
    
    if stats.get('services'):
        print("\n📈 Chunks per service:")
        for service, count in sorted(stats['services'].items()):
            print(f"  {service:20s}: {count:4d} chunks")
    
    input("\nNhấn Enter để tiếp tục...")


def demo_6_practical_use():
    """Demo 6: Use case thực tế."""
    print_header("DEMO 6: Use Case Thực Tế - Q&A Bot")
    
    print("Giả lập một Q&A Bot đơn giản:\n")
    
    # Simulated questions
    questions = [
        "How does payment processing work?",
        "What is the order placement flow?",
        "How to troubleshoot lancedb issues?"
    ]
    
    for question in questions:
        print(f"❓ Question: {question}")
        
        # Search
        results = search(question, limit=1)
        
        if not results:
            print("   ❌ No answer found\n")
            continue
        
        result = results[0]
        
        if result['similarity'] < 0.7:
            print(f"   ⚠️  Low confidence ({result['similarity']:.0%})\n")
            continue
        
        print(f"   ✅ Answer from {result['file_name']}")
        print(f"   📊 Confidence: {result['similarity']:.0%}")
        print(f"   📝 {result['text'][:150]}...")
        print()
    
    input("Nhấn Enter để tiếp tục...")


def demo_7_code_example():
    """Demo 7: Code example để copy."""
    print_header("DEMO 7: Code Example - Copy & Use")
    
    print("Đây là code bạn có thể copy và sử dụng:\n")
    
    code = '''
# Import
import sys
sys.path.insert(0, 'scripts')
from agent_search import search, get_context

# Tìm kiếm đơn giản
results = search("your query", limit=5)

# Xem kết quả
for result in results:
    print(f"File: {result['file_name']}")
    print(f"Similarity: {result['similarity']:.0%}")
    print(f"Text: {result['text'][:200]}...")
    print()

# Lấy context cho LLM
context = get_context("your query", max_tokens=2000)

# Dùng trong prompt
prompt = f"""
Context: {context}

Question: {user_question}

Answer:
"""
'''
    
    print("```python" + code + "```\n")
    
    print("💾 Code này có thể dùng trong:")
    print("  - Python scripts")
    print("  - Jupyter notebooks")
    print("  - Flask/FastAPI applications")
    print("  - CLI tools")
    print("  - Agent systems")
    
    input("\nNhấn Enter để kết thúc demo...")


def main():
    """Run all demos."""
    print("\n")
    print("╔" + "=" * 78 + "╗")
    print("║" + " " * 15 + "🚀 LanceDB Semantic Search - DEMO 🚀" + " " * 22 + "║")
    print("╚" + "=" * 78 + "╝")
    
    print("\nDemo này sẽ chỉ cho bạn 7 cách sử dụng hệ thống.\n")
    
    try:
        demo_1_basic_search()
        demo_2_filtered_search()
        demo_3_context_retrieval()
        demo_4_multiple_queries()
        demo_5_explore_kb()
        demo_6_practical_use()
        demo_7_code_example()
        
        print_header("✅ DEMO HOÀN TẤT")
        
        print("Bạn đã thấy 7 cách sử dụng hệ thống!")
        print("\nTài liệu:")
        print("  📖 HUONG_DAN_SU_DUNG.md - Hướng dẫn đầy đủ")
        print("  ⚡ AGENT_QUICK_REFERENCE.md - Cheat sheet")
        print("  📚 AGENT_INTEGRATION.md - Integration guide")
        print("\nBắt đầu sử dụng:")
        print("  python scripts/agent_search.py \"your query\"")
        print("  hoặc import agent_search trong code của bạn")
        print()
        
    except Exception as e:
        print(f"\n❌ Error: {e}")
        print("\nĐảm bảo database đã được index:")
        print("  python scripts/ingest.py")
        return 1
    
    return 0


if __name__ == "__main__":
    sys.exit(main())
