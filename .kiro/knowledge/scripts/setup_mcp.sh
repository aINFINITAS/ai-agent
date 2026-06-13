#!/bin/bash
# Setup MCP Server for Knowledge Search

echo "========================================"
echo "Setup MCP Knowledge Search Server"
echo "========================================"
echo

# Step 1: Install MCP
echo "Step 1: Installing MCP dependencies..."
pip install mcp

if [ $? -ne 0 ]; then
    echo "Error: Failed to install MCP dependencies"
    exit 1
fi

echo
echo "Step 2: Creating MCP configuration..."

CONFIG_DIR="$HOME/.kiro/settings"
CONFIG_FILE="$CONFIG_DIR/mcp.json"
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_PATH="$(dirname "$(dirname "$(dirname "$SCRIPT_DIR")")")"

# Create directory if not exists
mkdir -p "$CONFIG_DIR"

# Create config file
cat > "$CONFIG_FILE" <<EOF
{
  "mcpServers": {
    "knowledge-search": {
      "command": "python",
      "args": [
        "$PROJECT_PATH/mcp_server/knowledge_search_server.py"
      ],
      "disabled": false,
      "autoApprove": [
        "search_knowledge",
        "get_context",
        "search_multiple",
        "list_services",
        "get_stats"
      ]
    }
  }
}
EOF

echo
echo "========================================"
echo "Setup Complete!"
echo "========================================"
echo
echo "Configuration created at:"
echo "$CONFIG_FILE"
echo
echo "Next steps:"
echo "1. Restart Kiro"
echo "2. MCP server will connect automatically"
echo "3. Try: \"Search the knowledge base for payment processing\""
echo
echo "Verify:"
echo "- Open Command Palette > MCP > View Connected Servers"
echo "- Should see \"knowledge-search\" server"
echo
