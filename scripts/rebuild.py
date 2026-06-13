#!/usr/bin/env python3
"""
LanceDB Knowledge Base Rebuild Script

Completely rebuilds the knowledge base index from scratch.
Use this when:
- Schema changes are needed
- Index corruption is suspected
- Major content updates have been made

Usage:
    python scripts/rebuild.py
    python scripts/rebuild.py --backup
"""

import argparse
import shutil
import lancedb
from pathlib import Path
from datetime import datetime
import sys


def backup_database(db_path: str):
    """Create a backup of the existing database."""
    db_path_obj = Path(db_path)
    
    if not db_path_obj.exists():
        print(f"No existing database at {db_path}, skipping backup.")
        return None
    
    # Create backup with timestamp
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    backup_path = db_path_obj.parent / f"{db_path_obj.name}_backup_{timestamp}"
    
    print(f"Creating backup at {backup_path}...")
    try:
        shutil.copytree(db_path_obj, backup_path)
        print(f"✓ Backup created: {backup_path}")
        return backup_path
    except Exception as e:
        print(f"⚠ Backup failed: {e}")
        return None


def drop_existing_table(db_path: str, table_name: str = "knowledge"):
    """Drop the existing knowledge table."""
    try:
        db = lancedb.connect(db_path)
        
        # Check if table exists
        tables = db.table_names()
        if table_name not in tables:
            print(f"Table '{table_name}' does not exist, nothing to drop.")
            return True
        
        print(f"Dropping existing table '{table_name}'...")
        db.drop_table(table_name)
        print(f"✓ Table '{table_name}' dropped")
        return True
        
    except Exception as e:
        print(f"Error dropping table: {e}")
        return False


def get_database_stats(db_path: str, table_name: str = "knowledge"):
    """Get statistics about the current database."""
    try:
        db = lancedb.connect(db_path)
        
        # Check if table exists
        tables = db.table_names()
        if table_name not in tables:
            return None
        
        table = db.open_table(table_name)
        df = table.to_pandas()
        
        stats = {
            "total_chunks": len(df),
            "unique_files": df["path"].nunique(),
            "services": df["service"].value_counts().to_dict()
        }
        
        return stats
        
    except Exception as e:
        print(f"Warning: Could not get database stats: {e}")
        return None


def rebuild_database(
    knowledge_dir: str = ".kiro/knowledge",
    db_path: str = "vectordb/lancedb",
    create_backup: bool = False
):
    """
    Rebuild the knowledge base from scratch.
    
    Args:
        knowledge_dir: Path to knowledge directory
        db_path: Path to LanceDB storage
        create_backup: Whether to backup existing database
    """
    print("=" * 60)
    print("LanceDB Knowledge Base Rebuild")
    print("=" * 60)
    print()
    
    # Show current stats
    print("Checking current database...")
    stats = get_database_stats(db_path)
    if stats:
        print(f"Current database contains:")
        print(f"  Total chunks: {stats['total_chunks']}")
        print(f"  Unique files: {stats['unique_files']}")
        print(f"  Services: {len(stats['services'])}")
        print()
    else:
        print("No existing database found.")
        print()
    
    # Create backup if requested
    if create_backup and stats:
        backup_path = backup_database(db_path)
        if backup_path:
            print(f"Backup saved to: {backup_path}")
            print()
    
    # Confirm rebuild
    if stats:
        response = input("This will delete and rebuild the index. Continue? [y/N]: ")
        if response.lower() not in ['y', 'yes']:
            print("Rebuild cancelled.")
            sys.exit(0)
        print()
    
    # Drop existing table
    print("Dropping existing table...")
    if not drop_existing_table(db_path):
        print("Failed to drop table. Aborting.")
        sys.exit(1)
    print()
    
    # Run ingestion
    print("Starting fresh ingestion...")
    print()
    
    # Import and run ingestion
    try:
        from ingest import ingest_knowledge_base
        ingest_knowledge_base(
            knowledge_dir=knowledge_dir,
            db_path=db_path
        )
    except ImportError:
        print("Could not import ingest.py")
        print("Please run: python scripts/ingest.py")
        sys.exit(1)
    except Exception as e:
        print(f"Error during ingestion: {e}")
        sys.exit(1)
    
    # Show new stats
    print("\n" + "=" * 60)
    print("Rebuild Complete")
    print("=" * 60)
    
    new_stats = get_database_stats(db_path)
    if new_stats:
        print(f"New database contains:")
        print(f"  Total chunks: {new_stats['total_chunks']}")
        print(f"  Unique files: {new_stats['unique_files']}")
        print(f"  Services: {len(new_stats['services'])}")
        
        if stats:
            delta = new_stats['total_chunks'] - stats['total_chunks']
            print(f"\nChange: {delta:+d} chunks")
    
    print("\n✓ Rebuild complete!\n")


def main():
    """Main entry point with argument parsing."""
    parser = argparse.ArgumentParser(
        description="Rebuild the LanceDB knowledge base from scratch",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  python scripts/rebuild.py
  python scripts/rebuild.py --backup
  python scripts/rebuild.py --knowledge-dir .kiro/knowledge
        """
    )
    
    parser.add_argument(
        "--backup",
        "-b",
        action="store_true",
        help="Create a backup before rebuilding"
    )
    
    parser.add_argument(
        "--knowledge-dir",
        type=str,
        default=".kiro/knowledge",
        help="Path to knowledge directory (default: .kiro/knowledge)"
    )
    
    parser.add_argument(
        "--db-path",
        type=str,
        default="vectordb/lancedb",
        help="Path to LanceDB storage (default: vectordb/lancedb)"
    )
    
    args = parser.parse_args()
    
    # Execute rebuild
    rebuild_database(
        knowledge_dir=args.knowledge_dir,
        db_path=args.db_path,
        create_backup=args.backup
    )


if __name__ == "__main__":
    main()
