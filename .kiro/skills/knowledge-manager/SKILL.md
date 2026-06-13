---

name: knowledge-manager
description: Create, update, organize, and maintain project knowledge documentation. Use when documenting services, architecture, implementation details, troubleshooting steps, decisions, or project knowledge.
-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

# Purpose

Maintain a structured knowledge repository that can be consumed by humans, AI agents, semantic search systems, and RAG pipelines.

The agent must continuously improve documentation quality, reduce duplication, and keep knowledge synchronized with the codebase.

# Knowledge Structure

The repository follows this structure:

.kiro/knowledge/

├── memory/
├── projects/
├── architecture/
├── implementation/
├── troubleshooting/
├── decisions/
├── references/
├── tasks/
├── playbooks/
├── scripts/           # Shell and batch scripts
└── generated/

# Responsibilities

## Create Documentation

Create new documents when:

* A new service is introduced
* A new feature is implemented
* A new architecture decision is made
* A new troubleshooting case is discovered
* A significant implementation pattern is identified

## Update Documentation

Update existing documents when:

* APIs change
* Event flows change
* Dependencies change
* Architecture changes
* Existing documentation becomes outdated

Never create duplicate documents if an existing document should be updated.

# Document Metadata

Every markdown file must begin with frontmatter:

```yaml
---
title:
category:
project:
service:
tags:
last_updated:
source:
---
```

Update `last_updated` whenever the document changes.

# Categories

Valid categories:

* architecture
* implementation
* troubleshooting
* decision
* reference
* project
* memory
* tasks
* playbooks
* scripts

# Documentation Rules

## Architecture

Document:

* System overview
* Service responsibilities
* Dependencies
* Event flows
* Integration points

## Implementation

Document:

* Business logic
* API behavior
* Design patterns
* Configuration requirements
* Deployment considerations

## Troubleshooting

Document:

* Symptoms
* Root cause
* Resolution
* Prevention
* Related systems

## Decisions

Document:

* Context
* Problem
* Options considered
* Decision
* Consequences

## Tasks

Document:

* Task description
* Implementation requirements
* Acceptance criteria
* Dependencies
* Priority
* Status
* Related components

## Playbooks

Document:

* Operational procedures
* Maintenance workflows
* Troubleshooting guides
* Step-by-step instructions
* Common operations
* Best practices

## Scripts

Store:

* Shell scripts (.sh)
* Batch scripts (.bat)
* Automation scripts
* Setup scripts
* Utility scripts

Include a companion .md file documenting:
* Script purpose
* Usage instructions
* Parameters
* Examples
* Prerequisites

# Knowledge Quality Standards

When updating documentation:

1. Remove obsolete information.
2. Avoid duplicate content.
3. Prefer concise explanations.
4. Link related documents.
5. Preserve historical decisions.
6. Use clear section headings.
7. Keep examples practical.

# Retrieval Optimization

Structure documents for semantic search:

* Use descriptive headings.
* Keep sections focused on a single topic.
* Avoid excessively large files.
* Prefer multiple small documents over one large document.
* Include meaningful keywords naturally.

# Change Detection

When reviewing code changes:

1. Identify impacted services.
2. Identify impacted APIs.
3. Identify impacted events.
4. Identify impacted dependencies.
5. Determine which documents require updates.
6. Update documentation before completing the task.

# Output Requirements

For every documentation task:

1. Determine create vs update.
2. Identify target location.
3. Generate or update markdown.
4. Validate metadata.
5. Verify consistency with existing knowledge.
6. Ensure retrieval-friendly structure.
