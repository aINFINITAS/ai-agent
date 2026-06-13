---
title: Knowledge Base Maintenance Guide
category: playbooks
project: ai-agent
service: LanceDB
tags: [maintenance, rebuild, index, knowledge-base, operations]
last_updated: 2026-06-13
source: scripts/rebuild.py
---

# Knowledge Base Maintenance Guide

## When to Rebuild Index

Rebuild index when:
- ✅ Adding new `.md` files to `.kiro/knowledge/`
- ✅ Modifying existing `.md` file content
- ✅ Deleting `.md` files
- ✅ Moving files between directories
- ✅ Renaming files

**No rebuild needed for**:
- ❌ Code changes (`.java`, `.js`, etc.)
- ❌ Config file changes
- ❌ Script changes

---

## Rebuild Options

### Option 1: Quick Rebuild (Fastest) ⭐

```bash
python scripts\rebuild.py
```

**When to use**: Adding/editing few files, no backup needed

**Duration**: ~1-2 minutes

**Output**:
```
Dropping existing table 'knowledge'...
✓ Table 'knowledge' dropped

Processing files and generating embeddings...
✓ Processed 20 files into 7,200 chunks

✓ Rebuild complete!
```

### Option 2: Rebuild With Backup (Safe)

```bash
python scripts\rebuild.py --backup
```

**When to use**: Major changes, want backup first

**Duration**: ~2-3 minutes

**Output**:
```
Creating backup at vectordb/lancedb_backup_20260613_143022...
✓ Backup created

This will delete and rebuild the index. Continue? [y/N]: y

Dropping existing table...
Processing files...
✓ Rebuild complete!

Change: +150 chunks
```

### Option 3: Fresh Ingest (Initial Setup)

```bash
python scripts\ingest.py
```

**When to use**: 
- First time setup
- Database corruption
- Testing from scratch

**Duration**: ~2-5 minutes (depends on file count)

---

## Workflow: Adding New Documentation

### Step 1: Create/Edit File

Create new file in `.kiro/knowledge/`:

```bash
# Example: Add new implementation guide
notepad .kiro\knowledge\implementation\new-feature-guide.md
```

**Important**: File must have frontmatter:

```yaml
---
title: New Feature Guide
category: implementation
project: ai-agent
service: feature-service
tags: [feature, guide, implementation]
last_updated: 2026-06-13
source: feature-implementation
---

# Content here...
```

### Step 2: Rebuild Index

```bash
python scripts\rebuild.py
```

### Step 3: Verify

```bash
# Test search
python scripts\agent_search.py "new feature"

# Or check stats
python scripts\status.py
```

### Step 4: Test in Agent

```
Search the knowledge base for "new feature"
```

---

## Quick Commands

### Check Status
```bash
python scripts\status.py
```

Output:
```
✓ Database: vectordb/lancedb
✓ Table: knowledge
✓ Total chunks: 7,200

Chunks per service:
  architecture    : 2,500 chunks
  implementation  : 1,800 chunks
  references      : 1,200 chunks
  ...
```

### Rebuild Without Confirmation
```bash
# For automation
echo y | python scripts\rebuild.py
```

### Check What Will Be Indexed
```bash
# Count markdown files
dir /s /b .kiro\knowledge\*.md | find /c ".md"
```

---

## Index Statistics

### Before Rebuild
```bash
python scripts\status.py
```

Note current stats:
```
Total chunks: 6,838
Total files: 17
```

### After Rebuild
```bash
python scripts\status.py
```

Compare:
```
Total chunks: 7,200  (+362 chunks)
Total files: 20      (+3 files)
```

---

## Troubleshooting

### Problem: Rebuild Takes Too Long

**Cause**: Large number of files or slow CPU

**Solutions**:
1. Be patient (first time model loads ~30s)
2. Close other applications
3. Check progress in terminal

**Normal times**:
- 10 files: ~1 minute
- 20 files: ~2 minutes
- 50 files: ~5 minutes

### Problem: New Files Not Found After Rebuild

**Check 1: File location**
```bash
# Must be in .kiro/knowledge/
dir .kiro\knowledge\implementation\your-file.md
```

