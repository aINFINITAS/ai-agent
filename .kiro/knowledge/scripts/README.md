---
title: Utility Scripts Documentation
category: scripts
project: ai-agent
service: Automation
tags: [scripts, automation, setup, testing, maintenance]
last_updated: 2026-06-13
source: .kiro/knowledge/scripts/
---

# Utility Scripts Documentation

This directory contains automation scripts for project setup, testing, and maintenance.

## Available Scripts

### setup_mcp.bat / setup_mcp.sh

**Purpose**: One-time setup for MCP Knowledge Search Server

**Usage**:
```bash
# Windows
.kiro\knowledge\scripts\setup_mcp.bat

# Linux/Mac
.kiro/knowledge/scripts/setup_mcp.sh
```

**What it does**:
1. Installs MCP Python package (`pip install mcp`)
2. Creates config directory: `~/.kiro/settings/`
3. Generates `mcp.json` with proper paths
4. Auto-configures knowledge-search server
5. Sets up auto-approve for all tools

**Output**:
- Config file: `~/.kiro/settings/mcp.json`
- Server configured and ready

**Next steps after running**:
1. Restart Kiro IDE
2. Verify connection in MCP panel
3. Test: "Search the knowledge base for payment processing"

**Related documentation**:
- [MCP Quick Start](../references/mcp-quick-start.md)
- [MCP Setup Guide](../references/mcp-setup-guide.md)

---

### test_quick.bat

**Purpose**: Quick test of LanceDB search functionality

**Usage**:
```bash
# Windows
.kiro\knowledge\scripts\test_quick.bat
```

**What it does**:
1. Checks database status (file count, chunk count)
2. Tests search: "payment processing" (3 results)
3. Tests search: "order placement" (3 results)

**Prerequisites**:
- Python environment active
- LanceDB indexed (run `scripts/ingest.py` first if needed)

**Example output**:
```
[1/3] Kiem tra status...
✓ Database: vectordb/lancedb
✓ Total chunks: 6,838

[2/3] Test tim kiem: "payment processing"
Result 1: payment-processing-flow.md (similarity: 0.85)
Result 2: order-placement-flow.md (similarity: 0.72)
...

Test hoan tat!
```

**Use cases**:
- Verify database is working
- Quick smoke test after rebuild
- Demo search functionality

---

### update_docs.bat

**Purpose**: Update knowledge base index after adding/editing documentation

**Usage**:
```bash
# Windows
.kiro\knowledge\scripts\update_docs.bat
```

**What it does**:
1. Shows current database status
2. Prompts for confirmation
3. Rebuilds search index (`scripts/rebuild.py`)
4. Shows completion message

**When to use**:
- After adding new `.md` files to `.kiro/knowledge/`
- After editing existing documentation
- After moving/renaming knowledge files
- After deleting documentation

**Interactive prompt**:
```
Current status:
✓ Total chunks: 6,838
✓ Total files: 17

Rebuild index now? [y/N]:
```

**Related documentation**:
- [Knowledge Base Maintenance](../playbooks/knowledge-base-maintenance.md)
- [LanceDB Rebuild](../playbooks/lancedb-rebuild.md)

---

## Script Locations

All scripts are located in: `.kiro/knowledge/scripts/`

**Rationale**: 
- Keeps root directory clean
- Groups automation scripts together
- Easy to find and maintain
- Part of knowledge base structure

---

## Running Scripts

### From Root Directory

**Windows**:
```bash
# Setup MCP
.kiro\knowledge\scripts\setup_mcp.bat

# Test
.kiro\knowledge\scripts\test_quick.bat

# Update docs
.kiro\knowledge\scripts\update_docs.bat
```

**Linux/Mac**:
```bash
# Setup MCP
.kiro/knowledge/scripts/setup_mcp.sh

# Make executable if needed
chmod +x .kiro/knowledge/scripts/*.sh
```

### From Scripts Directory

```bash
cd .kiro\knowledge\scripts

# Windows
setup_mcp.bat
test_quick.bat
update_docs.bat

# Linux/Mac
./setup_mcp.sh
```

---

## Path Resolution

All scripts use relative paths from their location to find project root:

```batch
REM Windows batch script
set PROJECT_ROOT=%~dp0..\..\..\
python "%PROJECT_ROOT%scripts\status.py"
```

```bash
# Linux/Mac shell script
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
PROJECT_PATH="$(dirname "$(dirname "$(dirname "$SCRIPT_DIR")")")"
python "$PROJECT_PATH/scripts/status.py"
```

**Path structure**:
```
.kiro/knowledge/scripts/setup_mcp.bat
          ↑ Go up 3 levels to reach project root
          ../../../scripts/status.py
```

---

## Prerequisites

### All Scripts

- Python 3.x installed
- Project dependencies: `pip install -r scripts/requirements.txt`

### MCP Setup Scripts

- `pip` package manager
- MCP package: `pip install mcp`

### Test/Update Scripts

- LanceDB indexed (run once: `python scripts/ingest.py`)
- Python packages: lancedb, sentence-transformers, pandas

---

## Troubleshooting

### Script Won't Run

**Windows**:
```bash
# Check if file exists
dir .kiro\knowledge\scripts\setup_mcp.bat

# Run with full path
"%CD%\.kiro\knowledge\scripts\setup_mcp.bat"
```

**Linux/Mac**:
```bash
# Check if file exists
ls -la .kiro/knowledge/scripts/

# Make executable
chmod +x .kiro/knowledge/scripts/*.sh

# Run
./.kiro/knowledge/scripts/setup_mcp.sh
```

### Path Errors

If script can't find Python files:

1. **Verify you're in project root**:
   ```bash
   # Should show: F:\PROJECT\ai-agent
   cd
   ```

2. **Check scripts folder exists**:
   ```bash
   dir scripts\status.py
   ```

3. **Use absolute paths** (temporary workaround):
   ```bash
   python F:\PROJECT\ai-agent\scripts\status.py
   ```

### Permission Errors

**Windows**: Run as Administrator if needed

**Linux/Mac**: 
```bash
chmod +x .kiro/knowledge/scripts/*.sh
```

---

## Adding New Scripts

When adding new automation scripts:

1. **Create script file** in `.kiro/knowledge/scripts/`
2. **Use relative paths** from script location to project root
3. **Add documentation** to this README
4. **Test from multiple directories** (root, scripts dir)
5. **Update** `last_updated` field in frontmatter

**Template for new script**:

```batch
@echo off
REM Description of what this script does

set PROJECT_ROOT=%~dp0..\..\..\

echo ========================================
echo Script Name
echo ========================================
echo.

REM Your script logic here
python "%PROJECT_ROOT%scripts\your_script.py"

echo.
echo Complete!
pause
```

---

## Related Documentation

- [Project Overview](../projects/ai-agent-overview.md)
- [MCP Setup Guide](../references/mcp-setup-guide.md)
- [Knowledge Base Maintenance](../playbooks/knowledge-base-maintenance.md)
- [LanceDB Rebuild](../playbooks/lancedb-rebuild.md)

---

## Quick Reference

| Script | Purpose | When to Use |
|--------|---------|-------------|
| `setup_mcp.bat/sh` | Setup MCP server | One-time initial setup |
| `test_quick.bat` | Test search | Verify database working |
| `update_docs.bat` | Rebuild index | After editing docs |

**Common workflow**:
1. First time: Run `setup_mcp.bat`
2. Add docs: Edit `.md` files in `.kiro/knowledge/`
3. Update index: Run `update_docs.bat`
4. Test: Run `test_quick.bat` or search in agent
