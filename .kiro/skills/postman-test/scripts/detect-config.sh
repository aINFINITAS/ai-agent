#!/bin/bash
# detect-config.sh - Auto-detect API configuration from project files

echo "🔍 Detecting API Configuration..."

# Find configuration files
CONFIG_FILES=$(find . -name "application.properties" -o -name "application.yml" -o -name "package.json" -o -name ".env" 2>/dev/null | head -10)

echo "Found configuration files:"
echo "$CONFIG_FILES"
echo ""

# Try to extract server port
PORT=$(grep -r "server.port\|PORT=" . 2>/dev/null | grep -v node_modules | grep -v ".git" | head -1)
if [ ! -z "$PORT" ]; then
    echo "✅ Port detected: $PORT"
else
    echo "⚠️ Port not found, using default: 8080"
fi

# Try to find API prefix
PREFIX=$(grep -r "server.servlet.context-path\|API_PREFIX=" . 2>/dev/null | grep -v node_modules | grep -v ".git" | head -1)
if [ ! -z "$PREFIX" ]; then
    echo "✅ API prefix detected: $PREFIX"
else
    echo "⚠️ API prefix not found, assuming: /api"
fi

# Find log files
echo ""
echo "📋 Searching for log files..."
LOG_FILES=$(find . -name "*.log" -type f 2>/dev/null | grep -v node_modules | grep -v ".git" | head -5)
if [ ! -z "$LOG_FILES" ]; then
    echo "Found log files:"
    echo "$LOG_FILES"
else
    echo "⚠️ No log files found"
fi

# Find mock server config
echo ""
echo "🔧 Searching for mock server configuration..."
MOCK_CONFIG=$(grep -r "mock.server.url\|MOCK_SERVER_URL=" . 2>/dev/null | grep -v node_modules | grep -v ".git" | head -1)
if [ ! -z "$MOCK_CONFIG" ]; then
    echo "✅ Mock server detected: $MOCK_CONFIG"
else
    echo "ℹ️ No mock server configuration found"
fi

echo ""
echo "✅ Configuration detection complete"