**Check 2: File extension**
```bash
# Must be .md not .txt
# Correct: file.md
# Wrong: file.txt, file.markdown
```

**Check 3: File not empty**
```bash
# File must have content
type .kiro\knowledge\implementation\your-file.md
```

### Problem: Rebuild Fails

**Error**: `No markdown files found`

**Solution**:
```bash
# Check files exist
dir /s .kiro\knowledge\*.md

# Should see files listed
```

**Error**: `ModuleNotFoundError`

**Solution**:
```bash
pip install -r scripts/requirements.txt
```

**Error**: `Database locked`

**Solution**:
```bash
# Close any programs using the database
# Kill Python processes
taskkill /F /IM python.exe

# Try again
python scripts\rebuild.py
```

---

## Best Practices

### 1. Always Add Frontmatter

```yaml
---
title: Document Title
category: architecture|implementation|reference|decision|troubleshooting
project: ai-agent
service: service-name
tags: [tag1, tag2, tag3]
last_updated: 2026-06-13
source: source-reference
---
```

### 2. Use Descriptive Filenames

```bash
# Good
payment-processing-flow.md
user-authentication-guide.md
lancedb-troubleshooting.md

# Bad
doc1.md
notes.md
temp.md
```

### 3. Organize by Category

```
.kiro/knowledge/
├── architecture/     # System design docs
├── implementation/   # How-to guides
├── references/       # API references
├── decisions/        # Decision records
└── troubleshooting/  # Problem solutions
```

### 4. Keep Chunks Focused

- One topic per section
- Use clear headings
- Keep sections < 800 tokens
- Link related documents

### 5. Update last_updated Field

```yaml
last_updated: 2026-06-13  # Always update when editing
```

---

## Maintenance Schedule

### Daily (If Active Development)
```bash
# Quick check
python scripts\status.py
```

### Weekly (Regular Updates)
```bash
# Rebuild if docs changed
python scripts\rebuild.py
```

### Monthly (Major Updates)
```bash
# Backup and rebuild
python scripts\rebuild.py --backup
```

### As Needed
```bash
# After adding new docs
# After major content changes
# After moving/renaming files
```

---

## Automation Scripts

### Auto-Rebuild on File Change (Advanced)

Create `watch_and_rebuild.bat`:

```batch
@echo off
echo Watching .kiro/knowledge/ for changes...
echo Press Ctrl+C to stop

:loop
timeout /t 60 /nobreak > nul
echo Checking for changes...
python scripts\rebuild.py --no-confirm
goto loop
```

**Note**: Requires `--no-confirm` flag (not implemented yet)

---

## Performance Tips

### 1. Batch Updates

Instead of rebuilding after each file:
1. Add/edit multiple files
2. Rebuild once at the end

### 2. Exclude Large Files

Skip very large files if not needed:
- Move to different directory
- Or use `.gitignore` pattern

### 3. Monitor Index Size

```bash
# Check database size
dir vectordb\lancedb

# Typical: 10-50MB for 50 files
```

---

## Quick Checklist

Before rebuild:
- [ ] Files in `.kiro/knowledge/`
- [ ] Files are `.md` format
- [ ] Files have frontmatter
- [ ] Content is meaningful

After rebuild:
- [ ] Run `python scripts/status.py`
- [ ] Check chunk count increased
- [ ] Test search: `python scripts/agent_search.py "new content"`
- [ ] Test in agent: `"Search KB for new content"`

---

## Related Documentation

- [Knowledge Manager Skill](../../skills/knowledge-manager/SKILL.md)
- [LanceDB Rebuild Playbook](lancedb-rebuild.md)
- [LanceDB Implementation](../implementation/lancedb-implementation.md)

---

## Summary

**Workflow for adding new docs**:
1. Create/edit `.md` file in `.kiro/knowledge/`
2. Run `python scripts\rebuild.py`
3. Test: `python scripts\agent_search.py "your query"`
4. Done! Agent can search new content

**Main commands**:
```bash
# Rebuild index
python scripts\rebuild.py

# Check status
python scripts\status.py

# Test search
python scripts\agent_search.py "query"
```

**Frequency**: Rebuild after adding/editing docs, no need to rebuild daily.
