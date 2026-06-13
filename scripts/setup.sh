#!/bin/bash
# Setup script for LanceDB Semantic Search

echo "========================================"
echo "LanceDB Semantic Search Setup"
echo "========================================"
echo

# Check Python
if ! command -v python3 &> /dev/null; then
    echo "Error: Python 3 not found. Please install Python 3.8 or later."
    exit 1
fi

echo "Python found: $(python3 --version)"
echo

# Install dependencies
echo "Installing dependencies..."
echo "This may take several minutes on first run..."
echo

pip install --upgrade pip
pip install -r scripts/requirements.txt

if [ $? -ne 0 ]; then
    echo
    echo "Error: Failed to install dependencies."
    exit 1
fi

echo
echo "========================================"
echo "Setup Complete!"
echo "========================================"
echo
echo "Next steps:"
echo "  1. Run ingestion: python scripts/ingest.py"
echo "  2. Test search: python scripts/search.py 'your query'"
echo "  3. Run tests: python scripts/test_search.py"
echo
