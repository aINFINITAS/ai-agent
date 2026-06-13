#!/usr/bin/env python3
"""Check LanceDB status quickly."""

import lancedb
from pathlib import Path
import pandas as pd

try:
    db = lancedb.connect("vectordb/lancedb")
    tables = db.table_names()
    
    print("=" * 60)
    print("LanceDB Status")
    print("=" * 60)
    
    if "knowledge" not in tables:
        print("❌ Table 'knowledge' not found")
        print("Run: python scripts/ingest.py")
    else:
        table = db.open_table("knowledge")
        count = table.count_rows()
        
        print(f"✓ Database: vectordb/lancedb")
        print(f"✓ Table: knowledge")
        print(f"✓ Total chunks: {count}")
        
        # Get sample data
        df = table.to_pandas()
        
        print(f"\nChunks per service:")
        service_counts = df["service"].value_counts()
        for service, count in service_counts.items():
            print(f"  {service:20s}: {count:4d} chunks")
        
        print(f"\nFiles indexed: {df['file_name'].nunique()}")
        print(f"Average chunk size: ~{df['token_estimate'].mean():.0f} tokens")
        
        print("\n✓ System ready for search!")
        
except Exception as e:
    print(f"Error: {e}")
    print("\nDatabase may not be initialized yet.")
    print("Run: python scripts/ingest.py")
